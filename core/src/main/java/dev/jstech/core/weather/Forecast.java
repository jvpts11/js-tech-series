/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather;

import dev.jstech.core.weather.cycle.WeatherCycle;
import dev.jstech.core.world.event.WorldEvent;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

/**
 * A forecast of a dimension's weather made at the game time {@code at}: its spells in ticks from then, each with how
 * sure it is, the world events planned within its reach, and whether the weather is held (the weather cycle off, or
 * no sky), in which case its one spell is the sky as it is.
 */
@ApiStatus.Experimental
public record Forecast(long at, List<WeatherCycle.Span> spans, List<WorldEvent> events, boolean held) {

    public Forecast {
        spans = List.copyOf(spans);
        events = List.copyOf(events);
    }

    /** How far the forecast reaches, in ticks from {@code at}. */
    public int reach() {
        return spans.isEmpty() ? 0 : spans.getLast().to();
    }
}
