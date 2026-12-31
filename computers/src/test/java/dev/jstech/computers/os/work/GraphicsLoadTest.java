/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.work;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphicsLoadTest {

    @Test
    void onCard_isWhatWasAskedOnTheMiddleCardOfTheEra() {
        assertEquals(420, GraphicsLoad.onCard(420, HardwareEra.STANDARD, 1_000L));
        assertEquals(420, GraphicsLoad.onCard(420, HardwareEra.ADVANCED, 9_000L));
    }

    @Test
    void onCard_takesLessOfABetterCardAndMoreOfAWorseOne() {
        assertEquals(105, GraphicsLoad.onCard(420, HardwareEra.STANDARD, 4_000L));
        assertEquals(1_680, GraphicsLoad.onCard(420, HardwareEra.STANDARD, 250L));
    }

    @Test
    void onCard_neverHidesWorkThereIsNorMakesUpWorkThereIsNot() {
        assertEquals(1, GraphicsLoad.onCard(1, HardwareEra.VINTAGE, 90_000L));
        assertEquals(0, GraphicsLoad.onCard(0, HardwareEra.EXA, 1L));
        assertEquals(0, GraphicsLoad.onCard(300, HardwareEra.EXA, 0L));
    }

    @Test
    void ofDots_growsWithWhatIsDrawn() {
        assertEquals(0, GraphicsLoad.ofDots(0.0));
        assertEquals(1, GraphicsLoad.ofDots(3.0));
        assertEquals(500, GraphicsLoad.ofDots(GraphicsLoad.DOTS_A_SECOND / 2.0));
        assertTrue(GraphicsLoad.ofDots(1.0e12) > GraphicsLoad.WHOLE);
    }

    @Test
    void pacePercent_slowsOnlyPastTheWholeCard() {
        assertEquals(100, GraphicsLoad.pacePercent(0));
        assertEquals(100, GraphicsLoad.pacePercent(GraphicsLoad.WHOLE));
        assertEquals(50, GraphicsLoad.pacePercent(2 * GraphicsLoad.WHOLE));
        assertEquals(1, GraphicsLoad.pacePercent(1_000_000));
    }
}
