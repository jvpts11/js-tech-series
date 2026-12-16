/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NotebookBatteryWearTest {

    private static final double EPSILON = 1.0E-9;
    /* A full charge cycle, in the millionths the wear counts. */
    private static final int CYCLE = 1_000_000;

    @Test
    void health_isNewBeforeAnyCharge() {
        assertEquals(1.0, NotebookBatteryWear.health(0), EPSILON);
    }

    @Test
    void health_wearsALittleWithEachFullCharge() {
        assertEquals(1.0 - 0.0004 * 100, NotebookBatteryWear.health(100 * CYCLE), EPSILON);
        assertTrue(NotebookBatteryWear.health(CYCLE) < NotebookBatteryWear.health(0));
    }

    @Test
    void health_neverFallsBelowHalfOfNew() {
        assertEquals(0.5, NotebookBatteryWear.health(Integer.MAX_VALUE), EPSILON);
    }

    @Test
    void capacityJoules_isTheWattHoursLessTheWear() {
        assertEquals(Math.round(72 * 3600.0), NotebookBatteryWear.capacityJoules(72.0, 0));
        assertEquals(Math.round(72 * 3600.0 * 0.5), NotebookBatteryWear.capacityJoules(72.0, Integer.MAX_VALUE));
    }

    @Test
    void joules_andMillionths_goBackAndForth() {
        final long capacity = 259_200L;
        final int half = NotebookBatteryWear.FULL / 2;
        assertEquals(capacity / 2, NotebookBatteryWear.joules(half, capacity));
        assertEquals(half, NotebookBatteryWear.millionths(capacity / 2, capacity));
    }

    @Test
    void joules_clampsAShareOutOfRange() {
        assertEquals(100L, NotebookBatteryWear.joules(NotebookBatteryWear.FULL * 2, 100L));
        assertEquals(0L, NotebookBatteryWear.joules(-5, 100L));
    }

    @Test
    void millionths_isNothingForABatteryThatHoldsNothing() {
        assertEquals(0, NotebookBatteryWear.millionths(50L, 0L));
    }

    @Test
    void cyclesAfter_countsAFullChargeAsOneCycle() {
        assertEquals(CYCLE, NotebookBatteryWear.cyclesAfter(0, 1_000L, 1_000L));
        assertEquals(CYCLE + CYCLE / 4, NotebookBatteryWear.cyclesAfter(CYCLE, 250L, 1_000L));
        assertEquals(7, NotebookBatteryWear.cyclesAfter(7, 500L, 0L));
    }

    @Test
    void cyclesAfter_countsEvenOneTicksCharge() {
        // A Legacy charger gives 3.6 J a tick to a 47 Wh battery: charged a tick at a time, it still wears.
        assertTrue(NotebookBatteryWear.cyclesAfter(0, 4L, 169_200L) > 0);
    }

    @Test
    void cyclesAfter_stopsAtTheMostItCounts() {
        assertEquals(Integer.MAX_VALUE, NotebookBatteryWear.cyclesAfter(Integer.MAX_VALUE - 1, 1_000L, 1_000L));
    }
}
