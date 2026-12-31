/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * Quince's Activity Monitor: over its list the round buttons that quit, inspect and sample a process, whose processes
 * are shown and a field that filters them; under it a panel for each thing a machine spends, its figures beside a black
 * graph of the last minute. From the flat faces on it has one more, for the energy the machine takes.
 */
@PaletteHolder
final class ActivityMonitorFace extends AbstractMonitorFace {

    private final boolean pulp;
    private final ProcessGrid grid = new ProcessGrid(List.of(
            new ProcessGrid.Column(FramesTaskTexts.PID, 30, true, one -> Integer.toString(one.pid()),
                    Comparator.comparingInt(LiveProcess::pid)),
            new ProcessGrid.Column(MonitorTexts.PROCESS_NAME, 40, false, LiveProcess::name, TaskColumns.BY_NAME),
            new ProcessGrid.Column(MonitorTexts.USER, 190, false, TaskColumns::user, USER.order()),
            new ProcessGrid.Column(MonitorTexts.CPU_SHARE, 270, true, one -> tenths(one.cpuPermille()),
                    TaskColumns.BY_CPU),
            new ProcessGrid.Column(MonitorTexts.THREADS, 316, true, THREADS.text(), THREADS.order()),
            new ProcessGrid.Column(MonitorTexts.REAL_MEMORY, 372, true, one -> TaskColumns.megabytes(one.memKb()),
                    TaskColumns.BY_MEMORY),
            new ProcessGrid.Column(MonitorTexts.KIND, 384, false, one -> this.kind(), TaskColumns.BY_NAME)), W, 1,
            CPU_COLUMN);
    private Whose whose = Whose.ALL;
    private Part part = Part.CPU;
    /** The process whose details stand over the list, 0 for none. */
    private int inspected;

    private static final int CPU_COLUMN = 3;
    private static final int W = 426;
    private static final int H = 270;
    private static final int TOOLS_H = 34;
    private static final int HEAD_H = 13;
    private static final int ROW_H = 13;
    private static final int PANEL_H = 82;
    private static final int GRAPH_W = 180;
    private static final int GRAPH_H = 36;
    private static final int LEAST_NETWORK = 2_000;
    private static final int PERMILLE = 1_000;
    private static final String[] INSPECT = {"X", ".", "X", "X", "X"};
    private static final String[] SAMPLE = {".X..X.", "X.XX.X"};

    private static final Palette<Colours> PULP = Palettes.declare(JsComputers.MODID, "app/activity_monitor",
            new Colours(0xFFD8D8D8, 0xFFC0C0C0, 0xFF7A7A7A, 0xFFFFFFFF, 0xFFDCDCDC, 0xFFA0A0A0, 0xFFB8D4F4, 0xFF7AAAE4,
                    0xFFFFFFFF, 0xFFEDF3FE, 0xFF3A76D8, 0xFFECECEC, 0xFF7AB0F0, 0xFF3A78D0, 0xFFFFFFFF, 0xFFD8D8D8,
                    0xFF8A8A8A, 0xFF141414));
    private static final Palette<Lights> LIGHTS = Palettes.declare(JsComputers.MODID, "app/activity_lights",
            new Lights(0xFFD0402A, 0xFF2A6AD0, 0xFF5A5A60, 0xFFFFFFFF, 0xFF101010, 0xFF1E3A24, 0xFF5AE07A, 0xFF2A8A3E,
                    0xFFFF5A4A, 0xFFB02A20, 0xFF2A8A3E, 0xFFC0302A, 0x40000000));

    /** Whose processes are listed. */
    private enum Whose {
        ALL(MonitorTexts.ALL_PROCESSES), MINE(MonitorTexts.MY_PROCESSES), SYSTEM(MonitorTexts.SYSTEM_PROCESSES);

        private final TextKey words;

        Whose(final TextKey words) {
            this.words = words;
        }

        private boolean lists(final LiveProcess process) {
            return this == ALL || mine(process) == (this == MINE);
        }
    }

    /** What the panel under the list is about. */
    private enum Part {
        CPU(MonitorTexts.CPU, 44), MEMORY(MonitorTexts.SYSTEM_MEMORY, 78), DISK(MonitorTexts.DISK_ACTIVITY, 68),
        NETWORK(MonitorTexts.NETWORK, 48), ENERGY(MonitorTexts.ENERGY, 44);

        private final TextKey words;
        private final int wide;

