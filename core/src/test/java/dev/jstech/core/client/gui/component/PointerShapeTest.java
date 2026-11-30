/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PointerShapeTest {

    @Test
    void asked_isTheArrowWhenNothingAskedSinceTheFrameBegan() {
        PointerShape.ask(PointerShape.TEXT);
        PointerShape.begin();

        assertEquals(PointerShape.ARROW, PointerShape.asked());
    }

    @Test
    void ask_lastToAskWins() {
        PointerShape.begin();
        PointerShape.ask(PointerShape.TEXT);
        PointerShape.ask(PointerShape.GRAB);

        assertEquals(PointerShape.GRAB, PointerShape.asked());
    }

    @Test
    void begin_startsALayerOverWhatAskedBefore() {
        PointerShape.begin();
        PointerShape.ask(PointerShape.LINK);
        PointerShape.begin();
        PointerShape.ask(PointerShape.GRABBING);

        assertEquals(PointerShape.GRABBING, PointerShape.asked());
    }
}
