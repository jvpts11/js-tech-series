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

/** The viewers' question and the VNC viewer's F8 menu: nothing overlaps and nothing leaves its box. */
class RemotePromptLayoutTest {

    @Test
    void promptLayout_isCleanAtItsOwnSizeAndItsSmallest() {
        assertClean(RemotePromptLayout.promptLayout(RemotePromptLayout.WIDTH, RemotePromptLayout.HEIGHT));
        assertClean(RemotePromptLayout.promptLayout(RemotePromptLayout.MIN_WIDTH, RemotePromptLayout.MIN_HEIGHT));
    }

    @Test
    void menuLayout_isClean() {
        assertClean(RemotePromptLayout.menuLayout());
    }

    @Test
    void menuLayout_theLongestItemFitsItsRow() {
        assertTrue(RemotePromptLayout.menuChars() * 6 + 8
                <= RemotePromptLayout.MENU_W - 2 * RemotePromptLayout.MENU_PAD);
    }

    private static void assertClean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the box "
                + layout.outOfBounds());
    }
}
