/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ContextWindowTest {

    @Test
    void fits_isWhetherTheItemsTokensFitInTheWindow() {
        assertTrue(ContextWindow.fits(3_000L, 4_096L));
        assertFalse(ContextWindow.fits(150_000L, 16_384L));
        assertFalse(ContextWindow.fits(0L, 4_096L), "an item off the list fits nowhere");
    }

    @Test
    void itemsPerPass_isHowManyFitInOnePass() {
        assertEquals(5L, ContextWindow.itemsPerPass(3_000L, 16_384L));
        assertEquals(0L, ContextWindow.itemsPerPass(150_000L, 16_384L));
    }

    @Test
    void clamp_holdsANewModelsWindowToItsArchitecture() {
        assertEquals(4_096L, ContextWindow.clamp(Architecture.MLP, 1_000_000L));
        assertEquals(32_768L, ContextWindow.clamp(Architecture.TRANSFORMER, 32_768L));
        assertEquals(0L, ContextWindow.clamp(Architecture.LSTM, 32_768L), "a forecaster has no token window");
    }
}
