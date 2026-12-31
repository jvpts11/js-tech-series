/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** How long a build takes: never under a second or over twenty, longer for more source and on a slower machine. */
class BuildTimeTest {

    private static final int SECOND = BuildTime.TICKS_PER_SECOND;
    /* What an old machine's one processor orchestrates, and what a good one's does, in items a tick. */
    private static final long OLD = 12L;
    private static final long GOOD = 8_000L;
    private static final long KB = 1_024L;

    @Test
    void ticks_staysBetweenASecondAndTwenty() {
        assertEquals(SECOND, BuildTime.ticks(0L, GOOD, false));
        assertEquals(20 * SECOND, BuildTime.ticks(10_000L * KB, OLD, true));
    }

    @Test
    void ticks_isLongerForMoreSourceOnAnOlderMachineAndForARelease() {
        final int plain = BuildTime.ticks(40L * KB, OLD, false);

        assertTrue(plain > BuildTime.ticks(10L * KB, OLD, false));
        assertTrue(plain > BuildTime.ticks(40L * KB, GOOD, false));
        assertTrue(plain < BuildTime.ticks(40L * KB, OLD, true));
    }

    @Test
    void ticks_takesAMachineWithNoCapacityAsTheSlowest() {
        assertEquals(BuildTime.ticks(KB, 1L, false), BuildTime.ticks(KB, 0L, false));
    }

    @Test
    void memoryMb_neverTakesMoreThanAnEighthOfTheMachine() {
        assertEquals(1, BuildTime.memoryMb(500L * KB, 4));
        assertEquals(4, BuildTime.memoryMb(500L * KB, 32));
        assertEquals(12, BuildTime.memoryMb(10L * KB, 65_536));
    }

    @Test
    void reached_goesThroughEverySourceAndNoFurther() {
        assertEquals(1, BuildTime.reached(4, 0L, 40));
        assertEquals(2, BuildTime.reached(4, 10L, 40));
        assertEquals(4, BuildTime.reached(4, 39L, 40));
        assertEquals(4, BuildTime.reached(4, 400L, 40));
        assertEquals(0, BuildTime.reached(0, 10L, 40));
    }
}
