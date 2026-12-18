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

class FramesServicesLayoutTest {

    @Test
    void layout_isCleanAtTheDefaultSize() {
        final GuiLayout layout = FramesServicesLayout.layout(FramesServicesLayout.DEFAULT_W,
                FramesServicesLayout.DEFAULT_H);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void layout_isCleanAtTheSmallestWindow() {
        final GuiLayout layout = FramesServicesLayout.layout(FramesServicesLayout.MIN_W, FramesServicesLayout.MIN_H);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void dialog_isClean() {
        final GuiLayout layout = FramesServicesLayout.dialog();

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }
}
