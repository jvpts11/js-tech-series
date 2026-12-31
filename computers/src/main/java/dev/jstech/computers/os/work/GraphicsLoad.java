/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.work;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;

/**
 * How much of a graphics card a program that draws keeps busy (computers/docs/design/programs.md). What a program asks
 * is said against the middle card of its machine's era, the one it was made for: a better card does the same drawing
 * with less of itself, and an older one with more, until it has no more to give and what it draws slows down. Pure.
 */
public final class GraphicsLoad {

    /** All a card can do, in thousandths. */
    public static final int WHOLE = 1_000;
    /**
     * What a second of drawing on the middle card of an era comes to, in the dots a program's own canvas draws: first
     * estimate, to tune in play.
     */
    public static final long DOTS_A_SECOND = 2_000_000L;

    /* What the middle card of each era can do, in the items a tick a card's power is counted in. */
    private static final EraTable<Long> MADE_FOR = EraTable.of(2L)
            .from(HardwareEra.LEGACY, 60L)
            .from(HardwareEra.TRANSITION, 300L)
            .from(HardwareEra.STANDARD, 1_000L)
            .from(HardwareEra.ADVANCED, 9_000L)
            .from(HardwareEra.EXA, 38_000L)
            .from(HardwareEra.SINGULARITY, 120_000L);

    private GraphicsLoad() {
    }

    /**
     * The share of a card of {@code power} that work of {@code permille} of an era's middle card takes, in thousandths;
     * past {@link #WHOLE} it is more than the card can do. Work there is never takes less than one, and a machine with
     * no card to draw with, of power 0, takes none.
     */
    public static int onCard(final int permille, final Era era, final long power) {
        if (permille <= 0 || power <= 0L) {
            return 0;
        }
        return (int) Math.clamp(Math.round((double) permille * MADE_FOR.get(era) / power), 1L, 1_000_000L);
    }

    /** What {@code dots} of drawing a second takes of an era's middle card, in thousandths. */
    public static int ofDots(final double dots) {
        return dots <= 0.0 ? 0 : (int) Math.clamp(Math.ceil(dots * WHOLE / DOTS_A_SECOND), 1.0, 1_000_000.0);
    }

    /** The pace drawing goes at when all of it together asks {@code permille} of the card, in hundredths, 100 whole. */
    public static int pacePercent(final int permille) {
        return permille <= WHOLE ? 100 : Math.max(1, 100 * WHOLE / permille);
    }
}
