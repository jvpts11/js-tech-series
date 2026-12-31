/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CascadeLayoutTest {

    private static final int SCREEN_W = 512;
    private static final int BOTTOM = 260;

    @Test
    void first_standsOnItsFootWithEveryRowInside() {
        final CascadeLayout.Panel panel = CascadeLayout.first(new boolean[] {false, true, false}, 100, 118, 240,
                SCREEN_W);

        assertEquals(240, panel.y() + panel.h());
        assertEquals(118, panel.x());
        assertEquals(3, panel.cells().size());
        assertEquals(CascadeLayout.ROW_H * 2 + CascadeLayout.RULE_H + 2 * CascadeLayout.PAD, panel.h());
        assertInside(panel);
    }

    @Test
    void first_runsOnIntoColumnsWhenItIsTallerThanTheDesktop() {
        final CascadeLayout.Panel panel = CascadeLayout.first(new boolean[60], 100, 118, 240, SCREEN_W);

        assertTrue(panel.y() >= 0, "its top is on the desktop: " + panel.y());
        // Eighteen rows stand over the foot, so sixty of them take four columns.
        assertEquals(4 * 100 + 2, panel.w());
        assertInside(panel);
    }

    @Test
    void beside_opensLevelWithItsRowAndNeverPastTheTaskbar() {
        final CascadeLayout.Panel from = CascadeLayout.first(new boolean[4], 100, 100, 240, SCREEN_W);
        final CascadeLayout.Panel near = CascadeLayout.beside(from, new boolean[2], 100, 60, SCREEN_W, BOTTOM);
        final CascadeLayout.Panel low = CascadeLayout.beside(from, new boolean[8], 100, 220, SCREEN_W, BOTTOM);

        assertEquals(60, near.cells().getFirst()[1]);
        assertTrue(near.x() >= from.x() + from.w() - 4, "to the right of the one it opened from");
        assertEquals(BOTTOM, low.y() + low.h());
        assertInside(near);
        assertInside(low);
    }

    @Test
    void beside_opensToTheLeftWithNoRoomToTheRight() {
        final CascadeLayout.Panel from = CascadeLayout.first(new boolean[4], 100, 400, 240, SCREEN_W);
        final CascadeLayout.Panel panel = CascadeLayout.beside(from, new boolean[3], 100, 200, SCREEN_W, BOTTOM);

        assertTrue(panel.x() + panel.w() <= from.x() + 4, "it stands left of the one it opened from");
        assertTrue(panel.x() >= 0, "and on the desktop");
    }

    @Test
    void itemAt_findsTheEntryUnderAPoint() {
        final CascadeLayout.Panel panel = CascadeLayout.first(new boolean[] {false, true, false}, 100, 118, 240,
                SCREEN_W);
        final int[] last = panel.cells().getLast();

        assertEquals(2, panel.itemAt(last[0] + 5, last[1] + 5));
        assertEquals(-1, panel.itemAt(panel.x() + 5, panel.y()));
    }

    private static void assertInside(final CascadeLayout.Panel panel) {
        for (final int[] cell : panel.cells()) {
            assertTrue(cell[0] >= panel.x() && cell[0] + cell[2] <= panel.x() + panel.w()
                    && cell[1] >= panel.y() && cell[1] + cell[3] <= panel.y() + panel.h(),
                    "an entry at " + cell[0] + ", " + cell[1] + " runs out of its panel");
        }
    }
}
