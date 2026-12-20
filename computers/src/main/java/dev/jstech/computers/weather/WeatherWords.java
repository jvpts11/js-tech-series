/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.weather;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.weather.cycle.Sky;
import java.util.Locale;

/**
 * What a day's sky does, in words, as the Weather program's cards and a site's weather line say it: clear all day,
 * rain from a time, thunder between two.
 */
@TextHolder
public final class WeatherWords {

    public static final TextKey CLEAR_ALL_DAY = TextKey.of("jsc.weather.clear_all_day", "Clear all day");
    public static final TextKey CLEAR = TextKey.of("jsc.weather.clear", "Clear");
    public static final TextKey RAIN_ALL_DAY = TextKey.of("jsc.weather.rain_all_day", "Rain all day");
    public static final TextKey RAIN_BETWEEN = TextKey.of("jsc.weather.rain_between", "Rain %s to %s");
    public static final TextKey RAIN_FROM = TextKey.of("jsc.weather.rain_from", "Rain from %s");
    public static final TextKey RAIN_UNTIL = TextKey.of("jsc.weather.rain_until", "Rain until %s");
    public static final TextKey THUNDER_ALL_DAY = TextKey.of("jsc.weather.thunder_all_day", "Thunder all day");
    public static final TextKey THUNDER_BETWEEN = TextKey.of("jsc.weather.thunder_between", "Thunder %s to %s");
    public static final TextKey THUNDER_FROM = TextKey.of("jsc.weather.thunder_from", "Thunder from %s");
    public static final TextKey THUNDER_UNTIL = TextKey.of("jsc.weather.thunder_until", "Thunder until %s");

    private WeatherWords() {
    }

    /** What the sky does on {@code day}, in words. */
    public static Text describe(final WeatherDays.Day day) {
        final String from = clock(day.fromMinutes());
        final String to = clock(day.toMinutes());
        final boolean thunder = day.sky() == Sky.THUNDER;
        return switch (day.shape()) {
            case CLEAR -> CLEAR.text();
            case ALL_DAY -> (day.sky() == Sky.CLEAR ? CLEAR_ALL_DAY : thunder ? THUNDER_ALL_DAY : RAIN_ALL_DAY).text();
            case FROM -> (thunder ? THUNDER_FROM : RAIN_FROM).with(from);
            case UNTIL -> (thunder ? THUNDER_UNTIL : RAIN_UNTIL).with(to);
            case BETWEEN -> (thunder ? THUNDER_BETWEEN : RAIN_BETWEEN).with(from, to);
        };
    }

    /** A clock's minutes past midnight, as HH:MM. */
    public static String clock(final int minutes) {
        return String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60);
    }
}
