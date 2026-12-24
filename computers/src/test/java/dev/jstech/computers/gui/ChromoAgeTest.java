/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class ChromoAgeTest {

    @Test
    void of_isTheFaceOfTheMachinesAge() {
        assertEquals(ChromoAge.STANDARD, ChromoAge.of(HardwareEra.STANDARD));
        assertEquals(ChromoAge.ADVANCED, ChromoAge.of(HardwareEra.ADVANCED));
        assertEquals(ChromoAge.EXA, ChromoAge.of(HardwareEra.EXA));
    }

    @Test
    void of_anEarlierAgeOrNoneWearsTheFirst() {
        assertEquals(ChromoAge.STANDARD, ChromoAge.of(HardwareEra.LEGACY));
        assertEquals(ChromoAge.STANDARD, ChromoAge.of(null));
    }

    @Test
    void dark_isTheExasAlone() {
        assertFalse(ChromoAge.STANDARD.dark());
        assertFalse(ChromoAge.ADVANCED.dark());
        assertTrue(ChromoAge.EXA.dark());
    }
}
