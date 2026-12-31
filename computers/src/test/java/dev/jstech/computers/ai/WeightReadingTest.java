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

import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class WeightReadingTest {

    private static final long MB = 1L << 20;
    private static final long GB = 1L << 30;
    private static final long TICKS_A_MINUTE = 1_200L;
    /* The largest model there is: 3 trillion parameters of two bytes. */
    private static final long LARGEST = 6_000_000_000_000L;

    @Test
    void mbPerSecond_followsTheKindOfTheDriveAndItsEra() {
        assertEquals(120, WeightReading.mbPerSecond(StorageTier.HDD, HardwareEra.EXA));
        assertEquals(500, WeightReading.mbPerSecond(StorageTier.SSD, HardwareEra.ADVANCED));
        assertEquals(3_500, WeightReading.mbPerSecond(StorageTier.NVME, HardwareEra.STANDARD));
        assertEquals(14_000, WeightReading.mbPerSecond(StorageTier.NVME, HardwareEra.ADVANCED));
        assertEquals(28_000, WeightReading.mbPerSecond(StorageTier.NVME, HardwareEra.EXA));
    }

    @Test
    void ticks_readsTheLargestModelInMinutesFromAnExaDrive() {
        final long ticks = WeightReading.ticks(LARGEST, WeightReading.mbPerSecond(StorageTier.NVME, HardwareEra.EXA));
        assertTrue(ticks > TICKS_A_MINUTE && ticks < 5L * TICKS_A_MINUTE, "took " + ticks + " ticks");
    }

    @Test
    void ticks_readsASmallModelInSecondsAndNeverForFree() {
        final long ticks = WeightReading.ticks(16L * GB, WeightReading.mbPerSecond(StorageTier.NVME,
                HardwareEra.STANDARD));
        assertTrue(ticks < 5L * 20L, "16 GB took " + ticks + " ticks");
        assertEquals(1L, WeightReading.ticks(1L, 28_000.0), "a few KB still takes a tick");
        assertEquals(0L, WeightReading.ticks(0L, 28_000.0));
    }

    @Test
    void ticks_isFasterThanWritingThemOnEveryKindOfDrive() {
        for (final StorageTier tier : StorageTier.values()) {
            assertTrue(WeightReading.ticks(GB, WeightReading.mbPerSecond(tier, HardwareEra.STANDARD))
                    < WeightWriting.ticks(GB, tier), tier + " reads faster than new weights are written on it");
        }
    }

    @Test
    void ticks_takesARateOfNothingForTheSlowestThereIs() {
        assertEquals(20L, WeightReading.ticks(MB, 0.0));
    }
}
