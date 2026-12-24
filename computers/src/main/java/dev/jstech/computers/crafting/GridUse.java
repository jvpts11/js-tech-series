/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.core.util.Sizes;

/**
 * What the runs of a bench recipe do with one thing: each takes {@code perRun} of it from the grid and leaves
 * {@code left} of the same behind. What a run leaves serves the next one, so a mould that stays in the grid is taken
 * once, whatever the runs, and is there again after the last; what a run only leaves, a cake's empty buckets, adds up.
 *
 * <p>Pure: no part of the game.
 *
 * @param perRun how much of it a run takes, none for a thing that only comes out
 * @param left   how much of it a run leaves in the grid
 */
record GridUse(long perRun, long left) {

    /** How much of it {@code runs} runs need to be given, the first run's before anything comes back. */
    long need(final long runs) {
        return runs <= 0L ? 0L : Sizes.plus(Sizes.times(perRun - shared(), runs), shared());
    }

    /** How much of it is there once {@code runs} runs are over, of what they were given and what they made. */
    long after(final long runs) {
        return runs <= 0L ? 0L : Sizes.plus(Sizes.times(left - shared(), runs), shared());
    }

    /** How many of {@code runs} runs {@code have} of it covers. */
    long covers(final long have, final long runs) {
        if (have < perRun) {
            return 0L;
        }
        return perRun == shared() ? runs : Math.min(runs, (have - shared()) / (perRun - shared()));
    }

    /* What passes from one run to the next: what a run leaves, up to what the next one takes. */
    private long shared() {
        return Math.min(perRun, left);
    }
}
