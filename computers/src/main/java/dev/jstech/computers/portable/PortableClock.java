/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import java.util.Locale;

/**
 * The world's time and day as the portables show them (computers/docs/design/wireless.md): the time on the
 * twenty-four hour clock, the world's day starting at six in the morning, and the date as the day's number, counting
 * from one.
 *
 * <p>Pure: no part of the game.
 */
public final class PortableClock {

    private static final long TICKS_A_DAY = 24_000L;
    private static final long TICKS_AN_HOUR = 1_000L;
    private static final int MINUTES_AN_HOUR = 60;
    private static final int HALF_A_DAY = 12;
    private static final int MINUTES_A_DAY = 24 * MINUTES_AN_HOUR;
    /* The world's day starts at six in the morning. */
    private static final int DAWN = 6 * MINUTES_AN_HOUR;

    private PortableClock() {
    }

    /** The time of day {@code dayTime} as {@code 07:42}. */
    public static String time(final long dayTime) {
        final long into = Math.floorMod(dayTime, TICKS_A_DAY);
        final int minutes = (int) ((into * MINUTES_AN_HOUR / TICKS_AN_HOUR + DAWN) % MINUTES_A_DAY);
        return String.format(Locale.ROOT, "%02d:%02d", minutes / MINUTES_AN_HOUR, minutes % MINUTES_AN_HOUR);
    }

    /** The time of day {@code dayTime}, on a clock that counts to twenty-four or to twelve twice. */
    public static String time(final long dayTime, final boolean twentyFour) {
        return ofMinute(PortableTimes.minuteOf(dayTime), twentyFour);
    }

    /** The minute {@code minute} of the day, counted from midnight, as {@code 07:42}. */
    public static String ofMinute(final int minute) {
        return ofMinute(minute, true);
    }

    /** The minute {@code minute} of the day as {@code 19:42}, or as {@code 7:42} on a clock of twelve hours. */
    public static String ofMinute(final int minute, final boolean twentyFour) {
        final int hour = minute / MINUTES_AN_HOUR;
        return twentyFour ? String.format(Locale.ROOT, "%02d:%02d", hour, minute % MINUTES_AN_HOUR)
                : String.format(Locale.ROOT, "%d:%02d", (hour + HALF_A_DAY - 1) % HALF_A_DAY + 1,
                minute % MINUTES_AN_HOUR);
    }

    /** Whether the minute {@code minute} of the day is after noon, which a clock of twelve hours says beside it. */
    public static boolean afterNoon(final int minute) {
        return minute / MINUTES_AN_HOUR >= HALF_A_DAY;
    }

    /** The day of {@code dayTime}, counting from zero, as every clock of the machines counts it. */
    public static long day(final long dayTime) {
        return Math.floorDiv(dayTime, TICKS_A_DAY);
    }
}
