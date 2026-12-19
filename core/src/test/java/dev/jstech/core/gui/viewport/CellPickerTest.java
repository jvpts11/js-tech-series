/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class CellPickerTest {

    private static final CellPicker.CellBox BOX = new CellPicker.CellBox(-5, -5, -5, 5, 5, 5);

    @Test
    void pick_fromAboveMeetsTheCellOnItsTop() {
        final Optional<CellHit> hit = CellPicker.pick(new Ray(0.5, 4.5, 0.5, 0, -1, 0), CellPickerTest::onlyOrigin,
                BOX);
        assertTrue(hit.isPresent());
        assertEquals(CellFace.UP, hit.get().face());
        assertEquals(1, hit.get().nextY());
        assertFalse(hit.get().floor());
    }

    @Test
    void pick_fromTheWestMeetsTheCellOnItsWestFace() {
        final Optional<CellHit> hit = CellPicker.pick(new Ray(-4.5, 0.5, 0.5, 1, 0, 0), CellPickerTest::onlyOrigin,
                BOX);
        assertTrue(hit.isPresent());
        assertEquals(CellFace.WEST, hit.get().face());
        assertEquals(-1, hit.get().nextX());
    }

    @Test
    void pick_missingEveryCellFindsNothing() {
        assertTrue(CellPicker.pick(new Ray(3.5, 4.5, 3.5, 0, -1, 0), CellPickerTest::onlyOrigin, BOX).isEmpty());
    }

    @Test
    void floor_isTheCellUnderTheFloorMetOnItsTop() {
        final Optional<CellHit> hit = CellPicker.floor(new Ray(2.5, 5, 3.5, 0, -1, 0), 2);
        assertTrue(hit.isPresent());
        assertEquals(1, hit.get().y());
        assertEquals(2, hit.get().nextY());
        assertEquals(2, hit.get().x());
        assertEquals(3, hit.get().z());
        assertTrue(hit.get().floor());
    }

    @Test
    void pickOrFloor_takesTheCellBeforeTheFloor() {
        final Optional<CellHit> hit = CellPicker.pickOrFloor(new Ray(0.5, 4.5, 0.5, 0, -1, 0),
                CellPickerTest::onlyOrigin, BOX, 0);
        assertFalse(hit.orElseThrow().floor());
    }

    private static boolean onlyOrigin(final int x, final int y, final int z) {
        return x == 0 && y == 0 && z == 0;
    }
}
