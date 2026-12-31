/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkEventsPayload;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.RequestNetworkEventsPayload;
import dev.jstech.computers.printer.PrintLayout;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What happened on the network, day by day: every event with the machine it happened to, only those that were trouble,
 * or the Operations that are over. What is shown can be searched, printed and saved as a text file.
 */
final class NetLogPage implements INetPage {

    private final NetManagerModel model;
    private final INetManager manager;
    private final PrintDialog printDialog;
    private final FileDialog files;
    private final Supplier<String> programName;
    private final SearchBox search = new SearchBox("find_in_log", NetManagerTexts.FIND_IN_LOG);
    private final Every refresh = Every.startingNow(REFRESH_MS);
    private List<NetworkEventsPayload.Row> rows = List.of();
    private long revision = RequestNetworkEventsPayload.NOTHING_KNOWN;
    private boolean answered;
    private Show show = Show.EVERYTHING;
    /* The one level shown, which only a test asks for; null for whatever the choice above keeps. */
    @Nullable
    private EventLevel only;
    /* What became of the last export, told at the foot until the next choice; and where it was sent. */
    @Nullable
    private Text exported;
    @Nullable
    private String exportedPath;
    private int scroll;
    private int over;

    private static final long REFRESH_MS = 1_000L;
    private static final int ROW_H = 17;
    private static final int DAY_H = 14;
    private static final int TOP = 25;
    /*
     * Plain text, which the Editor opens: a .log is the system's own, written only by the system, so a program's save
     * of one is refused.
     */
    private static final String FILE_NAME = "network-log-day%d.txt";
    private static final String FILE_KIND = "txt";

    NetLogPage(final NetManagerModel model, final INetManager manager, final IDesktopApp owner,
               final PrintDialog printDialog, final Supplier<String> programName) {
        this.model = model;
        this.manager = manager;
        this.printDialog = printDialog;
        this.files = new FileDialog(model.host(), owner);
        this.programName = programName;
    }

    /** Takes what the server says the log holds, if it is about this window's Mainframe. */
    void accept(final NetworkEventsPayload payload) {
        // Nothing changed since a revision that is not the one held here: said to another window of this Mainframe.
        if (!payload.hostPos().equals(this.model.host())
                || payload.unchanged() && payload.revision() != this.revision) {
            return;
        }
        this.answered = true;
        this.revision = payload.revision();
        if (!payload.unchanged()) {
            this.rows = payload.rows();
        }
    }

    /** Asks the server for the log, saying which revision this window holds. */
    void request() {
        PacketDistributor.sendToServer(new RequestNetworkEventsPayload(this.model.host(),
                RequestNetworkEventsPayload.ANY_LEVEL, RequestNetworkEventsPayload.ANY_MACHINE,
                RequestNetworkEventsPayload.PERIOD_ALL, this.revision));
    }

    /** The events shown now, newest first. */
    List<NetworkEventsPayload.Row> shown() {
        return this.rows.stream().filter(this::keeps).toList();
    }

    /** The Operations shown now, newest first. */
    List<OperationRecord> operations() {
        return this.model.logged().stream().filter(one -> this.search.finds(NetOperationsPage.titleOf(one),
                NetManagerModel.asker(one))).toList();
    }

    boolean answered() {
        return this.answered;
    }

    /** Shows only the events of {@code level}, or every one for null; for tests. */
    void showLevel(@Nullable final EventLevel level) {
        this.only = level;
        this.showEvents(true);
    }

    /** Shows the events, or the Operations that are over. */
    void showEvents(final boolean events) {
        this.choose(events ? Show.EVERYTHING : Show.OPERATIONS);
    }

    FileDialog exportDialog() {
        return this.files;
    }

    @Nullable
    String exportedPath() {
        return this.exportedPath;
    }

    /** What is shown as the file it is saved as: one line each. */
    String exportText() {
        final StringBuilder out = new StringBuilder();
        for (final List<String> line : this.table()) {
            out.append(String.join(" ", line)).append('\n');
        }
        return out.toString();
    }

