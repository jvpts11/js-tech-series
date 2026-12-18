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

/** GNOME's Connections: its list and its session, clean at its own size and its smallest. */
class ConnectionsLayoutTest {

    @Test
    void listLayout_isCleanAtItsOwnSizeAndItsSmallest() {
        assertClean(ConnectionsLayout.listLayout(ConnectionsLayout.WIDTH, ConnectionsLayout.HEIGHT));
        assertClean(ConnectionsLayout.listLayout(ConnectionsLayout.MIN_WIDTH, ConnectionsLayout.MIN_HEIGHT));
    }

    @Test
    void sessionLayout_isCleanAtItsOwnSizeAndItsSmallest() {
        assertClean(ConnectionsLayout.sessionLayout(ConnectionsLayout.WIDTH, ConnectionsLayout.HEIGHT));
        assertClean(ConnectionsLayout.sessionLayout(ConnectionsLayout.MIN_WIDTH, ConnectionsLayout.MIN_HEIGHT));
    }

    @Test
    void rows_showSomeComputersInTheSmallestWindow() {
        assertTrue(ConnectionsLayout.rows(ConnectionsLayout.MIN_HEIGHT) >= 5);
    }

    private static void assertClean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of the window "
                + layout.outOfBounds());
    }
}
