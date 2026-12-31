/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import dev.jstech.computers.os.SystemProcesses;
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
    /* How long a process takes to go from one figure of its memory to the next, and how far apart they are at most. */
    private static final int BREATH_SECONDS = 6;
    private static final int BREATH_SPREAD = 41;
    /* The same of the slower movement, as a program takes on work and lets go of it. */
    private static final int SWELL_SECONDS = 40;
    private static final int SWELL_SPREAD = 141;
    /* A process moves something about one second in so many, and how far from each other two such seconds may be. */
    private static final int BURST_EVERY = 3;
    private static final int BURST_SPREAD_PERCENT = 120;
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

    /**
     * What a process that moves {@code baseKbps} on the average moves in {@code second}, on the disk or on the network:
     * nothing in most seconds and a good deal in some, as a real one reads what it needs and is quiet until it needs
     * more. {@code sort} tells one kind of traffic from another, so a process does not do both at once.
     */
    public static int burst(final int baseKbps, final int pid, final long second, final int sort) {
        if (baseKbps <= 0 || Math.floorMod(mix(pid * 31 + sort, second), BURST_EVERY) != 0) {
            return 0;
        }
        final int roll = Math.floorMod(mix(pid * 31 + sort, second * 7L + 3L), BURST_SPREAD_PERCENT + 1);
        return (int) Math.min(Integer.MAX_VALUE,
                (long) baseKbps * BURST_EVERY * (100 - BURST_SPREAD_PERCENT / 2 + roll) / 100L);
    }

    /**
     * What a process of {@code baseKb} holds in {@code second}: more and less as it works, a little from one
     * {@value #BREATH_SECONDS} seconds to the next as a real one's memory breathes, and some more over the
     * {@value #SWELL_SECONDS} in which it takes on work and lets go of it; never by more than a tenth of it.
     */
    public static long memoryKb(final long baseKb, final int pid, final long second) {
        final long moved = between(pid, second, BREATH_SECONDS, BREATH_SPREAD, 31L)
                + between(pid, second, SWELL_SECONDS, SWELL_SPREAD, 57L);
        return Math.max(0L, baseKb + baseKb * moved / PERMILLE);
    }

    /*
     * A figure that goes evenly from one roll to the next every so many seconds, each within half of {@code spread} of
     * nothing, each process at its own moment.
     */
    private static int between(final int pid, final long second, final int every, final int spread, final long sort) {
        final long at = second + Math.floorMod(pid, every);
        final long roll = Math.floorDiv(at, (long) every);
        final int step = (int) Math.floorMod(at, (long) every);
        final int from = Math.floorMod(mix(pid, roll * sort), spread);
        final int to = Math.floorMod(mix(pid, (roll + 1L) * sort), spread);
        return from + (to - from) * step / every - spread / 2;
    }

    /** How many threads a process of {@code memKb} runs: a few for a small one, a hundred for a browser. */
    public static int threads(final int pid, final long memKb) {
        return 1 + Math.floorMod(mix(pid, 7L), 9) + (int) Math.min(120L, memKb / 6_144L);
    }

    /** How many handles a process of {@code memKb} holds open: files, windows and the rest. */
    public static int handles(final int pid, final long memKb) {
        return 60 + Math.floorMod(mix(pid, 11L), 180) + (int) Math.min(2_600L, memKb / 256L);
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
            // A number a service keeps for itself is left to it, whether that service runs or not.
            if (SystemProcesses.serviceIndex(next) >= 0) {
                next += step;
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
