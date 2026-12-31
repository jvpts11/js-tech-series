/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BenchmarkTest {

    /* A fast desktop of the Advanced: eight cores of 3.7 GHz and sixteen smaller ones, DDR5, a solid disk. */
    private static final BenchRig DESKTOP = new BenchRig(14.43, 263.9, 33_312.0, 2_860.0, 2_210.0);
    /* The fast card and processor of 2002 3DMarc is measured by, and a 486 at 33 MHz. */
    private static final BenchRig OF_2002 = new BenchRig(1.771, 1.771, 36.0, 420.0, 239.0);
    private static final BenchRig A_486 = new BenchRig(0.01485, 0.01485, 0.0, 40.0, 239.0);

    @Test
    void scores_ofAFastDesktopComeNearTheirReal() {
        final BenchScores scores = BenchScores.of(DESKTOP);
        assertTrue(scores.one() > 2_600 && scores.one() < 3_200, () -> "one core: " + scores);
        assertTrue(scores.every() > 19_000 && scores.every() < 24_000, () -> "every core: " + scores);
        assertTrue(scores.graphics() > 20_000 && scores.graphics() < 25_000, () -> "graphics: " + scores);
        assertEquals(BenchTest.values().length, scores.tests().size());
    }

    @Test
    void scores_ofAnOverclockGainMoreWhereTheProcessorCounts() {
        final BenchScores own = BenchScores.of(DESKTOP);
        final BenchScores faster = BenchScores.of(DESKTOP.at(1.15));
        final int encrypt = gain(own, faster, BenchTest.ENCRYPT);
        assertEquals(15, encrypt);
        assertTrue(gain(own, faster, BenchTest.SORT) < encrypt, "sorting waits for the memory");
        assertTrue(gain(own, faster, BenchTest.MEMORY) <= 1, "the memory is no faster for it");
        assertTrue(gain(own, faster, BenchTest.DISK) <= 1, "nor the disk");
        assertEquals(15, BenchScores.over(faster.every(), own.every()));
    }

    @Test
    void scores_fallWithTheClockTheHeatTakes() {
        final BenchScores cool = BenchScores.of(DESKTOP);
        final BenchScores hot = BenchScores.of(DESKTOP, List.of(1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0), 0.6, 0.6);
        assertEquals(cool.one(), hot.one());
        assertEquals(-40, BenchScores.over(hot.every(), cool.every()));
        assertTrue(hot.graphics() < cool.graphics());
    }

    @Test
    void marc_givesTheMachineItIsMeasuredByItsOwnScore() {
        final MarcScores scores = MarcScores.of(OF_2002, List.of());
        assertEquals(List.of(710, 473, 886, 319), scores.games());
        assertEquals(3_120, scores.fill());
        assertEquals(584, scores.triangles());
        assertEquals(8_416, scores.score());
    }

    @Test
    void morton_countsInMachinesOfItsOwnDay() {
        assertEquals(720, MortonIndex.of(A_486, 1.0));
        assertEquals(List.of("Kompakt 386/25", "IMB PC AT, 8 MHz", "IMB PC XT"), MortonIndex.beside(720, 3).stream()
                .map(MortonIndex.Reference::name).toList());
        assertEquals("Dwell 486DX2/66", MortonIndex.beside(1_800, 3).getFirst().name());
        assertEquals(3, MortonIndex.beside(1, 3).size());
    }

    @Test
    void stress_holdsWithRoomToSpare() {
        final StressTest test = new StressTest(30, 24, 15, 5_000L);
        int ticks = 0;
        while (!test.tick(5_700, 71, 284, StressTest.HOLDS_EASILY, 1.0, 0.0, 5_000L + ticks)) {
            ticks++;
        }
        assertEquals(499, ticks);
        assertEquals(30, test.minutesDone());
        assertEquals(-1, test.slipped());
        assertEquals(5_700, test.lowest());
        assertTrue(test.mhz().size() >= StressTest.POINTS, "a point every so often");
        assertEquals(List.of(StressTest.Kind.STARTED, StressTest.Kind.DONE), test.events().stream()
                .map(StressTest.Event::kind).toList());
    }

    @Test
    void stress_theWeakestCoreSlipsNearTheEdge() {
        final StressTest test = new StressTest(30, 24, 15, 0L);
        for (int i = 0; i < 100; i++) {
            assertFalse(test.tick(5_700, 71, 284, 1, 1.0, 0.0, i));
        }
        assertEquals(15, test.slipped());
        assertEquals(1, test.least());
        assertEquals(50, StressTest.millivoltsFor(1));
        assertEquals(2, StressTest.clockLess(1));
        assertEquals(0, StressTest.millivoltsFor(StressTest.SAFE));
    }

    @Test
    void stress_saysWhenItsHeatSlowsIt() {
        final StressTest test = new StressTest(10, 4, 0, 0L);
        test.tick(4_000, 85, 200, StressTest.HOLDS_EASILY, 1.0, 1.0, 0L);
        test.tick(4_000, 90, 200, StressTest.HOLDS_EASILY, 0.5, 1.0, 1L);
        assertEquals(2_000, test.lowest());
        assertEquals(StressTest.Kind.SLOWED, test.events().getLast().kind());
    }

    private static int gain(final BenchScores own, final BenchScores now, final BenchTest test) {
        return BenchScores.over(now.tests().get(test.ordinal()), own.tests().get(test.ordinal()));
    }
}
