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

/** KRDC: nothing overlaps and nothing leaves the window, at its own size and its smallest. */
class KrdcLayoutTest {

    @Test
    void layout_isCleanAtItsOwnSize() {
        assertClean(KrdcLayout.layout(KrdcLayout.WIDTH, KrdcLayout.HEIGHT));
    }

    @Test
    void layout_isCleanAtItsSmallest() {
        assertClean(KrdcLayout.layout(KrdcLayout.MIN_WIDTH, KrdcLayout.MIN_HEIGHT));
    }

    @Test
    void layout_theToolbarFitsTheSmallestWindow() {
        final int last = KrdcLayout.TOOLS - 1;
        assertTrue(KrdcLayout.toolX(last) + KrdcLayout.toolW(last) <= KrdcLayout.MIN_WIDTH - KrdcLayout.PAD);
    }

    private static void assertClean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }
}
