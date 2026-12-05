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

class LogisticsUplinkLayoutTest {

    @Test
    void layout_isCleanOnEveryTab() {
        for (int tab = 0; tab < LogisticsUplinkLayout.TAB_W.length; tab++) {
            final GuiLayout layout = LogisticsUplinkLayout.layout(tab);
            assertTrue(layout.isClean(), tab + ": " + layout.overlaps() + " " + layout.outOfBounds());
        }
    }

    @Test
    void joins_fitTheirLineWithTheirArrowsBetween() {
        final int last = LogisticsUplinkLayout.nodeX(LogisticsUplinkLayout.NODES - 1) + LogisticsUplinkLayout.NODE_W;
        assertTrue(last < LogisticsUplinkLayout.RIGHT);
        assertTrue(LogisticsUplinkLayout.NODE_Y + LogisticsUplinkLayout.NODE_H
                < LogisticsUplinkLayout.FLOW_Y + LogisticsUplinkLayout.FLOW_H);
    }

    @Test
    void gridCellAt_countsCellsRowByRowAndNothingPastTheGrid() {
        assertEquals(0, LogisticsUplinkLayout.gridCellAt(LogisticsUplinkLayout.LABEL_X + 1,
                LogisticsUplinkLayout.GRID_Y + 1));
        assertEquals(LogisticsUplinkLayout.GRID_COLUMNS + 1, LogisticsUplinkLayout.gridCellAt(
                LogisticsUplinkLayout.LABEL_X + LogisticsUplinkLayout.CELL_PITCH + 1,
                LogisticsUplinkLayout.GRID_Y + LogisticsUplinkLayout.CELL_PITCH + 1));
        assertEquals(-1, LogisticsUplinkLayout.gridCellAt(LogisticsUplinkLayout.LABEL_X + 1,
                LogisticsUplinkLayout.GRID_Y + LogisticsUplinkLayout.GRID_ROWS * LogisticsUplinkLayout.CELL_PITCH));
        assertEquals(-1, LogisticsUplinkLayout.gridCellAt(LogisticsUplinkLayout.LABEL_X - 1,
                LogisticsUplinkLayout.GRID_Y + 1));
    }
}
