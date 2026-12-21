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

class SampleAccuracyTest {

    @Test
    void bp_isTheTablesFourPoints() {
        assertEquals(5_000, SampleAccuracy.bp(64L));
        assertEquals(7_500, SampleAccuracy.bp(256L));
        assertEquals(9_000, SampleAccuracy.bp(1_024L));
        assertEquals(9_900, SampleAccuracy.bp(4_096L));
    }

    @Test
    void bp_climbsBetweenThePointsAndStopsPastTheLast() {
        final int at128 = SampleAccuracy.bp(128L);
        assertTrue(at128 > 5_000 && at128 < 7_500, "between 64 and 256: " + at128);
        assertEquals(6_250, at128, "halfway in the logarithm");
        assertEquals(9_900, SampleAccuracy.bp(1_000_000L), "more samples add nothing past 4,096");
    }

    @Test
    void bp_fallsInProportionBelowSixtyFourAndIsNothingForNone() {
        assertEquals(2_500, SampleAccuracy.bp(32L));
        assertEquals(0, SampleAccuracy.bp(0L));
        assertEquals(0, SampleAccuracy.bp(-5L));
    }
}
