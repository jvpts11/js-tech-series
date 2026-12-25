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

class CachyHelloLayoutTest {

    @Test
    void layout_keepsEveryPartClearOfTheOthers() {
        final GuiLayout layout = CachyHelloLayout.layout();
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out " + layout.outOfBounds());
    }

    @Test
    void sunk_putsTheFootAtTheFootOfATallerWindow() {
        assertEquals(0, CachyHelloLayout.sunk(CachyHelloLayout.CONTENT_H));
        assertEquals(0, CachyHelloLayout.sunk(CachyHelloLayout.CONTENT_H - 30));
        assertEquals(40, CachyHelloLayout.sunk(CachyHelloLayout.CONTENT_H + 40));
    }
}
