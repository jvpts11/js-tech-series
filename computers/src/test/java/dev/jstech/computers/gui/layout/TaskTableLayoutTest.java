/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TaskTableLayoutTest {

    private static final int[] WIDTHS = {90, 35, 48, 48, 44, 32};
    private static final List<Integer> KEEP = List.of(1, 2, 3, 5, 4);

    @Test
    void of_withRoomGivesTheNameWhatIsLeft() {
        final TaskTableLayout at = TaskTableLayout.of(360, WIDTHS, KEEP);

        assertEquals(360 - 207, at.w()[0]);
        for (int i = 1; i < WIDTHS.length; i++) {
            assertEquals(WIDTHS[i], at.w()[i]);
        }
        assertEquals(360, at.x()[5] + at.w()[5]);
    }

    @Test
    void of_neverLaysOneColumnOverAnother() {
        for (int width = 90; width < 420; width++) {
            final TaskTableLayout at = TaskTableLayout.of(width, WIDTHS, KEEP);
            int end = 0;
            for (int i = 0; i < WIDTHS.length; i++) {
                if (!at.shows(i)) {
                    continue;
                }
                assertTrue(at.x()[i] >= end, "column " + i + " starts over the one before it at " + width);
                end = at.x()[i] + at.w()[i];
            }
            assertTrue(end <= width, "the table runs out at " + width);
            assertTrue(at.w()[0] >= WIDTHS[0], "the name is squeezed at " + width);
        }
    }

    @Test
    void of_leavesOutTheLeastNeededFirst() {
        final TaskTableLayout at = TaskTableLayout.of(90 + 35 + 48 + 48 + 32 + 10, WIDTHS, KEEP);

        assertFalse(at.shows(4));
        assertTrue(at.shows(1) && at.shows(2) && at.shows(3) && at.shows(5));
    }

    @Test
    void borderAt_findsTheColumnAHandDrags() {
        final TaskTableLayout at = TaskTableLayout.of(360, WIDTHS, KEEP);

        assertEquals(2, at.borderAt(at.x()[2] + 1));
        assertEquals(-1, at.borderAt(20));
        assertEquals(1, at.columnAt(at.x()[1] + 5));
    }
}
