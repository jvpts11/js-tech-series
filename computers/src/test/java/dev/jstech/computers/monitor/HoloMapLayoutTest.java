/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.monitor;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The hologram's map: a machine far away does not shrink the others, and no name is written over another. */
class HoloMapLayoutTest {

    @Test
    void drawnIn_keepsWhatIsNearAndShortensTheLongWay() {
        final double[] drawn = HoloMapLayout.drawnIn(new double[] {10.5, 12.5, 10.5, 67.5});

        assertEquals(0.0, drawn[0]);
        assertEquals(2.0, drawn[1]);
        assertEquals(drawn[0], drawn[2]);
        assertTrue(drawn[3] > drawn[1] + 3.0 && drawn[3] < drawn[1] + 8.0, "55 blocks away: " + drawn[3]);
    }

    @Test
    void drawnIn_keepsTheOrder() {
        final double[] drawn = HoloMapLayout.drawnIn(new double[] {-400, 3, 0, 900});
        assertTrue(drawn[0] < drawn[2] && drawn[2] < drawn[1] && drawn[1] < drawn[3]);
    }

    @Test
    void lifted_raisesANameThatWouldMeetAnother() {
        assertArrayEquals(new double[] {3, 3.5, 3, 4}, HoloMapLayout.lifted(new double[] {0, 1, 4, 0.5},
                new double[] {3, 3, 3, 3}, new double[] {2, 2, 2, 2}, 0.5, 4));
    }

    @Test
    void lifted_leavesOutANameThereIsNoRoomFor() {
        assertArrayEquals(new double[] {1, 2, Double.NaN}, HoloMapLayout.lifted(new double[] {0, 0, 0},
                new double[] {1, 1, 1}, new double[] {1, 1, 1}, 1.0, 2));
    }

    @Test
    void lifted_letsNamesOfDifferentHeightsBe() {
        assertArrayEquals(new double[] {6, 1}, HoloMapLayout.lifted(new double[] {0, 0}, new double[] {6, 1},
                new double[] {3, 3}, 0.5, 3));
    }
}
