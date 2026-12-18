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

class RenameComputerLayoutTest {

    @Test
    void layout_isCleanWithEveryLineShown() {
        final GuiLayout layout = RenameComputerLayout.layout();

        assertTrue(layout.isClean(), "overlaps " + layout.overlaps() + ", out of bounds " + layout.outOfBounds());
    }

    @Test
    void buttonsY_leavesTheLastLineAbove() {
        assertTrue(RenameComputerLayout.buttonsY() >= RenameComputerLayout.DNS_NOTE_Y + RenameComputerLayout.LINE_H,
                "the buttons stand under the line about the DNS");
    }
}
