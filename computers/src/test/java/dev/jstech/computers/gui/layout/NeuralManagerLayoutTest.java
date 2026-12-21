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

class NeuralManagerLayoutTest {

    @Test
    void layout_isCleanAtEverySize() {
        assertClean(NeuralManagerLayout.layout(NeuralManagerLayout.DEFAULT_W, NeuralManagerLayout.DEFAULT_H));
        assertClean(NeuralManagerLayout.layout(NeuralManagerLayout.MIN_W, NeuralManagerLayout.MIN_H));
        assertClean(NeuralManagerLayout.layout(1_000, 640));
    }

    @Test
    void classic_isCleanAtEverySize() {
        assertClean(NeuralManagerLayout.classic(NeuralManagerLayout.CLASSIC_W, NeuralManagerLayout.CLASSIC_H));
        assertClean(NeuralManagerLayout.classic(NeuralManagerLayout.CLASSIC_MIN_W,
                NeuralManagerLayout.CLASSIC_MIN_H));
        assertClean(NeuralManagerLayout.classic(800, 500));
    }

    @Test
    void dialog_isCleanWithEveryField() {
        assertClean(NeuralManagerLayout.dialog(NeuralManagerLayout.DEFAULT_W, NeuralManagerLayout.DEFAULT_H, 7));
        assertClean(NeuralManagerLayout.dialog(NeuralManagerLayout.MIN_W, NeuralManagerLayout.MIN_H, 7));
    }

    @Test
    void cardsAcross_showsAnAiServersEightCardsAtTheDefaultSize() {
        assertTrue(NeuralManagerLayout.cardsAcross(NeuralManagerLayout.DEFAULT_W) >= 8);
    }

    @Test
    void sidebarRowAt_findsTheRowUnderTheClick() {
        assertEquals(0, NeuralManagerLayout.sidebarRowAt(NeuralManagerLayout.SIDE_TOP + 2, 5));
        assertEquals(2, NeuralManagerLayout.sidebarRowAt(NeuralManagerLayout.SIDE_TOP
                + 2 * NeuralManagerLayout.SIDE_ROW_H + 3, 5));
        assertEquals(-1, NeuralManagerLayout.sidebarRowAt(NeuralManagerLayout.SIDE_TOP
                + 5 * NeuralManagerLayout.SIDE_ROW_H + 3, 5));
        assertEquals(-1, NeuralManagerLayout.sidebarRowAt(0, 5));
    }

    private static void assertClean(final GuiLayout layout) {
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", out of bounds "
                + layout.outOfBounds());
    }
}
