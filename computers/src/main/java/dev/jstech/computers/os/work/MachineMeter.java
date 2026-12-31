/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.work;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

/**
 * What a machine really moves, a second at a time: what its disk reads and writes, what goes out and comes in on its
 * line, what is copied to its graphics card and what video the card decodes. Whoever does the work says how much of it
 * there was, all at once or spread over the seconds it takes, and a system monitor reads the last whole second. It
 * belongs to the machine's run and is not written down with the world. Pure.
 */
public final class MachineMeter {

    /* Each sort of work's kilobytes by the second, written round and round. */
    private final Map<Work, long[]> done = new EnumMap<>(Work.class);
    private long second = NEVER;

    /** The most seconds work is spread over: a longer one says what it did as it goes. */
    public static final int MOST_SECONDS = 30;
    /* The second before this one, this one, and the ones work already spread reaches. */
    private static final int KEPT = MOST_SECONDS + 2;
    private static final long NEVER = Long.MIN_VALUE;
    private static final long TICKS_PER_SECOND = 20L;

    public MachineMeter() {
        for (final Work work : Work.values()) {
            this.done.put(work, new long[KEPT]);
        }
    }

    /** What a machine moves. */
    public enum Work {
        DISK_READ, DISK_WRITE, SENT, RECEIVED, COPIED, DECODED
    }

    /** {@code kilobytes} of that work were done at the tick {@code now}. */
    public void add(final Work work, final long kilobytes, final long now) {
        this.spread(work, kilobytes, 1, now);
    }

    /** {@code kilobytes} of that work are done evenly over the {@code seconds} from the tick {@code now}. */
    public void spread(final Work work, final long kilobytes, final int seconds, final long now) {
        if (kilobytes <= 0L) {
            return;
        }
        this.turn(now);
        final int over = Math.clamp(seconds, 1, MOST_SECONDS);
        final long[] by = this.done.get(work);
        for (int i = 0; i < over; i++) {
            // What does not divide evenly goes into the first seconds, so nothing of it is lost.
            by[at(this.second + i)] += kilobytes / over + (i < kilobytes % over ? 1L : 0L);
        }
    }

    /** What was done of that work in the last whole second before the tick {@code now}, in kilobytes. */
    public long lastSecond(final Work work, final long now) {
        this.turn(now);
        return this.done.get(work)[at(this.second - 1L)];
    }

    /* Moves on to the second of {@code now}, forgetting the ones gone by before the last. */
    private void turn(final long now) {
        final long here = Math.floorDiv(now, TICKS_PER_SECOND);
        if (here == this.second) {
            return;
        }
        if (this.second == NEVER || here < this.second || here - this.second >= KEPT) {
            this.done.values().forEach(by -> Arrays.fill(by, 0L));
        } else {
            for (long gone = this.second - 1L; gone < here - 1L; gone++) {
                for (final long[] by : this.done.values()) {
                    by[at(gone)] = 0L;
                }
            }
        }
        this.second = here;
    }

    private static int at(final long second) {
        return (int) Math.floorMod(second, (long) KEPT);
    }
}
