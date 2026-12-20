/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather.cycle;

import java.util.function.IntUnaryOperator;

/**
 * One of the four draws the game's weather makes when one of its timers runs out, with the range the game draws it
 * from: how long until it rains, how long it rains, how long until it thunders, how long it thunders, in ticks.
 */
public enum WeatherDraw {
    RAIN_DELAY(12_000, 180_000),
    RAIN_LENGTH(12_000, 24_000),
    THUNDER_DELAY(12_000, 180_000),
    THUNDER_LENGTH(3_600, 15_600);

    private final int least;
    private final int most;

    WeatherDraw(final int least, final int most) {
        this.least = least;
        this.most = most;
    }

    public int least() {
        return least;
    }

    public int most() {
        return most;
    }

    /**
     * A draw from the range, both ends included, as the game's own draws are; {@code below} answers a number from 0
     * up to the bound it is given, left out.
     */
    public int draw(final IntUnaryOperator below) {
        return least + below.applyAsInt(most - least + 1);
    }
}
