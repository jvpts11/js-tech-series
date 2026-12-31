/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CapsuleFlightTest {

    private static final double THERE = CapsuleFlight.NOT_TAKEN;
    private static final double NEAR = 1.0E-6;

    @Test
    void height_onlyComesDownUntilItLands() {
        double last = CapsuleFlight.height(0, THERE);
        assertTrue(last > 100.0, "it starts high over the clouds: " + last);
        for (int age = 1; age <= CapsuleFlight.LANDS; age++) {
            final double now = CapsuleFlight.height(age, THERE);
            assertTrue(now < last, "still falling at " + age + ": " + now + " from " + last);
            last = now;
        }
        assertEquals(0.0, last, NEAR);
        assertEquals(0.0, CapsuleFlight.height(100_000, THERE), NEAR, "and it stays on the ground");
    }

    @Test
    void height_hasNoStepWhereTheRocketsLight() {
        final double before = CapsuleFlight.height(CapsuleFlight.BRAKES - 1.0E-4, THERE);
        final double after = CapsuleFlight.height(CapsuleFlight.BRAKES, THERE);
        assertEquals(before, after, 0.01);
    }

    @Test
    void place_isOverTheSpotAsItLands() {
        assertTrue(CapsuleFlight.east(0) > 10.0, "it comes from the side");
        assertEquals(0.0, CapsuleFlight.east(CapsuleFlight.LANDS - 1.0E-4), 0.01);
        assertEquals(0.0, CapsuleFlight.south(CapsuleFlight.LANDS - 1.0E-4), 0.01);
        assertEquals(0.0, CapsuleFlight.east(CapsuleFlight.LANDS), NEAR);
    }

    @Test
    void parcel_isOfferedOnlyOpenAndOnce() {
        assertFalse(CapsuleFlight.offers(CapsuleFlight.LANDS, THERE));
        assertFalse(CapsuleFlight.offers(CapsuleFlight.OPENS, THERE));
        assertTrue(CapsuleFlight.offers(CapsuleFlight.OPEN, THERE));
        assertTrue(CapsuleFlight.offers(1_000_000, THERE), "for as long as it takes to come for it");
        assertFalse(CapsuleFlight.offers(CapsuleFlight.OPEN + 5, 0), "and never again once taken");
    }

    @Test
    void petals_openOnTheGroundAndShutBeforeItClimbs() {
        assertEquals(0.0, CapsuleFlight.open(CapsuleFlight.OPENS, THERE), NEAR);
        assertEquals(1.0, CapsuleFlight.open(CapsuleFlight.OPEN, THERE), NEAR);
        assertEquals(1.0, CapsuleFlight.open(5_000, CapsuleFlight.SHUTS), NEAR);
        assertEquals(0.0, CapsuleFlight.open(5_000, CapsuleFlight.SHUT), NEAR);
        assertEquals(0.0, CapsuleFlight.height(5_000, CapsuleFlight.LIFTS), NEAR);
        assertTrue(CapsuleFlight.height(5_000, CapsuleFlight.GONE) > 60.0, "it is far up when it goes");
    }

    @Test
    void legs_areDownBeforeItTouchesTheGround() {
        assertEquals(0.0, CapsuleFlight.legs(CapsuleFlight.BRAKES, THERE), NEAR);
        assertEquals(1.0, CapsuleFlight.legs(CapsuleFlight.LANDS - 10, THERE), NEAR);
        assertEquals(1.0, CapsuleFlight.legs(5_000, CapsuleFlight.LIFTS), NEAR);
        assertEquals(0.0, CapsuleFlight.legs(5_000, CapsuleFlight.GONE), NEAR);
    }

    @Test
    void rockets_burnToBrakeAndToClimbOnly() {
        assertFalse(CapsuleFlight.burns(CapsuleFlight.BRAKES - 1, THERE));
        assertTrue(CapsuleFlight.burns(CapsuleFlight.BRAKES, THERE));
        assertFalse(CapsuleFlight.burns(CapsuleFlight.LANDS, THERE));
        assertFalse(CapsuleFlight.burns(5_000, CapsuleFlight.SHUT));
        assertTrue(CapsuleFlight.burns(5_000, CapsuleFlight.LIFTS));
    }
}
