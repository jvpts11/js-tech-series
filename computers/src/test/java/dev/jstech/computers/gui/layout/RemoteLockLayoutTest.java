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

/** The remote session's lock screen: nothing overlaps and nothing leaves the desktop, from the smallest one up. */
class RemoteLockLayoutTest {

    @Test
    void layout_isCleanOnTheSmallestDesktop() {
        assertClean(RemoteLockLayout.layout(RemoteLockLayout.MIN_WIDTH, RemoteLockLayout.MIN_HEIGHT));
    }

    @Test
    void layout_isCleanOnALargeDesktop() {
        assertClean(RemoteLockLayout.layout(960, 540));
    }

    @Test
    void layout_signInSitsUnderTheNote() {
        assertTrue(RemoteLockLayout.NOTE_Y + RemoteLockLayout.LINE <= RemoteLockLayout.BUTTON_Y);
    }

    private static void assertClean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the desktop "
                + layout.outOfBounds());
    }
}
