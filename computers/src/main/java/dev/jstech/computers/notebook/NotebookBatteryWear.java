/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

/**
 * How a notebook's battery holds and wears (computers/docs/design/power.md): its charge kept as a share of what it
 * holds full, so one battery of an era fits every notebook of it; it holds less the more full charges it has been
 * through, four parts in ten thousand a charge, down to half of new at the worst (estimates, weighed in play).
 *
 * <p>Pure: no part of the game.
 */
public final class NotebookBatteryWear {

    /** A full battery's charge, in millionths. */
    public static final int FULL = 1_000_000;
    /*
     * A charge cycle's millionths, what the cycles are counted in: fine enough that a tick of a charger, a few joules
     * into tens of thousands, still counts, as a battery charged a tick at a time wears as one charged at once.
     */
    private static final double MICRO = 1_000_000.0;
    private static final double JOULES_A_WATT_HOUR = 3600.0;
    /* What one full charge takes off what it holds, and the least it ever holds of new. */
    private static final double WEAR_A_CYCLE = 0.0004;
    private static final double LEAST_HEALTH = 0.5;

    private NotebookBatteryWear() {
    }

    /** What share of new a battery holds after {@code cyclesMicro} millionths of full charges. */
    public static double health(final int cyclesMicro) {
        return Math.max(LEAST_HEALTH, 1.0 - WEAR_A_CYCLE * cyclesMicro / MICRO);
    }

    /** How many full charges {@code cyclesMicro} millionths of them are, as a battery's tooltip counts them. */
    public static int fullCycles(final int cyclesMicro) {
        return (int) (cyclesMicro / MICRO);
    }

    /** What a battery of {@code wattHours} new holds after {@code cyclesMicro}, in joules. */
    public static long capacityJoules(final double wattHours, final int cyclesMicro) {
        return Math.round(wattHours * JOULES_A_WATT_HOUR * health(cyclesMicro));
    }

    /** The joules {@code millionths} of a battery holding {@code capacity} full is. */
    public static long joules(final int millionths, final long capacity) {
        return capacity * Math.max(0, Math.min(FULL, millionths)) / FULL;
    }

    /** The share of a battery holding {@code capacity} full that {@code joules} is, in millionths. */
    public static int millionths(final long joules, final long capacity) {
        return capacity <= 0L ? 0 : (int) Math.max(0L, Math.min(FULL, joules * FULL / capacity));
    }

    /**
     * The millionths of cycles a battery holding {@code capacity} has been through, from {@code cyclesMicro}, once
     * {@code charged} more joules went into it; at most what an int counts, long past the least it ever holds.
     */
    public static int cyclesAfter(final int cyclesMicro, final long charged, final long capacity) {
        return capacity <= 0L ? cyclesMicro : (int) Math.min(Integer.MAX_VALUE,
                cyclesMicro + Math.round(charged * MICRO / capacity));
    }
}