    @Override
    public SearchBox search() {
        return this.search;
    }

    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.one(page + "show", () -> this.show, told -> this.show = told, Show.values())
                .one(page + "only", () -> this.only, told -> this.only = told, EventLevel.values())
                .number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public boolean scrolled(final int notches) {
        this.scroll = Math.max(0, Math.min(this.over, this.scroll - notches * ROW_H));
        return true;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        if (!OffscreenDesktop.drawingFace() && this.refresh.due()) {
            this.request();
        }
        final long trouble = this.rows.stream().filter(NetLogPage::isTrouble).count();
        int at = x + 8;
        for (final Show each : Show.values()) {
            final String title = PagePen.say(each == Show.TROUBLE ? NetManagerTexts.TROUBLE_COUNT.with(trouble)
                    : each.title.text());
            at = pen.chip("log." + each.id, at, y + 6, title, this.show == each && this.only == null, () -> {
                this.only = null;
                this.choose(each);
            });
        }
        final String save = PagePen.say(NetManagerTexts.SAVE_AS);
        final int saveW = pen.smallW(save) + 12;
        int right = x + w - 8 - saveW;
        pen.button("export", right, y + 6, saveW, save, false, this::chooseExport);
        final String print = GameText.resolve(PrintTexts.PRINT);
        final int printW = pen.smallW(print) + 12;
        if (right - printW - 4 > at) {
            right -= printW + 4;
            pen.button("print", right, y + 6, printW, print, false, this::print);
        }
        if (right - at > 50) {
            final int searchW = Math.min(78, right - at - 6);
            this.search.render(pen, right - searchW - 5, y + 6, searchW);
        }
        final int foot = this.exported == null ? 0 : 12;
        this.days(pen, x, y + TOP, w, h - TOP - foot);
        if (this.exported != null) {
            pen.small(pen.cut(PagePen.say(this.exported), w - 16), x + 8, y + h - 10, pen.dim());
        }
    }

    private void days(final PagePen pen, final int x, final int y, final int w, final int h) {
        final List<Line> lines = this.lines();
        if (lines.isEmpty()) {
            pen.small(PagePen.say(this.show == Show.EVERYTHING && this.only == null && this.search.empty()
                    ? NetManagerTexts.LOG_IS_EMPTY : NetManagerTexts.NOTHING_LOGGED), x + 10, y + 6, pen.dim());
            return;
        }
        final long today = GameCalendar.day(NetManagerModel.dayTime());
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        int at = y - this.scroll;
        long day = Long.MIN_VALUE;
        try {
            for (int i = 0; i < lines.size(); i++) {
                final Line line = lines.get(i);
                if (line.day() != day) {
                    at += day == Long.MIN_VALUE ? 0 : 3;
                    day = line.day();
                    if (at + DAY_H > y && at < y + h) {
                        pen.fill(x, at, w, 12, pen.soft());
                        pen.strong(PagePen.say(day < 0L ? NetManagerTexts.BEFORE_DAYS.text() : day == today
                                ? NetManagerTexts.TODAY.with(day) : NetManagerTexts.ON_DAY.with(day)), x + 10, at + 2,
                                pen.ink());
                    }
                    at += DAY_H;
                }
                if (at + ROW_H > y && at < y + h) {
                    this.line(pen, x, at, w, line, i);
                }
                at += ROW_H;
            }
        } finally {
            Draw.popScissor(pen.graphics());
        }
        final int whole = at + this.scroll - y;
        this.over = Math.max(0, whole - h);
        this.scroll = Math.min(this.scroll, this.over);
        pen.scrolled(x + w - 4, y + 2, h - 4, this.scroll, whole, h, to -> this.scroll = to);
    }

    private void line(final PagePen pen, final int x, final int at, final int w, final Line line, final int index) {
        pen.fill(x + 10, at + 1, 2, 13, line.tone());
        pen.small(line.clock(), x + 17, at + 4, pen.dim());
        if (line.operation() != null) {
            DesktopItems.data(pen.graphics(), pen.font(), line.operation().key(), x + 45, at, null);
            pen.spot("logged." + index, x + 4, at, w - 12, ROW_H - 1, () -> this.manager.detail(line.operation()));
        } else {
            final NetManagerModel.Machine machine = this.model.named(line.who());
            if (machine != null) {
                MachinePictures.draw(pen.graphics(), x + 45, at, machine.node().kind(), machine.era(), pen.skin());
                pen.spot("logged." + index, x + 4, at, w - 12, ROW_H - 1, () -> {
                    this.model.pick(machine.id());
                    this.manager.go(NetPage.DEVICES);
                });
            } else {
                NetManagerRail.network(pen, x + 48, at + 3);
            }
        }
        int from = x + 65;
        if (!line.who().isEmpty()) {
            final String who = pen.cut(line.who(), w / 3);
            from += pen.strong(who, from, at + 4, line.operation() == null ? pen.ink()
                    : OperationPalette.colorFor(line.operation().type())) + 5;
        }
        pen.small(pen.cut(line.what(), x + w - 10 - from), from, at + 4, pen.ink());
    }

    /* What is shown, newest first: with everything, what happened and the Operations that are over as they fell. */
    private List<Line> lines() {
        if (this.show == Show.OPERATIONS) {
            return this.operationLines();
        }
        final List<Line> lines = this.eventLines();
        if (this.show == Show.EVERYTHING && this.only == null) {
            lines.addAll(this.operationLines());
            lines.sort(Comparator.comparingLong(Line::at).reversed());
        }
        return lines;
    }

