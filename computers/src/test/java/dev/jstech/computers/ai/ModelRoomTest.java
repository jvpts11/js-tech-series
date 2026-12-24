/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ModelRoomTest {

    private static final long STANDARD_VAULT = 20_000_000_000L;
    private static final long ADVANCED_VAULT = 200_000_000_000L;
    private static final long EXA_VAULT = 2_000_000_000_000L;
    private static final Map<Era, Long> VAULTS = Map.of(HardwareEra.STANDARD, STANDARD_VAULT, HardwareEra.ADVANCED,
            ADVANCED_VAULT, HardwareEra.EXA, EXA_VAULT);

    @Test
    void window_keepsEveryArchitectureWithinItsEra() {
        VAULTS.forEach((era, parameters) -> {
            for (final Architecture each : Architecture.all()) {
                final long window = ModelRoom.window(each, parameters, era);
                assertTrue(WeightWriting.bytes(parameters) + each.windowBytes(window, parameters)
                        <= ModelRoom.of(era), each.serializedName() + " of the " + era.path());
                assertTrue(!each.generates() || window >= 4_096L, "with a window worth having");
                assertTrue(window <= each.largestWindow(), "never longer than it takes");
            }
        });
    }

    @Test
    void window_isTheLargestWhereThereIsRoomForIt() {
        assertEquals(Architecture.VAE.largestWindow(),
                ModelRoom.window(Architecture.VAE, STANDARD_VAULT, HardwareEra.STANDARD));
        assertEquals(Architecture.TRANSFORMER.largestWindow(),
                ModelRoom.window(Architecture.TRANSFORMER, 100_000_000L, HardwareEra.ADVANCED));
    }

    @Test
    void window_isShorterOnTheHardwareOfAnEarlierEra() {
        final long standard = ModelRoom.window(Architecture.TRANSFORMER, STANDARD_VAULT, HardwareEra.STANDARD);
        assertTrue(ContextWindow.fits(150_000L, standard), "iron's");
        assertTrue(standard < ModelRoom.window(Architecture.TRANSFORMER, STANDARD_VAULT, HardwareEra.ADVANCED));
    }

    @Test
    void window_isNoneWhereNotEvenTheWeightsFit() {
        assertEquals(0L, ModelRoom.window(Architecture.CNN, EXA_VAULT, HardwareEra.STANDARD));
    }

    @Test
    void eraOf_isWhereItWasFoundOrTheFirstAfterThatHoldsIt() {
        assertEquals(HardwareEra.STANDARD, ModelRoom.eraOf(HardwareEra.VINTAGE, Architecture.CNN, STANDARD_VAULT));
        assertEquals(HardwareEra.ADVANCED, ModelRoom.eraOf(HardwareEra.ADVANCED, Architecture.CNN, STANDARD_VAULT));
        assertEquals(HardwareEra.ADVANCED, ModelRoom.eraOf(HardwareEra.STANDARD, Architecture.MOE, ADVANCED_VAULT));
        assertEquals(HardwareEra.EXA, ModelRoom.eraOf(HardwareEra.STANDARD, Architecture.MOE, 2L * EXA_VAULT));
        assertEquals(HardwareEra.EXA, ModelRoom.eraOf(HardwareEra.EXA, Architecture.CNN, STANDARD_VAULT));
    }

    /* A model found before windows were fitted to an era has its architecture's largest: a rack loads that too. */
    @Test
    void theLargestWindowOfTheLargestFoundModel_loadsOnTheLargestRack() {
        for (final Architecture each : List.of(Architecture.CNN, Architecture.DBN, Architecture.VAE, Architecture.GAN,
                Architecture.TRANSFORMER, Architecture.MOE, Architecture.SSM)) {
            assertTrue(WeightWriting.bytes(EXA_VAULT) + each.windowBytes(each.largestWindow(), EXA_VAULT)
                    <= ModelRoom.of(HardwareEra.EXA), each.serializedName());
        }
    }

    @Test
    void windowBytes_growWithTheModelUpToFourMegabytesAToken() {
        final long small = Architecture.TRANSFORMER.windowBytes(1L, 7_000_000_000L);
        final long middle = Architecture.TRANSFORMER.windowBytes(1L, 60_000_000_000L);
        assertTrue(small < middle && middle < 4L << 20, "the bigger the model, the dearer each token");
        assertEquals(4L << 20, Architecture.TRANSFORMER.windowBytes(1L, ADVANCED_VAULT));
        assertEquals(4L << 20, Architecture.TRANSFORMER.windowBytes(1L, EXA_VAULT), "and never dearer than that");
    }
}
