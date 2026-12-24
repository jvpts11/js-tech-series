/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class BusClockTest {

    @Test
    void of_readsRealProcessorsAsTheirBoardsDid() {
        assertEquals(new BusClock(66, 4.5), BusClock.of(300, HardwareEra.VINTAGE));
        assertEquals(new BusClock(33, 1), BusClock.of(33, HardwareEra.VINTAGE));
        assertEquals(new BusClock(200, 12), BusClock.of(2_400, HardwareEra.LEGACY));
        assertEquals(new BusClock(266, 9), BusClock.of(2_400, HardwareEra.TRANSITION));
        assertEquals(new BusClock(100, 35), BusClock.of(3_500, HardwareEra.STANDARD));
    }

    @Test
    void of_aClockUnderEveryBusIsItsOwnBus() {
        assertEquals(new BusClock(12, 1), BusClock.of(12, HardwareEra.VINTAGE));
    }

    @Test
    void busAt_andRatioAt_pushOneAndLeaveTheOther() {
        final BusClock clock = new BusClock(266, 9);
        assertEquals(399, clock.busAt(50));
        assertEquals(266, clock.busAt(0));
        assertEquals(46.2, new BusClock(100, 35).ratioAt(32));
    }
}
