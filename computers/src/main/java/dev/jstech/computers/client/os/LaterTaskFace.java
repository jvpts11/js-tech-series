/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * What the later editions' Task Managers share: the processes in their three groups under their tinted columns, the
 * Performance page, Details, and the plainer pages, each drawn in the colours the edition hands them.
 */
abstract class LaterTaskFace extends TaskFace {

    private final TaskPerformance performance = new TaskPerformance(this);

    private static final Map<ProcessDef.Group, TextKey> GROUPS = Map.of(ProcessDef.Group.APPS, FramesTaskTexts.APPS,
            ProcessDef.Group.BACKGROUND, FramesTaskTexts.BACKGROUND, ProcessDef.Group.SYSTEM,
            FramesTaskTexts.FRAMES_PROCESSES);
    private static final List<ProcessDef.Group> ORDER = List.of(ProcessDef.Group.APPS, ProcessDef.Group.BACKGROUND,
            ProcessDef.Group.SYSTEM);
    private static final int LINE_H = 13;

    LaterTaskFace(final TaskMachine machine, final IWindow window) {
        super(machine, window);
    }

    /** The table's look on this edition, with the totals over its headings or without. */
    abstract TaskTable.Style style(boolean totals);

    /** The colours of its Performance page. */
    abstract TaskPerformance.Ink ink();

    final TaskPerformance performance() {
        return this.performance;
    }

    /** The processes in their groups, each group under its heading, of those the search names. */
    final void drawProcesses(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final TaskTable table = this.table();
        final List<TaskTable.Row> rows = new ArrayList<>();
        for (final ProcessDef.Group group : ORDER) {
            final List<LiveProcess> in = this.found().stream().filter(one -> one.group() == group).toList();
            if (!in.isEmpty()) {
                rows.add(TaskTable.Row.heading(GameText.resolve(GROUPS.get(group).with(in.size()))));
                table.ordered(in).forEach(one -> rows.add(TaskTable.Row.of(one)));
            }
        }
        this.drawTable(g, table, x, y, w, h, rows, this.style(true));
    }

    final void drawDetails(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final TaskTable table = this.table();
        this.drawTable(g, table, x, y, w, h, table.ordered(this.found()).stream().map(TaskTable.Row::of).toList(),
                this.style(false));
    }

    private void drawTable(final GuiGraphics g, final TaskTable table, final int x, final int y, final int w,
                           final int h, final List<TaskTable.Row> rows, final TaskTable.Style style) {
        table.render(g, this.font(), this.hits(), x, y, w, h, this.mouseX(), this.mouseY(), rows, style,
                (hg, hx, hy, hw, hh) -> hg.fill(hx, hy, hx + 1, hy + hh - 1, style.rule()), this.window().menu());
    }

    /** How often each program was opened by the player here, the most first. */
    final void drawHistory(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final DesktopState desktop = DesktopScreen.current();
        final TaskTable.Style s = this.style(false);
        this.heads(g, x, y, w, List.of(TaskManagerTexts.NAME, FramesTaskTexts.TIMES_OPENED), new int[] {4, 62});
        if (desktop == null) {
            return;
        }
        int ry = y + LINE_H + 1;
        final StartHabits habits = StartHabits.at(this.host());
        for (final Launcher launcher : habits.started(desktop.launcherList())) {
            if (ry + LINE_H > y + h) {
                break;
            }
            ProgramIcons.draw(g, x + 4, ry + 1, 11, 11, launcher.programId(), this.skin().iconSet());
            this.small(g, this.cut(launcher.label(), w * 58 / 100 - 20), x + 19, ry + 4, s.ink());
            this.small(g, String.valueOf(habits.timesStarted(launcher)), x + w * 62 / 100, ry + 4, s.ink());
            ry += LINE_H;
        }
    }

    final void drawStartup(final GuiGraphics g, final int x, final int y, final int w) {
        this.heads(g, x, y, w, List.of(TaskManagerTexts.NAME, TaskManagerTexts.STATUS), new int[] {4, 62});
        this.small(g, this.words(FramesTaskTexts.NO_STARTUP), x + 4, y + LINE_H + 6, this.style(false).dim());
    }

