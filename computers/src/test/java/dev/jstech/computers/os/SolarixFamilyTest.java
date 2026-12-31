/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import org.junit.jupiter.api.Test;

class SolarixFamilyTest {

    /** The desktop a version came with is its own, whatever machine it is installed on. */
    @Test
    void deskEra_isTheVersionsAndNotTheMachines() {
        for (final Era machine : List.of(HardwareEra.TRANSITION, HardwareEra.STANDARD, HardwareEra.ADVANCED)) {
            assertEquals(HardwareEra.TRANSITION, SolarixFamily.deskEra(SolarixFamily.SOLARIX_10, machine));
            assertEquals(HardwareEra.TRANSITION, SolarixFamily.deskEra(SolarixFamily.SOLARIX_11, machine));
        }
        assertEquals(HardwareEra.STANDARD, SolarixFamily.deskEra(SolarixFamily.SOLARIX_11_4, HardwareEra.TRANSITION));
        assertEquals(HardwareEra.ADVANCED, SolarixFamily.deskEra(SolarixFamily.SOLARIX_11_4, HardwareEra.ADVANCED));
    }

    @Test
    void javaDesktop_isSolarix10sAlone() {
        assertTrue(SolarixFamily.javaDesktop(SolarixFamily.SOLARIX_10));
        assertFalse(SolarixFamily.javaDesktop(SolarixFamily.SOLARIX_9));
        assertFalse(SolarixFamily.javaDesktop(SolarixFamily.SOLARIX_11));
    }
}
