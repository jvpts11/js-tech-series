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

import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class BorderLinkLayoutTest {

    @Test
    void layout_isCleanWithTheStatusBarAndWithout() {
        for (final boolean statusBar : new boolean[] {false, true}) {
            final GuiLayout layout = BorderLinkLayout.layout(statusBar);
            assertTrue(layout.isClean(), statusBar + ": " + layout.overlaps() + " " + layout.outOfBounds());
        }
    }

    @Test
    void layout_isCleanWithAnInterdimensionalPortPicked() {
        for (final boolean statusBar : new boolean[] {false, true}) {
            final GuiLayout layout = BorderLinkLayout.layout(statusBar, true);
            assertTrue(layout.isClean(), statusBar + ": " + layout.overlaps() + " " + layout.outOfBounds());
        }
    }

    @Test
    void height_growsByTheLinkRowsForAnInterdimensionalPort() {
        assertEquals(BorderLinkLayout.height(false) + BorderLinkLayout.ICI_EXTRA, BorderLinkLayout.height(false, true));
        assertEquals(BorderLinkLayout.ICI_EXTRA, BorderLinkLayout.shift(true));
        assertEquals(0, BorderLinkLayout.shift(false));
        assertTrue(BorderLinkLayout.ICI_SECOND_Y + 11 <= BorderLinkLayout.RIGHTS_Y + BorderLinkLayout.shift(true));
    }

    @Test
    void layout_hasACheckboxForEveryRight() {
        assertEquals(WanRight.values().length, BorderLinkLayout.RIGHTS);
        assertTrue(BorderLinkLayout.RIGHTS <= BorderLinkLayout.CHECK_Y.length * BorderLinkLayout.CHECK_X.length);
    }

    @Test
    void layout_keepsTheButtonsClearOfTheSwitches() {
        assertTrue(BorderLinkLayout.SWITCHES_Y + BorderLinkLayout.CHECK_H + 5 <= BorderLinkLayout.BUTTONS_Y);
        assertTrue(BorderLinkLayout.LIST_Y + BorderLinkLayout.LIST_H < BorderLinkLayout.DETAIL_Y);
    }
}
