/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.core.text.GameText;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

/**
 * The columns the Frames' Task Managers have, and how each edition writes a figure: the processor in two digits and
 * memory in kilobytes on the early ones, tenths and units after them.
 */
final class TaskColumns {

    private static final double KB_PER_MB = 1_024.0;
    /* What a busy program takes of each thing, which gives a cell its deepest tint. */
    private static final double BUSY_CPU = 300.0;
    private static final double BUSY_MEMORY_KB = 1_600.0 * KB_PER_MB;
    private static final double BUSY_DISK_KBPS = 2_560.0;
    private static final double BUSY_NET_KBPS = 3_000.0;
    private static final double BUSY_GPU = 400.0;

    static final Comparator<LiveProcess> BY_NAME =
            Comparator.comparing(LiveProcess::name, String.CASE_INSENSITIVE_ORDER);
    static final Comparator<LiveProcess> BY_CPU = Comparator.comparingInt(LiveProcess::cpuPermille);
    static final Comparator<LiveProcess> BY_MEMORY = Comparator.comparingLong(LiveProcess::memKb);

    static final TaskTable.Column IMAGE = new TaskTable.Column(TaskManagerTexts.IMAGE_NAME, 76, false,
            TaskTable::image, Comparator.comparing(TaskTable::image, String.CASE_INSENSITIVE_ORDER), null);
    static final TaskTable.Column USER = new TaskTable.Column(FramesTaskTexts.USER_NAME, 80, false,
            TaskColumns::user, Comparator.comparing(TaskColumns::user, String.CASE_INSENSITIVE_ORDER), null);
    static final TaskTable.Column CPU_DIGITS = new TaskTable.Column(TaskManagerTexts.CPU, 28, true,
            one -> String.format(Locale.ROOT, "%02d", Math.min(99, Math.round(one.cpuPermille() / 10.0F))), BY_CPU,
            null);
    static final TaskTable.Column MEMORY_K = new TaskTable.Column(TaskManagerTexts.MEM_USAGE, 60, true,
            one -> String.format(Locale.ROOT, "%,d K", one.memKb()), BY_MEMORY, null);
    static final TaskTable.Column DESCRIPTION = new TaskTable.Column(FramesTaskTexts.DESCRIPTION, 92, false,
            LiveProcess::description, Comparator.comparing(LiveProcess::description, String.CASE_INSENSITIVE_ORDER),
            null);
    static final TaskTable.Column PID = new TaskTable.Column(FramesTaskTexts.PID, 34, true,
            one -> String.valueOf(one.pid()), Comparator.comparingInt(LiveProcess::pid), null);
    static final TaskTable.Column STATUS = new TaskTable.Column(TaskManagerTexts.STATUS, 52, false,
            one -> GameText.resolve(TaskManagerTexts.RUNNING), BY_NAME, null);
    static final TaskTable.Column TASK = new TaskTable.Column(TaskManagerTexts.TASK, 90, false, LiveProcess::name,
            BY_NAME, null);
    static final TaskTable.Column NAME = new TaskTable.Column(TaskManagerTexts.NAME, 96, false, LiveProcess::name,
            BY_NAME, null);
    static final TaskTable.Column CPU = new TaskTable.Column(TaskManagerTexts.CPU, 35, true,
            one -> tenths(one.cpuPermille() / 10.0) + "%", BY_CPU, one -> one.cpuPermille() / BUSY_CPU);
    static final TaskTable.Column MEMORY = new TaskTable.Column(TaskManagerTexts.MEMORY, 49, true,
            one -> megabytes(one.memKb()), BY_MEMORY, one -> one.memKb() / BUSY_MEMORY_KB);
    static final TaskTable.Column DISK = new TaskTable.Column(FramesTaskTexts.DISK, 46, true,
            one -> tenths(one.diskKbps() / KB_PER_MB) + " MB/s", Comparator.comparingInt(LiveProcess::diskKbps),
            one -> one.diskKbps() / BUSY_DISK_KBPS);
    static final TaskTable.Column NETWORK = new TaskTable.Column(TaskManagerTexts.NETWORK, 46, true,
            one -> tenths(one.netKbps() / 1_000.0) + " Mbps", Comparator.comparingInt(LiveProcess::netKbps),
            one -> one.netKbps() / BUSY_NET_KBPS);
    static final TaskTable.Column GPU = new TaskTable.Column(TaskManagerTexts.GPU, 34, true,
            one -> Math.round(one.gpuPermille() / 10.0F) + "%", Comparator.comparingInt(LiveProcess::gpuPermille),
            one -> one.gpuPermille() / BUSY_GPU);
    static final TaskTable.Column MEMORY_DETAIL = new TaskTable.Column(TaskManagerTexts.MEMORY, 54, true,
            one -> String.format(Locale.ROOT, "%,d K", one.memKb()), BY_MEMORY, null);

    private TaskColumns() {
    }

    /** The table of processes of the later editions, a column to each thing a machine spends. */
    static TaskTable processes() {
        return new TaskTable(List.of(NAME, CPU, MEMORY, DISK, NETWORK, GPU), List.of(1, 2, 3, 5, 4));
    }

    /** Their Details: the file, its number, who runs it and what it is. */
    static TaskTable details() {
        return new TaskTable(List.of(IMAGE, PID, STATUS, USER, CPU_DIGITS, MEMORY_DETAIL, DESCRIPTION),
                List.of(1, 4, 5, 3, 6, 2));
    }

    /** What stands over each heading of {@link #processes()}: how much of all there is the machine is using. */
    static String[] totals(final TaskMachine machine) {
        final ProcessTablePayload.Totals totals = machine.feed().totals();
        return new String[] {null, machine.cpuNow() + "%", Math.round(machine.memoryPermille() / 10.0F) + "%",
            Math.round(totals.diskPermille() / 10.0F) + "%", Math.min(100, totals.netKbps() / 1_000) + "%",
            machine.graphicsNow() + "%"};
    }

    /** Who runs it: the player by their own name, the system by its accounts'. */
    static String user(final LiveProcess process) {
        return ProcessDef.PLAYER.equals(process.user()) ? Minecraft.getInstance().getUser().getName()
                : process.user();
    }

    /** A figure with one decimal, and none when it is nothing. */
    static String tenths(final double value) {
        return value <= 0.0 ? "0" : String.format(Locale.ROOT, "%.1f", Math.max(0.1, value));
    }

    static String megabytes(final long kb) {
        return String.format(Locale.ROOT, "%.1f MB", kb / KB_PER_MB);
    }

    static String gigabytes(final double mb) {
        return String.format(Locale.ROOT, "%.1f", mb / KB_PER_MB);
    }

    /** How long the system has been up, as every edition writes it: days, hours, minutes and seconds. */
    static String upTime(final long ticks) {
        final long seconds = ticks / 20L;
        return String.format(Locale.ROOT, "%d:%02d:%02d:%02d", seconds / 86_400L, seconds / 3_600L % 24L,
                seconds / 60L % 60L, seconds % 60L);
    }
}
