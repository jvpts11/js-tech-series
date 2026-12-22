/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

/** TeamPeeker's windows: nothing overlaps and nothing leaves its window. */
class TeamPeekerLayoutTest {

    @Test
    void layout_isClean() {
        assertClean(TeamPeekerLayout.layout());
    }

    @Test
    void dialogLayout_isClean() {
        assertClean(TeamPeekerLayout.dialogLayout());
    }

    @Test
    void licenceLayout_isClean() {
        assertClean(TeamPeekerLayout.licenceLayout());
    }

    @Test
    void filesLayout_isClean() {
        assertClean(TeamPeekerLayout.filesLayout());
    }

    @Test
    void filesLayout_showsSomeFilesInEachList() {
        assertTrue(TeamPeekerLayout.listRows(TeamPeekerLayout.FILES_H) >= 8);
    }

    @Test
    void layout_theNoteEndsAboveTheStatusBar() {
        assertTrue(TeamPeekerLayout.NOTE_Y + TeamPeekerLayout.NOTE_LINES * TeamPeekerLayout.LINE
                <= TeamPeekerLayout.HEIGHT - TeamPeekerLayout.STATUS_H);
    }

    private static void assertClean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }
}
