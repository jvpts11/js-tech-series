/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.abandoned;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class HyperscaleHouseTest {

    @Test
    void of_offersClosedAiOnlyFromTheExaOn() {
        assertFalse(HyperscaleHouse.of(HardwareEra.STANDARD).contains(HyperscaleHouse.CLOSEDAI));
        assertFalse(HyperscaleHouse.of(HardwareEra.ADVANCED).contains(HyperscaleHouse.CLOSEDAI));
        assertTrue(HyperscaleHouse.of(HardwareEra.EXA).contains(HyperscaleHouse.CLOSEDAI));
        assertEquals(HyperscaleHouse.values().length - 1, HyperscaleHouse.of(HardwareEra.STANDARD).size());
    }

    @Test
    void at_laysEveryNameWithinTheBandInTheMiddle() {
        for (final HyperscaleHouse house : HyperscaleHouse.values()) {
            int first = -1;
            int last = -1;
            int letters = 0;
            for (int column = 0; column < HyperscaleHouse.BAND_WIDTH; column++) {
                for (int row = 0; row < HyperscaleHouse.BAND_HEIGHT; row++) {
                    final HyperscaleHouse.Cell cell = house.at(column, row);
                    if (cell != HyperscaleHouse.Cell.NONE) {
                        first = first < 0 ? column : first;
                        last = column;
                    }
                    letters += cell == HyperscaleHouse.Cell.LETTER ? 1 : 0;
                }
            }
            assertTrue(letters > 0, house.shown());
            final int right = HyperscaleHouse.BAND_WIDTH - 1 - last;
            assertTrue(Math.abs(first - right) <= 1, house.shown() + " stands in the middle: " + first + ", " + right);
            // A border of the ground on both sides, so no letter touches the band's edge.
            for (int row = 0; row < HyperscaleHouse.BAND_HEIGHT; row++) {
                assertEquals(HyperscaleHouse.Cell.GROUND, house.at(first, row), house.shown());
                assertEquals(HyperscaleHouse.Cell.GROUND, house.at(last, row), house.shown());
            }
        }
    }

    @Test
    void at_isNothingOutsideTheBand() {
        assertEquals(HyperscaleHouse.Cell.NONE, HyperscaleHouse.DOODLE.at(-1, 0));
        assertEquals(HyperscaleHouse.Cell.NONE, HyperscaleHouse.DOODLE.at(HyperscaleHouse.BAND_WIDTH, 0));
        assertEquals(HyperscaleHouse.Cell.NONE, HyperscaleHouse.DOODLE.at(HyperscaleHouse.BAND_WIDTH / 2,
                HyperscaleHouse.BAND_HEIGHT));
    }
}
