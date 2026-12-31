/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

/**
 * How long a build takes on the machine that does it: longer for more source, shorter on a better processor, and
 * longer again for a release, which is worked over to run fast where a debug build is only written out. The prompt's
 * compilers and the studios take the same time for the same sources on the same machine.
 *
 * <p>The processor counts for less than its whole capacity: between the oldest machine and the newest there are
 * thousands of times, and a build shared out by that would never end on the one and never be seen on the other.
 *
 * <p>Pure: no part of the game. The figures are a balance, and may move.
 */
public final class BuildTime {

    /** The ticks of a second. */
    public static final int TICKS_PER_SECOND = 20;
    /* No build is shorter than a second or longer than this. */
    private static final int LEAST_TICKS = TICKS_PER_SECOND;
    private static final int MOST_TICKS = 20 * TICKS_PER_SECOND;
    /* What starting the compiler takes, and what each kilobyte of source adds, in seconds on a middling machine. */
    private static final double STARTING = 0.25;
    private static final double EACH_KB = 0.08;
    private static final double RELEASE = 1.5;
    private static final double KB = 1_024.0;
    /* The orchestration capacity of that middling machine, and how much of a better one is felt. */
    private static final double MIDDLING = 1_000.0;
    private static final double FELT = 0.3;
    /* What the compiler holds while it works: itself, and a megabyte for each kilobyte it reads, up to a point. */
    private static final int COMPILER_MB = 2;
    private static final int MOST_MB = 512;

    private BuildTime() {
    }

    /**
     * The ticks a build of {@code chars} characters of source takes on a machine whose processors orchestrate
     * {@code capacity} items a tick.
     */
    public static int ticks(final long chars, final long capacity, final boolean release) {
        final double work = STARTING + Math.max(0L, chars) / KB * EACH_KB * (release ? RELEASE : 1.0);
        final double slower = Math.pow(MIDDLING / Math.max(1L, capacity), FELT);
        return (int) Math.max(LEAST_TICKS, Math.min(MOST_TICKS, Math.round(work * slower * TICKS_PER_SECOND)));
    }

    /**
     * The megabytes the compiler holds while it builds {@code chars} characters of source, never more than an eighth
     * of the {@code machineMb} it runs in.
     */
    public static int memoryMb(final long chars, final int machineMb) {
        final long wanted = COMPILER_MB + (long) Math.ceil(Math.max(0L, chars) / KB);
        return (int) Math.max(1L, Math.min(Math.min(MOST_MB, Math.max(1, machineMb / 8)), wanted));
    }

    /** How many of {@code files} sources have been reached {@code done} ticks into a build of {@code ticks}. */
    public static int reached(final int files, final long done, final int ticks) {
        if (files <= 0) {
            return 0;
        }
        return (int) Math.max(1L, Math.min(files, 1L + Math.max(0L, done) * files / Math.max(1, ticks)));
    }
}
