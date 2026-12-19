/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class IndexWeightTest {

    private static final double CLOSE = 1e-9;

    @Test
    void neededBytes_weighsEachItemRowAndThePlayersRows() {
        assertEquals(1000L * 128L + 5000L, IndexWeight.neededBytes(1000L, 5000L));
        assertEquals(0L, IndexWeight.neededBytes(-3L, -1L));
    }

    @Test
    void frameBytes_isAQuarterOfItsMemoryAndAllOfAModule() {
        final long item = IndexWeight.BYTES_PER_ITEM;
        assertEquals(4L * item / 4L, IndexWeight.frameBytes(4L, 0L));
        assertEquals(item + 2L * item, IndexWeight.frameBytes(4L, 2L));
    }

    @Test
    void pace_isFullWhileTheIndexFits() {
        assertEquals(1.0, IndexWeight.pace(100L, 100L, 0.25), CLOSE);
        assertEquals(1.0, IndexWeight.pace(0L, 0L, 0.25), CLOSE);
    }

    @Test
    void pace_slowsByTheShareThatWaitsOnTheDisk() {
        // Half in memory at full pace, half at a quarter: five eighths.
        assertEquals(0.625, IndexWeight.pace(200L, 100L, 0.25), CLOSE);
        assertEquals(0.25, IndexWeight.pace(200L, 0L, 0.25), CLOSE);
    }

    @Test
    void partOf_oneFrameHoldsEveryKind() {
        assertEquals(0, IndexWeight.partOf("zinc", new long[] {8L}));
    }

    @Test
    void partOf_splitsTheLettersByTheMemoryEachFrameLends() {
        final long[] even = {1L, 1L};
        assertEquals(0, IndexWeight.partOf("diamond", even));
        assertEquals(0, IndexWeight.partOf("iron_ingot", even));
        assertEquals(1, IndexWeight.partOf("oak_planks", even));
        assertEquals(1, IndexWeight.partOf("zinc", even));
        assertEquals(12, IndexWeight.lastLetter(0, even));
        assertEquals(13, IndexWeight.firstLetter(1, even));
        assertEquals(25, IndexWeight.lastLetter(1, even));
    }

    @Test
    void partOf_aLargerFrameTakesALongerRun() {
        final long[] lopsided = {3L, 1L};
        // Three quarters of a to z: up to t.
        assertEquals(19, IndexWeight.lastLetter(0, lopsided));
        assertEquals(0, IndexWeight.partOf("torch", lopsided));
        assertEquals(1, IndexWeight.partOf("wool", lopsided));
    }

    @Test
    void partOf_aNameNotStartingWithALetterGoesWithA() {
        assertEquals(0, IndexWeight.partOf("_hidden", new long[] {1L, 1L}));
    }

    @Test
    void hopTicks_isShorterOnAFasterCable() {
        assertEquals(1, IndexWeight.hopTicks(5_000L));
        assertEquals(2, IndexWeight.hopTicks(100L));
        assertEquals(IndexWeight.SLOW_HOP, IndexWeight.hopTicks(20L));
    }
}
