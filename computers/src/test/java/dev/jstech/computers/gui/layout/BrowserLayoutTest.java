/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class BrowserLayoutTest {

    private static final int WIDE = 512;
    private static final int TALL = 300;

    @Test
    void of_leavesEveryLooksPartsApartAndInsideTheWindow() {
        for (final BrowserLayout.Look look : BrowserLayout.Look.values()) {
            for (final int open : look.tabbed() ? new int[] {1, 2, 5, 16} : new int[] {1}) {
                final GuiLayout checked = BrowserLayout.check(of(look, WIDE, open), look, WIDE, TALL);
                assertTrue(checked.isClean(), look + " with " + open + ": " + checked.overlaps() + " "
                        + checked.outOfBounds());
            }
        }
    }

    @Test
    void of_leavesTheNewerLooksPartsApartAtTheLeastWidth() {
        for (final BrowserLayout.Look look : BrowserLayout.Look.values()) {
            if (look.titleRoom() > 0) {
                final GuiLayout checked = BrowserLayout.check(of(look, 260, 3), look, 260, TALL);
                assertTrue(checked.isClean(), look + ": " + checked.overlaps() + " " + checked.outOfBounds());
            }
        }
    }

    @Test
    void of_keepsThePageBelowTheBarsAndAboveTheStatusLine() {
        final BrowserLayout.Parts parts = of(BrowserLayout.Look.NETSCOPE, WIDE, 1);
        assertTrue(parts.page().y() >= parts.address().y() + parts.address().height());
        assertTrue(parts.status() != null && parts.page().y() + parts.page().height() <= parts.status().y());
    }

    @Test
    void of_givesATabForEachOpenAndAWayToAnother() {
        final BrowserLayout.Parts parts = of(BrowserLayout.Look.LEDGE, WIDE, 3);
        assertEquals(3, parts.tabs().size());
        assertNotNull(parts.another());
        assertEquals(1, parts.tabAt(parts.tabs().get(1).box().x() + 2, parts.tabs().get(1).box().y() + 2));
        assertTrue(parts.tabs().get(0).box().width() <= BrowserLayout.TAB_MOST);
        assertEquals(-1, parts.tabAt(parts.another().x() + 1, parts.another().y() + 1));
    }

    @Test
    void of_showsSafarosTabsOnceThereAreTwo() {
        assertTrue(of(BrowserLayout.Look.SAFARO, WIDE, 1).tabs().isEmpty());
        final BrowserLayout.Parts two = of(BrowserLayout.Look.SAFARO, WIDE, 2);
        assertEquals(2, two.tabs().size());
        assertTrue(two.page().y() >= two.tabs().get(0).box().height());
    }

    @Test
    void onTitle_isOnWhatTheBrowserKeepsThereAndNotOnTheBarItself() {
        final BrowserLayout.Parts parts = of(BrowserLayout.Look.CHROMO, WIDE, 1);
        final BrowserLayout.Box tab = parts.tabs().get(0).box();
        assertTrue(tab.y() < 0, "the tabs stand over the content's corner");
        assertTrue(parts.onTitle(tab.x() + 3, tab.y() + 3));
        assertFalse(parts.onTitle(parts.another().x() + parts.another().width() + 20, tab.y() + 3),
                "past the tabs the bar is the window's, to be dragged by");
        assertFalse(parts.onTitle(parts.address().x() + 2, parts.address().y() + 2), "the toolbar is not the title");
    }

    @Test
    void buttonAt_findsTheButtonUnderThePoint() {
        final BrowserLayout.Parts parts = of(BrowserLayout.Look.CHROMO, WIDE, 1);
        final BrowserLayout.Box back = parts.buttons().get(BrowserLayout.Button.BACK);
        assertEquals(BrowserLayout.Button.BACK, parts.buttonAt(back.x() + 1, back.y() + 1));
        assertNull(parts.buttonAt(parts.page().x() + 5, parts.page().y() + 5));
    }

    @Test
    void of_givesEveryButtonOfTheOldRowsSomethingToDo() {
        assertEquals(BrowserLayout.MOSAIK_BUTTONS.size(), of(BrowserLayout.Look.MOSAIK, WIDE, 1).buttons().size());
        assertEquals(BrowserLayout.NETSCOPE_BUTTONS.size(), of(BrowserLayout.Look.NETSCOPE, WIDE, 1).buttons().size());
    }

    private static BrowserLayout.Parts of(final BrowserLayout.Look look, final int width, final int open) {
        return BrowserLayout.of(look, width, TALL, BrowserLayoutTest::sixAChar,
                BrowserLayout.Title.across(look, width), open);
    }

    private static int sixAChar(final String words) {
        return words.length() * 6;
    }
}