    private List<Line> eventLines() {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final List<Line> out = new ArrayList<>();
        for (final NetworkEventsPayload.Row row : this.shown()) {
            final EventLevel level = EventLevel.byId(row.level());
            out.add(new Line(row.dayTime(), GameCalendar.day(row.dayTime()), NetManagerModel.clock(row.dayTime()),
                    level == EventLevel.ERROR ? c.bad() : level == EventLevel.WARN ? c.warn() : c.good(),
                    GameText.resolve(level.label()), row.machineName(), GameText.resolve(row.message()), null));
        }
        return out;
    }

    private List<Line> operationLines() {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final List<Line> out = new ArrayList<>();
        for (final OperationRecord one : this.operations()) {
            final boolean stamped = one.settledAt() != 0L;
            final String subject = NetOperationsPage.titleOf(one).substring(
                    OperationPalette.labelFor(one.type()).length() + 1);
            final String asker = NetManagerModel.asker(one);
            final String kind = OperationPalette.labelFor(one.type());
            out.add(new Line(stamped ? one.settledDayTime() : -1L,
                    stamped ? GameCalendar.day(one.settledDayTime()) : -1L,
                    stamped ? NetManagerModel.clock(one.settledDayTime()) : "",
                    one.completed() ? c.good() : one.status() == OperationRecord.STATUS_PARTIAL ? c.warn() : c.bad(),
                    kind, kind, subject + "  " + ProcessList.statusLabel(one.status())
                    + (asker.isEmpty() ? "" : "  " + PagePen.say(NetManagerTexts.BY.with(asker))), one));
        }
        return out;
    }

    private void choose(final Show which) {
        this.show = which;
        this.scroll = 0;
        this.exported = null;
    }

    private boolean keeps(final NetworkEventsPayload.Row row) {
        if (this.only != null && EventLevel.byId(row.level()) != this.only) {
            return false;
        }
        final boolean kind = switch (this.show) {
            case TROUBLE -> isTrouble(row);
            case MACHINES -> !row.machineName().isEmpty();
            default -> true;
        };
        return kind && this.search.finds(row.machineName(), GameText.resolve(row.message()));
    }

    private static boolean isTrouble(final NetworkEventsPayload.Row row) {
        return EventLevel.byId(row.level()) != EventLevel.INFO;
    }

    /* What is shown, a row each, as it is printed and saved. */
    private List<List<String>> table() {
        final List<List<String>> out = new ArrayList<>();
        for (final Line line : this.lines()) {
            final String who = line.operation() != null ? NetManagerModel.asker(line.operation()) : line.who();
            out.add(List.of(String.valueOf(Math.max(0L, line.day())), line.clock(), line.sort(), who.isEmpty()
                    ? GameText.resolve(NetworkEvents.WHOLE_NETWORK) : who, line.what()));
        }
        return out;
    }

    private void print() {
        this.printDialog.show(PrintDialog.Document.text(GameText.resolve(NetworkManagerTexts.LOG_TITLE),
                this.programName.get(), PrintLayout.table(this.table(), false)));
    }

    private void chooseExport() {
        this.files.saveAs(NetworkEventLogTexts.EXPORT_TITLE.text(), "", String.format(Locale.ROOT, FILE_NAME,
                GameCalendar.day(NetManagerModel.dayTime())), List.of(FileDialog.Filter.of(
                NetworkEventLogTexts.TEXT_FILES, FILE_KIND)), this::exportTo);
    }

    private void exportTo(final String path) {
        final String content = this.exportText();
        final IHostAddress host = this.model.host();
        if (!FileSaves.sendUnheard(host, path, content)) {
            this.exported = FileSaves.tooLong(path, content);
            return;
        }
        FilesApps.diskChanged();
        this.exported = NetworkEventLogTexts.EXPORTED.with(path);
        this.exportedPath = path;
    }

    private enum Show {

        EVERYTHING("events", NetManagerTexts.EVERYTHING),
        TROUBLE("trouble", NetManagerTexts.TROUBLE_COUNT),
        MACHINES("machines", NetManagerTexts.DEVICES),
        OPERATIONS("operations", NetManagerTexts.LOG_OPERATIONS);

        private final String id;
        private final TextKey title;

        Show(final String id, final TextKey title) {
            this.id = id;
            this.title = title;
        }
    }

    /*
     * One line of a day: when, how bad, what sort of thing it is, who or what kind of Operation, what of it, and the
     * Operation it is of.
     */
    private record Line(long at, long day, String clock, int tone, String sort, String who, String what,
                        @Nullable OperationRecord operation) {
    }
}
