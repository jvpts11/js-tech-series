/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DialUpLayoutTest {

    /* Make New Connection and the most connections a computer keeps. */
    private static final int MOST_ICONS = 17;

    @Test
    void window_isCleanAtTheDefaultSizeWithEveryConnection() {
        assertClean(DialUpLayout.window(DialUpLayout.DEFAULT_W, DialUpLayout.DEFAULT_H, MOST_ICONS));
    }

    @Test
    void window_isCleanAtTheSmallestSizeWithMakeNewConnectionAlone() {
        assertClean(DialUpLayout.window(DialUpLayout.MIN_W, DialUpLayout.MIN_H, 1));
    }

    @Test
    void dialogs_areClean() {
        assertClean(DialUpLayout.connectTo());
        assertClean(DialUpLayout.connected());
        assertClean(DialUpLayout.server());
        assertClean(DialUpLayout.password());
    }

    @Test
    void iconAt_findsTheIconOfACellAndNoneBetweenOrPast() {
        final int[] second = DialUpLayout.cell(DialUpLayout.DEFAULT_W, 1);

        assertEquals(1, DialUpLayout.iconAt(DialUpLayout.DEFAULT_W, 3, second[0] + 4, second[1] + 4));
        assertEquals(-1, DialUpLayout.iconAt(DialUpLayout.DEFAULT_W, 1, second[0] + 4, second[1] + 4));
        assertEquals(-1, DialUpLayout.iconAt(DialUpLayout.DEFAULT_W, 3, 2, 2));
    }

    @Test
    void dialogs_fitInTheSmallestWindow() {
        for (final int[] size : new int[][] {{DialUpLayout.CONNECT_W, DialUpLayout.CONNECT_H},
            {DialUpLayout.SERVER_W, DialUpLayout.SERVER_H}, {DialUpLayout.CONNECTED_W, DialUpLayout.CONNECTED_H},
            {DialUpLayout.PASSWORD_W, DialUpLayout.PASSWORD_H}}) {
            assertTrue(size[0] <= DialUpLayout.MIN_W && size[1] <= DialUpLayout.MIN_H,
                    size[0] + "x" + size[1] + " fits in the smallest window");
        }
    }

    private static void assertClean(final GuiLayout layout) {
        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }
}
