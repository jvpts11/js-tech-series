/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import java.util.List;

/**
 * The arithmetic behind a process list's moving figures: a process's share of the processors wanders about what it
 * does at rest, the same for everyone looking in the same second; a priority changes the share the scheduler gives it;
 * a process's number is stable for the run; and a disk is as busy as its kind makes it under what is read from it.
 */
public final class ProcessFigures {

    /** What a share at rest wanders between, in hundredths of itself. */
    private static final int LEAST_PERCENT = 60;
    private static final int SPREAD_PERCENT = 80;
    /* A Unix numbers its processes from its init up; Frames' numbers are multiples of four. */
    private static final int FRAMES_STEP = 4;
    private static final int FRAMES_FIRST = 96;
    private static final int UNIX_FIRST = 2;
    private static final int UNIX_STEP_MOST = 37;
    /*
     * The first and the last of the numbers a machine keeps for the windows, the desktop's shell, the work run for its
     * devices and the miner ({@link ProcessTable}): the system's crowd is numbered around them, as two processes of
     * one number could not be told apart when one of them is ended.
     */
    static final int FRAMES_KEPT_FROM = 4_800;
    static final int FRAMES_KEPT_TO = 7_124;
    static final int UNIX_KEPT_FROM = 2_093;
    static final int UNIX_KEPT_TO = 4_242;
    /* What each kind of disk moves a second at most, in kilobytes, and how a disk's busyness reads at most. */
    private static final int PERMILLE = 1_000;
    /* How long the queue of a disk kept busy makes it answer against its access time, and the least shown, 0.1 ms. */
    private static final double QUEUE_FACTOR = 40.8;
    private static final long LEAST_RESPONSE = 10L;

    private ProcessFigures() {
    }

    /** A share at rest of {@code basePermille}, as it stands in {@code second} for the process numbered {@code pid}. */
    public static int cpu(final int basePermille, final int pid, final long second) {
        if (basePermille <= 0) {
            return 0;
        }
        final int roll = Math.floorMod(mix(pid, second), SPREAD_PERCENT + 1);
        return Math.min(PERMILLE, basePermille * (LEAST_PERCENT + roll) / 100);
    }

    /** A share under a priority: the scheduler gives a higher one more and a lower one less. */
    public static int withPriority(final int sharePermille, final Priority priority) {
        return Math.min(PERMILLE, sharePermille * priority.weightPercent() / 100);
    }

    /**
     * The numbers a roster's processes run under on a machine, in roster order: Frames' scattered multiples of four,
     * a Unix's rising from just after its init, none of them one of those the machine keeps for what the player runs.
     * The same machine starting the same run numbers them the same way.
     */
    public static int[] pids(final int count, final boolean frames, final long seed) {
        final int[] out = new int[count];
        final int step = frames ? FRAMES_STEP * 7 : 1;
        final int keptFrom = frames ? FRAMES_KEPT_FROM : UNIX_KEPT_FROM;
        final int keptTo = frames ? FRAMES_KEPT_TO : UNIX_KEPT_TO;
        int next = frames ? FRAMES_FIRST : UNIX_FIRST;
        for (int i = 0; i < count; i++) {
            final int gap = Math.floorMod(mix((int) seed + i, seed >>> 16), UNIX_STEP_MOST) + 1;
            next += gap * step;
            if (next >= keptFrom && next <= keptTo) {
                next += ((keptTo - keptFrom) / step + 1) * step;
            }
            out[i] = next;
        }
        return out;
    }

    /**
     * How busy a disk is, in thousandths, under {@code kbps} read and written each second by many small reads: a hard
     * disk's head is busy all the time it seeks, so a few megabytes a second peg it, while a solid-state disk is busy
     * only for what it moves.
     */
    public static int diskBusy(final DiskKind kind, final List<Integer> kbps) {
        int total = 0;
        for (final int each : kbps) {
            total += Math.max(0, each);
        }
        if (total == 0) {
            return 0;
        }
        return Math.min(PERMILLE, (int) ((long) total * PERMILLE / kind.busyAtKbps()));
    }

    /**
     * A disk's average response time at {@code busyPermille}, in hundredths of a millisecond: its access time at rest,
     * and the queue that builds while it is busy, which on a hard disk pegged by small reads reaches some 418 ms.
     */
    public static int responseHundredthsMs(final DiskKind kind, final int busyPermille) {
        final double queued = 1.0 + QUEUE_FACTOR * Math.max(0, Math.min(PERMILLE, busyPermille)) / PERMILLE;
        return (int) Math.max(LEAST_RESPONSE, Math.round(kind.accessMs() * queued * 100.0));
    }

    /* A small, even mix of two numbers, so neighbouring seconds and processes do not move together. */
    private static int mix(final int a, final long b) {
        long h = a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (int) h;
    }

    /** The kinds of disk, by what pegs each: a hard disk's seeking, a solid-state disk's bandwidth. */
    public enum DiskKind {
        HDD(2_000, 10.0),
        SSD(500_000, 0.1),
        NVME(3_500_000, 0.02);

        private final int busyAtKbps;
        private final double accessMs;

        DiskKind(final int busyAtKbps, final double accessMs) {
            this.busyAtKbps = busyAtKbps;
            this.accessMs = accessMs;
        }

        /** What read and written each second keeps it busy all the time. */
        public int busyAtKbps() {
            return busyAtKbps;
        }

        /** How long it takes to reach what is asked of it, at rest, in milliseconds. */
        public double accessMs() {
            return accessMs;
        }
    }

    /** Frames' six priorities, and the share each gives a process against the normal one. */
    public enum Priority {
        REALTIME(400, -20), HIGH(200, -10), ABOVE_NORMAL(140, -5), NORMAL(100, 0), BELOW_NORMAL(70, 5),
        LOW(40, 19);

        private final int weightPercent;
        private final int nice;

        Priority(final int weightPercent, final int nice) {
            this.weightPercent = weightPercent;
            this.nice = nice;
        }

        /** The share it gives a process, in hundredths of what the normal one gives. */
        public int weightPercent() {
            return weightPercent;
        }

        /** The nice value it stands for on a Unix. */
        public int nice() {
            return nice;
        }

        /** The priority of that name, as a task manager sends it; normal for a name none has. */
        public static Priority named(final String name) {
            for (final Priority each : values()) {
                if (each.name().equalsIgnoreCase(name)) {
                    return each;
                }
            }
            return NORMAL;
        }

        /** The priority a Unix nice value stands for. */
        public static Priority ofNice(final int nice) {
            Priority out = NORMAL;
            for (final Priority each : values()) {
                if (nice >= each.nice) {
                    out = each;
                }
            }
            return out;
        }
    }
}
