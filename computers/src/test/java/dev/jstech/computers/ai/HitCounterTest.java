/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HitCounterTest {

    @Test
    void hits_isTheExpectedNumberWhateverTheLuck() {
        assertEquals(950L, new HitCounter().hits(1_000L, 9_500, Architecture.TRANSFORMER));
    }

    @Test
    void hits_carriesWhatABatchLeavesOverToTheNext() {
        final HitCounter counter = new HitCounter();
        assertEquals(0L, counter.hits(1L, 5_000, Architecture.MLP));
        assertEquals(5_000L, counter.carriedBp());
        assertEquals(1L, counter.hits(1L, 5_000, Architecture.MLP), "the two halves make one");
        long total = 0L;
        for (int i = 0; i < 1_000; i++) {
            total += counter.hits(1L, 9_000, Architecture.MLP);
        }
        assertEquals(900L, total, "a thousand batches of one add up to one batch of a thousand");
    }

    @Test
    void hits_resumesWhereASavedCounterWas() {
        final HitCounter counter = new HitCounter(5_000L, 3L);
        assertEquals(1L, counter.hits(1L, 5_000, Architecture.MLP));
        assertEquals(4L, counter.batches());
    }

    @Test
    void swung_movesAGansAccuracyAtMostItsSwingEitherWayAroundTheSameMean() {
        long sum = 0L;
        final int batches = 10_000;
        for (int batch = 0; batch < batches; batch++) {
            final int swung = HitCounter.swung(8_000, batch);
            assertTrue(swung >= 6_500 && swung <= 9_500, "batch " + batch + ": " + swung);
            sum += swung;
        }
        final long mean = sum / batches;
        assertTrue(Math.abs(mean - 8_000L) < 100L, "the mean stays the accuracy: " + mean);
    }
}
