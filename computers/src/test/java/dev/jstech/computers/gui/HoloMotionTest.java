/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HoloMotionTest {

    private static final double NEAR = 1.0E-9;

    @Test
    void at_endsATurnWhereItBeganIt() {
        final HoloMotion start = HoloMotion.at(0, 0);
        final HoloMotion again = HoloMotion.at(HoloMotion.TURN_MS, 0);
        assertEquals(start.share(), again.share(), NEAR);
        assertEquals(start.turn() + 1, again.turn());
        // Just before the end every part of it is a hair from where the next turn begins.
        final HoloMotion end = new HoloMotion(1.0 - NEAR, 0);
        assertEquals(start.foot(), end.foot(), 1.0E-6);
        assertEquals(start.pulse(), end.pulse(), 1.0E-6);
        assertEquals(start.flicker(), end.flicker(), 1.0E-6);
        assertEquals(1.0, end.drift(), 1.0E-6);
        assertEquals(1.0, end.glint(), 1.0E-6);
    }

    @Test
    void sweep_startsOverThePictureAndLeavesUnderIt() {
        assertTrue(new HoloMotion(0.0, 0).sweep() < 0);
        assertTrue(new HoloMotion(1.0 - NEAR, 0).sweep() > 1);
    }

    @Test
    void tear_movesAFewStripsAndOnlyWhileItIsTorn() {
        final HoloMotion whole = new HoloMotion(0.2, 3);
        final HoloMotion torn = new HoloMotion(0.65, 3);
        assertFalse(whole.torn());
        assertTrue(torn.torn());
        int moved = 0;
        for (int turn = 0; turn < 50; turn++) {
            for (int strip = 0; strip < HoloMotion.STRIPS; strip++) {
                assertEquals(0.0, whole.tear(strip));
                final double by = new HoloMotion(0.65, turn).tear(strip);
                assertTrue(Math.abs(by) < 0.01, "a strip is torn by a hair, not by " + by);
                moved += by == 0.0 ? 0 : 1;
            }
        }
        assertTrue(moved > 50 && moved < 50 * HoloMotion.STRIPS / 4, moved + " strips in fifty turns");
    }

    @Test
    void at_setsTwoHologramsApart() {
        assertNotEquals(HoloMotion.at(1_000, 0).share(), HoloMotion.at(1_000, 977).share());
        assertTrue(HoloMotion.at(5, -123_456).share() >= 0);
    }

    @Test
    void rise_goesUpAndBeginsAgain() {
        assertEquals(0.75, new HoloMotion(0.5, 0).rise(0.25, 1), NEAR);
        assertEquals(0.25, new HoloMotion(0.5, 0).rise(0.25, 2), NEAR);
        assertEquals(0.5, new HoloMotion(0.0, 0).ring(1), NEAR);
    }
}