        Part(final TextKey words, final int wide) {
            this.words = words;
            this.wide = wide;
        }
    }

    ActivityMonitorFace(final TaskMachine machine, final IWindow window, final boolean pulp) {
        super(machine, window);
        this.pulp = pulp;
    }

    @Override
    TextKey title() {
        return MonitorTexts.ACTIVITY_MONITOR;
    }

    @Override
    List<TextKey> pages() {
        return List.of(MonitorTexts.PROCESSES);
    }

    @Override
    int defaultWidth() {
        return W;
    }

    @Override
    int defaultHeight() {
        return H;
    }

    @Override
    int minWidth() {
        return 340;
    }

    @Override
    int minHeight() {
        return 190;
    }

    @Override
    List<String> listed() {
        return this.grid.names();
    }

    @Override
    void scrollBy(final int rows) {
        this.grid.scrollBy(rows);
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final ShellPen pen = this.pen(g);
        final Colours c = this.colours();
        this.tools(pen, x, y, w, c);
        final int top = y + TOOLS_H;
        final int listH = h - TOOLS_H - PANEL_H;
        pen.fall(x, top, w, HEAD_H, c.headTop(), c.headFoot());
        pen.rect(x, top + HEAD_H, w, listH - HEAD_H, c.row());
        this.grid.render(pen, this.hits(), x, top, w, listH, this.found().stream().filter(this.whose::lists).toList(),
                new ProcessGrid.Style(ROW_H, HEAD_H, c.ink(), c.picked(), c.onPicked(), PagePen.mix(c.row(),
                        c.picked(), 0.12), c.stripe(), this.skin().iconSet()), (hx, hw, sorted) -> {
                    if (sorted) {
                        pen.fall(hx, top, hw, HEAD_H - ShellPen.THIN, c.sortedTop(), c.sortedFoot());
                    }
                }, this::processMenu, this.mouseX(), this.mouseY());
        pen.rect(x, top + HEAD_H - ShellPen.THIN, w, ShellPen.THIN, c.headLine());
        this.panel(g, pen, x, top + listH, w, c);
        final LiveProcess about = this.machine().feed().process(this.inspected);
        if (about != null) {
            this.inspect(pen, x + (w - 210) / 2, y + TOOLS_H, about, c);
        }
    }

    /* Pulp's own, or for the faces after it the window's: flat, its accent for what is chosen. */
    private Colours colours() {
        if (this.pulp) {
            return PULP.get();
        }
        final OsSkin skin = this.skin();
        final int page = skin.windowBg();
        final int light = PagePen.mix(page, skin.fieldBg(), 0.5);
        final int picked = PagePen.mix(skin.fieldBg(), skin.accent(), 0.25);
        return new Colours(page, page, skin.edge(), skin.fieldBg(), skin.fieldBg(), skin.edge(), picked, picked,
                skin.fieldBg(), PagePen.mix(skin.fieldBg(), skin.text(), 0.04), skin.accent(), page, skin.accent(),
                skin.accent(), light, light, skin.edge(), skin.text());
    }

    private String kind() {
        return this.machine().data() == null ? "" : GameText.resolve(this.machine().data().cpuArch());
    }

    // Over the list

