/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.hardware.FloorServer;
import dev.jstech.computers.hardware.FloorServers;
import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class FloorServerLayoutTest {

    @Test
    void layout_isCleanForEveryFloorServer() {
        for (final FloorServer model : FloorServers.ALL) {
            final GuiLayout l = FloorServerLayout.layout(model.trayRows(), model.trayColumns());
            assertTrue(l.isClean(), () -> model.model() + ": overlaps " + l.overlaps() + ", out of bounds "
                    + l.outOfBounds());
            assertTrue(l.zeroSizedSolids().isEmpty(), () -> model.model() + ": zero-sized " + l.zeroSizedSolids());
        }
    }

    @Test
    void layout_isCleanForTheLargestFront() {
        final GuiLayout l = FloorServerLayout.layout(FloorServerLayout.MOST_ROWS, FloorServerLayout.MOST_COLUMNS);
        assertTrue(l.isClean(), () -> "overlaps " + l.overlaps() + ", out of bounds " + l.outOfBounds());
    }

    @Test
    void bays_standOnTheFront() {
        for (final FloorServer model : FloorServers.ALL) {
            assertTrue(model.trayRows() <= FloorServerLayout.MOST_ROWS
                    && model.trayColumns() <= FloorServerLayout.MOST_COLUMNS,
                    model.model() + " has room for its trays");
            final GuiLayout l = FloorServerLayout.layout(model.trayRows(), model.trayColumns());
            final GuiLayout.Box front = l.boxAt("front");
            for (int i = 0; i < model.drives(); i++) {
                final GuiLayout.SlotPosition bay = l.slotAt(FloorServerLayout.bay(i));
                final int x = bay.x();
                final int y = bay.y();
                assertTrue(x >= front.x() && y >= front.y() && x + GuiLayout.SLOT_SIZE <= front.x() + front.width()
                        && y + GuiLayout.SLOT_SIZE <= front.y() + front.height(),
                        model.model() + " bay " + i + " stands on its front");
            }
        }
    }

    @Test
    void buttons_standAboveTheInventory() {
        for (int rows = 1; rows <= FloorServerLayout.MOST_ROWS; rows++) {
            assertTrue(FloorServerLayout.buttonsY(rows) + FloorServerLayout.BUTTON_H <= FloorServerLayout.INVENTORY_Y,
                    rows + " rows leave room for the buttons");
        }
    }
}
