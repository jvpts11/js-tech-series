/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class AutoTuneTest {

    @Test
    void best_alwaysHoldsAtTheTemperatureItWasGiven() {
        for (final Era era : HardwareEra.SERIES) {
            for (final double celsius : new double[] {-190, 25, 45, 70, 95}) {
                final Overclock found = AutoTune.best(era, false, true, celsius, 95, 300);
                assertEquals(Overclock.Verdict.HOLDS, found.verdict(era, false, celsius), era + " at " + celsius);
            }
        }
    }

    @Test
    void best_staysWithinTheCooler() {
        final Overclock small = AutoTune.best(HardwareEra.STANDARD, false, true, 45, 95, 110);
        final Overclock large = AutoTune.best(HardwareEra.STANDARD, false, true, 45, 95, 400);
        assertTrue(small.watts(95) <= 110, "within its watts");
        assertTrue(large.clock() > small.clock(), "a larger cooler lets it go further");
    }

    @Test
    void best_aLockedProcessorIsPushedByItsBusAlone() {
        assertEquals(Overclock.MOST_LOCKED, AutoTune.best(HardwareEra.STANDARD, false, false, 45, 65, 300).clock());
    }
}
