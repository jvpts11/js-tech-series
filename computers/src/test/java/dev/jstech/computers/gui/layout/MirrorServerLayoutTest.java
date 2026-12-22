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

/**
 * The Mirror Server program: with every repository listed and one open, nothing overlaps or leaves the window, at the
 * height it asks for and at the least it is read at.
 */
class MirrorServerLayoutTest {

    private static final int[] HEIGHTS = {MirrorServerLayout.HEIGHT, 260, MirrorServerLayout.LOW};

    @Test
    void layout_withEveryRepositoryAndOneOpen_isCleanAtEveryHeight() {
        for (final int height : HEIGHTS) {
            assertClean(MirrorServerLayout.layout(height, 14, true), height);
        }
    }

    @Test
    void layout_withEveryRepositoryClosed_isCleanAtEveryHeight() {
        for (final int height : HEIGHTS) {
            assertClean(MirrorServerLayout.layout(height, 14, false), height);
        }
    }

    @Test
    void rowsThatFit_leavesRoomForOneOpenRepository() {
        assertTrue(MirrorServerLayout.rowsThatFit(MirrorServerLayout.HEIGHT, true) >= 3,
                "an open repository still shows some others");
    }

    private static void assertClean(final GuiLayout layout, final int height) {
        assertTrue(layout.isClean(), () -> "at " + height + ": overlaps " + layout.overlaps()
                + ", out of the window " + layout.outOfBounds());
    }
}
