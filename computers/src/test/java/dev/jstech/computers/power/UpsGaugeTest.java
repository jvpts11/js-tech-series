/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.power;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** What a UPS's gauge says of its battery. */
class UpsGaugeTest {

    @Test
    void lit_goesFromNoneToAll() {
        assertEquals(0, UpsGauge.lit(0, 10));
        assertEquals(5, UpsGauge.lit(500, 10));
        assertEquals(9, UpsGauge.lit(999, 10));
        assertEquals(10, UpsGauge.lit(1_000, 10));
    }

    @Test
    void lit_keepsTheLowestWhileAnythingIsLeft() {
        assertEquals(1, UpsGauge.lit(1, 10));
        assertEquals(1, UpsGauge.lit(150, 5));
    }

    @Test
    void lit_neverPassesTheLightsThereAre() {
        assertEquals(5, UpsGauge.lit(4_000, 5));
        assertEquals(0, UpsGauge.lit(1_000, 0));
    }

    @Test
    void needle_swingsFromLeftToRight() {
        assertEquals(-56.0F, UpsGauge.needle(0));
        assertEquals(0.0F, UpsGauge.needle(500));
        assertEquals(56.0F, UpsGauge.needle(1_000));
        assertEquals(56.0F, UpsGauge.needle(9_000));
    }
}
