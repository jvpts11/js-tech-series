/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RescueLayoutTest {

    @Test
    void bootLayout_isClean() {
        assertTrue(RescueLayout.bootLayout().isClean(), RescueLayout.bootLayout().overlaps().toString()
                + RescueLayout.bootLayout().outOfBounds());
    }

    @Test
    void toolsLayout_isClean() {
        assertTrue(RescueLayout.toolsLayout().isClean(), RescueLayout.toolsLayout().overlaps().toString()
                + RescueLayout.toolsLayout().outOfBounds());
    }

    @Test
    void menuRowY_fitsSixChoicesInTheMenu() {
        assertTrue(RescueLayout.menuRowY(RescueLayout.MENU_ROWS - 1) + RescueLayout.MENU_ROW
                <= RescueLayout.MENU_Y + RescueLayout.MENU_H);
    }

    @Test
    void toolY_fitsNineToolsAboveTheButtons() {
        assertTrue(RescueLayout.toolY(RescueLayout.TOOLS - 1) + RescueLayout.TOOL_ROW <= RescueLayout.BUTTON_Y);
    }

    @Test
    void saidLine_sitsAboveTheKeyBar() {
        assertTrue(RescueLayout.SAID_Y + 8 <= RescueLayout.KEYBAR_Y);
    }
}
