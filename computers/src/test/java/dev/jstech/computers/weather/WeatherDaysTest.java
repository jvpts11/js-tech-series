/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.weather.cycle.Sky;
import java.util.List;
import org.junit.jupiter.api.Test;

class WeatherDaysTest {

    private static final int DAY = WeatherDays.DAY;

    @Test
    void of_clearForecastReadsClearAllDay() {
        final List<WeatherDays.Day> days = WeatherDays.of(List.of(spell(0, 2 * DAY, Sky.CLEAR, 990)), 0L, 2 * DAY, 10);
        assertEquals(2, days.size());
        assertEquals(1L, days.getFirst().number());
        assertEquals(Sky.CLEAR, days.getFirst().sky());
        assertEquals(WeatherDays.Shape.ALL_DAY, days.getFirst().shape());
        assertTrue(days.getFirst().whole());
    }

    @Test
    void of_rainBetweenTwoTimesSaysBothOnTheClock() {
        final List<WeatherDays.Day> days = WeatherDays.of(List.of(spell(0, 3000, Sky.CLEAR, 990),
                spell(3000, 10_000, Sky.RAIN, 950), spell(10_000, DAY, Sky.CLEAR, 940)), 0L, DAY, 10);
        final WeatherDays.Day day = days.getFirst();
        assertEquals(Sky.RAIN, day.sky());
        assertEquals(WeatherDays.Shape.BETWEEN, day.shape());
        assertEquals(9 * 60, day.fromMinutes());
        assertEquals(16 * 60, day.toMinutes());
    }

    @Test
    void of_thunderOutweighsRain() {
        final List<WeatherDays.Day> days = WeatherDays.of(List.of(spell(0, 6000, Sky.RAIN, 990),
                spell(6000, 9000, Sky.THUNDER, 980), spell(9000, DAY, Sky.CLEAR, 970)), 0L, DAY, 10);
        assertEquals(Sky.THUNDER, days.getFirst().sky());
    }

    @Test
    void of_sureIsTheLeastOfTheDaysSpells() {
        final List<WeatherDays.Day> days = WeatherDays.of(List.of(spell(0, 6000, Sky.CLEAR, 990),
                spell(6000, DAY, Sky.RAIN, 700)), 0L, DAY, 10);
        assertEquals(700, days.getFirst().sure());
    }

    @Test
    void of_spellRunningPastTheReachIsFrom() {
        final List<WeatherDays.Day> days = WeatherDays.of(List.of(spell(0, 12_000, Sky.CLEAR, 990),
                spell(12_000, DAY, Sky.RAIN, 900)), 0L, DAY, 10);
        assertEquals(WeatherDays.Shape.FROM, days.getFirst().shape());
        assertEquals(18 * 60, days.getFirst().fromMinutes());
    }

    @Test
    void of_partOfTodayIsNotWhole() {
        final List<WeatherDays.Day> days = WeatherDays.of(List.of(spell(0, DAY, Sky.CLEAR, 990)), 12_000L, DAY, 10);
        assertEquals(2, days.size());
        assertFalse(days.getFirst().whole());
        assertEquals(WeatherDays.Shape.CLEAR, days.getFirst().shape());
    }

    @Test
    void of_stopsAtTheMostAsked() {
        assertEquals(3, WeatherDays.of(List.of(spell(0, 10 * DAY, Sky.CLEAR, 990)), 0L, 10 * DAY, 3).size());
    }

    @Test
    void clockMinutes_readsSixAtADaysFirstTick() {
        assertEquals(6 * 60, WeatherDays.clockMinutes(0L));
        assertEquals(0, WeatherDays.clockMinutes(18_000L));
        assertEquals(12 * 60, WeatherDays.clockMinutes(30_000L));
    }

    private static WeatherDays.Spell spell(final int from, final int to, final Sky sky, final int sure) {
        return new WeatherDays.Spell(from, to, sky, sure);
    }
}
