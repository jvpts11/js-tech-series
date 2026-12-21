/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * How many of a batch come out right (computers/docs/design/ai.md): each item is right at the model's accuracy for it,
 * worked out per batch as the expected number of hits, with what a batch leaves over carried to the next, never a
 * roll per item, so a thousand items at 95% give 950 whatever the luck. A GAN's accuracy swings from batch to batch,
 * by a fixed pattern of the batch's number, around the same mean.
 *
 * <p>Pure: no part of the game. One counter per generation, kept with it so a reload goes on where it was.
 */
public final class HitCounter {

    private long carriedBp;
    private long batches;

    public HitCounter() {
        this(0L, 0L);
    }

    /** A counter resumed with what it carried and how many batches it has counted. */
    public HitCounter(final long carriedBp, final long batches) {
        this.carriedBp = Math.max(0L, Math.min(SyntheticCeiling.WHOLE_BP - 1L, carriedBp));
        this.batches = Math.max(0L, batches);
    }

    /**
     * How many of {@code made} items come out right at {@code accuracyBp}, on {@code architecture}; the rest are the
     * misses.
     */
    public long hits(final long made, final int accuracyBp, final Architecture architecture) {
        if (made <= 0L) {
            return 0L;
        }
        final int accuracy = architecture.unstable() ? swung(accuracyBp, batches) : clamp(accuracyBp);
        batches++;
        final long whole = SyntheticCeiling.WHOLE_BP;
        final long exact;
        final long product = made * accuracy;
        if (Math.multiplyHigh(made, accuracy) != 0L || product < 0L || product > Long.MAX_VALUE - whole) {
            exact = Long.MAX_VALUE;
        } else {
            exact = product + carriedBp;
        }
        final long hits = Math.min(made, exact / whole);
        carriedBp = exact % whole;
        return hits;
    }

    public long carriedBp() {
        return carriedBp;
    }

    public long batches() {
        return batches;
    }

    /**
     * A GAN's accuracy on batch {@code batch}: {@code accuracyBp} moved by a fixed pattern of the batch's number up to
     * {@link Architecture#GAN_SWING_BP} either way, the pattern's mean nothing.
     */
    public static int swung(final int accuracyBp, final long batch) {
        final long mixed = (batch * 0x9E3779B97F4A7C15L) >>> 33;
        final int span = 2 * Architecture.GAN_SWING_BP + 1;
        final int offset = (int) (mixed % span) - Architecture.GAN_SWING_BP;
        return clamp(accuracyBp + offset);
    }

    private static int clamp(final int bp) {
        return Math.max(0, Math.min(SyntheticCeiling.WHOLE_BP, bp));
    }
}
