/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

/**
 * What the log is told of a long-distance line that keeps falling and coming back, as routers dampen a route that
 * flaps: its first falls each in a line of their own, then once that it keeps falling, and nothing more until it has
 * stood one way for a while. A gateway short of energy starts and stops every few minutes for as long as nobody looks
 * after it, and would fill its network's log with nothing else.
 */
public final class LineFlaps {

    private int falls;
    private long fellAt = NEVER;
    private long changedAt = NEVER;
    private boolean quiet;

    /** How many falls, one soon after the other, are one too many to tell apart. */
    public static final int MOST = 3;
    /** How soon after the last a fall counts with it, and how long the line stands before it is settled, in ticks. */
    public static final int SETTLES_AFTER = 12_000;

    private static final long NEVER = Long.MIN_VALUE / 2;

    /** What to write down of a change. */
    public enum Say {
        /** Nothing: it was said that it keeps falling. */
        NOTHING,
        /** That it came up, or went down. */
        THE_CHANGE,
        /** That it keeps falling and coming back. */
        KEEPS_FALLING
    }

    /** The line came up, or went down, at game tick {@code now}: what the log is told. */
    public Say changed(final boolean up, final long now) {
        changedAt = now;
        if (!up) {
            falls = now - fellAt <= SETTLES_AFTER ? falls + 1 : 1;
            fellAt = now;
        }
        if (quiet) {
            return Say.NOTHING;
        }
        if (!up && falls >= MOST) {
            quiet = true;
            return Say.KEEPS_FALLING;
        }
        return Say.THE_CHANGE;
    }

    /** Whether a line that kept falling has settled by {@code now}: true once, when the log is told how it stands. */
    public boolean settled(final long now) {
        if (!quiet || now - changedAt < SETTLES_AFTER) {
            return false;
        }
        quiet = false;
        falls = 0;
        return true;
    }
}
