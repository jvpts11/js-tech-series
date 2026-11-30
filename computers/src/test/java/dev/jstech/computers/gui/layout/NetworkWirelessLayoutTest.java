/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class NetworkWirelessLayoutTest {

    /* Apply at the width a longer translation takes, and the box that asks for the password with its words. */
    private static final int APPLY_W = 56;
    private static final int ASK_W = 130;
    /* The most access points the tab is sent. */
    private static final int MOST_POINTS = 64;

    @Test
    void layout_isCleanAtTheDefaultWidthWithEveryAccessPointItCanSend() {
        final GuiLayout layout = NetworkWirelessLayout.layout(NetworkServicesLayout.DEFAULT_CONTENT_W, MOST_POINTS,
                APPLY_W, ASK_W);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void layout_isCleanAtTheNarrowestWindow() {
        final GuiLayout layout = NetworkWirelessLayout.layout(NetworkServicesLayout.MIN_CONTENT_W, 3, APPLY_W, ASK_W);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void layout_isCleanWithNoAccessPoint() {
        final GuiLayout layout = NetworkWirelessLayout.layout(NetworkServicesLayout.DEFAULT_CONTENT_W, 0, APPLY_W,
                ASK_W);

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void fieldWidth_leavesRoomForShowAfterThePasswordAtTheNarrowestWindow() {
        final int width = NetworkServicesLayout.MIN_CONTENT_W;

        assertTrue(NetworkWirelessLayout.showX(width) + NetworkWirelessLayout.SHOW_ROOM - 8
                <= width - NetworkWirelessLayout.PAD, "Show fits inside the tab");
    }

    @Test
    void columnX_startsAtThePadAndRisesColumnByColumn() {
        final int width = NetworkServicesLayout.DEFAULT_CONTENT_W;

        assertEquals(NetworkWirelessLayout.PAD, NetworkWirelessLayout.columnX(width, 0));
        for (int column = 1; column < NetworkWirelessLayout.columns(); column++) {
            assertTrue(NetworkWirelessLayout.columnX(width, column) > NetworkWirelessLayout.columnX(width, column - 1),
                    "column " + column + " stands right of the one before it");
        }
    }

    @Test
    void height_growsARowAnAccessPoint() {
        assertEquals(NetworkWirelessLayout.ROW_H, NetworkWirelessLayout.height(5) - NetworkWirelessLayout.height(4));
        assertEquals(NetworkWirelessLayout.height(1), NetworkWirelessLayout.height(0));
    }
}
