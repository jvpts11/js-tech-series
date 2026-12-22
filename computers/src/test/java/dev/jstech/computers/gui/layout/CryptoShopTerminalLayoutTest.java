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

class CryptoShopTerminalLayoutTest {

    @Test
    void layout_isClean() {
        final GuiLayout layout = CryptoShopTerminalLayout.layout();

        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + " out " + layout.outOfBounds());
    }

    @Test
    void layout_putsTheTrayBesideTheStick() {
        final GuiLayout layout = CryptoShopTerminalLayout.layout();

        assertEquals(CryptoShopTerminalLayout.SLOT_Y, layout.slotAt("tray_2").y());
        assertTrue(layout.slotAt("tray_2").x() + 18 < layout.slotAt("stick").x());
    }
}
