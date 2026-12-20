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

class SkyTest {

    @Test
    void of_noRainIsClearWhateverTheThunderFlagSays() {
        assertEquals(Sky.CLEAR, Sky.of(false, false));
        assertEquals(Sky.CLEAR, Sky.of(false, true));
    }

    @Test
    void of_rainIsRainAndRainWithThunderIsThunder() {
        assertEquals(Sky.RAIN, Sky.of(true, false));
        assertEquals(Sky.THUNDER, Sky.of(true, true));
    }
}
