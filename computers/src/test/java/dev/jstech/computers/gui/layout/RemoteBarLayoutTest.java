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

/** A remote session's connection bar: on the smallest glass and a wide one, nothing overlaps or leaves the bar. */
class RemoteBarLayoutTest {

    @Test
    void layout_onTheSmallestGlass_isClean() {
        final GuiLayout layout = RemoteBarLayout.layout(RemoteBarLayout.MIN_WIDTH);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the bar "
                + layout.outOfBounds());
    }

    @Test
    void layout_onAWideGlass_isCleanAndCentred() {
        final GuiLayout layout = RemoteBarLayout.layout(640);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the bar "
                + layout.outOfBounds());
        assertTrue(RemoteBarLayout.left(640) * 2 + RemoteBarLayout.width(640) == 640, "the bar stands in the middle");
    }
}