    private void tools(final ShellPen pen, final int x, final int y, final int w, final Colours c) {
        final Lights l = LIGHTS.get();
        pen.fall(x, y, w, TOOLS_H, c.toolsTop(), c.toolsFoot());
        pen.rect(x, y + TOOLS_H - ShellPen.THIN, w, ShellPen.THIN, c.toolsLine());
        final int picked = this.grid.selected();
        final boolean any = this.machine().feed().process(picked) != null;
        this.tool(pen, "end", x + 34, y, MonitorTexts.QUIT_PROCESS, any ? l.quit() : l.sample(), DroidixMarks.CROSS, c,
                () -> {
                    if (any) {
                        this.window().end(picked);
                    }
                });
        this.tool(pen, "inspect", x + 90, y, MonitorTexts.INSPECT, any ? l.inspect() : l.sample(), INSPECT, c,
                () -> this.inspected = any ? picked : 0);
        this.tool(pen, "sample", x + 146, y, MonitorTexts.SAMPLE, l.sample(), SAMPLE, c,
                () -> this.machine().feed().ask());

        final int show = x + w - 208;
        pen.rect(show, y + 6, 96, 13, c.field());
        pen.frame(show, y + 6, 96, 13, c.fieldLine(), ShellPen.THIN);
        pen.text(pen.cut(ShellPen.say(this.whose.words), 78, ShellPen.SMALL), show + 6, y + 9.4F, c.ink(),
                ShellPen.SMALL);
        pen.glyph(UnixMarks.DOWN, show + 86, y + 11, c.fieldLine());
        pen.textMid(ShellPen.say(MonitorTexts.SHOW), show + 48, y + 24, c.ink(), ShellPen.SMALL);
        this.hits().add("show", show, y + 6, 96, 13, () -> this.window().unfold(this.whoseMenu(), show, y + 19));

        final int filter = x + w - 104;
        pen.rect(filter, y + 6, 96, 13, c.field());
        pen.frame(filter, y + 6, 96, 13, this.seeking() ? c.picked() : c.fieldLine(), ShellPen.THIN);
        pen.glyph(UnixMarks.FIND, filter + 4, y + 9, c.fieldLine());
        pen.text(pen.cut(this.sought() + (this.seeking() ? "_" : ""), 78, ShellPen.SMALL), filter + 14, y + 9.4F,
                c.ink(), ShellPen.SMALL);
        pen.textMid(ShellPen.say(MonitorTexts.FILTER), filter + 48, y + 24, c.ink(), ShellPen.SMALL);
        this.hits().add("search", filter, y + 6, 96, 13, () -> this.seek(true));
    }

    private void tool(final ShellPen pen, final String id, final int middle, final int y, final TextKey words,
                      final int colour, final String[] mark, final Colours c, final Runnable pressed) {
        for (int r = -8; r <= 8; r++) {
            final int half = (int) Math.sqrt(64 - r * r);
            pen.rect(middle - half, y + 12 + r, half * 2, 1, r > -7 || !this.pulp ? colour
                    : PagePen.mix(colour, LIGHTS.get().onTool(), 0.5));
        }
        pen.glyphMid(mark, middle, y + 12, LIGHTS.get().onTool());
        pen.textMid(ShellPen.say(words), middle, y + 24, c.ink(), ShellPen.SMALL);
        this.hits().add(id, middle - 27, y + 3, 54, 29, pressed);
    }

    // Under it

    private void panel(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                       final Colours c) {
        pen.rect(x, y, w, PANEL_H, c.panel());
        pen.rect(x, y, w, ShellPen.THIN, c.headLine());
        final List<Part> parts = this.pulp ? List.of(Part.CPU, Part.MEMORY, Part.DISK, Part.NETWORK)
                : List.of(Part.values());
        int left = x + (w - parts.stream().mapToInt(one -> one.wide).sum()) / 2;
        for (final Part one : parts) {
            final boolean on = one == this.part;
            pen.fall(left, y + 5, one.wide, 13, on ? c.tabTop() : c.offTop(), on ? c.tabFoot() : c.offFoot());
            pen.frame(left, y + 5, one.wide, 13, c.fieldLine(), ShellPen.THIN);
            pen.textMid(pen.cut(ShellPen.say(one.words), one.wide - 4, ShellPen.SMALL), left + one.wide / 2F, y + 8.4F,
                    on ? c.onPicked() : c.ink(), ShellPen.SMALL);
            this.hits().add("part:" + one.name(), left, y + 5, one.wide, 13, () -> this.part = one);
            left += one.wide;
        }
        final int gx = x + w - GRAPH_W - 10;
        final int at = y + 25;
        switch (this.part) {
            case CPU -> this.cpu(g, pen, x, at, gx, c);
            case MEMORY -> this.memory(g, pen, x, at, gx, c);
            case DISK -> this.disk(g, pen, x, at, gx, c);
            case NETWORK -> this.network(g, pen, x, at, gx, c);
            default -> this.energy(g, pen, x, at, gx, c);
        }
    }

    private void cpu(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int gx,
                     final Colours c) {
        final TaskMachine m = this.machine();
        final Lights l = LIGHTS.get();
        final int system = m.kernelNow();
        final int mine = m.cpuNow() - system;
        this.figure(pen, x, y, 0, MonitorTexts.USER_SHARE, mine + ".00", l.user());
        this.figure(pen, x, y, 1, MonitorTexts.SYSTEM_SHARE, system + ".00", l.system());
        this.figure(pen, x, y, 2, MonitorTexts.IDLE_SHARE, 100 - m.cpuNow() + ".00", c.ink());
        pen.text(this.say(MonitorTexts.PROCESS_COUNT.with(m.feed().rows().size())), x + 132, y, c.ink(),
                ShellPen.SMALL);
        pen.text(this.say(MonitorTexts.THREAD_COUNT.with(m.threads())), x + 132, y + 11, c.ink(), ShellPen.SMALL);
        this.graph(g, pen, gx, y, m.cpu(), 100, m.kernel());
    }

