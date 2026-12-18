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

/** The Mirror Server program: with every repository listed and one open, nothing overlaps or leaves the window. */
class MirrorServerLayoutTest {

    @Test
    void layout_withEveryRepositoryAndOneOpen_isClean() {
        final GuiLayout layout = MirrorServerLayout.layout(14, true);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }

    @Test
    void layout_withEveryRepositoryClosed_isClean() {
        final GuiLayout layout = MirrorServerLayout.layout(14, false);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }

    @Test
    void rowsThatFit_leavesRoomForOneOpenRepository() {
        assertTrue(MirrorServerLayout.rowsThatFit(true) >= 3, "an open repository still shows some others");
    }
}
