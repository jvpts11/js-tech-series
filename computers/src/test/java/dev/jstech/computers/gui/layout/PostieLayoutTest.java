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

/** Postie: nothing overlaps and nothing leaves the window, at its smallest and at a usual size. */
class PostieLayoutTest {

    @Test
    void layout_isCleanAtItsSmallest() {
        final GuiLayout layout = PostieLayout.layout(PostieLayout.MIN_WIDTH, PostieLayout.MIN_HEIGHT);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out " + layout.outOfBounds());
    }

    @Test
    void layout_isCleanAtAUsualSize() {
        final GuiLayout layout = PostieLayout.layout(480, 300);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out " + layout.outOfBounds());
    }
}
