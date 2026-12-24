/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

/** What an overclock asks of a processor, and what holds it. */
class OverclockTest {

    private static final double ON_AIR = 65.0;
    private static final double ON_NITROGEN = -140.0;

    private static CpuSpec standard() {
        return new CpuSpec(HardwareEra.STANDARD, CpuSocketId.LGA_1155, 4, 3500, 77, false)
                .on(Microarchitectures.IVY_BRIDGE, "");
    }

    @Test
    void of_leavesAStockProcessorAsItIs() {
        final CpuSpec cpu = standard();
        assertSame(cpu, Overclock.STOCK.of(cpu));
    }

    @Test
    void of_raisesTheClockTheWorkAndTheWatts() {
        final CpuSpec cpu = standard();
        final CpuSpec fast = new Overclock(20, 0).of(cpu);
        assertEquals(4200, fast.freqMhz());
        assertEquals(92, fast.tdpWatts());
        assertEquals(Math.round(cpu.orchestrationCapacity() * 1.2), fast.orchestrationCapacity(), 1);
    }

    @Test
    void of_raisesTheEfficiencyCoresToo() {
        final CpuSpec cpu = new CpuSpec(HardwareEra.ADVANCED, CpuSocketId.LGA_1700, 8, 3200, 125, false)
                .on(Microarchitectures.ALDER_LAKE, "").withEfficiencyCores(8, 2400, Microarchitectures.GRACEMONT);
        assertEquals(2640, new Overclock(10, 0).of(cpu).design().efficiencyMhz());
    }

    @Test
    void watts_growWithTheSquareOfTheVoltage() {
        assertEquals(100, new Overclock(0, 0).watts(100));
        assertEquals(144, new Overclock(0, 250).watts(100));
        assertEquals(173, new Overclock(20, 250).watts(100));
    }

    @Test
    void holds_moreVoltageAndColdHoldAFasterClock() {
        final int plain = Overclock.STOCK.holds(HardwareEra.STANDARD, false, ON_AIR);
        assertTrue(new Overclock(0, 200).holds(HardwareEra.STANDARD, false, ON_AIR) > plain);
        assertTrue(Overclock.STOCK.holds(HardwareEra.STANDARD, false, ON_NITROGEN) > plain + 20);
        assertTrue(Overclock.STOCK.holds(HardwareEra.STANDARD, true, ON_AIR) > plain);
        assertTrue(Overclock.STOCK.holds(HardwareEra.ADVANCED, false, ON_AIR) < plain);
    }

    @Test
    void verdict_goesFromHoldingToNeverStarting() {
        final int holds = Overclock.STOCK.holds(HardwareEra.STANDARD, false, ON_AIR);
        assertEquals(Overclock.Verdict.HOLDS, new Overclock(holds, 0).verdict(HardwareEra.STANDARD, false, ON_AIR));
        assertEquals(Overclock.Verdict.SHAKES,
                new Overclock(holds + 3, 0).verdict(HardwareEra.STANDARD, false, ON_AIR));
        assertEquals(Overclock.Verdict.DEAD,
                new Overclock(holds + 20, 0).verdict(HardwareEra.STANDARD, false, ON_AIR));
    }

    @Test
    void crashChance_isNoneWhileItHolds() {
        final int holds = Overclock.STOCK.holds(HardwareEra.STANDARD, false, ON_AIR);
        assertEquals(0.0, new Overclock(holds, 0).crashChance(HardwareEra.STANDARD, false, ON_AIR));
        assertEquals(0.01, new Overclock(holds + 3, 0).crashChance(HardwareEra.STANDARD, false, ON_AIR), 1e-9);
    }

    @Test
    void within_keepsALockedProcessorToItsBus() {
        assertEquals(Overclock.MOST_LOCKED, new Overclock(40, 100).within(false).clock());
        assertEquals(40, new Overclock(40, 100).within(true).clock());
    }

    @Test
    void settings_areClampedToWhatTheFirmwareSets() {
        assertEquals(new Overclock(Overclock.MOST_UNLOCKED, Overclock.MOST_VOLTS), new Overclock(9_000, 9_000));
        assertEquals(new Overclock(Overclock.LEAST_CLOCK, Overclock.LEAST_VOLTS), new Overclock(-9_000, -9_000));
    }
}
