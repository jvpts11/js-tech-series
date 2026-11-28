/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

/**
 * How likely a pattern's output comes, in whole percent, as a pattern keeps it: from a recipe's share of one, as a
 * byproduct's 0.05 is. Pure logic, so its tests run without the game.
 */
public final class OutputChance {

    /** An output that comes every run. */
    public static final int ALWAYS = 100;

    private OutputChance() {
    }

    /**
     * {@code share} in whole percent: the nearest, at least 1, as an output that comes at all comes in some runs, and
     * at most {@link #ALWAYS}.
     */
    public static int percentOf(final double share) {
        final long percent = Math.round(share * ALWAYS);
        return (int) Math.max(1, Math.min(ALWAYS, percent));
    }
}
