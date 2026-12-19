/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LayerViewTest {

    @Test
    void show_hidesAboveAndGhostsBelowTheLayerWorkedOn() {
        final LayerView layers = LayerView.at(3, true, true);
        assertEquals(LayerView.Show.HIDDEN, layers.show(4));
        assertEquals(LayerView.Show.WHOLE, layers.show(3));
        assertEquals(LayerView.Show.GHOST, layers.show(2));
    }

    @Test
    void show_keepsEveryHeightWholeWhenNothingIsAsked() {
        assertEquals(LayerView.Show.WHOLE, LayerView.ALL.show(-60));
        assertEquals(LayerView.Show.WHOLE, LayerView.ALL.show(300));
    }

    @Test
    void show_hidesWhatLiesOutsideTheBand() {
        final LayerView slice = new LayerView(0, false, false, 2, 4);
        assertEquals(LayerView.Show.HIDDEN, slice.show(1));
        assertEquals(LayerView.Show.WHOLE, slice.show(3));
        assertEquals(LayerView.Show.HIDDEN, slice.show(5));
    }

    @Test
    void onLayer_keepsHowTheOthersShow() {
        assertEquals(LayerView.at(5, true, false), LayerView.at(2, true, false).onLayer(5));
    }
}
