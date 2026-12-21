/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModelCapacityTest {

    @Test
    void capacity_isTheParametersOverWhatEachItemTakesAtLeastOne() {
        assertEquals(2L, ModelCapacity.capacity(Architecture.MLP, 4_000L), "an MLP of a few KB holds two items");
        assertEquals(1L, ModelCapacity.capacity(Architecture.TRANSFORMER, 10L));
        assertEquals(70L, ModelCapacity.capacity(Architecture.TRANSFORMER, 7_000_000_000L));
    }

    @Test
    void accuracyBp_isTheLeastOfTheSamplesAndTheCeiling() {
        assertEquals(8_000, ModelCapacity.accuracyBp(Architecture.MLP, 4_000L, 1, 4_096L, 0), "the MLP's ceiling");
        assertEquals(7_500, ModelCapacity.accuracyBp(Architecture.TRANSFORMER, 7_000_000_000L, 1, 256L, 0),
                "what 256 samples reach");
    }

    @Test
    void accuracyBp_fallsWhenASmallModelKnowsTooManyItems() {
        assertEquals(4_000, ModelCapacity.accuracyBp(Architecture.MLP, 2_000L, 2, 4_096L, 0), "half each");
    }

    @Test
    void accuracyBp_isLoweredByTheSyntheticShareAndNothingOnAForecaster() {
        assertEquals(8_075, ModelCapacity.accuracyBp(Architecture.GAN, 50_000_000L, 1, 4_096L, 2_500));
        assertEquals(0, ModelCapacity.accuracyBp(Architecture.LSTM, 50_000_000L, 1, 4_096L, 0));
    }
}
