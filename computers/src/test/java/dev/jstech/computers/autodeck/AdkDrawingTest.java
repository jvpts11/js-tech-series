/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class AdkDrawingTest {

    private static final String STONE = "minecraft:stone_bricks";
    private static final String PLANKS = "minecraft:spruce_planks";

    @Test
    void put_keepsABlockOnlyInsideTheBox() {
        final AdkDrawing drawing = new AdkDrawing("test");
        assertTrue(drawing.put(0, 0, 0, STONE));
        assertFalse(drawing.put(AdkDrawing.SIDE, 0, 0, STONE));
        assertFalse(drawing.put(-1, 0, 0, STONE));
        assertEquals(STONE, drawing.blockAt(0, 0, 0));
        assertNull(drawing.blockAt(1, 0, 0));
    }

    @Test
    void undo_takesBackAWholeAction() {
        final AdkDrawing drawing = new AdkDrawing("test");
        drawing.put(0, 0, 0, STONE);
        drawing.begin();
        drawing.put(1, 0, 0, STONE);
        drawing.put(0, 0, 0, PLANKS);
        drawing.end();
        assertTrue(drawing.undo());
        assertEquals(STONE, drawing.blockAt(0, 0, 0));
        assertNull(drawing.blockAt(1, 0, 0));
        assertTrue(drawing.undo());
        assertEquals(0, drawing.count());
        assertFalse(drawing.undo());
    }

    @Test
    void bounds_spanTheBlocksDrawn() {
        final AdkDrawing drawing = new AdkDrawing("test");
        drawing.put(2, 1, 3, STONE);
        drawing.put(5, 4, 1, STONE);
        assertArrayEquals(new int[] {2, 1, 1, 5, 4, 3}, drawing.bounds());
        assertEquals(5, drawing.layers());
    }

    @Test
    void materials_putTheMostNeededFirst() {
        final AdkDrawing drawing = new AdkDrawing("test");
        drawing.put(0, 0, 0, PLANKS);
        drawing.put(1, 0, 0, STONE);
        drawing.put(2, 0, 0, STONE);
        assertEquals(List.of(STONE, PLANKS), List.copyOf(drawing.materials().keySet()));
        assertEquals(2, drawing.materials().get(STONE));
    }

    @Test
    void rename_keepsANameShortAndOnOneLine() {
        final AdkDrawing drawing = new AdkDrawing("a\nb");
        assertEquals("a b", drawing.name());
        drawing.rename("x".repeat(100));
        assertEquals(AdkDrawing.LONGEST_NAME, drawing.name().length());
    }
}