    /** The player and what everything of theirs takes together. */
    final void drawUsers(final GuiGraphics g, final int x, final int y, final int w) {
        final TaskTable.Style s = this.style(false);
        this.heads(g, x, y, w, List.of(FramesTaskTexts.USER, TaskManagerTexts.CPU, TaskManagerTexts.MEMORY,
                FramesTaskTexts.DISK, TaskManagerTexts.NETWORK), new int[] {4, 40, 54, 70, 85});
        int cpu = 0;
        long memory = 0L;
        int disk = 0;
        int net = 0;
        int count = 0;
        for (final LiveProcess one : this.machine().feed().rows()) {
            if (ProcessDef.PLAYER.equals(one.user())) {
                cpu += one.cpuPermille();
                memory += one.memKb();
                disk += one.diskKbps();
                net += one.netKbps();
                count++;
            }
        }
        final List<String> said = List.of(Minecraft.getInstance().getUser().getName() + " (" + count + ")",
                TaskColumns.tenths(cpu / 10.0) + "%", TaskColumns.megabytes(memory),
                TaskColumns.tenths(disk / 1_024.0) + " MB/s", TaskColumns.tenths(net / 1_000.0) + " Mbps");
        final int[] at = {4, 40, 54, 70, 85};
        for (int i = 0; i < at.length; i++) {
            this.small(g, said.get(i), x + (i == 0 ? 4 : w * at[i] / 100), y + LINE_H + 5, s.ink());
        }
    }

    /** What the machine runs in the background, with what each holds, and the way to the console that rules it. */
    final void drawServices(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final TaskTable.Style s = this.style(false);
        this.heads(g, x, y, w, List.of(TaskManagerTexts.NAME, TaskManagerTexts.STATUS, TaskManagerTexts.MEMORY),
                new int[] {4, 60, 82});
        int ry = y + LINE_H + 1;
        final SettingsSnapshotPayload data = this.machine().data();
        for (final SettingsSnapshotPayload.RamUse use : data == null
                ? List.<SettingsSnapshotPayload.RamUse>of() : data.ramUses()) {
            if (RamLedger.Kind.find(use.kind()) != RamLedger.Kind.SERVICE || ry + LINE_H > y + h - LINE_H) {
                continue;
            }
            this.small(g, this.cut(use.label(), w * 56 / 100), x + 4, ry + 4, s.ink());
            this.small(g, this.words(TaskManagerTexts.RUNNING), x + w * 60 / 100, ry + 4, s.ink());
            this.small(g, String.format(Locale.ROOT, "%,d MB", use.mb()), x + w * 82 / 100, ry + 4, s.ink());
            ry += LINE_H;
        }
        this.link(g, "services", FramesTaskTexts.OPEN_SERVICES, x + 4, y + h - 10,
                () -> this.window().open("frames_services"));
    }

    /** Words that open something when they are pressed. */
    final int link(final GuiGraphics g, final String id, final TextKey words, final int x, final int y,
                   final Runnable run) {
        final String said = this.words(words);
        final int wide = this.smallW(said);
        this.small(g, said, x, y, this.ink().accent());
        if (this.over(x, y - 2, wide, 10)) {
            g.fill(x, y + 8, x + wide, y + 9, this.ink().accent());
        }
        this.hits().add(id, x, y - 2, wide, 10, run);
        return wide;
    }

    private void heads(final GuiGraphics g, final int x, final int y, final int w, final List<TextKey> heads,
                       final int[] at) {
        final TaskTable.Style s = this.style(false);
        for (int i = 0; i < heads.size(); i++) {
            this.small(g, this.words(heads.get(i)), x + (i == 0 ? at[0] : w * at[i] / 100), y + 4, s.dim());
        }
        g.fill(x, y + LINE_H - 1, x + w, y + LINE_H, s.rule());
    }

    /* Those the search names: by what it is called, its file, who made it or its number. */
    private List<LiveProcess> found() {
        final String asked = this.sought().trim().toLowerCase(Locale.ROOT);
        final List<LiveProcess> all = this.machine().feed().rows();
        if (asked.isEmpty()) {
            return all;
        }
        return all.stream().filter(one -> one.name().toLowerCase(Locale.ROOT).contains(asked)
                || TaskTable.image(one).toLowerCase(Locale.ROOT).contains(asked)
                || one.description().toLowerCase(Locale.ROOT).contains(asked)
                || String.valueOf(one.pid()).startsWith(asked)).toList();
    }

    /** A flat box with words in its middle, as the later editions draw their buttons. */
    final void flat(final GuiGraphics g, final String id, final int x, final int y, final int w, final int h,
                    final TextKey words, final int ground, final int rim, final int ink, final Runnable run) {
        g.fill(x, y, x + w, y + h, ground);
        Draw.outline(g, x, y, w, h, rim);
        final String said = this.cut(this.words(words), w - 4);
        this.small(g, said, x + (w - this.smallW(said)) / 2, y + (h - 6) / 2, ink);
        this.hits().add(id, x, y, w, h, run);
    }
}
