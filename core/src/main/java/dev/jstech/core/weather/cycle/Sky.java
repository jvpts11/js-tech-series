/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather.cycle;

/** What the sky holds over a stretch of the game's own weather: clear, rain, or a storm, which is rain with thunder. */
public enum Sky {
    CLEAR,
    RAIN,
    THUNDER;

    /**
     * The sky the game's two flags make: thunder only storms while it rains, as the game draws it, so thunder without
     * rain is a clear sky.
     */
    public static Sky of(final boolean raining, final boolean thundering) {
        if (!raining) {
            return CLEAR;
        }
        return thundering ? THUNDER : RAIN;
    }
}
