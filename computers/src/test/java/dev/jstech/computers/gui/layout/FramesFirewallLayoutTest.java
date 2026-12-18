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

class FramesFirewallLayoutTest {

    @Test
    void layout_isCleanAtTheDefaultSizeWithARulePicked() {
        final GuiLayout layout = FramesFirewallLayout.layout(FramesFirewallLayout.DEFAULT_W,
                FramesFirewallLayout.DEFAULT_H, true);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void layout_isCleanAtTheSmallestWindow() {
        final GuiLayout layout = FramesFirewallLayout.layout(FramesFirewallLayout.MIN_W, FramesFirewallLayout.MIN_H,
                true);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void dialog_isClean() {
        final GuiLayout layout = FramesFirewallLayout.dialog();

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }
}
