/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.gui.layout.EventViewerLayout;
import dev.jstech.computers.gui.layout.MmcLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.journal.FramesEvent;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.journal.JournalLines;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The Frames' Event Viewer: what the system wrote down of the computer, from this start and the ones before it, in the
 * three logs the Frames keep. Why a computer that went dark did so is in System, among the errors.
 */
public final class EventViewerApp implements IMenuedApp {

    private final MachineLog log;
    private final Panel root = new Panel();
    private final ListView<JournalEntry> table;
    private final ProgramMenus menus = MmcPanes.menus(this, "event_viewer", this::lines, this::follow,
            this::askAgain);
    private OsSkin skin = OsSkin.fallback();
    private FramesEvent.Log shown = FramesEvent.Log.SYSTEM;
    private boolean errorsOnly;
    /* The events of the log shown, worked out again only when the journal or what is asked of it changes. */
    private List<JournalEntry> events = List.of();
    @Nullable
    private JournalEntry picked;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final List<FramesEvent.Log> LOGS = List.of(FramesEvent.Log.APPLICATION, FramesEvent.Log.SECURITY,
            FramesEvent.Log.SYSTEM);
    private static final Map<FramesEvent.Log, TextKey> LOG_WORDS = Map.of(FramesEvent.Log.APPLICATION,
            MachineLogTexts.APPLICATION, FramesEvent.Log.SECURITY, MachineLogTexts.SECURITY,
            FramesEvent.Log.SYSTEM, MachineLogTexts.SYSTEM);
    private static final Map<EventLevel, TextKey> LEVEL_WORDS = Map.of(EventLevel.INFO, MachineLogTexts.INFORMATION,
            EventLevel.WARN, MachineLogTexts.WARNING, EventLevel.ERROR, MachineLogTexts.ERROR);

    EventViewerApp(final IHostAddress host) {
        this.log = new MachineLog(host, this::sort);
        this.table = this.root.add(new ListView<JournalEntry>(() -> this.events, MmcLayout.ROW_H, this::renderRow)
                .setOnClick((index, button, mx, my) -> {
                    if (index >= 0 && index < this.events.size()) {
                        this.picked = this.events.get(index);
                    }
                }));
    }

    @Override
    public String title() {
        return GameText.resolve(MachineLogTexts.VIEWER);
    }

