/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ForecastTest {

    private static final List<Long> FALLING = List.of(310L, 300L, 290L, 280L, 270L, 260L, 250L);

    @Test
    void ahead_carriesTheRecentTrendForward() {
        assertEquals(220L, Forecast.ahead(FALLING, 3));
        assertEquals(250L, Forecast.ahead(FALLING, 0), "today is the last reading");
        assertEquals(0L, Forecast.ahead(FALLING, 1_000), "never below none");
    }

    @Test
    void ahead_holdsASingleReadingAndIsNothingForNone() {
        assertEquals(42L, Forecast.ahead(List.of(42L), 5));
        assertEquals(0L, Forecast.ahead(List.of(), 5));
    }

    @Test
    void daysUntilBelow_isTheFirstDayTheStockFallsUnderTheThreshold() {
        assertEquals(3, Forecast.daysUntilBelow(FALLING, 225L, 7));
        assertEquals(-1, Forecast.daysUntilBelow(FALLING, 100L, 7), "not within a week");
    }

    @Test
    void horizon_isHowFarTheArchitectureLooks() {
        assertEquals(7, Forecast.horizon(Architecture.RNN, 30));
        assertEquals(30, Forecast.horizon(Architecture.LSTM, 90));
        assertEquals(3, Forecast.horizon(Architecture.SSM, 3));
        assertEquals(0, Forecast.horizon(Architecture.CNN, 3), "a generator does not forecast");
    }
}
