/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.MemorySize;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The Task Manager of tabs, Frames XP's and the servers' of its age, and Frames 7's: a menu bar, the tabs, a status bar
 * along the foot, and the green scopes on black. Frames 7's has its services on a tab, a graph to each core, its
 * memory in blue and the way to the Resource Monitor.
 */
@PaletteHolder
final class LunaTaskFace extends TaskFace {

    private final boolean seven;
    private boolean allUsers = true;

    private static final int MENU_H = 14;
    private static final int TAB_H = 13;
    private static final int STATUS_H = 15;
    private static final int PAD = 5;
    private static final int LIST_PAD = 9;
    private static final int BUTTON_H = 14;
    private static final int ROW_H = 10;
    private static final int TASK_ROW_H = 13;
    private static final int HEAD_H = 12;
    /* The least a row of Performance's graphs takes. */
    private static final int LEAST_PITCH = 44;
    private static final int APPLICATIONS = 0;
    private static final int PROCESSES = 1;
    /* Watts are joules a second, and a tick a twentieth of one: what makes the line's watts FE a tick. */
    private static final double TICKS_A_SECOND = 20.0;
    /* How much of the memory nobody uses Frames keeps with what it read. */
    private static final int CACHED_PERCENT = 40;
    private static final int KB_PER_MB = 1_024;
    private static final int MOST_CORES = 8;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/frames_task_classic",
            new Colours(0xFF000000, 0xFF008040, 0xFF00FF00, 0xFFFFFF00, 0xFF005A00, 0xFF7F9DB9, 0xFF005A28,
                    0xFFFF3030, 0xFF40A0FF, 0xFF004A20, 0xFFB0B0B0, 0xFFFFFFFF, 0xFF000000, 0xFF316AC5, 0xFFFFFFFF,
                    0xFFE8EEF8, 0xFF0046D5, 0xFFD0D0BF, 0xFF1A1A1A, 0xFFF3F1EC, 0xFFB9CDFA, 0xFFF0F0F0, 0xFFC4C4C4,
                    0xFFEBEADB, 0xFFC0BCA8, 0xFFE05A2A));

    LunaTaskFace(final TaskMachine machine, final IWindow window, final boolean seven) {
        super(machine, window);
        this.seven = seven;
        this.keep(APPLICATIONS, new TaskTable(List.of(TaskColumns.TASK, TaskColumns.STATUS), List.of(1)));
        this.keep(PROCESSES, seven
                ? new TaskTable(List.of(TaskColumns.IMAGE, TaskColumns.USER, TaskColumns.CPU_DIGITS,
                        TaskColumns.MEMORY_K, TaskColumns.DESCRIPTION), List.of(2, 3, 1, 4))
                : new TaskTable(List.of(TaskColumns.IMAGE, TaskColumns.USER, TaskColumns.CPU_DIGITS,
                        TaskColumns.MEMORY_K), List.of(2, 3, 1)));
    }

    @Override
    TextKey title() {
        return FramesTaskTexts.FRAMES_TITLE;
    }

    @Override
    int defaultWidth() {
        return this.seven ? 358 : 312;
    }

    @Override
    int defaultHeight() {
        return this.seven ? 300 : 285;
    }

    /** The tabs stand side by side in all of the width it opens with, and the last is cut in any less. */
    @Override
    int minWidth() {
        return this.defaultWidth();
    }

    /** Performance is the tallest page: its two rows of graphs at their least, then the facts under them. */
    @Override
    int minHeight() {
        return MENU_H + TAB_H + 2 * LEAST_PITCH + this.factsH() + 14 + STATUS_H;
    }

    @Override
    List<TextKey> pages() {
        return this.seven ? List.of(TaskManagerTexts.APPLICATIONS, TaskManagerTexts.PROCESSES,
                TaskManagerTexts.SERVICES, TaskManagerTexts.PERFORMANCE, TaskManagerTexts.NETWORKING,
                TaskManagerTexts.USERS, TaskManagerTexts.POWER)
                : List.of(TaskManagerTexts.APPLICATIONS, TaskManagerTexts.PROCESSES, TaskManagerTexts.PERFORMANCE,
                        TaskManagerTexts.NETWORKING, TaskManagerTexts.USERS, TaskManagerTexts.POWER);
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        this.drawMenus(g, x + 5, y + 4);
        final int top = y + MENU_H + TAB_H;
        final int foot = y + h - STATUS_H;
        g.fill(x + PAD, top, x + w - PAD, foot - 1, c.paper());
        Draw.outline(g, x + PAD, top, w - 2 * PAD, foot - 1 - top, this.skin().edge());
        this.drawTabs(g, x + PAD, y + MENU_H, w - 2 * PAD, c);
        final int px = x + PAD + 1;
        final int py = top + 1;
        final int pw = w - 2 * PAD - 2;
        final int ph = foot - 2 - py;
        final TextKey at = this.pages().get(this.page());
        if (at == TaskManagerTexts.APPLICATIONS) {
            this.drawApplications(g, px, py, pw, ph, c);
        } else if (at == TaskManagerTexts.PROCESSES) {
            this.drawProcesses(g, px, py, pw, ph, c);
        } else if (at == TaskManagerTexts.SERVICES) {
            this.drawServices(g, px, py, pw, ph, c);
        } else if (at == TaskManagerTexts.PERFORMANCE) {
            this.drawPerformance(g, px, py, pw, ph, c);
        } else if (at == TaskManagerTexts.NETWORKING) {
            this.drawNetworking(g, px, py, pw, ph, c);
        } else if (at == TaskManagerTexts.USERS) {
            this.drawUsers(g, px, py, pw, ph, c);
        } else {
            this.drawPower(g, px, py, pw, ph, c);
        }
        this.drawStatus(g, x, foot, w, at);
    }

    private void drawMenus(final GuiGraphics g, final int x, final int y) {
        final List<TextKey> menus = this.seven
                ? List.of(TaskManagerTexts.FILE, TaskManagerTexts.OPTIONS, TaskManagerTexts.VIEW,
                        TaskManagerTexts.HELP)
                : List.of(TaskManagerTexts.FILE, TaskManagerTexts.OPTIONS, TaskManagerTexts.VIEW,
                        TaskManagerTexts.WINDOWS, TaskManagerTexts.SHUT_DOWN, TaskManagerTexts.HELP);
        int at = x;
        for (final TextKey menu : menus) {
            this.small(g, this.words(menu), at, y, this.skin().text());
            at += this.smallW(this.words(menu)) + 10;
        }
    }

    /* The tabs, the one in front standing two over the rest and open to its page. */
    private void drawTabs(final GuiGraphics g, final int x, final int y, final int w, final Colours c) {
        int tx = x;
        final List<TextKey> pages = this.pages();
        for (int i = 0; i < pages.size(); i++) {
            final String name = this.words(pages.get(i));
            final int tw = this.smallW(name) + 8;
            final boolean on = i == this.page();
            this.skin().tab(g, this.font(), tx, on ? y - 1 : y + 1, tw, TAB_H + (on ? 1 : -1), "", on);
            if (on) {
                g.fill(tx + 1, y + TAB_H - 1, tx + tw - 1, y + TAB_H + 1, c.paper());
            }
            this.small(g, name, tx + 4, y + 4, this.skin().text());
            final int index = i;
            this.hits().add("page:" + i, tx, y - 1, tw, TAB_H + 1, () -> this.turnTo(index));
            tx += tw;
        }
    }

    private void drawStatus(final GuiGraphics g, final int x, final int y, final int w, final TextKey at) {
        g.fill(x, y, x + w, y + 1, this.skin().edge());
        final TaskMachine machine = this.machine();
        final MachineReadingsPayload now = machine.readings().latest();
        final List<String> said = new ArrayList<>();
        if (at == TaskManagerTexts.POWER) {
            // The Power tab's own status: the draw, the processor's heat, and the period its histories cover.
            said.add(GameText.resolve(TaskManagerTexts.STATUS_POWER.with(now == null ? 0 : now.drawNow())));
            said.add(now == null || !now.hasTemperature() ? "" : GameText.resolve(
                    TaskManagerTexts.STATUS_CPU_TEMPERATURE.with(now.celsius())));
            said.add(GameText.resolve(TaskManagerTexts.STATUS_HISTORY.with(machine.readings().periodWords())));
            this.hits().add("period", x, y, w, STATUS_H, () -> machine.readings().next());
        } else {
            said.add(GameText.resolve(TaskManagerTexts.PROCESS_COUNT.with(machine.feed().rows().size())));
            said.add(GameText.resolve(TaskManagerTexts.CPU_USAGE_IS.with(machine.cpuNow())));
            said.add(this.seven ? GameText.resolve(FramesTaskTexts.PHYSICAL_MEMORY_IS.with(
                    Math.round(machine.memoryPermille() / 10.0F)))
                    : GameText.resolve(FramesTaskTexts.COMMIT.with(MemorySize.ofMegabytes(machine.commitMb()),
                            MemorySize.ofMegabytes(machine.limitMb()))));
        }
        int sx = x + 6;
        for (int i = 0; i < said.size(); i++) {
            this.small(g, said.get(i), sx, y + 5, this.skin().text());
            sx += 78;
            if (i < 2) {
                g.fill(sx - 6, y + 3, sx - 5, y + STATUS_H - 2, this.skin().edge());
            }
        }
    }

    private void drawApplications(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                  final Colours c) {
        final int listH = h - 2 * LIST_PAD - BUTTON_H - 5;
        final List<LiveProcess> open = this.machine().feed().windows();
        this.drawTable(g, x + LIST_PAD, y + LIST_PAD, w - 2 * LIST_PAD, listH, open, TASK_ROW_H, true, c);
        final int by = y + h - LIST_PAD - BUTTON_H + 2;
        final int bw = 58;
        final int right = x + w - LIST_PAD;
        final LiveProcess picked = this.machine().feed().process(this.picked());
        this.button(g, "end", right - 3 * bw - 8, by, bw, BUTTON_H, TaskManagerTexts.END_TASK, picked != null,
                () -> this.window().end(this.picked()));
        this.button(g, "switch", right - 2 * bw - 4, by, bw, BUTTON_H, TaskManagerTexts.SWITCH_TO, picked != null,
                () -> ActiveDesktop.openOrFocus(this.machine().feed().windowKey(this.picked())));
        this.button(g, "new", right - bw, by, bw, BUTTON_H, FramesTaskTexts.NEW_TASK, true,
                () -> this.window().newTask());
    }

    private void drawProcesses(final GuiGraphics g, final int x, final int y, final int w, final int h,
                               final Colours c) {
        final int listH = h - 2 * LIST_PAD - BUTTON_H - 5;
        final List<LiveProcess> rows = new ArrayList<>();
        for (final LiveProcess one : this.machine().feed().rows()) {
            if (this.allUsers || ProcessDef.PLAYER.equals(one.user())) {
                rows.add(one);
            }
        }
        if (this.allUsers && !this.seven && this.machine().feed().ready()) {
            rows.add(this.idle());
        }
        this.drawTable(g, x + LIST_PAD, y + LIST_PAD, w - 2 * LIST_PAD, listH, rows, ROW_H, false, c);
        final int by = y + h - LIST_PAD - BUTTON_H + 2;
        final int bx = x + LIST_PAD;
        this.skin().field(g, bx, by + 3, 9, 9, false);
        if (this.allUsers) {
            for (int i = 0; i < 6; i++) {
                final int up = i < 2 ? 6 + i : 9 - i;
                g.fill(bx + 1 + i, by + 2 + up - 1, bx + 2 + i, by + 3 + up, c.tick());
            }
        }
        this.small(g, this.words(FramesTaskTexts.ALL_USERS), bx + 13, by + 5, this.skin().text());
        this.hits().add("all_users", bx, by, 130, BUTTON_H, () -> this.allUsers = !this.allUsers);
        this.button(g, "end", x + w - LIST_PAD - 66, by, 66, BUTTON_H, TaskManagerTexts.END_PROCESS,
                this.picked() > 0, () -> this.window().end(this.picked()));
    }

    /* XP's last line: what is left of the processors, and whose it is. */
    private LiveProcess idle() {
        final ProcessTablePayload.Totals totals = this.machine().feed().totals();
        return new LiveProcess(0, 0, ProcessTableView.IDLE_PROCESS, ProcessTableView.IDLE_PROCESS, "SYSTEM", "",
                ProcessDef.Group.SYSTEM, Math.max(0, 1_000 - totals.cpuPermille()), 28L, 0, 0, 0, "", 0,
                ProcessDef.Role.CRITICAL);
    }

    private void drawTable(final GuiGraphics g, final int x, final int y, final int w, final int h,
                           final List<LiveProcess> rows, final int rowH, final boolean icons, final Colours c) {
        this.skin().field(g, x, y, w, h, false);
        final TaskTable table = this.table();
        final List<TaskTable.Row> lines = table.ordered(rows).stream().map(TaskTable.Row::of).toList();
        table.render(g, this.font(), this.hits(), x + 1, y + 1, w - 2, h - 2, this.mouseX(), this.mouseY(), lines,
                new TaskTable.Style(rowH, HEAD_H, SMALL, null, false, icons, icons, new int[0], c.ink(), c.ink(),
                        c.ink(), c.picked(), c.pickedInk(), c.hover(), c.headRule(),
                        this.seven ? c.trackSeven() : c.track(), this.seven ? c.thumbSeven() : c.thumb(),
                        this.skin().iconSet()), (hg, hx, hy, hw, hh) -> {
                    hg.fillGradient(hx, hy, hx + hw, hy + hh - 1, c.paper(), c.headFoot());
                    hg.fill(hx + hw - 1, hy + 2, hx + hw, hy + hh - 3, c.headRule());
                }, this.window().menu());
    }

    /* Frames 7's Services: what the machine runs in the background, and the way to the console that rules it. */
    private void drawServices(final GuiGraphics g, final int x, final int y, final int w, final int h,
                              final Colours c) {
        final int lx = x + LIST_PAD;
        final int ly = y + LIST_PAD;
        final int lw = w - 2 * LIST_PAD;
        final int listH = h - 2 * LIST_PAD - BUTTON_H - 5;
        this.skin().field(g, lx, ly, lw, listH, false);
        g.fillGradient(lx + 1, ly + 1, lx + lw - 1, ly + HEAD_H, c.paper(), c.headFoot());
        this.small(g, this.words(TaskManagerTexts.NAME), lx + 5, ly + 4, c.ink());
        this.small(g, this.words(TaskManagerTexts.STATUS), lx + lw - 70, ly + 4, c.ink());
        int ry = ly + HEAD_H + 1;
        final SettingsSnapshotPayload data = this.machine().data();
        for (final SettingsSnapshotPayload.RamUse use : data == null
                ? List.<SettingsSnapshotPayload.RamUse>of() : data.ramUses()) {
            if (RamLedger.Kind.find(use.kind()) != RamLedger.Kind.SERVICE || ry + ROW_H > ly + listH) {
                continue;
            }
            this.small(g, this.cut(use.label(), lw - 82), lx + 5, ry + 2, c.ink());
            this.small(g, this.words(TaskManagerTexts.RUNNING), lx + lw - 70, ry + 2, c.ink());
            ry += ROW_H;
        }
        this.button(g, "services", x + w - LIST_PAD - 66, y + h - LIST_PAD - BUTTON_H + 2, 66, BUTTON_H,
                FramesTaskTexts.SERVICES_BUTTON, true, () -> this.window().open("frames_services"));
    }

    /* The boxes of figures under Performance's graphs. */
    private int factsH() {
        return this.seven ? 86 : 82;
    }

    private void drawPerformance(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                 final Colours c) {
        final TaskMachine m = this.machine();
        final int left = x + 6;
        final int right = x + w - 6;
        final int pitch = Math.max(LEAST_PITCH, (h - 8 - this.factsH()) / 2);
        final int meterW = 58;
        for (int i = 0; i < 2; i++) {
            final int top = y + 4 + i * pitch;
            final int gh = pitch - 4;
            final boolean processor = i == 0;
            this.group(g, left, top, meterW, gh, this.words(processor ? TaskManagerTexts.CPU_USAGE
                    : this.seven ? TaskManagerTexts.MEMORY : TaskManagerTexts.PF_USAGE), c);
            final double share = processor ? m.cpuNow() / 100.0 : this.seven ? m.memoryPermille() / 1_000.0
                    : (double) m.commitMb() / m.limitMb();
            final int light = processor || !this.seven ? c.trace() : c.memory();
            final int my = top + 11;
            final int mh = gh - 17;
            TaskGraphs.lights(g, left + 8, my, meterW - 16, mh, share, c.scope(), light,
                    this.seven ? c.deadSeven() : c.dead(), this.seven ? c.rimSeven() : c.rim());
            final String said = processor ? m.cpuNow() + " %" : this.seven
                    ? GameText.resolve(FramesTaskTexts.GB.with(TaskColumns.gigabytes(m.usedMb())))
                    : MemorySize.ofMegabytes(m.commitMb());
            this.small(g, said, left + (meterW - this.smallW(said)) / 2, my + mh - 9, light);
            final int gx = left + meterW + 5;
            this.group(g, gx, top, right - gx, gh, this.words(processor ? TaskManagerTexts.CPU_HISTORY
                    : this.seven ? FramesTaskTexts.PHYSICAL_HISTORY : TaskManagerTexts.PAGE_FILE_HISTORY), c);
            this.drawScope(g, gx + 5, my, right - gx - 10, mh, processor, c);
        }
        final int fy = y + 4 + 2 * pitch;
        if (this.seven) {
            this.drawFactsSeven(g, left, fy, right, c);
        } else {
            this.drawFactsXp(g, left, fy, right, c);
        }
    }

    /* A history's scope; Frames 7's has one to each core, as many as there is room for. */
    private void drawScope(final GuiGraphics g, final int x, final int y, final int w, final int h,
                           final boolean processor, final Colours c) {
        final TaskMachine m = this.machine();
        final int grid = this.seven ? c.gridSeven() : c.grid();
        final int rim = this.seven ? c.rimSeven() : c.rim();
        if (!processor) {
            TaskGraphs.scope(g, x, y, w, h, c.scope(), grid, rim);
            TaskGraphs.trace(g, x, y, w, h, this.seven ? m.memory() : m.commit(), this.seven ? 1_000 : m.limitMb(),
                    this.seven ? c.memory() : c.trace());
            return;
        }
        final int cores = this.seven ? Math.max(1, Math.min(MOST_CORES, m.processors().threads())) : 1;
        final int each = (w - 2 * (cores - 1)) / cores;
        for (int i = 0; i < cores; i++) {
            final int cx = x + i * (each + 2);
            TaskGraphs.scope(g, cx, y, each, h, c.scope(), grid, rim);
            TaskGraphs.trace(g, cx, y, each, h, m.kernel(), 100, this.seven ? c.kernelSeven() : c.kernel());
            TaskGraphs.trace(g, cx, y, each, h, m.core(i, cores), 100, c.trace());
        }
    }

    private void drawFactsXp(final GuiGraphics g, final int x, final int y, final int right, final Colours c) {
        final TaskMachine m = this.machine();
        final int half = (right - x - 5) / 2;
        final long total = (long) m.totalMb() * KB_PER_MB;
        final long free = (long) m.availableMb() * KB_PER_MB;
        this.facts(g, x, y, half, 38, FramesTaskTexts.TOTALS, List.of(
                new Fact(FramesTaskTexts.HANDLES, String.valueOf(m.handles())),
                new Fact(FramesTaskTexts.THREADS, String.valueOf(m.threads())),
                new Fact(TaskManagerTexts.PROCESSES, String.valueOf(m.feed().rows().size()))), c);
        this.facts(g, x + half + 5, y, half, 38, FramesTaskTexts.PHYSICAL_MEMORY_K, List.of(
                new Fact(FramesTaskTexts.TOTAL, String.valueOf(total)),
                new Fact(FramesTaskTexts.AVAILABLE, String.valueOf(free)),
                new Fact(FramesTaskTexts.SYSTEM_CACHE, String.valueOf(free * CACHED_PERCENT / 100))), c);
        this.facts(g, x, y + 40, half, 38, FramesTaskTexts.COMMIT_CHARGE_K, List.of(
                new Fact(FramesTaskTexts.TOTAL, String.valueOf((long) m.commitMb() * KB_PER_MB)),
                new Fact(FramesTaskTexts.LIMIT, String.valueOf((long) m.limitMb() * KB_PER_MB)),
                new Fact(FramesTaskTexts.PEAK, String.valueOf((long) m.peakCommitMb() * KB_PER_MB))), c);
        final long kernel = m.kernelMemoryKb();
        this.facts(g, x + half + 5, y + 40, half, 38, FramesTaskTexts.KERNEL_MEMORY_K, List.of(
                new Fact(FramesTaskTexts.TOTAL, String.valueOf(kernel)),
                new Fact(FramesTaskTexts.PAGED, String.valueOf(kernel * 3L / 4L)),
                new Fact(FramesTaskTexts.NONPAGED, String.valueOf(kernel - kernel * 3L / 4L))), c);
    }

    private void drawFactsSeven(final GuiGraphics g, final int x, final int y, final int right, final Colours c) {
        final TaskMachine m = this.machine();
        final int half = (right - x) * 42 / 100;
        final int cached = m.availableMb() * CACHED_PERCENT / 100;
        this.facts(g, x, y, half, 48, FramesTaskTexts.PHYSICAL_MEMORY_MB, List.of(
                new Fact(FramesTaskTexts.TOTAL, String.valueOf(m.totalMb())),
                new Fact(FramesTaskTexts.CACHED, String.valueOf(cached)),
                new Fact(FramesTaskTexts.AVAILABLE, String.valueOf(m.availableMb())),
                new Fact(FramesTaskTexts.FREE, String.valueOf(m.availableMb() - cached))), c);
        final long kernel = m.kernelMemoryKb() / KB_PER_MB;
        this.facts(g, x, y + 50, half, 30, FramesTaskTexts.KERNEL_MEMORY_MB, List.of(
                new Fact(FramesTaskTexts.PAGED, String.valueOf(kernel * 3L / 4L)),
                new Fact(FramesTaskTexts.NONPAGED, String.valueOf(kernel - kernel * 3L / 4L))), c);
        final int sx = x + half + 6;
        this.facts(g, sx, y, right - sx, 57, FramesTaskTexts.SYSTEM, List.of(
                new Fact(FramesTaskTexts.HANDLES, String.valueOf(m.handles())),
                new Fact(FramesTaskTexts.THREADS, String.valueOf(m.threads())),
                new Fact(TaskManagerTexts.PROCESSES, String.valueOf(m.feed().rows().size())),
                new Fact(FramesTaskTexts.UP_TIME, TaskColumns.upTime(m.processors().upTicks())),
                new Fact(FramesTaskTexts.COMMIT_GB, String.format(Locale.ROOT, "%d / %d",
                        Math.round(m.commitMb() / (double) KB_PER_MB),
                        Math.round(m.limitMb() / (double) KB_PER_MB)))), c);
        this.button(g, "resource_monitor", sx + 8, y + 62, right - sx - 16, BUTTON_H + 1,
                FramesTaskTexts.RESOURCE_MONITOR, true, () -> this.window().open("system_monitor"));
    }

    private void drawNetworking(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                final Colours c) {
        final boolean up = DesktopState.hostNetworked(this.host());
        final int left = x + 6;
        final int gh = h - 50;
        this.group(g, left, y + 4, w - 12, gh, this.words(FramesTaskTexts.LOCAL_AREA), c);
        TaskGraphs.scope(g, left + 6, y + 15, w - 24, gh - 17, c.scope(), this.seven ? c.gridSeven() : c.grid(),
                this.seven ? c.rimSeven() : c.rim());
        if (up) {
            TaskGraphs.trace(g, left + 6, y + 15, w - 24, gh - 17, this.machine().network(),
                    this.machine().network().most(2_000), c.trace());
        }
        final int ty = y + gh + 9;
        this.skin().field(g, left, ty, w - 12, h - gh - 14, false);
        g.fillGradient(left + 1, ty + 1, left + w - 13, ty + HEAD_H, c.paper(), c.headFoot());
        final int[] at = {5, (w - 12) * 33 / 100, (w - 12) * 59 / 100, (w - 12) * 78 / 100};
        final List<String> heads = List.of(this.words(FramesTaskTexts.ADAPTER),
                this.words(FramesTaskTexts.NETWORK_UTILIZATION), this.words(FramesTaskTexts.LINK_SPEED),
                this.words(FramesTaskTexts.STATE));
        final int speed = this.seven ? 1_000 : 100;
        final double busy = up ? Math.min(100.0, this.machine().feed().totals().netKbps() / (speed * 10.0)) : 0.0;
        final List<String> said = List.of(this.words(FramesTaskTexts.LOCAL_AREA),
                String.format(Locale.ROOT, "%.2f %%", busy), up ? (this.seven ? "1 Gbps" : "100 Mbps") : "-",
                this.words(up ? FramesTaskTexts.OPERATIONAL : FramesTaskTexts.DISCONNECTED));
        for (int i = 0; i < at.length; i++) {
            final int room = (i == at.length - 1 ? w - 12 : at[i + 1]) - at[i] - 3;
            this.small(g, this.cut(heads.get(i), room), left + at[i], ty + 4, c.ink());
            this.small(g, this.cut(said.get(i), room), left + at[i], ty + HEAD_H + 4, c.ink());
        }
    }

    private void drawUsers(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        final int lx = x + LIST_PAD;
        final int ly = y + LIST_PAD;
        final int lw = w - 2 * LIST_PAD;
        this.skin().field(g, lx, ly, lw, h - 2 * LIST_PAD, false);
        g.fillGradient(lx + 1, ly + 1, lx + lw - 1, ly + HEAD_H, c.paper(), c.headFoot());
        final List<TextKey> heads = List.of(FramesTaskTexts.USER, FramesTaskTexts.ID, TaskManagerTexts.STATUS,
                FramesTaskTexts.SESSION);
        final List<String> said = List.of(Minecraft.getInstance().getUser().getName(), "0",
                this.words(FramesTaskTexts.ACTIVE), this.words(FramesTaskTexts.CONSOLE));
        for (int i = 0; i < heads.size(); i++) {
            final int cx = lx + 5 + lw * (new int[] {0, 38, 52, 74})[i] / 100;
            this.small(g, this.words(heads.get(i)), cx, ly + 4, c.ink());
            this.small(g, said.get(i), cx, ly + HEAD_H + 4, c.ink());
        }
    }

    /*
     * The Power tab: the draw, what the line gives and the temperature, each a meter beside its history over the period
     * the status bar names, and three boxes of figures under them.
     */
    private void drawPower(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        final MachineReadingsPayload now = this.machine().readings().latest();
        if (now == null) {
            this.small(g, this.words(TaskManagerTexts.READING_POWER), x + 8, y + 8, this.skin().dim());
            return;
        }
        final int left = x + 6;
        final int right = x + w - 6;
        final int rows = now.hasTemperature() ? 3 : 2;
        final int pitch = (h - 8 - 40) / rows;
        final int rating = Math.max(1, now.rating());
        for (int i = 0; i < rows; i++) {
            final int top = y + 4 + i * pitch;
            final int gh = pitch - 3;
            final int my = top + 10;
            final int mh = gh - 14;
            final TextKey small = i == 0 ? TaskManagerTexts.POWER : i == 1 ? TaskManagerTexts.GAUGE_LINE
                    : TaskManagerTexts.GAUGE_HEAT;
            final TextKey big = i == 0 ? TaskManagerTexts.POWER_HISTORY : i == 1 ? TaskManagerTexts.LINE_HISTORY
                    : TaskManagerTexts.TEMPERATURE_HISTORY;
            final int[] series = i == 0 ? now.draw() : i == 1 ? now.line() : now.temperature();
            final double most = i == 2 ? ThermalModel.TRIP_AT : rating;
            final double value = i == 0 ? now.drawNow() : i == 1 ? now.lineNow() : now.celsius();
            final int light = i == 2 ? c.heat() : c.trace();
            this.group(g, left, top, 58, gh, this.words(small), c);
            TaskGraphs.lights(g, left + 8, my, 42, mh, value / most, c.scope(), light, c.dead(), c.rim());
            final String said = i == 0 ? GameText.resolve(TaskManagerTexts.WATTS.with(now.drawNow())) : i == 1
                    ? GameText.resolve(TaskManagerTexts.FE_PER_TICK.with(Math.round(now.lineNow() / TICKS_A_SECOND)))
                    : GameText.resolve(TaskManagerTexts.CELSIUS.with(now.celsius()));
            this.small(g, said, left + (58 - this.smallW(said)) / 2, my + mh - 9, light);
            this.group(g, left + 63, top, right - left - 63, gh, this.words(big), c);
            TaskGraphs.scope(g, left + 68, my, right - left - 73, mh, c.scope(), c.grid(), c.rim());
            TaskGraphs.trace(g, left + 68, my, right - left - 73, mh, TaskSeries.of(MachineReadingsView
                    .filled(series)), (int) most, light);
        }
        final int fy = y + 4 + rows * pitch;
        final int box = (right - left - 8) / 3;
        this.facts(g, left, fy, box, 38, TaskManagerTexts.POWER, List.of(
                new Fact(TaskManagerTexts.DRAW, GameText.resolve(TaskManagerTexts.WATTS.with(now.drawNow()))),
                new Fact(TaskManagerTexts.RATING, GameText.resolve(TaskManagerTexts.WATTS.with(now.rating()))),
                new Fact(TaskManagerTexts.EFFICIENCY, GameText.resolve(TaskManagerTexts.PERCENT.with(
                        now.lineNow() <= 0 ? 0 : Math.round(100.0 * now.drawNow() / now.lineNow()))))), c);
        this.facts(g, left + box + 4, fy, box, 38, TaskManagerTexts.FROM_LINE, List.of(
                new Fact(TaskManagerTexts.DRAW, GameText.resolve(TaskManagerTexts.WATTS.with(now.lineNow()))),
                new Fact(TaskManagerTexts.RATE, GameText.resolve(TaskManagerTexts.FE_PER_TICK.with(
                        Math.round(now.lineNow() / TICKS_A_SECOND)))),
                new Fact(TaskManagerTexts.TODAY, MachineReadingsView.kwh(now.joulesToday()))), c);
        if (now.hasTemperature()) {
            this.facts(g, left + 2 * (box + 4), fy, box, 38, TaskManagerTexts.TEMPERATURE, List.of(
                    new Fact(TaskManagerTexts.CPU, GameText.resolve(TaskManagerTexts.CELSIUS.with(now.celsius()))),
                    new Fact(TaskManagerTexts.AROUND, GameText.resolve(TaskManagerTexts.CELSIUS.with(
                            now.ambient())))), c);
        }
    }

    private void group(final GuiGraphics g, final int x, final int y, final int w, final int h, final String title,
                       final Colours c) {
        Draw.outline(g, x, y + 3, w, h - 3, c.groupRim());
        final String said = this.cut(title, w - 12);
        g.fill(x + 4, y, x + 8 + this.smallW(said), y + 7, c.paper());
        this.small(g, said, x + 6, y, this.seven ? c.groupInkSeven() : c.groupInk());
    }

    private void facts(final GuiGraphics g, final int x, final int y, final int w, final int h, final TextKey title,
                       final List<Fact> facts, final Colours c) {
        this.group(g, x, y, w, h, this.words(title), c);
        for (int i = 0; i < facts.size(); i++) {
            final Fact fact = facts.get(i);
            final int fy = y + 9 + i * 9;
            final String value = this.cut(fact.value(), w - 16);
            this.smallTo(g, value, x + w - 6, fy, c.ink());
            this.small(g, this.cut(this.words(fact.name()), w - 18 - this.smallW(value)), x + 6, fy, c.ink());
        }
    }

    /** A name and its figure in one of the boxes. */
    private record Fact(TextKey name, String value) {
    }

    /**
     * The scopes' colours, the edition's own of each where Frames 7 has one: the ground, the grid, the trace, the
     * system's part, a light that is off and the rim; the page's paper and ink, what is picked and its words, a row
     * under the cursor, the boxes' titles and rims, the scroll bar's track and thumb, a heading's foot and its rule,
     * and the temperature's trace; the tick of a box is the trace's own green darkened.
     */
    private record Colours(int scope, int grid, int trace, int kernel, int dead, int rim, int gridSeven,
                           int kernelSeven, int memory, int deadSeven, int rimSeven, int paper, int ink, int picked,
                           int pickedInk, int hover, int groupInk, int groupRim, int groupInkSeven, int track,
                           int thumb, int trackSeven, int thumbSeven, int headFoot, int headRule, int heat) {

        /** The tick in a ticked box. */
        int tick() {
            return this.grid;
        }
    }
}
