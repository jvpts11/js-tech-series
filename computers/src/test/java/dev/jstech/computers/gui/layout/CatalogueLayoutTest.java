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

class CatalogueLayoutTest {

    /* The least room the game gives a screen: a window of 854 by 480 at the scale it picks for it. */
    private static final int LEAST_W = 427;
    private static final int LEAST_H = 240;

    @Test
    void layout_isCleanWithEveryPlaceFilled() {
        final GuiLayout l = CatalogueLayout.layout();
        assertTrue(l.overlaps().isEmpty(), "overlaps: " + l.overlaps());
        assertTrue(l.outOfBounds().isEmpty(), "out of bounds: " + l.outOfBounds());
    }

    @Test
    void layout_fitsTheSmallestScreen() {
        assertTrue(CatalogueLayout.WIDTH + CatalogueLayout.TAB_W + CatalogueLayout.TAB_OUT <= LEAST_W);
        assertTrue(CatalogueLayout.HEIGHT <= LEAST_H);
    }

    @Test
    void cells_stayOnTheirPageAndOverItsFoot() {
        for (int i = 0; i < CatalogueLayout.ON_A_PAGE; i++) {
            assertTrue(CatalogueLayout.cellX(i) + CatalogueLayout.CELL_W <= CatalogueLayout.PAGE, "cell " + i);
            assertTrue(CatalogueLayout.cellY(i) + CatalogueLayout.CELL_H < CatalogueLayout.FOOT_Y, "cell " + i);
        }
    }

    @Test
    void pages_areAsManyAsTheThingsNeed() {
        assertEquals(1, CatalogueLayout.pages(0));
        assertEquals(1, CatalogueLayout.pages(8));
        assertEquals(2, CatalogueLayout.pages(9));
        assertEquals(9, CatalogueLayout.pages(68));
    }
}
