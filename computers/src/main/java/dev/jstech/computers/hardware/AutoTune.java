/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;

/**
 * What a board that tunes a processor by itself sets it to: the fastest clock that holds with a little to spare, on no
 * more voltage than its cooler takes the heat of. It is what an owner would come to after an afternoon of trying, less
 * the last few hundredths.
 */
public final class AutoTune {

    /* How far under what holds it stays, in hundredths, and how much of the cooler it uses, in hundredths. */
    private static final int TO_SPARE = 2;
    private static final int OF_THE_COOLER = 90;
    /* The most voltage it dares over the processor's own: under a room's air, and over liquid nitrogen. */
    private static final int DARES = 150;
    private static final int DARES_IN_THE_COLD = 400;
    private static final int COLD = 0;

    private AutoTune() {
    }

    /**
     * The settings for a processor of {@code era} at {@code celsius}.
     *
     * @param cheapest    whether it is one of the bottom of its maker's line
     * @param unlocked    whether its clock is open, or only the bus can be pushed
     * @param stockWatts  what it makes as it was sold
     * @param coolerWatts what its cooler takes away; 0 when that is not known
     */
    public static Overclock best(final Era era, final boolean cheapest, final boolean unlocked, final double celsius,
                                 final int stockWatts, final int coolerWatts) {
        Overclock best = Overclock.STOCK;
        final int dares = celsius < COLD ? DARES_IN_THE_COLD : DARES;
        for (int millivolts = 0; millivolts <= dares; millivolts += Overclock.VOLT_STEP) {
            final int holds = new Overclock(0, millivolts).holds(era, cheapest, celsius) - TO_SPARE;
            final Overclock tried = new Overclock(Math.max(0, holds), millivolts).within(unlocked);
            if (coolerWatts > 0 && tried.watts(stockWatts) * 100 > coolerWatts * OF_THE_COOLER) {
                break;
            }
            if (tried.clock() > best.clock()) {
                best = tried;
            }
        }
        return best;
    }
}
