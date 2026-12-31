/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Frames 11's Task Manager: a rail of small pictures down the side, a search over the page, the page's name with what
 * can be done beside it, and the processes under columns tinted blue. Efficiency mode has a program use the processor
 * less, for the rest to have it.
 */
@PaletteHolder
final class ElevenTaskFace extends LaterTaskFace {

    private static final int PROCESSES = 0;
    private static final int DETAILS = 5;
    private static final int RAIL_W = 28;
    private static final int HEAD_H = 18;
    private static final int PAGE_H = 23;
    private static final int RAIL_ROW = 20;

    /* The rail's pictures, drawn as the approved pages have them, a texel to a pixel. */
    private static final List<List<String>> RAIL = List.of(
            List.of("####.####", "#..#.#..#", "#..#.#..#", "####.####", ".........", "####.....", "#..#.....",
                    "#..#.....", "####....."),
            List.of("#########", "#.......#", "#..#....#", "#.#.#...#", "##...#.##", "#.....#.#", "#.......#",
                    "#########"),
            List.of("..#####..", ".#.....#.", "#...#...#", "#...#...#", "#...###.#", "#.......#", ".#.....#.",
                    "..#####.."),
            List.of("..#####..", ".#.....#.", "#.....#.#", "#....#..#", "#...#...#", "#.......#", ".#.....#."),
            List.of("..##.....", ".#..#.##.", ".#..##..#", "..##.#..#", ".####.##.", "#....####", "#....#..#",
                    "######..#"),
            List.of("#.#######", ".........", "#.#######", ".........", "#.#######", ".........", "#.#######"),
            List.of("...###...", ".#.#.#.#.", "..#...#..", "###...###", "#.......#", "###...###", "..#...#..",
                    ".#.#.#.#.", "...###..."));
    private static final List<String> LENS = List.of(".###..", "#...#.", "#...#.", ".###..", "....#.", ".....#");
    private static final List<String> NEW = List.of("######...", "#....#...", "#....#...", "#..#.....", "####..#..",
            "......#..", "....#####", "......#..", "......#..");
    private static final List<String> END = List.of(".#####.", "#....##", "#...#.#", "#..#..#", "#.#...#", "##....#",
            ".#####.");
    private static final List<String> LEAF = List.of("....###.", "..##..#.", ".#....#.", "#..#..#.", "#.#..#..",
            "##..#...", "#.##....", "#.......");

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/frames_task_11",
            new Colours(0xFFEEF2F8, 0xFFFBFCFE, 0xFF1B1F26, 0xFF5A6270, 0xFFDFE5EE, 0xFFDDE5F0, 0xFF0067C0,
                    0xFFFFFFFF, 0xFFD5DBE5, 0xFF8A93A3, 0xFF9AA2AE, 0xFFE2EBF7, 0xFFF1F5FA, 0xFFEEF4F9, 0xFFEAEFF6,
                    0xFFEEF8FD, 0xFFDFF2FB, 0xFFC8E9F9, 0xFFA9DCF6, 0xFF83CDF2, 0xFF5CBCEE, 0xFF0078C8, 0x7ECFE6F6,
                    0xFF8B12AE, 0x7EEAD3F0, 0xFF4DA60C, 0x7EDCEDCD, 0xFFA74F01, 0x7EEDD9C6, 0xFF7A8494, 0xFF4DA6E0,
                    0xFF8B5CF6, 0xFFB794F6, 0xFF202630, 0xFF282F3A, 0xFFE8ECF3, 0xFFA3ACBA, 0xFF3A4250, 0xFF343D4B));

    ElevenTaskFace(final TaskMachine machine, final IWindow window) {
        super(machine, window);
        this.keep(PROCESSES, TaskColumns.processes());
        this.keep(DETAILS, TaskColumns.details());
    }

    @Override
    List<TextKey> pages() {
        return List.of(TaskManagerTexts.PROCESSES, TaskManagerTexts.PERFORMANCE, FramesTaskTexts.APP_HISTORY,
                TaskManagerTexts.STARTUP, TaskManagerTexts.USERS, TaskManagerTexts.DETAILS,
                TaskManagerTexts.SERVICES);
    }

    @Override
    int defaultWidth() {
        return 406;
    }

    @Override
    int defaultHeight() {
        return 298;
    }

    @Override
    int minHeight() {
        return 190;
    }

    @Override
    TaskTable.Style style(final boolean totals) {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        return new TaskTable.Style(15, totals ? 25 : 14, SMALL, totals ? TaskColumns.totals(this.machine()) : null,
                totals, true, false, totals ? c.heat() : new int[0], totals || !dark ? c.ink() : c.inkDark(),
                dark ? c.dimDark() : c.dim(), dark ? c.inkDark() : c.ink(), dark ? c.railOnDark() : c.picked(),
                dark ? c.inkDark() : c.ink(), dark ? c.railOnDark() : c.hover(), dark ? c.ruleDark() : c.rule(),
                dark ? c.pageDark() : c.page(), dark ? c.dimDark() : c.thumb(), this.skin().iconSet());
    }

    @Override
    TaskPerformance.Ink ink() {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        return new TaskPerformance.Ink(dark ? c.inkDark() : c.ink(), dark ? c.dimDark() : c.dim(),
                dark ? c.pageDark() : c.field(), dark ? c.ruleDark() : c.rule(),
                dark ? c.railOnDark() : c.partOn(), c.mark(), true, dark ? c.ruleDark() : c.grid(), c.fills(),
                new int[] {c.shareMonitor(), c.shareWindow(), c.mark(), c.shareTalk(), c.shareTalkPale()},
                dark ? c.ruleDark() : c.grid());
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        final int ink = dark ? c.inkDark() : c.ink();
        g.fill(x, y, x + w, y + h, dark ? c.groundDark() : c.ground());
        this.drawSearch(g, x + w / 2 - 87, y + 1, 174, c, dark);
        final int px = x + RAIL_W;
        final int py = y + HEAD_H;
        g.fill(px, py, x + w, y + h, dark ? c.pageDark() : c.page());
        g.fill(px, py, x + w, py + 1, dark ? c.ruleDark() : c.rule());
        g.fill(px, py, px + 1, y + h, dark ? c.ruleDark() : c.rule());
        final List<TextKey> pages = this.pages();
        for (int i = 0; i < pages.size(); i++) {
            final int ry = y + HEAD_H + 3 + i * RAIL_ROW;
            final boolean on = i == this.page();
            if (on || this.over(x + 3, ry, RAIL_W - 6, RAIL_ROW - 2)) {
                g.fill(x + 3, ry, x + RAIL_W - 3, ry + RAIL_ROW - 2, dark ? c.railOnDark() : c.railOn());
            }
            if (on) {
                g.fill(x + 3, ry + 4, x + 5, ry + RAIL_ROW - 6, c.mark());
            }
            glyph(g, RAIL.get(i), x + 10, ry + 5, ink);
            final int index = i;
            this.hits().add("page:" + i, x + 3, ry, RAIL_W - 6, RAIL_ROW - 2, () -> this.turnTo(index));
        }
        this.large(g, this.words(pages.get(this.page())), px + 9, py + 7, ink);
        this.drawTools(g, x + w, py + 8, c, dark);
        g.fill(px + 1, py + PAGE_H - 1, x + w, py + PAGE_H, dark ? c.ruleDark() : c.rule());
        final int top = py + PAGE_H;
        final int room = y + h - 2 - top;
        final int left = px + 3;
        final int wide = x + w - left - 3;
        switch (this.page()) {
            case PROCESSES -> this.drawProcesses(g, left, top + 1, wide, room);
            case 1 -> this.performance().draw(g, px + 1, top, x + w - px - 2, room, this.ink());
            case 2 -> this.drawHistory(g, left, top, wide, room);
            case 3 -> this.drawStartup(g, left, top, wide);
            case 4 -> this.drawUsers(g, left, top, wide);
            case DETAILS -> this.drawDetails(g, left, top, wide, room);
            default -> this.drawServices(g, left, top, wide, room);
        }
    }

    private void drawSearch(final GuiGraphics g, final int x, final int y, final int w, final Colours c,
                            final boolean dark) {
        g.fill(x, y, x + w, y + 14, dark ? c.pageDark() : c.field());
        Draw.outline(g, x, y, w, 14, dark ? c.ruleDark() : c.fieldRim());
        g.fill(x, y + 13, x + w, y + 14, this.seeking() ? c.mark() : c.thumb());
        glyph(g, LENS, x + 5, y + 4, dark ? c.dimDark() : c.dim());
        this.drawSought(g, FramesTaskTexts.SEARCH_HINT, x + 15, y + 4, w - 22, dark ? c.inkDark() : c.ink(),
                dark ? c.dimDark() : c.dim());
        this.hits().add("search", x, y, w, 14, () -> {
            this.seek(true);
            this.turnTo(this.page() == DETAILS ? DETAILS : PROCESSES);
        });
    }

    /* What can be done to the process picked, at the right of the page's name. */
    private void drawTools(final GuiGraphics g, final int right, final int y, final Colours c, final boolean dark) {
        final int picked = this.picked();
        int at = right - 6;
        if (this.page() == PROCESSES || this.page() == DETAILS) {
            at = this.tool(g, "efficiency", LEAF, FramesTaskTexts.EFFICIENCY_MODE, at, y, picked != 0, c, dark,
                    () -> this.machine().feed().prioritise(picked, ProcessFigures.Priority.LOW.name()));
            at = this.tool(g, "end", END, TaskManagerTexts.END_TASK_LOWER, at, y, picked != 0, c, dark,
                    () -> this.window().end(picked));
        }
        this.tool(g, "new", NEW, FramesTaskTexts.RUN_NEW_TASK, at, y, true, c, dark, () -> this.window().newTask());
    }

    private int tool(final GuiGraphics g, final String id, final List<String> glyph, final TextKey words,
                     final int right, final int y, final boolean on, final Colours c, final boolean dark,
                     final Runnable run) {
        final String said = this.words(words);
        final int wide = this.smallW(said) + 18;
        final int x = right - wide;
        final int ink = !on ? c.faint() : dark ? c.inkDark() : c.ink();
        if (on && this.over(x, y - 3, wide, 13)) {
            g.fill(x, y - 3, right, y + 10, dark ? c.railOnDark() : c.railOn());
        }
        glyph(g, glyph, x + 3, y - 1, ink);
        this.small(g, said, x + 14, y, ink);
        this.hits().add(id, x, y - 3, wide, 13, on ? run : () -> { });
        return x - 3;
    }

    /** A picture of texels, each {@code #} a pixel of that colour. */
    static void glyph(final GuiGraphics g, final List<String> rows, final int x, final int y, final int colour) {
        for (int j = 0; j < rows.size(); j++) {
            final String row = rows.get(j);
            int from = -1;
            for (int i = 0; i <= row.length(); i++) {
                final boolean on = i < row.length() && row.charAt(i) == '#';
                if (on && from < 0) {
                    from = i;
                } else if (!on && from >= 0) {
                    g.fill(x + from, y + j, x + i, y + j + 1, colour);
                    from = -1;
                }
            }
        }
    }

    /**
     * Its colours: the ground of the rail and the head, the page's, the words, the lesser ones, the rules, the rail's
     * entry in front and its mark, the search box and its rim, the scroll bar's thumb, a tool that does nothing now,
     * what is picked, a row under the cursor, a chart's grid and the part in front; the tints of a cell from the least
     * to the most; each part's line and fill; what fills the graphics memory; and in the dark the ground, the page,
     * the words, the lesser ones, the rules and the entry in front.
     */
    private record Colours(int ground, int page, int ink, int dim, int rule, int railOn, int mark, int field,
                           int fieldRim, int thumb, int faint, int picked, int hover, int grid, int partOn, int heat0,
                           int heat1, int heat2, int heat3, int heat4, int heat5, int cpu, int cpuFill, int memory,
                           int memoryFill, int disk, int diskFill, int network, int networkFill, int shareMonitor,
                           int shareWindow, int shareTalk, int shareTalkPale, int groundDark, int pageDark,
                           int inkDark, int dimDark, int ruleDark, int railOnDark) {

        int[] heat() {
            return new int[] {this.heat0, this.heat1, this.heat2, this.heat3, this.heat4, this.heat5};
        }

        Map<TaskPerformance.Part, int[]> fills() {
            final int[] blue = {this.cpu, this.cpuFill};
            return Map.of(TaskPerformance.Part.CPU, blue, TaskPerformance.Part.MEMORY,
                    new int[] {this.memory, this.memoryFill}, TaskPerformance.Part.DISK,
                    new int[] {this.disk, this.diskFill}, TaskPerformance.Part.NETWORK,
                    new int[] {this.network, this.networkFill}, TaskPerformance.Part.GPU, blue,
                    TaskPerformance.Part.POWER, new int[] {this.disk, this.diskFill});
        }
    }
}
