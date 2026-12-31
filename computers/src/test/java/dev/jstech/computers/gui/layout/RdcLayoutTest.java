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

/** Remote Desktop Connection: nothing overlaps or leaves the window, on its page and on each tab of its options. */
class RdcLayoutTest {

    @Test
    void layout_isClean() {
        assertClean(RdcLayout.layout());
    }

    @Test
    void optionsLayout_isCleanOnEveryTab() {
        for (int tab = 0; tab < RdcLayout.TABS - 1; tab++) {
            assertClean(RdcLayout.optionsLayout(tab));
        }
    }

    @Test
    void optionsLayout_theTabsFitTheWindow() {
        final int last = RdcLayout.TABS - 1;
        assertTrue(RdcLayout.tabX(last) + RdcLayout.tabW(last) <= RdcLayout.WIDTH - RdcLayout.PAD);
    }

    @Test
    void optionsLayout_localResourcesEndsAboveTheButtons() {
        assertTrue(RdcLayout.statusY(RdcLayout.RESOURCES_EXPERIENCE_Y) + 10
                <= RdcLayout.buttonY(RdcLayout.HEIGHT));
    }

    @Test
    void dialogLayout_isClean() {
        assertClean(RdcLayout.dialogLayout());
    }

    @Test
    void dialogLayout_theReasonEndsAboveOk() {
        assertTrue(RdcLayout.BODY_Y + RdcLayout.BODY_LINES * RdcLayout.BODY_LINE <= RdcLayout.OK_Y);
    }

    @Test
    void layout_theNoteEndsAboveTheButtons() {
        // On a Legacy monitor's glass too, where the window is shorter than it opens elsewhere.
        for (int height = 160; height <= 400; height++) {
            assertTrue(RdcLayout.noteY(height) + RdcLayout.NOTE_LINES * RdcLayout.NOTE_LINE
                    <= RdcLayout.buttonY(height), "the note runs into the buttons " + height + " tall");
        }
    }

    private static void assertClean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }
}
