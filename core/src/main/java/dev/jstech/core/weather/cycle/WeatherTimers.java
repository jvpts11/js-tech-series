/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather.cycle;

/**
 * The game's weather as it stands: the clear spell a command set, the thunder's and the rain's timers, and whether it
 * thunders and rains now. Everything the weather does next follows from these and the draws still to come.
 */
public record WeatherTimers(int clear, int thunder, int rain, boolean thundering, boolean raining) {

    /** The sky these make now. */
    public Sky sky() {
        return Sky.of(raining, thundering);
    }
}
