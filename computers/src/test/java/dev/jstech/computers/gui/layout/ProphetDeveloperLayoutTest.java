/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ProphetDeveloperLayoutTest {

    @Test
    void layout_isCleanAtEverySize() {
        assertTrue(ProphetDeveloperLayout.layout().isClean(),
                () -> ProphetDeveloperLayout.layout().overlaps().toString());
        assertTrue(ProphetDeveloperLayout.layout(ProphetDeveloperLayout.MIN_W, ProphetDeveloperLayout.MIN_H).isClean());
        assertTrue(ProphetDeveloperLayout.layout(640, 400).isClean());
    }

    @Test
    void worksheet_isCleanAtEverySize() {
        assertTrue(ProphetDeveloperLayout.worksheet(ProphetDeveloperLayout.DEFAULT_W, ProphetDeveloperLayout.DEFAULT_H)
                .isClean(), () -> ProphetDeveloperLayout.worksheet(400, 236).overlaps().toString());
        assertTrue(ProphetDeveloperLayout.worksheet(ProphetDeveloperLayout.MIN_W, ProphetDeveloperLayout.MIN_H)
                .isClean(), () -> ProphetDeveloperLayout.worksheet(320, 190).overlaps().toString());
    }

    @Test
    void guard_isCleanAtEverySize() {
        assertTrue(ProphetDeveloperLayout.guard(ProphetDeveloperLayout.DEFAULT_W, ProphetDeveloperLayout.DEFAULT_H)
                .isClean(), () -> ProphetDeveloperLayout.guard(400, 236).overlaps().toString());
        assertTrue(ProphetDeveloperLayout.guard(ProphetDeveloperLayout.MIN_W, ProphetDeveloperLayout.MIN_H)
                .isClean(), () -> ProphetDeveloperLayout.guard(320, 190).overlaps().toString());
    }

    @Test
    void vector_isCleanAtEverySize() {
        assertTrue(ProphetDeveloperLayout.vector(ProphetDeveloperLayout.DEFAULT_W, ProphetDeveloperLayout.DEFAULT_H)
                .isClean(), () -> ProphetDeveloperLayout.vector(400, 236).overlaps().toString());
        assertTrue(ProphetDeveloperLayout.vector(ProphetDeveloperLayout.MIN_W, ProphetDeveloperLayout.MIN_H)
                .isClean(), () -> ProphetDeveloperLayout.vector(320, 190).overlaps().toString());
    }

    @Test
    void vector_notesEndAboveTheStatusBar() {
        final int notesEnd = ProphetDeveloperLayout.vectorNotesY()
                + ProphetDeveloperLayout.VECTOR_NOTES * ProphetDeveloperLayout.LINE_H;
        assertTrue(notesEnd <= ProphetDeveloperLayout.statusY(ProphetDeveloperLayout.MIN_H), () -> "notes end at "
                + notesEnd);
    }

    @Test
    void buttons_standInARowWithTheirGap() {
        assertArrayEquals(new int[] {10, 10 + 28 + ProphetDeveloperLayout.BUTTON_GAP},
                ProphetDeveloperLayout.buttons(10, ProphetDeveloperLayout.WORKSHEET_BUTTONS));
    }

    @Test
    void worksheetButtons_fitTheirLabels() {
        // "Explain Plan" at the small font is about 60 pixels: its button keeps a margin around it.
        assertTrue(ProphetDeveloperLayout.WORKSHEET_BUTTONS[1] >= 64);
    }

    @Test
    void columns_shareTheTablesWidth() {
        final int[] at = ProphetDeveloperLayout.columns(0, 200, ProphetDeveloperLayout.PLAN_COLUMNS);
        assertEquals(0, at[0]);
        assertEquals(74, at[1]);
        assertEquals(110, at[2]);
        assertEquals(138, at[3]);
    }

    @Test
    void fitted_givesEachColumnWhatItWantsAndSharesWhatIsOver() {
        assertArrayEquals(new int[] {5, 5 + 60 + 20, 5 + 60 + 20 + 40 + 20},
                ProphetDeveloperLayout.fitted(5, 180, new int[] {60, 40, 20}));
    }

    @Test
    void fitted_keepsTheNarrowWholeWhenTheWideDoNotFit() {
        // 200 wide: 30 and 20 as they want, the two wide ones 75 each.
        assertArrayEquals(new int[] {0, 75, 105, 125},
                ProphetDeveloperLayout.fitted(0, 200, new int[] {300, 30, 20, 160}));
    }

    @Test
    void columnShares_addUpToTheWholeTable() {
        assertEquals(100, sum(ProphetDeveloperLayout.CATALOGUE_COLUMNS));
        assertEquals(100, sum(ProphetDeveloperLayout.PLAN_COLUMNS));
    }

    @Test
    void rowsFitting_keepsAtLeastOneRow() {
        assertEquals(1, ProphetDeveloperLayout.rowsFitting(5, ProphetDeveloperLayout.ROW_H));
        assertEquals(4, ProphetDeveloperLayout.rowsFitting(ProphetDeveloperLayout.COLUMNS_H + 45,
                ProphetDeveloperLayout.ROW_H));
    }

    private static int sum(final int[] values) {
        int total = 0;
        for (final int value : values) {
            total += value;
        }
        return total;
    }
}
