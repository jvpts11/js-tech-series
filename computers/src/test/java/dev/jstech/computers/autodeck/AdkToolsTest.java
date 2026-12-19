/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AdkToolsTest {

    private static final String STONE = "minecraft:stone_bricks";

    @Test
    void fill_hollowLeavesTheInsideEmpty() {
        final AdkDrawing drawing = new AdkDrawing("box");
        assertEquals(26, AdkTools.fill(drawing, new int[] {0, 0, 0}, new int[] {2, 2, 2}, STONE, true));
        assertNull(drawing.blockAt(1, 1, 1));
        assertEquals(27, AdkTools.fill(new AdkDrawing("full"), new int[] {2, 2, 2}, new int[] {0, 0, 0}, STONE, false));
    }

    @Test
    void wall_standsAlongTheLineTallAsAsked() {
        final AdkDrawing drawing = new AdkDrawing("wall");
        assertEquals(12, AdkTools.wall(drawing, 0, 0, 3, 0, 1, 3, STONE));
        assertEquals(STONE, drawing.blockAt(3, 3, 0));
        assertNull(drawing.blockAt(3, 0, 0));
    }

    @Test
    void line_crossesEveryCellBetweenItsEnds() {
        assertEquals(4, AdkTools.line(0, 0, 3, 3).size());
        assertEquals(List.of(0, 0), List.of(AdkTools.line(0, 0, 3, 1).getFirst()[0],
                AdkTools.line(0, 0, 3, 1).getFirst()[1]));
    }

    @Test
    void shift_movesOrCopiesThePickedBlocks() {
        final AdkDrawing drawing = new AdkDrawing("shift");
        drawing.put(0, 0, 0, STONE);
        final Set<Integer> moved = AdkTools.shift(drawing, Set.of(AdkDrawing.key(0, 0, 0)), 2, 0, 0, false);
        assertNull(drawing.blockAt(0, 0, 0));
        assertEquals(Set.of(AdkDrawing.key(2, 0, 0)), moved);
        AdkTools.shift(drawing, moved, 0, 1, 0, true);
        assertEquals(STONE, drawing.blockAt(2, 0, 0));
        assertEquals(STONE, drawing.blockAt(2, 1, 0));
    }

    @Test
    void rotate_turnsAQuarterAboutTheLowCorner() {
        final AdkDrawing drawing = new AdkDrawing("turn");
        drawing.put(0, 0, 0, STONE);
        drawing.put(2, 0, 0, STONE);
        AdkTools.rotate(drawing, Set.of(AdkDrawing.key(0, 0, 0), AdkDrawing.key(2, 0, 0)), 1);
        assertEquals(STONE, drawing.blockAt(0, 0, 0));
        assertEquals(STONE, drawing.blockAt(0, 0, 2));
        assertNull(drawing.blockAt(2, 0, 0));
    }

    @Test
    void mirror_flipsAcrossTheMiddleOfThePickedBlocks() {
        final AdkDrawing drawing = new AdkDrawing("mirror");
        drawing.put(0, 0, 0, STONE);
        drawing.put(1, 0, 0, "minecraft:glass");
        drawing.put(3, 0, 0, STONE);
        AdkTools.mirror(drawing, Set.of(AdkDrawing.key(0, 0, 0), AdkDrawing.key(1, 0, 0), AdkDrawing.key(3, 0, 0)),
                true);
        assertEquals("minecraft:glass", drawing.blockAt(2, 0, 0));
        assertNull(drawing.blockAt(1, 0, 0));
    }
}
