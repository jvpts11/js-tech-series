/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.work;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MachineMeterTest {

    private static final long SECOND = 20L;

    private MachineMeter meter;

    @BeforeEach
    void setUp() {
        meter = new MachineMeter();
    }

    @Test
    void lastSecond_isWhatWasDoneInTheSecondBefore() {
        meter.add(MachineMeter.Work.DISK_READ, 300L, 100L);
        meter.add(MachineMeter.Work.DISK_READ, 200L, 119L);
        assertEquals(0L, meter.lastSecond(MachineMeter.Work.DISK_READ, 119L));
        assertEquals(500L, meter.lastSecond(MachineMeter.Work.DISK_READ, 120L));
        assertEquals(0L, meter.lastSecond(MachineMeter.Work.DISK_WRITE, 120L));
        assertEquals(0L, meter.lastSecond(MachineMeter.Work.DISK_READ, 140L));
    }

    @Test
    void spread_sharesTheWorkOverItsSecondsAndLosesNothing() {
        meter.spread(MachineMeter.Work.SENT, 1_003L, 4, 200L);
        long whole = 0L;
        for (int i = 1; i <= 6; i++) {
            whole += meter.lastSecond(MachineMeter.Work.SENT, 200L + i * SECOND);
        }
        assertEquals(1_003L, whole);
        assertEquals(0L, meter.lastSecond(MachineMeter.Work.SENT, 200L + 7 * SECOND));
    }

    @Test
    void spread_overMoreSecondsThanItKeepsStillComesToTheSame() {
        meter.spread(MachineMeter.Work.RECEIVED, 9_000L, 10_000, 0L);
        long whole = 0L;
        for (int i = 1; i <= MachineMeter.MOST_SECONDS; i++) {
            whole += meter.lastSecond(MachineMeter.Work.RECEIVED, i * SECOND);
        }
        assertEquals(9_000L, whole);
    }

    @Test
    void lastSecond_afterALongRestIsNothing() {
        meter.add(MachineMeter.Work.COPIED, 700L, 40L);
        assertEquals(0L, meter.lastSecond(MachineMeter.Work.COPIED, 40L + 5_000L * SECOND));
    }

    @Test
    void add_ofNothingChangesNothing() {
        meter.add(MachineMeter.Work.DECODED, 0L, 20L);
        meter.add(MachineMeter.Work.DECODED, -5L, 20L);
        assertEquals(0L, meter.lastSecond(MachineMeter.Work.DECODED, 40L));
    }
}
