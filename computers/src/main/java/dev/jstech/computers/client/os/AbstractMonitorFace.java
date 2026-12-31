/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;

/**
 * What the monitors of the Unix desktops and of Quince OS X share (computers/docs/design/operating-systems.md): the
 * columns those systems list a process under, the ones a search leaves, and how each writes a figure.
 */
abstract class AbstractMonitorFace extends TaskFace {

    private static final double KB_PER_MB = 1_024.0;
    private static final double KBPS_PER_MBPS = 1_000.0;
    private static final int MHZ_PER_GHZ = 1_000;
    /* A process is promised more than it holds; what a Unix calls its size is that. */
    private static final long PROMISED_TENTHS = 14L;
    private static final long TENTHS = 10L;

    static final TaskTable.Column NAME = new TaskTable.Column(MonitorTexts.PROCESS_NAME, 104, false,
            LiveProcess::name, TaskColumns.BY_NAME, null);
    static final TaskTable.Column USER = new TaskTable.Column(MonitorTexts.USER, 58, false, TaskColumns::user,
            Comparator.comparing(TaskColumns::user, String.CASE_INSENSITIVE_ORDER), null);
    static final TaskTable.Column CPU = new TaskTable.Column(MonitorTexts.CPU_SHARE, 40, true,
            one -> tenths(one.cpuPermille()), TaskColumns.BY_CPU, null);
    static final TaskTable.Column ID = new TaskTable.Column(MonitorTexts.ID, 34, true,
            one -> Integer.toString(one.pid()), Comparator.comparingInt(LiveProcess::pid), null);
    static final TaskTable.Column MEMORY = new TaskTable.Column(MonitorTexts.MEMORY, 54, true,
            one -> TaskColumns.megabytes(one.memKb()), TaskColumns.BY_MEMORY, null);
    static final TaskTable.Column DISK = new TaskTable.Column(MonitorTexts.DISK, 50, true,
            one -> one.diskKbps() == 0 ? "" : GameText.resolve(MonitorTexts.MB_PER_SECOND.with(TaskColumns.tenths(
                    one.diskKbps() / KB_PER_MB))), Comparator.comparingInt(LiveProcess::diskKbps), null);
    static final TaskTable.Column PRIORITY = new TaskTable.Column(MonitorTexts.PRIORITY, 40, true,
            one -> Integer.toString(one.nice()), Comparator.comparingInt(LiveProcess::nice), null);
    static final TaskTable.Column THREADS = new TaskTable.Column(MonitorTexts.THREADS, 42, true,
            one -> Integer.toString(ProcessFigures.threads(one.pid(), one.memKb())),
            Comparator.comparingInt(one -> ProcessFigures.threads(one.pid(), one.memKb())), null);

    AbstractMonitorFace(final TaskMachine machine, final IWindow window) {
        super(machine, window);
    }

    @Override
    TextKey title() {
        return MonitorTexts.TITLE;
    }

    /** A pen that only draws, what answers a press being the face's own hits. */
    final ShellPen pen(final GuiGraphics g) {
        return new ShellPen(g, this.font(), null, this.mouseX(), this.mouseY());
    }

    /** The processes the search leaves, in the machine's own order. */
    final List<LiveProcess> found() {
        final String asked = this.sought().trim().toLowerCase(Locale.ROOT);
        return asked.isEmpty() ? this.machine().feed().rows() : this.machine().feed().rows().stream()
                .filter(one -> one.name().toLowerCase(Locale.ROOT).contains(asked)
                        || TaskColumns.user(one).toLowerCase(Locale.ROOT).contains(asked)
                        || Integer.toString(one.pid()).equals(asked)).toList();
    }

    /** Whether the player started it, rather than the system. */
    static boolean mine(final LiveProcess process) {
        return ProcessDef.PLAYER.equals(process.user());
    }

    final String say(final Text text) {
        return GameText.resolve(text);
    }

    /** How busy the disk is, in whole percent. */
    final int diskNow() {
        return Math.round(this.machine().feed().totals().diskPermille() / 10.0F);
    }

    /** What comes in and what goes out this second, in megabits. */
    final String receiving() {
        return TaskColumns.tenths(this.machine().feed().totals().traffic().receivedKbps() / KBPS_PER_MBPS);
    }

    final String sending() {
        return TaskColumns.tenths(this.machine().feed().totals().traffic().sentKbps() / KBPS_PER_MBPS);
    }

    /** What a process was promised, as a Unix gives its size, in kilobytes. */
    static long promisedKb(final LiveProcess process) {
        return process.memKb() * PROMISED_TENTHS / TENTHS;
    }

    /** A share of the processors, in tenths of a percent. */
    static String tenths(final int permille) {
        return String.format(Locale.ROOT, "%.1f", permille / 10.0);
    }

    /** An amount of memory or of a disk as these systems write it, in the unit that suits it. */
    static String amount(final long mb) {
        if (mb >= 1_024L * 1_024L) {
            return String.format(Locale.ROOT, "%.1f TB", mb / (1_024.0 * 1_024.0));
        }
        return mb >= 1_024L ? String.format(Locale.ROOT, "%.1f GB", mb / 1_024.0) : mb + " MB";
    }

    /** The processors' clock, in gigahertz. */
    final String gigahertz() {
        final SettingsSnapshotPayload data = this.machine().data();
        return String.format(Locale.ROOT, "%.1f", (data == null ? 0 : data.cpuMhz()) / (double) MHZ_PER_GHZ);
    }

    /** The disk the system is on, or null before the machine has told of one. */
    final SettingsSnapshotPayload.DiskUse systemDisk() {
        final List<SettingsSnapshotPayload.DiskUse> disks = this.machine().disks();
        return disks.stream().filter(SettingsSnapshotPayload.DiskUse::system).findFirst()
                .orElse(disks.isEmpty() ? null : disks.getFirst());
    }
}
