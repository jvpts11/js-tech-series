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

/** A UPS's window: nothing over anything else, and its lines inside their panel. */
class UpsLayoutTest {

    @Test
    void layout_isClean() {
        final GuiLayout layout = UpsLayout.layout();
        assertTrue(layout.isClean(), layout.overlaps() + " " + layout.outOfBounds());
    }

    @Test
    void loads_fitTheirPanel() {
        assertTrue(UpsLayout.LOADS_TOP + UpsLayout.LOAD_LINES * UpsLayout.LOAD_PITCH <= UpsLayout.LOADS_H);
    }

    @Test
    void battery_holdsItsCellAndItsPercent() {
        assertTrue(UpsLayout.CELL_Y + UpsLayout.CELL_H < UpsLayout.PERCENT_Y);
        assertTrue(UpsLayout.PERCENT_Y + GuiLayout.LINE_HEIGHT <= UpsLayout.BATTERY_H);
        assertTrue((UpsLayout.CELL_H - 2) % UpsLayout.BARS == 0, "every bar as tall as the others");
    }
}
