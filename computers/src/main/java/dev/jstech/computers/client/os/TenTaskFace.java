/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Frames 10's Task Manager. It opens small, with the programs that are open and End task alone, and More details turns
 * it into seven tabs: the processes under columns tinted yellow by how much each takes, a chart for every part of the
 * machine, and the rest.
 */
@PaletteHolder
final class TenTaskFace extends LaterTaskFace {

    private boolean full;
    private int pickedSmall;

    private static final int PROCESSES = 0;
    private static final int DETAILS = 5;
    private static final int MENU_H = 14;
    private static final int TAB_H = 13;
    private static final int FOOT_H = 22;
    private static final int SMALL_ROW = 15;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/frames_task_10",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF5A5A5A, 0xFFD9D9D9, 0xFFF0F0F0, 0xFFCCE8FF, 0xFFE5F3FF, 0xFF2A4A8A,
                    0xFF0066CC, 0xFFCDCDCD, 0xFFE1E1E1, 0xFFADADAD, 0xFFE6EFF5, 0xFFFFF9E8, 0xFFFFF4C4, 0xFFFFEAA0,
                    0xFFFFD977, 0xFFFFC04E, 0xFFFFA93A, 0xFF117DBB, 0x7ED2E7F3, 0xFF8B12AE, 0x7EEAD3F0, 0xFF4DA60C,
                    0x7EDCEDCD, 0xFFA74F01, 0x7EEDD9C6, 0xFF1F1F1F, 0xFFF2F2F2, 0xFFB0B0B0, 0xFF3F3F3F, 0xFF2B2B2B,
                    0xFF3E5A78, 0xFF333333, 0xFF9CC3FF));

    TenTaskFace(final TaskMachine machine, final IWindow window) {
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
        return this.full ? 390 : 240;
    }

    @Override
    int defaultHeight() {
        return this.full ? 297 : 193;
    }

    @Override
    int minWidth() {
        return 220;
    }

    boolean full() {
        return this.full;
    }

    /** More details, or fewer; the window takes the size the form wants. */
    void unfold(final boolean more) {
        this.full = more;
    }

    @Override
    List<String> listed() {
        return this.full ? super.listed() : this.machine().feed().windows().stream().map(LiveProcess::name).toList();
    }

    @Override
    TaskTable.Style style(final boolean totals) {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        return new TaskTable.Style(13, totals ? 25 : 13, SMALL, totals ? TaskColumns.totals(this.machine()) : null,
                totals, true, false, totals ? c.heat() : new int[0], totals || !dark ? c.ink() : c.inkDark(),
                dark ? c.dimDark() : c.dim(), dark ? c.groupDark() : c.group(), dark ? c.pickedDark() : c.picked(),
                dark ? c.inkDark() : c.ink(), dark ? c.hoverDark() : c.hover(), dark ? c.ruleDark() : c.rule(),
                dark ? c.ruleDark() : c.bar(), dark ? c.dimDark() : c.thumb(), this.skin().iconSet());
    }

    @Override
    TaskPerformance.Ink ink() {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        return new TaskPerformance.Ink(dark ? c.inkDark() : c.ink(), dark ? c.dimDark() : c.dim(),
                dark ? c.paperDark() : c.paper(), dark ? c.ruleDark() : c.rule(),
                dark ? c.pickedDark() : c.picked(), c.link(), false, dark ? c.ruleDark() : c.grid(), c.fills(),
                new int[] {c.cpu(), c.memory(), c.disk(), c.network(), c.thumb()}, dark ? c.ruleDark() : c.bar());
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        final boolean dark = this.skin().isDark();
        g.fill(x, y, x + w, y + h, dark ? c.paperDark() : c.paper());
        if (!this.full) {
            this.drawSmall(g, x, y, w, h, c, dark);
            return;
        }
        int mx = x + 6;
        for (final TextKey menu : List.of(TaskManagerTexts.FILE, TaskManagerTexts.OPTIONS, TaskManagerTexts.VIEW)) {
            this.small(g, this.words(menu), mx, y + 4, dark ? c.inkDark() : c.ink());
            mx += this.smallW(this.words(menu)) + 9;
        }
        this.drawTabs(g, x, y + MENU_H, w, c, dark);
        final int top = y + MENU_H + TAB_H + 1;
        final int room = y + h - FOOT_H - top;
        switch (this.page()) {
            case PROCESSES -> this.drawProcesses(g, x + 3, top, w - 5, room);
            case 1 -> this.performance().draw(g, x, top, w, room, this.ink());
            case 2 -> this.drawHistory(g, x + 3, top, w - 6, room);
            case 3 -> this.drawStartup(g, x + 3, top, w - 6);
            case 4 -> this.drawUsers(g, x + 3, top, w - 6);
            case DETAILS -> this.drawDetails(g, x + 3, top, w - 5, room);
            default -> this.drawServices(g, x + 3, top, w - 6, room);
        }
        final int foot = this.drawFoot(g, x, y, w, h, FramesTaskTexts.FEWER_DETAILS, false, c, dark);
        if (this.page() == 1) {
            g.fill(foot, y + h - FOOT_H + 6, foot + 1, y + h - 6, dark ? c.ruleDark() : c.rule());
            ProgramIcons.draw(g, foot + 6, y + h - FOOT_H + 5, 11, 11, ResourceLocation.fromNamespaceAndPath(
                    JsComputers.MODID, "system_monitor"), this.skin().iconSet());
            this.link(g, "resource_monitor", FramesTaskTexts.OPEN_RESOURCE_MONITOR, foot + 21, y + h - 14,
                    () -> this.window().open("system_monitor"));
        } else if (this.page() == PROCESSES || this.page() == DETAILS) {
            this.flat(g, "end", x + w - 64, y + h - FOOT_H + 4, 56, 13, TaskManagerTexts.END_TASK_LOWER,
                    dark ? c.ruleDark() : c.button(), c.buttonRim(), this.picked() == 0 ? dark ? c.dimDark() : c.dim()
                    : dark ? c.inkDark() : c.ink(), () -> this.window().end(this.picked()));
        }
    }

    private void drawTabs(final GuiGraphics g, final int x, final int y, final int w, final Colours c,
                          final boolean dark) {
        final int rule = dark ? c.ruleDark() : c.rule();
        g.fill(x, y + TAB_H, x + w, y + TAB_H + 1, rule);
        int tx = x + 3;
        final List<TextKey> pages = this.pages();
        for (int i = 0; i < pages.size(); i++) {
            final String name = this.words(pages.get(i));
            final int tw = this.smallW(name) + 9;
            final boolean on = i == this.page();
            final int ty = on ? y : y + 2;
            g.fill(tx, ty, tx + tw, y + TAB_H + (on ? 1 : 0), on ? (dark ? c.paperDark() : c.paper())
                    : dark ? c.ruleDark() : c.panel());
            g.fill(tx, ty, tx + tw, ty + 1, rule);
            g.fill(tx, ty, tx + 1, y + TAB_H, rule);
            g.fill(tx + tw - 1, ty, tx + tw, y + TAB_H, rule);
            this.small(g, name, tx + 4, y + 5, dark ? c.inkDark() : c.ink());
            final int index = i;
            this.hits().add("page:" + i, tx, ty, tw, TAB_H, () -> this.turnTo(index));
            tx += tw - 1;
        }
    }

    /* The foot's panel with the way to the other form; answers where its words end. */
    private int drawFoot(final GuiGraphics g, final int x, final int y, final int w, final int h, final TextKey words,
                         final boolean more, final Colours c, final boolean dark) {
        final int top = y + h - FOOT_H;
        g.fill(x, top, x + w, y + h, dark ? c.ruleDark() : c.panel());
        g.fill(x, top, x + w, top + 1, dark ? c.ruleDark() : c.rule());
        final int ink = dark ? c.inkDark() : c.ink();
        Draw.outline(g, x + 8, top + 6, 9, 9, dark ? c.dimDark() : c.dim());
        for (int i = 0; i < 5; i++) {
            final int down = more ? 2 - Math.abs(i - 2) : Math.abs(i - 2);
            g.fill(x + 10 + i, top + 9 + down, x + 11 + i, top + 10 + down, dark ? c.dimDark() : c.dim());
        }
        this.small(g, this.words(words), x + 22, top + 8, ink);
        final int end = x + 22 + this.smallW(this.words(words)) + 6;
        this.hits().add("details", x + 6, top + 3, end - x - 6, 16, () -> this.unfold(more));
        return end;
    }

    private void drawSmall(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c,
                           final boolean dark) {
        final List<LiveProcess> open = this.machine().feed().windows();
        int ry = y + 3;
        for (final LiveProcess one : open) {
            if (ry + SMALL_ROW > y + h - FOOT_H - 2) {
                break;
            }
            if (one.pid() == this.pickedSmall) {
                g.fill(x, ry, x + w, ry + SMALL_ROW, dark ? c.pickedDark() : c.picked());
            }
            TaskTable.picture(g, one, x + 6, ry + 2, 11, this.skin().iconSet());
            Draw.text(g, this.font(), this.font().plainSubstrByWidth(one.name(), w - 30), x + 22, ry + 4,
                    dark ? c.inkDark() : c.ink());
            this.hits().add("row:" + one.name(), x, ry, w, SMALL_ROW, () -> this.pickedSmall = one.pid());
            ry += SMALL_ROW;
        }
        this.drawFoot(g, x, y, w, h, FramesTaskTexts.MORE_DETAILS, true, c, dark);
        final boolean any = this.machine().feed().process(this.pickedSmall) != null;
        this.flat(g, "end", x + w - 65, y + h - FOOT_H + 3, 57, 15, TaskManagerTexts.END_TASK_LOWER,
                dark ? c.ruleDark() : c.button(), any ? this.skin().accent() : c.buttonRim(),
                any ? dark ? c.inkDark() : c.ink() : dark ? c.dimDark() : c.dim(),
                () -> this.window().end(this.pickedSmall));
    }

    /**
     * Its colours: the paper, the words and the lesser ones, the rules, the panel at the foot, what is picked and what
     * is under the cursor, the groups' headings, a link, the scroll bar's thumb, a button and its rim, the grid of a
     * chart, the tints of a cell from the least to the most, and each part's line and fill; then, in the dark, its
     * paper, words, lesser words, rules, a row under the cursor, what is picked, the bar and the groups' headings.
     */
    private record Colours(int paper, int ink, int dim, int rule, int panel, int picked, int hover, int group,
                           int link, int thumb, int button, int buttonRim, int grid, int heat0, int heat1, int heat2,
                           int heat3, int heat4, int heat5, int cpu, int cpuFill, int memory, int memoryFill,
                           int disk, int diskFill, int network, int networkFill, int paperDark, int inkDark,
                           int dimDark, int ruleDark, int hoverDark, int pickedDark, int barDark, int groupDark) {

        /** The scroll bar's track, the panel's own. */
        int bar() {
            return this.panel;
        }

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