    @Override
    public int defaultWidth() {
        return EventViewerLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return EventViewerLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return EventViewerLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return EventViewerLayout.MIN_H;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public ProgramMenus menus() {
        return this.menus;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.log.drawn();
        this.lastX = x;
        this.lastY = y;
        this.lastW = width;
        this.lastH = height;
        g.fill(x, y, x + width, y + height, this.skin.fieldBg());
        MmcPanes.rule(g, this.skin, x, y, width);
        final int treeW = EventViewerLayout.treeW(width);
        final int actionsW = EventViewerLayout.actionsW(width);
        MmcPanes.tree(g, font, this.skin, x, y, height, treeW, this.tree(), 1 + LOGS.indexOf(this.shown));
        final int tableX = x + MmcLayout.tableX(treeW);
        final int tableW = MmcLayout.tableW(width, treeW, actionsW);
        this.headings(g, font, tableX, y + MmcLayout.BODY_Y, tableW);
        if (this.log.ready() && this.events.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(MachineLogTexts.NONE), tableW - 8),
                    tableX + MmcLayout.PAD, y + MmcLayout.rowsY() + 2, this.skin.dim());
        }
        final int detailY = EventViewerLayout.detailY(height);
        this.table.setBounds(tableX, y + MmcLayout.rowsY(), tableW, detailY - MmcLayout.rowsY() - 2);
        final List<String> lines = this.lines();
        MmcPanes.actions(g, font, this.skin, x + MmcLayout.actionsX(width, actionsW), y, height, actionsW, lines,
                lines.size(), "");
        final UiContext ctx = new UiContext(this.skin, font, mouseX, mouseY, partialTick);
        this.root.render(g, ctx);
        g.fill(tableX, y + detailY, tableX + tableW, y + detailY + 1, this.skin.edge());
        this.detail(g, font, tableX + MmcLayout.PAD, y, tableW - 2 * MmcLayout.PAD, height);
        this.menus.render(g, ctx, x, y, width, height);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        final int localX = (int) Math.floor(mouseX) - this.lastX;
        final int localY = (int) Math.floor(mouseY) - this.lastY;
        if (button == 0 && localX < EventViewerLayout.treeW(this.lastW)) {
            for (int i = 0; i < LOGS.size(); i++) {
                final int top = MmcLayout.treeRowY(i + 1);
                if (localY >= top && localY < top + MmcLayout.ROW_H) {
                    this.show(LOGS.get(i));
                }
            }
            return;
        }
        if (button == 0 && localX >= MmcLayout.actionsX(this.lastW, EventViewerLayout.actionsW(this.lastW))) {
            final int line = MmcPanes.lineAt(localY, EventViewerLayout.LINES, EventViewerLayout.LINES);
            if (line > 0) {
                this.follow(line);
            }
            return;
        }
        this.root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("log", () -> LOGS.indexOf(this.shown), told -> this.show(LOGS.get(Math.floorMod(told,
                        LOGS.size()))))
                .on("errors", () -> this.errorsOnly, told -> {
                    this.errorsOnly = told;
                    this.sort();
                })
                .panel("parts", this.root);
    }

    @Override
    public void onClosed() {
        this.log.closed();
    }

    /** The events listed, by their numbers, the latest first; what the client tests read. */
    public List<Integer> listed() {
        return this.events.stream().map(entry -> FramesEvent.of(entry).id()).toList();
    }

    /** The desktop point on the tree's log {@code index}, counted from 0. */
    public int[] logPoint(final int index) {
        return new int[] {this.lastX + EventViewerLayout.treeW(this.lastW) / 2,
                this.lastY + MmcLayout.treeRowY(index + 1) + MmcLayout.ROW_H / 2};
    }

    /** The desktop point on the table's row {@code index}. */
    public int[] rowPoint(final int index) {
        return this.table.rowCenter(index);
    }

    /** The event told whole under the table, or null when none is picked. */
    @Nullable
    public JournalEntry picked() {
        return this.picked;
    }

    private void show(final FramesEvent.Log which) {
        if (which != this.shown) {
            this.shown = which;
            this.table.setScroll(0);
            this.sort();
        }
    }

    /* The events of the log shown out of the whole journal, with the one picked let go when it is not among them. */
    private void sort() {
        final List<JournalEntry> out = new ArrayList<>();
        for (final JournalEntry entry : this.log.entries()) {
            if (FramesEvent.of(entry).log() == this.shown
                    && (!this.errorsOnly || entry.level() != EventLevel.INFO)) {
                out.add(entry);
            }
        }
        this.events = List.copyOf(out);
        if (this.picked != null && !this.events.contains(this.picked)) {
            this.picked = null;
        }
    }

    private void askAgain() {
        this.log.ask();
    }

    private List<String> tree() {
        final List<String> rows = new ArrayList<>(List.of(GameText.resolve(MachineLogTexts.LOCAL)));
        LOGS.forEach(one -> rows.add(GameText.resolve(LOG_WORDS.get(one))));
        return rows;
    }

    private List<String> lines() {
        return List.of(GameText.resolve(LOG_WORDS.get(this.shown)), GameText.resolve(MachineLogTexts.REFRESH),
                GameText.resolve(this.errorsOnly ? MachineLogTexts.EVERYTHING : MachineLogTexts.ERRORS_ONLY),
                GameText.resolve(MachineLogTexts.HELP));
    }

    private void follow(final int line) {
        switch (line) {
            case 1 -> this.askAgain();
            case 2 -> {
                this.errorsOnly = !this.errorsOnly;
                this.sort();
            }
            default -> ActiveDesktop.openProgramById("help_viewer");
        }
    }

    private void headings(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        g.fill(x, y, x + w, y + MmcLayout.HEADER_H, this.skin.panelBg());
        final TextKey[] headings = {MachineLogTexts.LEVEL, MachineLogTexts.WHEN, MachineLogTexts.SOURCE,
                MachineLogTexts.EVENT};
        for (int c = 0; c < headings.length; c++) {
            this.cell(g, font, x, w, c, y + 2, GameText.resolve(headings[c]), this.skin.dim());
        }
    }

    private void renderRow(final GuiGraphics g, final UiContext ctx, final JournalEntry one, final int index,
                           final int x, final int y, final int w, final int h, final boolean hovered,
                           final boolean selectedRow) {
        final Font font = ctx.font();
        if (one.equals(this.picked)) {
            g.fill(x, y, x + w, y + h, this.skin.listSelect());
        } else if (hovered) {
            g.fill(x, y, x + w, y + h, this.skin.listHover());
        }
        final FramesEvent event = FramesEvent.of(one);
        this.cell(g, font, x, w, 0, y + 1, GameText.resolve(LEVEL_WORDS.get(one.level())), this.levelInk(one));
        this.cell(g, font, x, w, 1, y + 1, GameText.resolve(JournalLines.when(one)), this.skin.text());
        this.cell(g, font, x, w, 2, y + 1, event.source(), this.skin.text());
        this.cell(g, font, x, w, 3, y + 1, String.valueOf(event.id()), this.skin.text());
    }

    private int levelInk(final JournalEntry one) {
        return one.level() == EventLevel.INFO ? this.skin.text() : MmcPanes.PALETTE.get().block();
    }

    private void cell(final GuiGraphics g, final Font font, final int x, final int w, final int column, final int y,
                      final String text, final int colour) {
        MmcPanes.cell(g, font, x, EventViewerLayout.columnX(w, column), EventViewerLayout.columnX(w, column + 1), y,
                text, colour);
    }

    /* The event picked, whole: its words, and in which log it is, by what and when. */
    private void detail(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h) {
        final JournalEntry one = this.picked;
        if (one == null) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(MachineLogTexts.PICK), w), x,
                    y + EventViewerLayout.detailLineY(h, 0), this.skin.dim());
            return;
        }
        final List<String> words = CutWords.lines(font, GameText.resolve(one.words()), w);
        for (int i = 0; i < Math.min(EventViewerLayout.WORD_LINES, words.size()); i++) {
            Draw.text(g, font, words.get(i), x, y + EventViewerLayout.detailLineY(h, i), this.skin.text());
        }
        final FramesEvent event = FramesEvent.of(one);
        final List<String> facts = List.of(
                GameText.resolve(MachineLogTexts.LOG_NAME.with(LOG_WORDS.get(event.log()), event.source())),
                GameText.resolve(MachineLogTexts.EVENT_ID.with(event.id(), LEVEL_WORDS.get(one.level()))),
                GameText.resolve(MachineLogTexts.LOGGED.with(JournalLines.when(one), this.log.computer())));
        for (int i = 0; i < facts.size(); i++) {
            Draw.text(g, font, Texts.clip(font, facts.get(i), w), x,
                    y + EventViewerLayout.detailLineY(h, EventViewerLayout.WORD_LINES + i), this.skin.dim());
        }
    }
}
