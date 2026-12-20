/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.weather;

import dev.jstech.core.weather.cycle.Sky;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A forecast's spells summed up a day at a time, as the Weather program's cards show them
 * (computers/docs/design/servers-and-racks.md): the day's worst sky (thunder over rain over clear), when its first
 * spell of that sky starts and ends on the clock, and how sure the forecast is of the day, the least of its spells.
 * A day starts at six in the morning, as the game counts them. Pure: the program and its tests read it alike.
 */
public final class WeatherDays {

    /** A game day in ticks. */
    public static final int DAY = 24000;
    /* The clock reads six at a day's first tick. */
    private static final int FIRST_HOUR_TICKS = 6000;
    private static final int MINUTES_A_DAY = 1440;

    private WeatherDays() {
    }

    /**
     * The days the forecast reaches into, at most {@code most}: {@code spells} in ticks from the forecast's time,
     * {@code now} the day time at that moment, {@code reach} how far it sees in ticks.
     */
    public static List<Day> of(final List<Spell> spells, final long now, final int reach, final int most) {
        final List<Day> out = new ArrayList<>();
        if (reach <= 0) {
            return out;
        }
        final long firstDay = Math.floorDiv(now, DAY);
        final long lastDay = Math.floorDiv(now + reach - 1, DAY);
        for (long d = firstDay; d <= lastDay && out.size() < most; d++) {
            out.add(day(spells, now, reach, d));
        }
        return out;
    }

    /** The clock's minutes past midnight at day time {@code dayTime}. */
    public static int clockMinutes(final long dayTime) {
        final long tick = Math.floorMod(dayTime + FIRST_HOUR_TICKS, DAY);
        return (int) (tick * MINUTES_A_DAY / DAY);
    }

    /* Day {@code d}: the part of it the forecast sees, its worst sky, that sky's first spell, and how sure. */
    private static Day day(final List<Spell> spells, final long now, final int reach, final long d) {
        final long start = d * DAY - now;
        final long end = start + DAY;
        final long seenFrom = Math.max(start, 0);
        final long seenTo = Math.min(end, reach);
        final boolean whole = start >= 0 && end <= reach;
        Spell first = null;
        Sky worst = Sky.CLEAR;
        int sure = 1000;
        for (final Spell spell : spells) {
            if (spell.to() <= seenFrom || spell.from() >= seenTo) {
                continue;
            }
            sure = Math.min(sure, spell.sure());
            if (rank(spell.sky()) > rank(worst)) {
                worst = spell.sky();
                first = spell;
            }
        }
        if (first == null) {
            return new Day(d + 1, Sky.CLEAR, whole ? Shape.ALL_DAY : Shape.CLEAR, 0, 0, sure, whole);
        }
        // A spell already on when the seen part starts runs "until"; one still on when it ends runs "from".
        final boolean fromStart = first.from() <= seenFrom;
        final boolean toEnd = first.to() >= seenTo;
        final int from = clockMinutes(now + Math.max(first.from(), seenFrom));
        final int to = clockMinutes(now + Math.min(first.to(), seenTo));
        final Shape shape = fromStart && toEnd ? Shape.ALL_DAY : fromStart ? Shape.UNTIL
                : toEnd ? Shape.FROM : Shape.BETWEEN;
        return new Day(d + 1, worst, shape, from, to, sure, whole);
    }

    private static int rank(final Sky sky) {
        return switch (sky) {
            case CLEAR -> 0;
            case RAIN -> 1;
            case THUNDER -> 2;
        };
    }

    /** How a day's sky is said: all day, clear, from a time, until a time, or between two. */
    public enum Shape {
        ALL_DAY,
        CLEAR,
        FROM,
        UNTIL,
        BETWEEN
    }

    /** A spell of one sky from tick {@code from} to {@code to} after the forecast's time, sure in thousandths. */
    public record Spell(int from, int to, Sky sky, int sure) {

        public Spell {
            Objects.requireNonNull(sky, "sky");
        }
    }

    /**
     * A day as a card shows it: its number (the game's first day is 1), its worst sky, how it is said, the clock
     * minutes its spell starts and ends, how sure in thousandths, and whether the forecast sees the whole of it.
     */
    public record Day(long number, Sky sky, Shape shape, int fromMinutes, int toMinutes, int sure, boolean whole) {

        public Day {
            Objects.requireNonNull(sky, "sky");
            Objects.requireNonNull(shape, "shape");
        }
    }
}
