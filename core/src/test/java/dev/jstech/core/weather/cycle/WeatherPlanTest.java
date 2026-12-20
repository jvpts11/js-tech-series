/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather.cycle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WeatherPlanTest {

    @Test
    void filled_topsEveryDrawUpToKeptAndLeavesWhatItHadFirst() {
        final WeatherPlan plan = new WeatherPlan(Map.of(WeatherDraw.RAIN_LENGTH, List.of(20_000)), 0L)
                .filled(bound -> 0);
        for (final WeatherDraw draw : WeatherDraw.values()) {
            assertEquals(WeatherPlan.KEPT, plan.of(draw).size(), draw.name());
        }
        assertEquals(20_000, plan.of(WeatherDraw.RAIN_LENGTH).getFirst());
        assertEquals(WeatherDraw.RAIN_LENGTH.least(), plan.of(WeatherDraw.RAIN_LENGTH).get(1));
    }

    @Test
    void take_givesTheFirstValueAndKeepsTheRestInOrderToppedUp() {
        final WeatherPlan plan = new WeatherPlan(Map.of(WeatherDraw.RAIN_DELAY, List.of(30_000, 40_000)), 0L);
        final WeatherPlan.Taken taken = plan.take(WeatherDraw.RAIN_DELAY, bound -> 0);
        assertEquals(30_000, taken.value());
        assertEquals(40_000, taken.rest().of(WeatherDraw.RAIN_DELAY).getFirst());
        assertEquals(WeatherPlan.KEPT, taken.rest().of(WeatherDraw.RAIN_DELAY).size());
    }

    @Test
    void take_onAnEmptyPlanDrawsFirst() {
        final WeatherPlan.Taken taken = WeatherPlan.EMPTY.take(WeatherDraw.THUNDER_LENGTH, bound -> bound - 1);
        assertEquals(WeatherDraw.THUNDER_LENGTH.most(), taken.value());
    }

    @Test
    void redrawn_changesOnlyTheValueAtItsIndex() {
        final WeatherPlan plan = new WeatherPlan(Map.of(WeatherDraw.RAIN_LENGTH, List.of(20_000, 21_000, 22_000)),
                0L).redrawn(WeatherDraw.RAIN_LENGTH, 1, bound -> 0);
        assertEquals(List.of(20_000, WeatherDraw.RAIN_LENGTH.least(), 22_000), plan.of(WeatherDraw.RAIN_LENGTH));
    }

    @Test
    void rerolledOn_keepsTheDrawsAndNotesTheDay() {
        final WeatherPlan plan = new WeatherPlan(Map.of(WeatherDraw.RAIN_LENGTH, List.of(20_000)), 0L);
        final WeatherPlan rerolled = plan.rerolledOn(7L);
        assertEquals(7L, rerolled.rerolledOn());
        assertEquals(plan.draws(), rerolled.draws());
    }

    @Test
    void constructor_copiesWhatItIsHanded() {
        final List<Integer> values = new ArrayList<>(List.of(20_000));
        final WeatherPlan plan = new WeatherPlan(Map.of(WeatherDraw.RAIN_LENGTH, values), 0L);
        values.add(99);
        assertEquals(List.of(20_000), plan.of(WeatherDraw.RAIN_LENGTH));
        assertTrue(plan.of(WeatherDraw.THUNDER_DELAY).isEmpty(), "a draw it was not handed is there, empty");
    }
}
