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

class CastDieTest {

    @Test
    void areaMm2_growsWithTheModel() {
        assertEquals(412, CastDie.areaMm2(7_900_000_000L));
        assertEquals(469, CastDie.areaMm2(9_000_000_000L));
    }

    @Test
    void areaMm2_neverDropsUnderOne() {
        assertEquals(1, CastDie.areaMm2(0L));
        assertEquals(1, CastDie.areaMm2(-5L));
    }

    @Test
    void layers_addOneForEachShareOfWeights() {
        assertEquals(23, CastDie.layers(7_900_000_000L));
        assertEquals(17, CastDie.layers(1_200_000_000L));
        assertEquals(CastDie.BASE_LAYERS, CastDie.layers(0L));
    }
}
