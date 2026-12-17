/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.helm;

import java.util.Locale;

/**
 * The times a cluster writes, from game ticks: an age in game days, hours or minutes ("41d", "5h", "12m"), and a time
 * of day on the world's clock ("16:02"), a game day starting at six in the morning as the world's does.
 *
 * <p>Pure: no Minecraft in it.
 */
public final class HelmClock {

    private static final long TICKS_A_DAY = 24_000L;
    private static final long TICKS_AN_HOUR = 1_000L;
    private static final int MORNING = 6;

    private HelmClock() {
    }

    /** How long ago {@code since} was at {@code now}. */
    public static String age(final long since, final long now) {
        final long ticks = Math.max(0L, now - since);
        if (ticks >= TICKS_A_DAY) {
            return ticks / TICKS_A_DAY + "d";
        }
        if (ticks >= TICKS_AN_HOUR) {
            return ticks / TICKS_AN_HOUR + "h";
        }
        return ticks * 60L / TICKS_AN_HOUR + "m";
    }

    /** The world's time of day at {@code tick}. */
    public static String clock(final long tick) {
        final long inDay = Math.floorMod(tick, TICKS_A_DAY);
        final long hours = (inDay / TICKS_AN_HOUR + MORNING) % 24L;
        final long minutes = inDay % TICKS_AN_HOUR * 60L / TICKS_AN_HOUR;
        return String.format(Locale.ROOT, "%02d:%02d", hours, minutes);
    }
}
