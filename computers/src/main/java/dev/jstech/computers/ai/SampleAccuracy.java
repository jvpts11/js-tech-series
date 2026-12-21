/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * The highest accuracy an item reaches from the samples a dataset holds of it (computers/docs/design/ai.md): 64
 * samples give 50%, 256 give 75%, 1,024 give 90% and 4,096 give 99%. Between two of them it climbs with the
 * logarithm of the count, as each doubling teaches less than the one before; below 64 it falls in proportion, and past
 * 4,096 more samples add nothing.
 *
 * <p>Pure: no part of the game.
 */
public final class SampleAccuracy {

    private static final long[] SAMPLES = {64L, 256L, 1_024L, 4_096L};
    private static final int[] ACCURACY_BP = {5_000, 7_500, 9_000, 9_900};

    private SampleAccuracy() {
    }

    /** The highest accuracy {@code samples} samples of an item reach, in basis points. */
    public static int bp(final long samples) {
        if (samples <= 0L) {
            return 0;
        }
        if (samples < SAMPLES[0]) {
            return (int) (ACCURACY_BP[0] * samples / SAMPLES[0]);
        }
        for (int i = 1; i < SAMPLES.length; i++) {
            if (samples <= SAMPLES[i]) {
                final double low = Math.log(SAMPLES[i - 1]);
                final double span = Math.log(SAMPLES[i]) - low;
                final double along = (Math.log(samples) - low) / span;
                return (int) Math.round(ACCURACY_BP[i - 1] + (ACCURACY_BP[i] - ACCURACY_BP[i - 1]) * along);
            }
        }
        return ACCURACY_BP[ACCURACY_BP.length - 1];
    }
}
