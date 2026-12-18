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

class ProcessTableLayoutTest {

    @Test
    void grouped_showsEveryColumnWhenThePageIsWide() {
        final int[] col = ProcessTableLayout.grouped(420);

        for (int i = 0; i < col.length; i++) {
            assertTrue(col[i] >= 0, "column " + i + " shown");
        }
        assertEquals(420 - ProcessTableLayout.RIGHT_W, col[ProcessTableLayout.STATUS]);
    }

    @Test
    void grouped_keepsTheNameReadableOnANarrowPage() {
        final int width = 220;
        final int[] col = ProcessTableLayout.grouped(width);

        assertTrue(ProcessTableLayout.next(col, ProcessTableLayout.NAME, width) - col[ProcessTableLayout.NAME]
                >= ProcessTableLayout.NAME_MIN, "the name keeps its least width");
        assertTrue(col[ProcessTableLayout.CPU] >= 0 && col[ProcessTableLayout.MEMORY] >= 0,
                "CPU and memory always stay");
        assertTrue(col[ProcessTableLayout.POWER] < 0, "power usage goes first");
    }

    @Test
    void grouped_columnsStandInOrderInsideThePage() {
        for (int width = 120; width <= 480; width += 20) {
            final int[] col = ProcessTableLayout.grouped(width);
            int at = col[ProcessTableLayout.NAME];
            for (int i = 1; i < col.length; i++) {
                if (col[i] >= 0) {
                    assertTrue(col[i] > at && col[i] < width, "column " + i + " in order at width " + width);
                    at = col[i];
                }
            }
        }
    }
}
