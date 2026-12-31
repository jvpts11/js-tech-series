/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NameRowTest {

    private static final float CELL = 42;
    private static final float WIDTH = 4 * CELL;
    private static final float GAP = 2;
    private static final float CLOSE = 0.01F;

    @Test
    void lay_leavesShortNamesUnderTheirIcons() {
        assertArrayEquals(new float[]{21, 63, 105, 147}, NameRow.lay(new float[]{20, 30, 24, 38}, CELL, WIDTH, GAP),
                CLOSE);
    }

    @Test
    void lay_movesNeighboursOfALongNameApart() {
        final float[] widths = {41, 27, 31, 47};
        apart(widths, NameRow.lay(widths, CELL, WIDTH, GAP));
    }

    @Test
    void lay_holdsARowOfLongNamesOnTheScreen() {
        final float[] widths = {44, 35, 40, 41};
        apart(widths, NameRow.lay(widths, CELL, WIDTH, GAP));
    }

    @Test
    void lay_takesTheRoomOnTheLeftWhenTheRightRunsOut() {
        final float[] widths = {20, 20, 46, 46};
        final float[] middles = NameRow.lay(widths, CELL, WIDTH, GAP);

        apart(widths, middles);
        assertTrue(middles[3] < 147, "the last name goes left of its icon's middle, off the edge");
    }

    @Test
    void lay_saysWhenTheNamesDoNotFit() {
        assertNull(NameRow.lay(new float[]{44, 44, 44, 44}, CELL, WIDTH, GAP));
    }

    @Test
    void lay_ofNoNamesIsEmpty() {
        assertArrayEquals(new float[0], NameRow.lay(new float[0], CELL, WIDTH, GAP));
    }

    /* The names keep the gap from one another and stay on the screen. */
    private static void apart(final float[] widths, final float[] middles) {
        assertNotNull(middles);
        float free = 1;
        for (int n = 0; n < widths.length; n++) {
            assertTrue(middles[n] - widths[n] / 2 >= free - CLOSE, "name " + n + " starts at " + (middles[n]
                    - widths[n] / 2) + ", clear of what ends at " + free);
            free = middles[n] + widths[n] / 2 + GAP;
        }
        assertTrue(free - GAP <= WIDTH - 1 + CLOSE, "the last ends on the screen, at " + (free - GAP));
    }
}
