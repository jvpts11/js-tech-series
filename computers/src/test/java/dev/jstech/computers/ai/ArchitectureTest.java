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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    @Test
    void largestWindow_letsEachErasArchitecturesReachThatErasItems() {
        assertTrue(ContextWindow.fits(3_000L, Architecture.MLP.largestWindow()), "the Vintage's stone");
        assertTrue(ContextWindow.fits(150_000L, Architecture.DBN.largestWindow()), "the Transition's iron");
        assertTrue(ContextWindow.fits(600_000L, Architecture.VAE.largestWindow()), "the Standard's gold");
        assertTrue(ContextWindow.fits(600_000L, Architecture.GAN.largestWindow()), "the Standard's gold");
        assertTrue(ContextWindow.fits(3_000_000L, Architecture.MOE.largestWindow()), "the Advanced's diamond");
    }

    @Test
    void largestWindow_keepsTheOldArchitecturesOnCheapItems() {
        assertFalse(ContextWindow.fits(150_000L, Architecture.CNN.largestWindow()), "no iron on a CNN");
        assertFalse(ContextWindow.fits(3_000_000L, Architecture.GAN.largestWindow()), "no diamond on a GAN");
        assertFalse(ContextWindow.fits(30_000_000L, Architecture.MOE.largestWindow()), "netherite wants a large one");
        assertTrue(ContextWindow.fits(30_000_000L, Architecture.DIFFUSION.largestWindow()), "the natural way");
    }

    @Test
    void role_tellsTheForecastersFromTheGenerators() {
        assertFalse(Architecture.RNN.generates());
        assertTrue(Architecture.LSTM.forecasts());
        assertTrue(Architecture.TRANSFORMER.generates() && Architecture.TRANSFORMER.forecasts(), "it does both");
        assertFalse(Architecture.CNN.forecasts());
    }

    @Test
    void named_readsBackEveryArchitectureAndNothingElse() {
        for (final Architecture a : Architecture.values()) {
            assertEquals(a, Architecture.named(a.serializedName()));
        }
        assertNull(Architecture.named("perceptron"));
    }

    @Test
    void windowBytes_isNothingOnAnMlpAndMuchOnALargeTransformer() {
        assertEquals(0L, Architecture.MLP.windowBytes(4_096L, 2_000L));
        final long sevenB = 7_000_000_000L;
        final long bytes = Architecture.TRANSFORMER.windowBytes(32_768L, sevenB);
        assertEquals(32_768L * (sevenB / 16_384L), bytes, "about 14 GB of KV cache");
        assertTrue(Architecture.SSM.windowBytes(32_768L, sevenB) < bytes / 50L, "an SSM's window is cheap");
    }

    @Test
    void availableIn_isFromTheArchitecturesOwnEra() {
        assertTrue(Architecture.MLP.availableIn(HardwareEra.VINTAGE));
        assertFalse(Architecture.TRANSFORMER.availableIn(HardwareEra.STANDARD));
        assertTrue(Architecture.TRANSFORMER.availableIn(HardwareEra.EXA));
    }
}
