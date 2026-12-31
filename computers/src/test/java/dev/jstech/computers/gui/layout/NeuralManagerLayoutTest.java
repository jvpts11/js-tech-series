/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import java.util.List;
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
    void rowsOf_goesOnToTheNextRowWhereOneHasNoRoomLeft() {
        final List<int[]> placed = NeuralManagerLayout.rowsOf(new int[] {60, 60, 60}, 130, 6);
        assertArrayEquals(new int[] {0, 0}, placed.get(0));
        assertArrayEquals(new int[] {66, 0}, placed.get(1));
        assertArrayEquals(new int[] {0, 1}, placed.get(2), "the third runs past the room, so it starts a row");
    }

    @Test
    void datasetsList_endsOverItsButtonsAtEverySize() {
        for (final int h : new int[] {NeuralManagerLayout.MIN_H, NeuralManagerLayout.DEFAULT_H}) {
            final int[] list = NeuralManagerLayout.datasetsList(NeuralManagerLayout.MIN_W, h);
            assertTrue(list[1] + list[3] <= NeuralManagerLayout.datasetButtonsY(h), "at " + h);
        }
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
