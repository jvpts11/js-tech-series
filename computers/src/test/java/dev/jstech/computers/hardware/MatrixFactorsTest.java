/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class MatrixFactorsTest {

    @Test
    void of_aDesignOfNoGeneralCompute_isNone() {
        assertEquals(0, MatrixFactors.of(Microarchitectures.CURIE, "G70"));
        assertEquals(0, MatrixFactors.of(Microarchitectures.R500, "R580"));
    }

    @Test
    void of_computeOnTheShaders_isOne() {
        assertEquals(1, MatrixFactors.of(Microarchitectures.PASCAL, "GP102"));
        assertEquals(1, MatrixFactors.of(Microarchitectures.GCN, "Tahiti"));
    }

    @Test
    void of_aTuringWithNoTensorCores_isOneThoughItsDesignIsThree() {
        assertEquals(1, MatrixFactors.of(Microarchitectures.TURING, "TU117"));
        assertEquals(3, MatrixFactors.of(Microarchitectures.TURING, "TU106"));
    }

    @Test
    void of_theDatacenterChips_goByTheirChip() {
        assertEquals(5, MatrixFactors.of(Microarchitectures.VOLTA, "GV100"));
        assertEquals(12, MatrixFactors.of(Microarchitectures.AMPERE, "GA100"));
        assertEquals(3, MatrixFactors.of(Microarchitectures.AMPERE, "GA102"));
        assertEquals(12, MatrixFactors.of(Microarchitectures.HOPPER, "GH100"));
    }

    @Test
    void matrixFactor_aCardThatDeclaresItsOwn_keepsIt() {
        final GpuSpec rubin = new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_5_0, 20000, 294912, 1800)
                .on(Microarchitectures.RUBIN, "GR100", 2000).matrixOf(28);
        assertEquals(28, rubin.matrixFactor());
    }

    @Test
    void computeOnly_hasNoOutputs() {
        final GpuSpec card = new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 6912, 40960, 250);
        assertEquals(true, card.outputs());
        assertEquals(false, card.computeOnly().outputs());
    }
}
