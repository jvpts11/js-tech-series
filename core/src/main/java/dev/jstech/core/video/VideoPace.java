/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.util.Arrays;

/**
 * How many pictures a second a video is taken at while the game runs as fast as it can: the most of some steps that
 * the game itself draws, so a game that slows down has its video step down with it, and up again; and a step fewer
 * whenever the pictures come faster than they are written. A step taken down that way is tried again once every
 * picture has been written for a few seconds, so a hitch does not mark the rest of a video; and each time the machine
 * falls behind again it waits twice as long before the next try, so one that is simply slow stays where it keeps up.
 *
 * <p>Pure: it is told the time, in nanoseconds, and when a picture had to be left out.
 */
public final class VideoPace {

    private static final long SECOND = 1_000_000_000L;
    /* In a second, one picture in so many left out is more than the machine writes. */
    private static final int LOST = 8;
    /* How many seconds in a row every picture must be written before a step up is tried, first and at most. */
    private static final int FIRST_WAIT = 4;
    private static final int LONGEST_WAIT = 64;

    private final int[] steps;
    private int game;
    /* The first of the steps the machine still writes in time. */
    private int written;
    private long next;
    private boolean began;
    private long since;
    private int taken;
    private int lost;
    /* The seconds in a row with nothing left out, how many it waits for, and whether it has tried a step up. */
    private int whole;
    private int wait = FIRST_WAIT;
    private boolean tried;

    /** @param steps the pictures a second it may go at, from the most down */
    public VideoPace(final int... steps) {
        if (steps.length == 0) {
            throw new IllegalArgumentException("a pace needs a step");
        }
        this.steps = Arrays.copyOf(steps, steps.length);
        this.game = steps[0];
    }

    /** The most of {@code steps} a game drawing {@code drawn} pictures a second gives; the least when it gives none. */
    public static int step(final int drawn, final int... steps) {
        for (final int step : steps) {
            if (drawn >= step) {
                return step;
            }
        }
        return steps[steps.length - 1];
    }

    /** The game draws {@code drawn} pictures a second now. */
    public void drawn(final int drawn) {
        game = drawn;
    }

    /** How many pictures a second it goes at now. */
    public int rate() {
        return Math.min(step(game, steps), steps[written]);
    }

    /** Whether the picture drawn at {@code now} is one of the video's: it is by then, or nearer it than the next. */
    public boolean due(final long now) {
        final long period = SECOND / rate();
        final long half = SECOND / Math.max(1, game) / 2;
        if (!began) {
            began = true;
            next = now + period;
            since = now;
            return true;
        }
        if (now + Math.min(half, period / 2) < next) {
            return false;
        }
        // One that fell far behind starts counting from now, never making up for what it missed.
        next = now - next > period ? now + period : next + period;
        return true;
    }

    /** A picture that was due at {@code now} was taken, or, when not {@code kept}, had to be left out. */
    public void taken(final long now, final boolean kept) {
        taken++;
        lost += kept ? 0 : 1;
        if (now - since < SECOND) {
            return;
        }
        whole = lost == 0 ? whole + 1 : 0;
        if (lost * LOST > taken && written < steps.length - 1) {
            // Down from what it goes at, not from the most it may.
            while (written < steps.length - 1 && steps[written] >= rate()) {
                written++;
                if (steps[written] < step(game, steps)) {
                    break;
                }
            }
            wait = tried ? Math.min(LONGEST_WAIT, wait * 2) : wait;
            tried = false;
        } else if (whole >= wait && steps[written] < step(game, steps)) {
            // Only while it is the writing that holds it back: a slow game says nothing of what the machine writes.
            written--;
            whole = 0;
            tried = true;
        }
        since = now;
        taken = 0;
        lost = 0;
    }
}
