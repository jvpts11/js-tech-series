/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Frames 12's Task Manager. It opens on Home, which says in words how the computer is doing, with a card for each part
 * of it in a colour of its own, the programs that are taking the most, and Autopilot saying what it means and what can
 * be done. The processes, the hardware and the models loaded are each a page down its side.
 */
@PaletteHolder
final class TwelveTaskFace extends LaterTaskFace {

    private static final int HOME = 0;
    private static final int PROCESSES = 1;
    private static final int HARDWARE = 2;
    private static final int MODELS = 3;
    private static final int SIDE_W = 104;
    private static final int SIDE_ROW = 18;
    private static final int CARD_H = 56;
    /* How strongly a dark card's graph is filled under its line, in 255ths. */
    private static final int FILL_ALPHA = 0x40;
    private static final int GAP = 6;
    private static final int MOST_ROW = 24;
    private static final float TITLE = 1.5F;
    /* What each page's entry wears, by its program's picture. */
    private static final List<String> PICTURES = List.of("system_monitor", "task_manager", "device_manager",
            "neural_manager", "frames_services", "settings", "remote_control");

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/frames_task_12",
            new Colours(0xFFF6F8FD, 0xFFEDF1FA, 0xFFFFFFFF, 0xFFC9D2E4, 0xFF1B2130, 0xFF4A5266, 0xFF7A8398, 0xFFD9E5FA,
                    0xFF2A7AF0, 0xFFD9DFEC, 0xFFE8ECF5, 0xFFB9CDF2, 0xFF2A62C4, 0xFFD6E5FD, 0xFF9B51E0, 0xFFECDCFA,
                    0xFF12A594, 0xFFD0F0EC, 0xFFE8590C, 0xFFFBE0D1, 0xFF2F9E44, 0xFFD8F0DC, 0xFFD6336C, 0xFFFADBE6,
                    0xFFEEF2FC, 0xFFE0E9FA, 0xFFCDDCF8, 0xFFB3CAF5, 0xFF90B2F2, 0xFF6E9AEF, 0xFF161B2B, 0xFF1C2236,
                    0xFF232A42, 0xFFE8EEFF, 0xFF9AA6C6, 0xFF323B58, 0xFF2E3A63));

    TwelveTaskFace(final TaskMachine machine, final IWindow window) {
        super(machine, window);
        this.keep(PROCESSES, TaskColumns.processes());
    }

    @Override
    List<String> listed() {
        return this.page() == HOME ? this.most().stream().map(LiveProcess::name).toList() : super.listed();
    }

    @Override
    List<TextKey> pages() {
        return List.of(FramesTaskTexts.HOME, TaskManagerTexts.PROCESSES, FramesTaskTexts.HARDWARE,
                FramesTaskTexts.MODELS, TaskManagerTexts.SERVICES, TaskManagerTexts.STARTUP, TaskManagerTexts.USERS);
    }

    @Override
    int defaultWidth() {
        return 470;
    }

    @Override
    int defaultHeight() {
        return 304;
    }

    @Override
    int minWidth() {
        return 330;
    }

    @Override
    int minHeight() {
        return 200;
    }

    @Override
    TaskTable.Style style(final boolean totals) {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        return new TaskTable.Style(15, totals ? 25 : 14, SMALL, totals ? TaskColumns.totals(this.machine()) : null,
                false, true, false, totals ? c.heat() : new int[0], totals || !dark ? c.ink() : c.inkDark(),
                dark ? c.dimDark() : c.dim(), dark ? c.inkDark() : c.said(), dark ? c.onDark() : c.on(),
                dark ? c.inkDark() : c.ink(), dark ? c.cardDark() : c.side(), dark ? c.ruleDark() : c.cardRim(),
                dark ? c.pageDark() : c.page(), dark ? c.dimDark() : c.dim(), this.skin().iconSet());
    }

    @Override
    TaskPerformance.Ink ink() {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        return new TaskPerformance.Ink(dark ? c.inkDark() : c.ink(), dark ? c.dimDark() : c.dim(),
                dark ? c.cardDark() : c.card(), dark ? c.ruleDark() : c.cardRim(), dark ? c.onDark() : c.on(),
                c.blue(), true, dark ? c.ruleDark() : c.track(), c.fills(),
                new int[] {c.dim(), c.blue(), c.green(), c.purple(), c.pink()}, dark ? c.ruleDark() : c.track());
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        g.fill(x, y, x + w, y + h, dark ? c.pageDark() : c.page());
        g.fill(x, y, x + SIDE_W, y + h, dark ? c.sideDark() : c.side());
        this.drawSide(g, x, y, c, dark);
        final int px = x + SIDE_W + 9;
        final int pw = w - SIDE_W - 18;
        final int bottom = y + h - 5;
        final int ink = dark ? c.inkDark() : c.ink();
        if (this.page() == HOME) {
            this.drawHome(g, px, y + 8, pw, bottom, c, dark);
            return;
        }
        Draw.textScaled(g, this.font(), this.words(this.pages().get(this.page())), px, y + 8, ink, TITLE);
        final int top = y + 25;
        switch (this.page()) {
            case PROCESSES -> {
                this.drawProcesses(g, px, top, pw, bottom - top);
                this.flat(g, "end", px + pw - 56, y + 7, 56, 13, TaskManagerTexts.END_TASK_LOWER,
                        this.picked() == 0 ? dark ? c.cardDark() : c.track() : c.blue(),
                        this.picked() == 0 ? c.fieldRim() : c.blue(), this.picked() == 0 ? c.dim() : c.card(),
                        () -> {
                            if (this.picked() != 0) {
                                this.window().end(this.picked());
                            }
                        });
            }
            case HARDWARE -> this.performance().draw(g, px - 5, top, pw + 10, bottom - top, this.ink());
            case MODELS -> this.drawModels(g, px, top, pw, bottom, c, dark);
            case 4 -> this.drawServices(g, px, top, pw, bottom - top);
            case 5 -> this.drawStartup(g, px, top, pw);
            default -> this.drawUsers(g, px, top, pw);
        }
    }

    private void drawSide(final GuiGraphics g, final int x, final int y, final Colours c, final boolean dark) {
        g.fill(x + 7, y + 7, x + SIDE_W - 7, y + 21, dark ? c.cardDark() : c.card());
        Draw.outline(g, x + 7, y + 7, SIDE_W - 14, 14, this.seeking() ? c.blue() : dark ? c.ruleDark()
                : c.fieldRim());
        this.drawSought(g, FramesTaskTexts.FIND_PROCESS, x + 12, y + 12, SIDE_W - 24, dark ? c.inkDark() : c.ink(),
                dark ? c.dimDark() : c.dim());
        this.hits().add("search", x + 7, y + 7, SIDE_W - 14, 14, () -> {
            this.seek(true);
            this.turnTo(PROCESSES);
        });
        final List<TextKey> pages = this.pages();
        for (int i = 0; i < pages.size(); i++) {
            final int ry = y + 26 + i * SIDE_ROW;
            if (i == this.page()) {
                g.fill(x + 4, ry, x + SIDE_W - 4, ry + SIDE_ROW - 2, dark ? c.onDark() : c.on());
                g.fill(x + 4, ry, x + 6, ry + SIDE_ROW - 2, c.blue());
            }
            ProgramIcons.draw(g, x + 11, ry + 2, 12, 12, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                    PICTURES.get(i)), this.skin().iconSet());
            Draw.text(g, this.font(), this.font().plainSubstrByWidth(this.words(pages.get(i)), SIDE_W - 34),
                    x + 27, ry + 5, dark ? c.inkDark() : c.ink());
            final int index = i;
            this.hits().add("page:" + i, x + 4, ry, SIDE_W - 8, SIDE_ROW - 2, () -> this.turnTo(index));
        }
    }

    private void drawHome(final GuiGraphics g, final int x, final int y, final int w, final int bottom,
                          final Colours c, final boolean dark) {
        final TaskMachine m = this.machine();
        final int ink = dark ? c.inkDark() : c.ink();
        final boolean full = m.memoryPermille() >= 900;
        final TextKey title = full ? FramesTaskTexts.SHORT_OF_MEMORY : m.cpuNow() >= 60 || m.graphicsNow() >= 60
                ? FramesTaskTexts.WORKING_HARD : m.cpuNow() >= 25 ? FramesTaskTexts.WORKING : FramesTaskTexts.CALM;
        Draw.textScaled(g, this.font(), this.words(title), x, y, ink, TITLE);
        final List<Card> cards = this.cards(c);
        final int cw = (w - 2 * GAP) / 3;
        for (int i = 0; i < cards.size(); i++) {
            this.drawCard(g, x + i % 3 * (cw + GAP), y + 16 + i / 3 * (CARD_H + GAP), cw, cards.get(i), c, dark);
        }
        final int ly = y + 16 + (cards.size() + 2) / 3 * (CARD_H + GAP) + 2;
        Draw.text(g, this.font(), this.words(FramesTaskTexts.USING_THE_MOST), x, ly, ink);
        final int rw = w * 61 / 100;
        final List<LiveProcess> most = this.most();
        int ry = ly + 11;
        for (final LiveProcess one : most) {
            if (ry + MOST_ROW - 2 > bottom) {
                break;
            }
            this.drawMost(g, x, ry, rw, one, c, dark);
            ry += MOST_ROW;
        }
        this.drawAutopilot(g, x + rw + GAP + 2, ly + 11, w - rw - GAP - 2, Math.min(bottom, ly + 11 + 4 * MOST_ROW),
                most.isEmpty() ? null : most.getFirst(), full, c, dark);
    }

    private void drawCard(final GuiGraphics g, final int x, final int y, final int w, final Card card,
                          final Colours c, final boolean dark) {
        final int ground = dark ? c.cardDark() : c.card();
        final int rim = dark ? c.ruleDark() : c.cardRim();
        g.fill(x, y, x + w, y + CARD_H, ground);
        TaskGraphs.chart(g, x + 1, y + 26, w - 1, CARD_H - 27, card.series(), card.most(),
                new TaskGraphs.Ink(card.line(), dark ? MachineArt.alpha(card.line(), FILL_ALPHA) : card.fill(),
                        ground, ground, 0), 1, 1);
        Draw.outline(g, x, y, w, CARD_H, rim);
        g.fill(x, y, x + 2, y + CARD_H, card.line());
        Draw.text(g, this.font(), this.words(card.name()), x + 8, y + 5, dark ? c.inkDark() : c.said());
        this.small(g, this.cut(card.said(), w - 14), x + 8, y + 16, dark ? c.dimDark() : c.dim());
        final int pw = (int) (this.font().width(card.figure()) * TITLE);
        Draw.textScaled(g, this.font(), card.figure(), x + w - 6 - pw, y + 4, dark ? c.inkDark() : c.ink(), TITLE);
        this.hits().add("card:" + card.part(), x, y, w, CARD_H, () -> {
            this.performance().pick(card.part());
            this.turnTo(HARDWARE);
        });
    }

    private List<Card> cards(final Colours c) {
        final TaskMachine m = this.machine();
        final ProcessTablePayload.Totals totals = m.feed().totals();
        final MachineReadingsPayload now = m.readings().latest();
        final int mhz = m.data() == null ? 0 : m.data().cpuMhz();
        final String heat = now == null || !now.hasTemperature() ? "" : ", " + GameText.resolve(
                TaskManagerTexts.CELSIUS.with(now.celsius()));
        final List<Card> out = new ArrayList<>();
        out.add(new Card(TaskManagerTexts.CPU, m.cpuNow() + "%", String.format(Locale.ROOT, "%.1f GHz", mhz / 1_000.0)
                + heat, m.cpu(), 100, c.blue(), c.blueFill(), TaskPerformance.Part.CPU));
        out.add(new Card(TaskManagerTexts.MEMORY, Math.round(m.memoryPermille() / 10.0F) + "%", GameText.resolve(
                FramesTaskTexts.OF_GB.with(TaskColumns.gigabytes(m.usedMb()), TaskColumns.gigabytes(m.totalMb()))),
                m.memory(), 1_000, c.purple(), c.purpleFill(), TaskPerformance.Part.MEMORY));
        final SettingsSnapshotPayload.Gpu gpu = m.graphics();
        if (gpu.present()) {
            out.add(new Card(TaskManagerTexts.GPU, gpu.load() + "%", VramLedger.label(gpu.usedKb()) + " / "
                    + VramLedger.label(gpu.totalKb()), m.gpu(), 100, c.green(), c.greenFill(),
                    TaskPerformance.Part.GPU));
        }
        final int tops = m.processors().npuTops();
        if (tops > 0) {
            out.add(new Card(FramesTaskTexts.NPU, m.npuNow() + "%", GameText.resolve(FramesTaskTexts.TOPS.with(tops)),
                    m.npu(), 100, c.orange(), c.orangeFill(), TaskPerformance.Part.CPU));
        }
        out.add(new Card(FramesTaskTexts.DISK, Math.round(totals.diskPermille() / 10.0F) + "%",
                TaskColumns.tenths(m.diskKbps() / 1_024.0) + " MB/s", m.disk(), 100, c.leaf(), c.leafFill(),
                TaskPerformance.Part.DISK));
        out.add(new Card(TaskManagerTexts.NETWORK, Math.min(100, totals.netKbps() / 1_000) + "%",
                TaskColumns.tenths(totals.netKbps() / 1_000.0) + " Mbps", m.network(), m.network().most(2_000),
                c.pink(), c.pinkFill(), TaskPerformance.Part.NETWORK));
        return out;
    }

    /* The programs of the player's and the models that take the most of whatever they take the most of. */
    private List<LiveProcess> most() {
        return this.machine().feed().rows().stream().filter(one -> one.group() == ProcessDef.Group.APPS
                || one.gpuPermille() >= 100).sorted(Comparator.comparingDouble(
                (LiveProcess one) -> -this.weight(one))).limit(4).toList();
    }

    private double weight(final LiveProcess one) {
        return Math.max(Math.max(one.cpuPermille(), one.gpuPermille()) / 1_000.0,
                one.memKb() / (this.machine().totalMb() * 1_024.0));
    }

    private void drawMost(final GuiGraphics g, final int x, final int y, final int w, final LiveProcess one,
                          final Colours c, final boolean dark) {
        g.fill(x, y, x + w, y + MOST_ROW - 3, dark ? c.cardDark() : c.card());
        Draw.outline(g, x, y, w, MOST_ROW - 3, dark ? c.ruleDark() : c.cardRim());
        TaskTable.picture(g, one, x + 5, y + 2, 16, this.skin().iconSet());
        final boolean graphics = one.gpuPermille() >= one.cpuPermille() && one.gpuPermille() >= 50;
        final boolean memory = !graphics && one.memKb() / (this.machine().totalMb() * 1_024.0)
                > one.cpuPermille() / 1_000.0;
        final String much = graphics ? Math.round(one.gpuPermille() / 10.0F) + "% GPU" : memory
                ? TaskColumns.megabytes(one.memKb()) : TaskColumns.tenths(one.cpuPermille() / 10.0) + "% CPU";
        final int bar = w * 23 / 100;
        final int right = x + w - 6;
        final int mw = this.smallW(much);
        this.small(g, much, right - mw, y + 8, dark ? c.inkDark() : c.ink());
        final int bx = right - 44 - bar;
        g.fill(bx, y + 9, bx + bar, y + 12, dark ? c.ruleDark() : c.track());
        g.fill(bx, y + 9, bx + (int) (bar * Math.min(1.0, Math.max(0.04, this.weight(one)))), y + 12,
                graphics ? c.green() : c.blue());
        Draw.text(g, this.font(), StartCascade.cut(this.font(), one.name(), bx - x - 30, 1.0F), x + 26, y + 3,
                dark ? c.inkDark() : c.ink());
        this.small(g, this.cut(TaskTable.image(one), bx - x - 30), x + 26, y + 13, dark ? c.dimDark() : c.dim());
        this.hits().add("most:" + one.name(), x, y, w, MOST_ROW - 3, () -> {
            this.turnTo(PROCESSES);
            this.table().select(one.pid());
        });
    }

    /* Autopilot's word on what the machine is doing, and what can be done to what takes the most. */
    private void drawAutopilot(final GuiGraphics g, final int x, final int y, final int w, final int bottom,
                               @Nullable final LiveProcess first, final boolean full, final Colours c,
                               final boolean dark) {
        final int h = bottom - y - 3;
        g.fill(x, y, x + w, y + h, dark ? c.onDark() : c.on());
        Draw.outline(g, x, y, w, h, dark ? c.ruleDark() : c.pilotRim());
        final int title = dark ? c.inkDark() : c.pilotInk();
        ElevenTaskFace.glyph(g, MARK, x + 7, y + 6, c.blue());
        Draw.text(g, this.font(), this.words(FramesTaskTexts.AUTOPILOT), x + 19, y + 6, title);
        final boolean model = first != null && first.gpuPermille() >= 300
                && this.machine().graphics().computeLoad() > 0;
        final boolean busy = first != null && first.cpuPermille() >= 300;
        final String said = first != null && full ? GameText.resolve(FramesTaskTexts.SAYS_MEMORY.with(first.name()))
                : model ? this.words(FramesTaskTexts.SAYS_MODEL) : busy
                ? GameText.resolve(FramesTaskTexts.SAYS_CPU.with(first.name()))
                : this.words(FramesTaskTexts.SAYS_CALM);
        TextWall.paragraph(g, this.font(), said, x + 7, y + 19, w - 14, dark ? c.inkDark() : c.ink());
        if (first == null || !full && !model && !busy) {
            return;
        }
        this.flat(g, "slow", x + 7, y + h - 18, 56, 13, FramesTaskTexts.SLOW_IT_DOWN, c.blue(), c.blue(), c.card(),
                () -> this.machine().feed().prioritise(first.pid(), ProcessFigures.Priority.LOW.name()));
        final String end = this.words(FramesTaskTexts.END_IT);
        this.small(g, end, x + 69, y + h - 14, title);
        this.hits().add("end_first", x + 67, y + h - 18, this.smallW(end) + 4, 13,
                () -> this.window().end(first.pid()));
    }

    private void drawModels(final GuiGraphics g, final int x, final int y, final int w, final int bottom,
                            final Colours c, final boolean dark) {
        final SettingsSnapshotPayload.Gpu gpu = this.machine().graphics();
        if (gpu.usedBy().stream().noneMatch(SettingsSnapshotPayload.VramRow::model)) {
            this.small(g, this.words(FramesTaskTexts.NO_MODELS), x, y + 6, dark ? c.dimDark() : c.dim());
            return;
        }
        this.performance().drawShares(g, x, y + 2, w, bottom, this.ink());
    }

    /* Autopilot's mark, drawn small. */
    private static final List<String> MARK = List.of("...##...", "...##...", "..####..", "..#..#..", ".##..##.",
            ".#....#.", "##.##.##", "##....##");

    /** A part of the machine on Home: its name, its figure, what is said under it, its last minute and its colours. */
    private record Card(TextKey name, String figure, String said, TaskSeries series, int most, int line, int fill,
                        TaskPerformance.Part part) {
    }

    /**
     * Its colours: the page, the side, a card, the search box's rim, the words, a card's name, the lesser words, what
     * is in front, the blue of its mark, a card's rim, the track of a bar, Autopilot's rim and its words; each part's
     * line and fill; the tints of a cell from the least to the most; and in the dark the page, the side, a card, the
     * words, the lesser words, the rules and what is in front.
     */
    private record Colours(int page, int side, int card, int fieldRim, int ink, int said, int dim, int on, int blue,
                           int cardRim, int track, int pilotRim, int pilotInk, int blueFill, int purple,
                           int purpleFill, int green, int greenFill, int orange, int orangeFill, int leaf,
                           int leafFill, int pink, int pinkFill, int heat0, int heat1, int heat2, int heat3,
                           int heat4, int heat5, int pageDark, int sideDark, int cardDark, int inkDark, int dimDark,
                           int ruleDark, int onDark) {

        int[] heat() {
            return new int[] {this.heat0, this.heat1, this.heat2, this.heat3, this.heat4, this.heat5};
        }

        Map<TaskPerformance.Part, int[]> fills() {
            return Map.of(TaskPerformance.Part.CPU, new int[] {this.blue, this.blueFill}, TaskPerformance.Part.MEMORY,
                    new int[] {this.purple, this.purpleFill}, TaskPerformance.Part.DISK,
                    new int[] {this.leaf, this.leafFill}, TaskPerformance.Part.NETWORK,
                    new int[] {this.pink, this.pinkFill}, TaskPerformance.Part.GPU,
                    new int[] {this.green, this.greenFill}, TaskPerformance.Part.POWER,
                    new int[] {this.orange, this.orangeFill});
        }
    }
}
