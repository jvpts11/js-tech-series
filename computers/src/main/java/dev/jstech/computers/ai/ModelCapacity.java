/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * What a model can learn (computers/docs/design/ai.md): its capacity is how many items it holds at full accuracy, its
 * parameters over what its architecture spends on each item; a small model taught more items than that is less
 * accurate on each, in proportion. An item's accuracy is the least of what its samples reach and the architecture's
 * ceiling, lowered by the synthetic share it learned from, then by the capacity.
 *
 * <p>Pure: no part of the game.
 */
public final class ModelCapacity {

    private ModelCapacity() {
    }

    /** How many items a model of {@code parameters} on {@code architecture} holds at full accuracy, at least one. */
    public static long capacity(final Architecture architecture, final long parameters) {
        return Math.max(1L, parameters / Math.max(1L, architecture.paramsPerItem()));
    }

    /**
     * The accuracy an item reaches, in basis points, on a model of {@code parameters} on {@code architecture} that
     * knows {@code items} items, from {@code samples} samples with a synthetic share of {@code syntheticBp}.
     */
    public static int accuracyBp(final Architecture architecture, final long parameters, final int items,
                                 final long samples, final int syntheticBp) {
        if (!architecture.generates()) {
            return 0;
        }
        final int ceiling = SyntheticCeiling.ceilingBp(architecture.ceilingBp(), syntheticBp);
        final int reached = Math.min(SampleAccuracy.bp(samples), ceiling);
        final long capacity = capacity(architecture, parameters);
        if (items <= capacity) {
            return reached;
        }
        return (int) (reached * capacity / items);
    }
}