    private void memory(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int gx,
                        final Colours c) {
        final TaskMachine m = this.machine();
        this.figure(pen, x, y, 0, MonitorTexts.FREE_IS, amount(m.availableMb()), LIGHTS.get().user());
        this.figure(pen, x, y, 1, MonitorTexts.USED_IS, amount(m.usedMb()), LIGHTS.get().system());
        this.figure(pen, x, y, 2, MonitorTexts.TOTAL_IS, amount(m.totalMb()), c.ink());
        pen.text(this.say(MonitorTexts.SWAP_USED.with(amount(m.swap().usedMb()))), x + 132, y, c.ink(),
                ShellPen.SMALL);
        this.graph(g, pen, gx, y, m.memory(), PERMILLE, null);
    }

    private void disk(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int gx,
                      final Colours c) {
        final TaskMachine m = this.machine();
        this.figure(pen, x, y, 0, MonitorTexts.BUSY_IS, this.say(MonitorTexts.SHARE.with(this.diskNow())), c.ink());
        this.figure(pen, x, y, 1, MonitorTexts.MOVED_IS, this.say(MonitorTexts.MB_PER_SECOND.with(TaskColumns.tenths(
                m.diskKbps() / 1_024.0))), LIGHTS.get().user());
        this.graph(g, pen, gx, y, m.disk(), 100, null);
    }

    private void network(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int gx,
                         final Colours c) {
        final TaskSeries traffic = this.machine().network();
        this.figure(pen, x, y, 0, MonitorTexts.RECEIVED_IS, this.say(MonitorTexts.MBPS.with(this.receiving())),
                LIGHTS.get().user());
        this.figure(pen, x, y, 1, MonitorTexts.SENT_IS, this.say(MonitorTexts.MBPS.with(this.sending())),
                LIGHTS.get().system());
        this.graph(g, pen, gx, y, traffic, traffic.most(LEAST_NETWORK), null);
    }

    private void energy(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int gx,
                        final Colours c) {
        final MachineReadingsPayload now = this.machine().readings().latest();
        if (now == null) {
            return;
        }
        this.figure(pen, x, y, 0, MonitorTexts.DRAWN_IS, this.say(MonitorTexts.WATTS.with(now.drawNow())),
                LIGHTS.get().user());
        this.figure(pen, x, y, 1, MonitorTexts.SUPPLY_IS, this.say(MonitorTexts.WATTS.with(now.rating())), c.ink());
        if (now.hasTemperature()) {
            this.figure(pen, x, y, 2, MonitorTexts.HEAT_IS, this.say(MonitorTexts.DEGREES.with(now.celsius())),
                    LIGHTS.get().system());
        }
        this.graph(g, pen, gx, y, TaskSeries.of(MachineReadingsView.filled(now.draw())), Math.max(1, now.rating()),
                null);
    }

    private void figure(final ShellPen pen, final int x, final int y, final int row, final TextKey name,
                        final String value, final int colour) {
        final Colours c = this.colours();
        pen.textTo(ShellPen.say(name), x + 69, y + row * 11, c.ink(), ShellPen.SMALL);
        final float wide = pen.boldWide(value, ShellPen.SMALL);
        pen.bold(value, Math.max(x + 73, x + 107 - wide), y + row * 11, colour, ShellPen.SMALL);
    }

    /* The black graph: the whole in green, and the system's own part of it, where it has one, in red over its foot. */
    private void graph(final GuiGraphics g, final ShellPen pen, final int x, final int y, final TaskSeries series,
                       final int most, @Nullable final TaskSeries inside) {
        final Lights l = LIGHTS.get();
        pen.rect(x, y - 3, GRAPH_W, GRAPH_H, l.ground());
        for (int i = 1; i < 4; i++) {
            pen.rect(x, y - 3 + GRAPH_H * i / 4F, GRAPH_W, ShellPen.THIN, l.rule());
        }
        TaskGraphs.area(g, x, y - 3, GRAPH_W, GRAPH_H, series, most, l.line(), l.fill());
        if (inside != null) {
            TaskGraphs.area(g, x, y - 3, GRAPH_W, GRAPH_H, inside, most, l.insideLine(), l.insideFill());
        }
        pen.frame(x, y - 3, GRAPH_W, GRAPH_H, this.colours().fieldLine(), ShellPen.THIN);
    }

