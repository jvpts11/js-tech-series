/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.computers.hardware.StorageTier;
import org.junit.jupiter.api.Test;

class WeightWritingTest {

    private static final long GB = 1L << 30;

    @Test
    void bytes_isTwoBytesAParameter() {
        assertEquals(6_000_000_000L, WeightWriting.bytes(3_000_000_000L), "a 3 B model is 6 GB");
        assertEquals(0L, WeightWriting.bytes(0L));
    }

    @Test
    void ticks_isThreeNineOrThirtySecondsAGigabyte() {
        assertEquals(60L, WeightWriting.ticks(GB, StorageTier.NVME));
        assertEquals(180L, WeightWriting.ticks(GB, StorageTier.SSD));
        assertEquals(600L, WeightWriting.ticks(GB, StorageTier.HDD));
    }

    @Test
    void ticks_roundsAPartOfAGigabyteUpAndWritesSomethingInATickAtLeast() {
        assertEquals(30L, WeightWriting.ticks(GB / 2L, StorageTier.NVME));
        assertEquals(1L, WeightWriting.ticks(1L, StorageTier.NVME), "a few KB of an MLP still takes a tick");
        assertEquals(0L, WeightWriting.ticks(0L, StorageTier.HDD));
    }
}
