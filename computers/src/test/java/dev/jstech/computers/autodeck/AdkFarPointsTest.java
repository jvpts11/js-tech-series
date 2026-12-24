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
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Points typed far outside a drawing's box, as a builder used to world coordinates types them. */
class AdkFarPointsTest {

    private static final String STONE = "minecraft:stone_bricks";
    private static final int FAR = 2_000_000_000;
    private static final Duration AT_ONCE = Duration.ofSeconds(5);
    private static final int LAST = AdkDrawing.SIDE - 1;

    @Test
    void fill_goesNoFurtherThanTheDrawing() {
        final AdkDrawing drawing = new AdkDrawing("far");
        final int filled = assertTimeoutPreemptively(AT_ONCE, () -> AdkTools.fill(drawing, new int[] {-FAR, 0, -FAR},
                new int[] {FAR, 0, FAR}, STONE, false));
        assertEquals(AdkDrawing.SIDE * AdkDrawing.SIDE, filled);
    }

    @Test
    void fill_hollowLeavesOutAShellThatIsPastTheDrawing() {
        final AdkDrawing drawing = new AdkDrawing("shell");
        AdkTools.fill(drawing, new int[] {0, 0, 0}, new int[] {FAR, 2, 2}, STONE, true);
        assertEquals(STONE, drawing.blockAt(0, 1, 1), "the near end is in the box");
        assertNull(drawing.blockAt(LAST, 1, 1), "the far end is not, and its last cell is inside the shell");
    }

    @Test
    void eraseBox_goesNoFurtherThanTheDrawing() {
        final AdkDrawing drawing = new AdkDrawing("erase");
        AdkTools.fill(drawing, new int[] {0, 0, 0}, new int[] {3, 3, 3}, STONE, false);
        final int erased = assertTimeoutPreemptively(AT_ONCE, () -> AdkTools.eraseBox(drawing,
                new int[] {-FAR, -FAR, -FAR}, new int[] {FAR, FAR, FAR}));
        assertEquals(64, erased);
    }

    @Test
    void wall_toAFarPointStandsAcrossTheDrawingAndNoTaller() {
        final AdkDrawing drawing = new AdkDrawing("wall");
        final int stood = assertTimeoutPreemptively(AT_ONCE, () -> AdkTools.wall(drawing, 0, 0, FAR, 0, 0, FAR,
                STONE));
        assertEquals(AdkDrawing.SIDE * AdkDrawing.SIDE, stood);
        assertEquals(STONE, drawing.blockAt(LAST, LAST, 0));
    }

    @Test
    void line_ofALongDiagonalCrossesTheBoxAsAShortOneDoes() {
        assertEquals(AdkDrawing.SIDE, AdkTools.line(0, 0, FAR, FAR).size());
        assertEquals(0, AdkTools.line(0, -FAR, FAR, -FAR).size(), "one that never comes near crosses nothing");
    }

    @Test
    void read_takesTheSizeAndNotTheXInAWord() {
        final AdkAssist.Request request = AdkAssist.read("a box tower, nine by seven, next to the six oaks");
        assertEquals(AdkAssist.Kind.TOWER, request.kind());
        assertEquals(9, request.width());
        assertEquals(7, request.depth());
    }

    @Test
    void read_takesTheFirstTwoOfThreeSizesRunTogether() {
        final AdkAssist.Request request = AdkAssist.read("a house 9x7x5");
        assertEquals(9, request.width());
        assertEquals(7, request.depth());
        assertEquals(16, AdkAssist.read("a wall sixteen x three").width(), "and no six out of a sixteen");
    }
}
