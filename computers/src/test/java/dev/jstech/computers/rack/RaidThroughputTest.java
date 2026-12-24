/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** What an array makes of its drives' speed as it stands: whole, short of a drive, and being rebuilt. */
class RaidThroughputTest {

    private static final int REBUILDING = 100 - RaidMode.REBUILD_THROUGHPUT_LOSS_PERCENT;

    @Test
    void throughputPercent_aWholeStripeIsFaster() {
        assertEquals(125, RaidMode.RAID0.throughputPercent(4, 4, false));
        assertEquals(100, RaidMode.RAID0.throughputPercent(4, 3, false), "a stripe short of a drive is none");
        assertEquals(100, RaidMode.RAID0.throughputPercent(0, 4, false), "nor is one never formed");
    }

    @Test
    void throughputPercent_anArrayBeingRebuiltIsSlower() {
        assertEquals(REBUILDING, RaidMode.RAID1.throughputPercent(2, 2, true));
        assertEquals(REBUILDING, RaidMode.RAID5.throughputPercent(3, 3, true));
    }

    @Test
    void throughputPercent_theRestMoveAtTheirDrivesSpeed() {
        assertEquals(100, RaidMode.RAID1.throughputPercent(2, 2, false));
        assertEquals(100, RaidMode.RAID5.throughputPercent(3, 2, false));
        assertEquals(100, RaidMode.NONE.throughputPercent(0, 4, false));
        assertEquals(100, RaidMode.NONE.throughputPercent(0, 4, true), "separate drives have nothing to rebuild");
    }
}
