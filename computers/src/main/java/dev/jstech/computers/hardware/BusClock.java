/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;

/**
 * A processor's clock as a board makes it: its bus times a ratio, which is how a firmware of any age names it. The
 * game keeps the clock alone, so the bus is the one the boards of the processor's age ran at that its clock is a whole
 * or a half multiple of: a 2400 MHz processor of the Legacy is 200 MHz twelve times, one of the Transition 266 nine
 * times, and from the Standard on every board runs at 100.
 *
 * @param bus   the bus, in megahertz
 * @param ratio how many times over it the processor runs, to a half
 */
public record BusClock(int bus, double ratio) {

    /* The buses of each age's boards, the commonest first, in megahertz. */
    private static final EraTable<int[]> BUSES = EraTable.of(new int[] {66, 60, 50, 33, 25})
            .from(HardwareEra.LEGACY, new int[] {200, 133, 166, 100, 66})
            .from(HardwareEra.TRANSITION, new int[] {266, 200, 333, 133})
            .from(HardwareEra.STANDARD, new int[] {100});
    /* How far from a half multiple a clock may be and still be one: buses are named without their thirds. */
    private static final double NEAR = 0.012;

    /** How a board of {@code era} makes {@code mhz}. */
    public static BusClock of(final int mhz, final Era era) {
        BusClock best = new BusClock(Math.max(1, mhz), 1);
        double off = Double.MAX_VALUE;
        for (final int bus : BUSES.get(era)) {
            if (bus > mhz) {
                continue;
            }
            final double ratio = Math.max(1, Math.round(mhz * 2.0 / bus) / 2.0);
            final double error = Math.abs(ratio * bus - mhz) / mhz;
            if (error <= NEAR) {
                return new BusClock(bus, ratio);
            }
            if (error < off) {
                off = error;
                best = new BusClock(bus, ratio);
            }
        }
        return best;
    }

    /** The bus with the clock pushed {@code clock} hundredths, the ratio left as it is. */
    public int busAt(final int clock) {
        return (int) Math.round(this.bus * (100 + clock) / 100.0);
    }

    /** The ratio with the clock pushed {@code clock} hundredths, the bus left as it is. */
    public double ratioAt(final int clock) {
        return Math.round(this.ratio * (100 + clock) / 10.0) / 10.0;
    }
}
