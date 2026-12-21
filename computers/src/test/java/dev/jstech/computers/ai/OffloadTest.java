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

import org.junit.jupiter.api.Test;

class OffloadTest {

    @Test
    void place_putsAModelThatFitsWhollyInVideoMemory() {
        final Offload placed = Offload.place(10L, 40L, 64L);
        assertEquals(new Offload(10L, 0L), placed);
        assertFalse(placed.spilled());
    }

    @Test
    void place_spillsWhatDoesNotFitIntoSystemMemory() {
        final Offload placed = Offload.place(40L, 20L, 64L);
        assertEquals(new Offload(20L, 20L), placed);
        assertTrue(placed.spilled());
        assertEquals(5_000, placed.memoryBp(), "half of it in system memory");
    }

    @Test
    void place_refusesAModelThatFitsInNeither() {
        assertNull(Offload.place(100L, 20L, 64L));
    }
}
