/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class RotationalScannerLayoutTest {

    @Test
    void layout_isCleanAtItsLargest() {
        final GuiLayout layout = RotationalScannerLayout.layout();
        assertTrue(layout.isClean(), layout.overlaps() + " " + layout.outOfBounds());
    }

    @Test
    void layout_keepsTheScopeOnItsPlateLeftOfTheSeam() {
        assertTrue(RotationalScannerLayout.SCOPE_X + RotationalScannerLayout.SCOPE_R
                < RotationalScannerLayout.FACE_X + 112);
        assertTrue(RotationalScannerLayout.SCOPE_ROOM < RotationalScannerLayout.SCOPE_R);
    }

    @Test
    void onButton_andOnScope_coverTheirPartsAlone() {
        assertTrue(RotationalScannerLayout.onButton(RotationalScannerLayout.PREV_X, RotationalScannerLayout.PREV_X,
                RotationalScannerLayout.PICK_Y));
        assertFalse(RotationalScannerLayout.onButton(RotationalScannerLayout.PREV_X, RotationalScannerLayout.NEXT_X,
                RotationalScannerLayout.PICK_Y));
        assertTrue(RotationalScannerLayout.onScope(RotationalScannerLayout.SCOPE_X,
                RotationalScannerLayout.SCOPE_Y));
        assertFalse(RotationalScannerLayout.onScope(RotationalScannerLayout.SCOPE_X + RotationalScannerLayout.SCOPE_R,
                RotationalScannerLayout.SCOPE_Y));
    }
}
