/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WorkRingTest {

    @Test
    void percents_areTheSharesOfEachSecond() {
        final WorkRing ring = new WorkRing();
        work(ring, 0L, 20L, 500);
        work(ring, 20L, 40L, 1_000);
        final int[] percents = ring.percents(40L);
        assertEquals(50, percents[WorkRing.SECONDS - 3]);
        assertEquals(100, percents[WorkRing.SECONDS - 2]);
        assertEquals(100, percents[WorkRing.SECONDS - 1], "the second just begun reads as the one before it");
        assertEquals(0, percents[0]);
    }

    @Test
    void percentNow_fallsToNothingOnceTheWorkStops() {
        final WorkRing ring = new WorkRing();
        work(ring, 0L, 20L, 700);
        assertEquals(70, ring.percentNow(25L));
        assertEquals(0, ring.percentNow(20L * 10L));
    }

    @Test
    void tokensNow_isWhatItMakesASecond() {
        final WorkRing ring = new WorkRing();
        for (long tick = 0L; tick < 60L; tick++) {
            ring.mark(tick, 5L, 100);
        }
        assertEquals(100L, ring.tokensNow(60L));
        assertEquals(0L, ring.tokensNow(20L * 200L));
    }

    private static void work(final WorkRing ring, final long from, final long to, final int permille) {
        for (long tick = from; tick < to; tick++) {
            ring.mark(tick, 1L, permille);
        }
    }
}
