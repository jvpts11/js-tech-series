/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class StationMonitorLayoutTest {

    @Test
    void layout_isCleanAtItsLargest() {
        final GuiLayout layout = StationMonitorLayout.layout();
        assertTrue(layout.isClean(), layout.overlaps() + " " + layout.outOfBounds());
    }

    @Test
    void board_holdsATrainsLineOfNameDestinationAndTime() {
        assertTrue(StationMonitorLayout.BOARD_CHARS >= 12 + 1 + 10 + 1 + 5);
    }

    @Test
    void onLever_andOnEdit_coverTheirControlsAlone() {
        assertTrue(StationMonitorLayout.onLever(StationMonitorLayout.HOLD_X, StationMonitorLayout.HOLD_X + 1,
                StationMonitorLayout.LEVER_Y + 10));
        assertFalse(StationMonitorLayout.onLever(StationMonitorLayout.HOLD_X, StationMonitorLayout.SEND_X + 1,
                StationMonitorLayout.LEVER_Y + 10));
        assertTrue(StationMonitorLayout.onEdit(StationMonitorLayout.EDIT_X + 1, StationMonitorLayout.EDIT_Y + 1));
        assertFalse(StationMonitorLayout.onEdit(StationMonitorLayout.EDIT_X - 1, StationMonitorLayout.EDIT_Y + 1));
    }
}
