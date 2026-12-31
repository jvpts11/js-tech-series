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

class RocketFlightTest {

    private static final double THERE = RocketFlight.NOT_TAKEN;
    private static final double NEAR = 1.0E-6;
    private static final double LONG_THERE = 5_000.0;

    @Test
    void height_onlyComesDownUntilItLands() {
        double last = RocketFlight.height(0, THERE);
        assertTrue(last > 150.0, "it starts high over the clouds: " + last);
        for (int age = 1; age <= RocketFlight.LANDS; age++) {
            final double now = RocketFlight.height(age, THERE);
            assertTrue(now < last, "still falling at " + age + ": " + now + " from " + last);
            last = now;
        }
        assertEquals(0.0, last, NEAR);
        assertEquals(0.0, RocketFlight.height(100_000, THERE), NEAR, "and it stays on the ground");
    }

    @Test
    void height_hasNoStepWhereTheEngineLights() {
        final double before = RocketFlight.height(RocketFlight.BRAKES - 1.0E-4, THERE);
        final double after = RocketFlight.height(RocketFlight.BRAKES, THERE);
        assertEquals(before, after, 0.01);
    }

    @Test
    void place_isOverTheSpotAsItLands() {
        assertTrue(RocketFlight.east(0) > 10.0, "it comes from the side");
        assertEquals(0.0, RocketFlight.east(RocketFlight.LANDS - 1.0E-4), 0.01);
        assertEquals(0.0, RocketFlight.south(RocketFlight.LANDS - 1.0E-4), 0.01);
        assertEquals(0.0, RocketFlight.east(RocketFlight.LANDS), NEAR);
    }

    @Test
    void lean_isGoneByTheTimeItLands() {
        assertTrue(RocketFlight.lean(0) > 10.0, "it leans the way it came");
        assertTrue(RocketFlight.lean(RocketFlight.LANDS - 10) < 1.0, "it comes down upright");
        assertEquals(0.0, RocketFlight.lean(RocketFlight.LANDS), NEAR);
    }

    @Test
    void parcel_isOfferedOnlyOutOnItsTrayAndOnce() {
        assertFalse(RocketFlight.offers(RocketFlight.LANDS, THERE));
        assertFalse(RocketFlight.offers(RocketFlight.OPENS, THERE));
        assertTrue(RocketFlight.offers(RocketFlight.OPEN, THERE));
        assertEquals(1.0, RocketFlight.tray(RocketFlight.OPEN, THERE), NEAR, "it is all the way out by then");
        assertTrue(RocketFlight.offers(1_000_000, THERE), "for as long as it takes to come for it");
        assertFalse(RocketFlight.offers(RocketFlight.OPEN + 5, 0), "and never again once taken");
    }

    @Test
    void tray_neverMovesThroughShutDoors() {
        for (int age = 0; age <= RocketFlight.OPEN; age++) {
            assertTrue(RocketFlight.tray(age, THERE) < 0.02 || RocketFlight.doors(age, THERE) > 0.7,
                    "out through the doors at " + age);
        }
        for (int taken = 0; taken <= RocketFlight.GONE; taken++) {
            assertTrue(RocketFlight.tray(LONG_THERE, taken) < 0.1 || RocketFlight.doors(LONG_THERE, taken) > 0.7,
                    "in through the doors " + taken + " after");
        }
    }

    @Test
    void doors_openOnTheGroundAndShutBeforeItClimbs() {
        assertEquals(0.0, RocketFlight.doors(RocketFlight.OPENS, THERE), NEAR);
        assertEquals(1.0, RocketFlight.doors(RocketFlight.OPEN, THERE), NEAR);
        assertEquals(1.0, RocketFlight.doors(LONG_THERE, 0), NEAR, "nothing jumps as the parcel is taken");
        assertEquals(1.0, RocketFlight.tray(LONG_THERE, 0), NEAR);
        assertEquals(0.0, RocketFlight.doors(LONG_THERE, RocketFlight.SHUT), NEAR);
        assertEquals(0.0, RocketFlight.height(LONG_THERE, RocketFlight.LIFTS), NEAR);
        assertTrue(RocketFlight.height(LONG_THERE, RocketFlight.GONE) > 80.0, "it is far up when it goes");
    }

    @Test
    void legsAndFins_areOutBeforeItTouchesTheGround() {
        assertEquals(0.0, RocketFlight.legs(RocketFlight.BRAKES, THERE), NEAR);
        assertEquals(1.0, RocketFlight.legs(RocketFlight.LANDS - 10, THERE), NEAR);
        assertEquals(1.0, RocketFlight.legs(LONG_THERE, RocketFlight.LIFTS), NEAR);
        assertEquals(0.0, RocketFlight.legs(LONG_THERE, RocketFlight.GONE), NEAR);
        assertEquals(0.0, RocketFlight.fins(0, THERE), NEAR);
        assertEquals(1.0, RocketFlight.fins(RocketFlight.BRAKES, THERE), NEAR);
        assertEquals(0.0, RocketFlight.fins(LONG_THERE, RocketFlight.GONE), NEAR);
    }

    @Test
    void engine_burnsToBrakeAndToClimbOnly() {
        assertFalse(RocketFlight.burns(RocketFlight.BRAKES - 1, THERE));
        assertTrue(RocketFlight.burns(RocketFlight.BRAKES, THERE));
        assertFalse(RocketFlight.burns(RocketFlight.LANDS, THERE));
        assertFalse(RocketFlight.burns(LONG_THERE, RocketFlight.SHUT));
        assertTrue(RocketFlight.burns(LONG_THERE, RocketFlight.LIFTS));
    }

    @Test
    void stands_onlyWhileItIsOnTheGround() {
        assertFalse(RocketFlight.stands(RocketFlight.LANDS - 1, THERE));
        assertTrue(RocketFlight.stands(RocketFlight.LANDS, THERE));
        assertTrue(RocketFlight.stands(LONG_THERE, RocketFlight.SHUT));
        assertFalse(RocketFlight.stands(LONG_THERE, RocketFlight.LIFTS));
    }
}
