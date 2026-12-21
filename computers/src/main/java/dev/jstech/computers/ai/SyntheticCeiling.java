/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * Model collapse (computers/docs/design/ai.md): a model trained on synthetic samples learns the models' mistakes, so
 * the highest accuracy it can reach falls with the synthetic share of what it learned from, to about 0.85 of its
 * ceiling at a quarter, and from half on the model collapses and what it misses comes out as AI Slop. The numbers are
 * estimates.
 *
 * <p>Pure: no part of the game.
 */
public final class SyntheticCeiling {

    /** A whole share, in basis points. */
    public static final int WHOLE_BP = 10_000;
    /** The synthetic share from which a model collapses, in basis points: half. */
    public static final int COLLAPSE_BP = 5_000;
    /** How much of the ceiling each unit of synthetic share takes away, in thousandths: 0.6. */
    private static final int LOSS_MILLI = 600;

    private SyntheticCeiling() {
    }

    /** The ceiling {@code ceilingBp} lowered by a synthetic share of {@code syntheticBp}, both in basis points. */
    public static int ceilingBp(final int ceilingBp, final int syntheticBp) {
        final int share = clamp(syntheticBp);
        final long kept = WHOLE_BP * 1_000L - (long) share * LOSS_MILLI;
        return (int) (ceilingBp * kept / (WHOLE_BP * 1_000L));
    }

    /** Whether a model that learned from a synthetic share of {@code syntheticBp} collapses. */
    public static boolean collapsed(final int syntheticBp) {
        return clamp(syntheticBp) >= COLLAPSE_BP;
    }

    /** The share {@code part} is of {@code whole}, in basis points, 0 when there is nothing. */
    public static int shareBp(final long part, final long whole) {
        if (whole <= 0L || part <= 0L) {
            return 0;
        }
        if (part >= whole) {
            return WHOLE_BP;
        }
        return (int) Math.round((double) part * WHOLE_BP / whole);
    }

    private static int clamp(final int bp) {
        return Math.max(0, Math.min(WHOLE_BP, bp));
    }
}
