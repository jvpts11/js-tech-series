/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather.cycle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WeatherCycleTest {

    /* Clear now, the rain ten ticks off, the thunder far off. */
    private static final WeatherTimers RAIN_SOON = new WeatherTimers(0, 100_000, 10, false, false);
    private static final double REDRAW = 0.12;

    @Test
    void run_rainStartsWhenItsTimerRunsOutAndTakesItsLengthFromThePlan() {
        final WeatherPlan plan = new WeatherPlan(Map.of(WeatherDraw.RAIN_LENGTH, List.of(50)), 0L);
        final WeatherCycle.Run run = WeatherCycle.run(RAIN_SOON, plan, 40);
        assertEquals(List.of(new WeatherCycle.Stretch(0, 10, Sky.CLEAR), new WeatherCycle.Stretch(10, 40, Sky.RAIN)),
                run.stretches());
        assertEquals(List.of(11), run.drawnAt().get(WeatherDraw.RAIN_LENGTH));
        assertEquals(40, run.reached());
    }

    @Test
    void run_endsTheRainAfterTheLengthItTook() {
        final WeatherPlan plan = new WeatherPlan(Map.of(WeatherDraw.RAIN_LENGTH, List.of(50),
                WeatherDraw.RAIN_DELAY, List.of(1_000)), 0L);
        final List<WeatherCycle.Stretch> stretches = WeatherCycle.run(RAIN_SOON, plan, 100).stretches();
        assertEquals(new WeatherCycle.Stretch(10, 61, Sky.RAIN), stretches.get(1));
        assertEquals(new WeatherCycle.Stretch(61, 100, Sky.CLEAR), stretches.get(2));
    }

    @Test
    void run_stopsWhereThePlanRunsOutAndSaysHowFarItReached() {
        final WeatherCycle.Run run = WeatherCycle.run(RAIN_SOON, WeatherPlan.EMPTY, 40);
        assertEquals(10, run.reached());
        assertEquals(List.of(new WeatherCycle.Stretch(0, 10, Sky.CLEAR)), run.stretches());
    }

    @Test
    void outlook_isLessSureTheMoreDailyRedrawsASpellFacesNeverAboveSurest() {
        final WeatherCycle.Run run = new WeatherCycle.Run(List.of(
                new WeatherCycle.Stretch(0, WeatherCycle.DAY, Sky.CLEAR),
                new WeatherCycle.Stretch(2 * WeatherCycle.DAY, 3 * WeatherCycle.DAY, Sky.RAIN)), Map.of(),
                3 * WeatherCycle.DAY);
        final List<WeatherCycle.Span> spans = WeatherCycle.outlook(run, REDRAW);
        assertEquals(WeatherCycle.SUREST, spans.get(0).sure(), 1e-9);
        assertEquals((1.0 - REDRAW) * (1.0 - REDRAW), spans.get(1).sure(), 1e-9);
        assertEquals(Sky.RAIN, spans.get(1).sky());
    }

    @Test
    void rerolled_neverChangesWhatTheNextDayTakesAndRedrawsTheRest() {
        // Rain at tick 10, its length drawn at tick 11, then a wait drawn at tick 20 012: both fall within the day.
        final WeatherPlan plan = new WeatherPlan(Map.of(
                WeatherDraw.RAIN_LENGTH, List.of(20_000, 15_000),
                WeatherDraw.RAIN_DELAY, List.of(50_000, 60_000),
                WeatherDraw.THUNDER_DELAY, List.of(30_000),
                WeatherDraw.THUNDER_LENGTH, List.of(5_000)), 0L);
        final WeatherPlan next = WeatherCycle.rerolled(RAIN_SOON, plan, REDRAW, () -> 0.0, bound -> 0);
        assertEquals(List.of(20_000, WeatherDraw.RAIN_LENGTH.least()), next.of(WeatherDraw.RAIN_LENGTH));
        assertEquals(List.of(50_000, WeatherDraw.RAIN_DELAY.least()), next.of(WeatherDraw.RAIN_DELAY));
        assertEquals(List.of(WeatherDraw.THUNDER_DELAY.least()), next.of(WeatherDraw.THUNDER_DELAY));
        assertEquals(List.of(WeatherDraw.THUNDER_LENGTH.least()), next.of(WeatherDraw.THUNDER_LENGTH));
    }

    @Test
    void rerolled_keepsEverythingWhenTheChanceNeverFalls() {
        final WeatherPlan plan = new WeatherPlan(Map.of(WeatherDraw.RAIN_DELAY, List.of(50_000, 60_000)), 0L);
        assertEquals(plan, WeatherCycle.rerolled(RAIN_SOON, plan, REDRAW, () -> 0.99, bound -> 0));
    }
}
