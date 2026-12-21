/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * A Tallas die with one model cast into its silicon (computers/docs/design/ai.md): the bigger the model, the bigger
 * the die and the more layers its mask set takes, as the lithography program's Models tab says before it writes them.
 * Balancing estimates, a 7.9 billion parameter model on a die of 412 square millimetres and 23 layers.
 */
public final class CastDie {

    /** The die's area for ten billion parameters, in square millimetres. */
    public static final long MM2_PER_TEN_BILLION = 521L;
    /** The layers every cast die's mask set has, before those its weights add. */
    public static final int BASE_LAYERS = 16;
    /** The parameters each further layer of the mask set holds. */
    public static final long PARAMETERS_A_LAYER = 1_200_000_000L;

    private static final long TEN_BILLION = 10_000_000_000L;

    private CastDie() {
    }

    /** The die's area for a model of {@code parameters}, in square millimetres, rounded; at least one. */
    public static int areaMm2(final long parameters) {
        final long area = (Math.max(0L, parameters) * MM2_PER_TEN_BILLION + TEN_BILLION / 2) / TEN_BILLION;
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, area));
    }

    /** The layers of the mask set for a model of {@code parameters}. */
    public static int layers(final long parameters) {
        final long extra = (Math.max(0L, parameters) + PARAMETERS_A_LAYER - 1) / PARAMETERS_A_LAYER;
        return (int) Math.min(Integer.MAX_VALUE, BASE_LAYERS + extra);
    }
}