    // What is told of one process

    private void inspect(final ShellPen pen, final int x, final int y, final LiveProcess about, final Colours c) {
        final int w = 210;
        final int h = 102;
        pen.rect(x + 2, y + 3, w, h, LIGHTS.get().shade());
        pen.rect(x, y, w, h, c.panel());
        pen.frame(x, y, w, h, c.toolsLine(), ShellPen.THIN);
        this.hits().add("sheet", x, y, w, h, () -> { });
        pen.bold(pen.cutBold(this.say(MonitorTexts.ABOUT.with(about.name(), about.pid())), w - 16, ShellPen.WORDS),
                x + 8, y + 7, c.ink(), ShellPen.WORDS);
        final LiveProcess parent = this.machine().feed().process(about.ppid());
        final TextKey[] names = {MonitorTexts.PARENT, MonitorTexts.RUN_BY, MonitorTexts.HOLDS, MonitorTexts.RUNS,
            MonitorTexts.FROM_FILE, MonitorTexts.DOES};
        final String[] values = {parent == null ? "-" : this.say(MonitorTexts.ABOUT.with(parent.name(),
                parent.pid())), TaskColumns.user(about), TaskColumns.megabytes(about.memKb()),
            Integer.toString(ProcessFigures.threads(about.pid(), about.memKb())), about.image(),
            about.description()};
        for (int i = 0; i < names.length; i++) {
            pen.textTo(ShellPen.say(names[i]), x + 80, y + 21 + i * 10, c.ink(), ShellPen.SMALL);
            pen.text(pen.cut(values[i], w - 92, ShellPen.SMALL), x + 85, y + 21 + i * 10, c.ink(), ShellPen.SMALL);
        }
        final int bx = x + w - 52;
        pen.fall(bx, y + h - 17, 46, 13, c.offTop(), c.offFoot());
        pen.frame(bx, y + h - 17, 46, 13, c.fieldLine(), ShellPen.THIN);
        pen.textMid(ShellPen.say(ServerTasksTexts.CLOSE), bx + 23, y + h - 13.6F, c.ink(), ShellPen.SMALL);
        this.hits().add("sheet:close", bx, y + h - 17, 46, 13, () -> this.inspected = 0);
    }

    private void processMenu(final LiveProcess process, final int mx, final int my) {
        this.window().unfold(List.of(new ContextMenu.Item(GameText.resolve(MonitorTexts.QUIT_PROCESS), true,
                        () -> this.window().end(process.pid())),
                new ContextMenu.Item(GameText.resolve(MonitorTexts.INSPECT), true,
                        () -> this.inspected = process.pid()),
                ContextMenu.Item.submenu(GameText.resolve(MonitorTexts.CHANGE_PRIORITY), UnixMonitorApp.priorities(
                        this.machine().feed(), process.pid(), true))), mx, my);
    }

    private List<ContextMenu.Item> whoseMenu() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final Whose each : Whose.values()) {
            out.add(ContextMenu.Item.ticked(GameText.resolve(each.words), "", each == this.whose, true,
                    () -> this.whose = each));
        }
        return out;
    }

    /**
     * Its colours: the tools' ground from its head to its foot and the line under it, the headings' the same, the one
     * the rows are in the order of, the rows and every second one, what is picked, the panel, the tab in front and
     * those behind, a field's line, and the words.
     */
    private record Colours(int toolsTop, int toolsFoot, int toolsLine, int headTop, int headFoot, int headLine,
                           int sortedTop, int sortedFoot, int row, int stripe, int picked, int panel, int tabTop,
                           int tabFoot, int offTop, int offFoot, int fieldLine, int ink) {

        int field() {
            return this.row;
        }

        int onPicked() {
            return LIGHTS.get().onTool();
        }
    }

    /**
     * What is the same on every face: the round buttons and the mark on them, the graph's ground and its rules, its
     * line and what is under it, the system's own part the same, the two colours the figures are told in, and the shade
     * of what stands over the list.
     */
    private record Lights(int quit, int inspect, int sample, int onTool, int ground, int rule, int line, int fill,
                          int insideLine, int insideFill, int user, int system, int shade) {
    }
}
