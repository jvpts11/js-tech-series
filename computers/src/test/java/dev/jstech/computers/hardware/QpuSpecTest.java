/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class QpuSpecTest {

    @Test
    void constructor_keepsAGateBudgetPastTheIntegers() {
        final QpuSpec albatross = new QpuSpec(HardwareEra.EXA, 8_000, 10_000_000_000L, 320_000);

        assertEquals(10_000_000_000L, albatross.gateBudget());
        assertEquals(8_000, albatross.logicalQubits());
    }

    @Test
    void constructor_refusesAModuleWithNoQubits() {
        assertThrows(IllegalArgumentException.class, () -> new QpuSpec(HardwareEra.EXA, 0, 1_000_000L, 25_000));
    }

    @Test
    void constructor_refusesAModuleWithNoGates() {
        assertThrows(IllegalArgumentException.class, () -> new QpuSpec(HardwareEra.EXA, 24, 0L, 25_000));
    }

    @Test
    void constructor_refusesANegativeDraw() {
        assertThrows(IllegalArgumentException.class, () -> new QpuSpec(HardwareEra.EXA, 24, 1_000_000L, -1));
    }

    @Test
    void constructor_refusesAModuleWithNoEra() {
        assertThrows(NullPointerException.class, () -> new QpuSpec(null, 24, 1_000_000L, 25_000));
    }
}
