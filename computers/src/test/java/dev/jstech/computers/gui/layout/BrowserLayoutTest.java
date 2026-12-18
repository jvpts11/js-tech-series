/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class BrowserLayoutTest {

    @Test
    void of_leavesEveryLooksPartsApartAndInsideTheWindow() {
        for (final BrowserLayout.Look look : BrowserLayout.Look.values()) {
            final BrowserLayout.Parts parts = BrowserLayout.of(look, 512, 320, BrowserLayoutTest::sixAChar);
            final GuiLayout checked = BrowserLayout.check(parts, 512, 320);
            assertTrue(checked.isClean(), look + ": " + checked.overlaps() + " " + checked.outOfBounds());
        }
    }

    @Test
    void of_keepsThePageBelowTheBarsAndAboveTheStatusLine() {
        final BrowserLayout.Parts parts = BrowserLayout.of(BrowserLayout.Look.NETSCOPE, 512, 320,
                BrowserLayoutTest::sixAChar);
        assertTrue(parts.page().y() >= parts.address().y() + parts.address().height());
        assertTrue(parts.status() != null && parts.page().y() + parts.page().height() <= parts.status().y());
    }

    @Test
    void buttonAt_findsTheButtonUnderThePoint() {
        final BrowserLayout.Parts parts = BrowserLayout.of(BrowserLayout.Look.CHROMO, 512, 320,
                BrowserLayoutTest::sixAChar);
        final BrowserLayout.Box back = parts.buttons().get(BrowserLayout.Button.BACK);
        assertEquals(BrowserLayout.Button.BACK, parts.buttonAt(back.x() + 1, back.y() + 1));
        assertEquals(BrowserLayout.Button.CLOSE, parts.buttonAt(511, 1));
        assertNull(parts.buttonAt(parts.page().x() + 5, parts.page().y() + 5));
    }

    private static int sixAChar(final String words) {
        return words.length() * 6;
    }
}
