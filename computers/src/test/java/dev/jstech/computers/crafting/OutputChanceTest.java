/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OutputChanceTest {

    @Test
    void percentOf_turnsARecipesShareIntoWholePercent() {
        assertEquals(5, OutputChance.percentOf(0.05));
        assertEquals(25, OutputChance.percentOf(0.25));
        assertEquals(33, OutputChance.percentOf(1.0 / 3.0));
    }

    @Test
    void percentOf_keepsARareOutputAtOnePercent() {
        assertEquals(1, OutputChance.percentOf(0.004));
        assertEquals(1, OutputChance.percentOf(0.0));
    }

    @Test
    void percentOf_neverGoesPastEveryRun() {
        assertEquals(OutputChance.ALWAYS, OutputChance.percentOf(1.0));
        assertEquals(OutputChance.ALWAYS, OutputChance.percentOf(1.5));
    }
}
