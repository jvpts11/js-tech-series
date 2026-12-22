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

/** Linux Mint's Software Sources: nothing overlaps and nothing leaves the window. */
class SoftwareSourcesLayoutTest {

    @Test
    void layout_isClean() {
        final GuiLayout layout = SoftwareSourcesLayout.layout();
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }

    @Test
    void layout_theChecksEndAboveTheButton() {
        assertTrue(SoftwareSourcesLayout.CHECK_Y + 2 * SoftwareSourcesLayout.CHECK
                <= SoftwareSourcesLayout.buttonY(SoftwareSourcesLayout.HEIGHT));
    }
}
