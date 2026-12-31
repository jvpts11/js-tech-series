/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.gui.layout.GuiLayout;
import org.junit.jupiter.api.Test;

class WeatherLayoutTest {

    @Test
    void forecast_isCleanAtTheWindowsSize() {
        final GuiLayout layout = WeatherLayout.forecast(WeatherLayout.WIDTH, WeatherLayout.HEIGHT);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", outside " + layout.outOfBounds());
    }

    @Test
    void settings_noFieldTouchesTheNextAtTheWindowsSize() {
        final GuiLayout layout = WeatherLayout.settings(WeatherLayout.WIDTH, WeatherLayout.HEIGHT);
        assertTrue(layout.isClean(), () -> "overlaps " + layout.overlaps() + ", outside " + layout.outOfBounds());
    }

    @Test
    void cardX_theLastCardFitsTheWindow() {
        assertTrue(WeatherLayout.cardX(WeatherLayout.DAYS - 1) + WeatherLayout.CARD_W <= WeatherLayout.WIDTH);
    }
}
