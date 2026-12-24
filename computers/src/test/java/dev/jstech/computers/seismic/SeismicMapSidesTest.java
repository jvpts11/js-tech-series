/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** A Seismic Map whose text says a side no survey has, as an item written by hand may: it is no map, and no error. */
class SeismicMapSidesTest {

    @Test
    void decode_readsTheLargestSideASurveyTakes() {
        final String text = text(SeismicReach.EXA_SIDE);
        assertEquals(SeismicReach.EXA_SIDE, SeismicMapData.decode(text).orElseThrow().side());
    }

    @Test
    void decode_refusesASideNoSurveyTakes() {
        // The square of the last three does not fit a number, so the cells they ask for came out below none.
        for (final int side : List.of(-1, 0, SeismicReach.EXA_SIDE + 1, 46_341, 65_535, Integer.MAX_VALUE)) {
            assertTrue(SeismicMapData.decode(text(side)).isEmpty(), "a side of " + side);
        }
    }

    @Test
    void constructor_holdsASideToTheLargest() {
        final SeismicMapData map = new SeismicMapData("t", 0, 0, 46_341, 0, 0, List.of(), "");
        assertEquals(SeismicReach.EXA_SIDE, map.side());
        assertEquals(SeismicReach.EXA_SIDE * SeismicReach.EXA_SIDE, map.cells().length());
    }

    private static String text(final int side) {
        return String.join("\n", "mesa", "0", "0", Integer.toString(side), "-58", "-50", "minecraft:iron_ore", "a");
    }
}
