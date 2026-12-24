/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Where a line that all but runs along the floor meets it: nowhere a player would be pointing at. */
class CellPickerFloorTest {

    private static final CellPicker.CellBox BOX = new CellPicker.CellBox(-5, -5, -5, 5, 5, 5);

    @Test
    void floor_isNotMetByALineTiltedOnlyByItsRounding() {
        assertTrue(CellPicker.floor(new Ray(0.5, 1.5, 0.5, 1, -1.0E-8, 0), 0).isEmpty(),
                "a view straight on runs level, whatever its floats leave");
    }

    @Test
    void pickOrFloor_findsNothingTowardsTheHorizon() {
        assertTrue(CellPicker.pickOrFloor(new Ray(0.5, 1.5, 0.5, 1, -1.0E-4, 0), CellPickerFloorTest::nothing, BOX, 0)
                .isEmpty(), "the floor fifteen thousand blocks away is no cell of the scene's");
    }

    @Test
    void pickOrFloor_findsTheFloorRoundTheScene() {
        final Optional<CellHit> hit = CellPicker.pickOrFloor(new Ray(20.5, 4.5, 0.5, 0, -1, 0),
                CellPickerFloorTest::nothing, BOX, 0);
        assertEquals(20, hit.orElseThrow().x(), "a cell beside what is built can still be built on");
        assertTrue(hit.orElseThrow().floor());
    }

    private static boolean nothing(final int x, final int y, final int z) {
        return false;
    }
}
