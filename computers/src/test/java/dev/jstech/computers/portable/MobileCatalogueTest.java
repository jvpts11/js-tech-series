/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import org.junit.jupiter.api.Test;

class MobileCatalogueTest {

    /* What a neural processor gives the AI a trillion operations a second. */
    private static final int AI_A_TOPS = 250;

    @Test
    void processors_holdEveryRowOfTheCatalogue() {
        assertEquals(114, MobileCatalogue.PROCESSORS.size());
    }

    @Test
    void graphics_holdEveryRowOfTheCatalogue() {
        assertEquals(137, MobileCatalogue.GRAPHICS.size());
    }

    @Test
    void names_areUniqueInEachList() {
        assertEquals(MobileCatalogue.PROCESSORS.size(),
                MobileCatalogue.PROCESSORS.stream().map(MobileProcessor::name).distinct().count());
        assertEquals(MobileCatalogue.GRAPHICS.size(),
                MobileCatalogue.GRAPHICS.stream().map(MobileGraphics::name).distinct().count());
    }

    @Test
    void era_isTheOneItsYearIsIn() {
        for (final MobileProcessor cpu : MobileCatalogue.PROCESSORS) {
            assertEquals(eraOf(cpu.year()), cpu.era(), cpu.name());
        }
        for (final MobileGraphics gpu : MobileCatalogue.GRAPHICS) {
            assertEquals(eraOf(gpu.year()), gpu.era(), gpu.name());
        }
    }

    @Test
    void capacity_growsWithCoresAndClockWithinADesign() {
        // Two chips of one design, both with performance cores only, orchestrate in proportion to their cores times
        // their clock, give or take the table's rounding.
        final List<MobileProcessor> plain = MobileCatalogue.PROCESSORS.stream()
                .filter(cpu -> cpu.efficiencyCores() == 0 && cpu.capacity() > 1).toList();
        for (final MobileProcessor a : plain) {
            for (final MobileProcessor b : plain) {
                if (a.design().equals(b.design()) && a.smt() == b.smt() && a.isa().equals(b.isa())) {
                    final double expected = (double) a.capacity() * b.performanceCores() * b.mhz()
                            / ((double) a.performanceCores() * a.mhz());
                    assertTrue(Math.abs(b.capacity() - expected) <= 1.0 + 0.02 * b.capacity(),
                            a.name() + " against " + b.name());
                }
            }
        }
    }

    @Test
    void aiPower_ofAGraphicsChipIsItsPowerTimesItsMatrixFactor() {
        for (final MobileGraphics gpu : MobileCatalogue.GRAPHICS) {
            if (gpu.aiPower() > 0) {
                assertTrue(Math.abs(gpu.aiPower() - gpu.power() * gpu.matrix()) <= 1, gpu.name());
            }
        }
    }

    @Test
    void aiPower_ofANeuralProcessorIsItsTopsTimesTheRate() {
        for (final MobileProcessor cpu : MobileCatalogue.PROCESSORS) {
            assertEquals(Math.round(cpu.npuTops() * AI_A_TOPS), cpu.aiPower(), cpu.name());
        }
    }

    /* The era a year is in (computers/docs/design/eras.md). */
    private static Era eraOf(final int year) {
        if (year < 2000) {
            return HardwareEra.VINTAGE;
        }
        if (year < 2005) {
            return HardwareEra.LEGACY;
        }
        if (year < 2011) {
            return HardwareEra.TRANSITION;
        }
        if (year < 2017) {
            return HardwareEra.STANDARD;
        }
        return year < 2027 ? HardwareEra.ADVANCED : HardwareEra.EXA;
    }
}
