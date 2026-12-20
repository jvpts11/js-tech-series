/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather.cycle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WeatherDrawTest {

    @Test
    void draw_lowestAnswerIsTheRangesLeastEnd() {
        for (final WeatherDraw draw : WeatherDraw.values()) {
            assertEquals(draw.least(), draw.draw(bound -> 0), draw.name());
        }
    }

    @Test
    void draw_highestAnswerIsTheRangesMostEndIncluded() {
        for (final WeatherDraw draw : WeatherDraw.values()) {
            assertEquals(draw.most(), draw.draw(bound -> bound - 1), draw.name());
        }
    }

    @Test
    void ranges_areTheGamesOwn() {
        assertEquals(12_000, WeatherDraw.RAIN_DELAY.least());
        assertEquals(180_000, WeatherDraw.RAIN_DELAY.most());
        assertEquals(12_000, WeatherDraw.RAIN_LENGTH.least());
        assertEquals(24_000, WeatherDraw.RAIN_LENGTH.most());
        assertEquals(3_600, WeatherDraw.THUNDER_LENGTH.least());
        assertEquals(15_600, WeatherDraw.THUNDER_LENGTH.most());
    }
}
