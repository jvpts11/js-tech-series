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

class WeatherTimersTest {

    @Test
    void sky_isTheSkyItsTwoFlagsMake() {
        assertEquals(Sky.CLEAR, new WeatherTimers(100, 0, 0, true, false).sky());
        assertEquals(Sky.RAIN, new WeatherTimers(0, 50, 50, false, true).sky());
        assertEquals(Sky.THUNDER, new WeatherTimers(0, 50, 50, true, true).sky());
    }
}
