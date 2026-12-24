/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;

/**
 * How big a model the machines of an era hold (computers/docs/design/ai.md): the video memory of an AI Rack of three AI
 * Servers, eight of the era's largest compute cards in each, joined by a GPU Interconnect Switch. A model that comes
 * ready made, as the ones found in the world, is given a window that fits there beside its weights, so there is always
 * hardware of its era that loads it whole.
 *
 * <p>Pure: no part of the game.
 */
public final class ModelRoom {

    private static final long GB = 1L << 30;
    /** The cards of a full AI Rack: three AI Servers, a switch and a Power Shelf fill its eight units. */
    public static final int CARDS = 3 * 8;
    /** The most video memory a compute card of each era has: the K40, the B300 and the MI355X, the BN200. */
    public static final long STANDARD_CARD = 12L * GB;
    public static final long ADVANCED_CARD = 288L * GB;
    public static final long EXA_CARD = 8_192L * GB;
    /* A window is given in steps of this many tokens. */
    private static final long STEP = 4_096L;

    private ModelRoom() {
    }

    /** The video memory of a full AI Rack of {@code era}, in bytes; the Standard's, the first, for one before it. */
    public static long of(final Era era) {
        final long card = era.isAtLeast(HardwareEra.EXA) ? EXA_CARD
                : era.isAtLeast(HardwareEra.ADVANCED) ? ADVANCED_CARD : STANDARD_CARD;
        return card * CARDS;
    }

    /**
     * The longest window a model of {@code parameters} on {@code architecture} has room for on the hardware of
     * {@code era}, beside its weights: the architecture's largest at most, and 0 where not even the weights fit.
     */
    public static long window(final Architecture architecture, final long parameters, final Era era) {
        final long room = of(era) - WeightWriting.bytes(parameters);
        if (room <= 0L) {
            return 0L;
        }
        final long perToken = architecture.windowBytes(1L, parameters);
        final long fits = perToken <= 0L ? architecture.largestWindow()
                : Math.min(architecture.largestWindow(), room / perToken);
        return fits >= architecture.largestWindow() || fits < STEP ? fits : fits - fits % STEP;
    }

    /**
     * The era whose hardware a model found in a place of {@code found} is made for: that one, or the first after it
     * that holds a model that big with a window worth having.
     */
    public static Era eraOf(final Era found, final Architecture architecture, final long parameters) {
        final long least = Math.min(STEP, architecture.largestWindow());
        if (HardwareEra.STANDARD.isAtLeast(found) && window(architecture, parameters, HardwareEra.STANDARD) >= least) {
            return HardwareEra.STANDARD;
        }
        return HardwareEra.ADVANCED.isAtLeast(found)
                && window(architecture, parameters, HardwareEra.ADVANCED) >= least ? HardwareEra.ADVANCED
                : HardwareEra.EXA;
    }
}
