/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class IconFitTest {

    private static final int TILE = 20;
    private static final int LOOSE = 16;
    private static final int LOOSE_SHOWS = 14;

    @Test
    void side_drawsATileAtWholeHalvesNearestItsPlace() {
        assertEquals(20.0F, IconFit.side(22, TILE, TILE));
        assertEquals(10.0F, IconFit.side(12, TILE, TILE));
        assertEquals(10.0F, IconFit.side(10, TILE, TILE));
    }

    @Test
    void side_countsWhatShowsOfADrawingWithARim() {
        assertEquals(24.0F, IconFit.side(20, LOOSE, LOOSE_SHOWS));
        assertEquals(16.0F, IconFit.side(16, LOOSE, LOOSE_SHOWS));
        assertEquals(16.0F, IconFit.side(12, LOOSE, LOOSE_SHOWS));
    }

    @Test
    void side_fillsThePlaceWhereNoWholeNumberComesNear() {
        assertEquals(16.0F, IconFit.side(16, TILE, TILE));
        assertEquals(10.0F * LOOSE / LOOSE_SHOWS, IconFit.side(10, LOOSE, LOOSE_SHOWS), 1.0E-4F);
    }
}
