/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EtheraDagTest {

    @Test
    void outgrowsAt_retiresA4GbCardAtEpoch286() {
        assertEquals(286, EtheraDag.outgrowsAt(4_096));
        assertEquals(158, EtheraDag.outgrowsAt(3_072));
        assertEquals(30, EtheraDag.outgrowsAt(2_048));
        assertEquals(0, EtheraDag.outgrowsAt(1_024));
    }

    @Test
    void sizeMb_growsBy8MbAnEpoch() {
        assertEquals(EtheraDag.START_MB, EtheraDag.sizeMb(0));
        assertEquals(EtheraDag.START_MB + 8L, EtheraDag.sizeMb(1));
    }

    @Test
    void fits_holdsUntilTheEpochItOutgrows() {
        final int lastFitting = 285 * EtheraDag.EPOCH_BLOCKS;
        final int firstNot = 286 * EtheraDag.EPOCH_BLOCKS;

        assertTrue(EtheraDag.fits(4_096, lastFitting));
        assertFalse(EtheraDag.fits(4_096, firstNot));
        assertTrue(EtheraDag.fits(6_144, firstNot));
    }

    @Test
    void epochOf_countsRunsOfBlocks() {
        assertEquals(0, EtheraDag.epochOf(EtheraDag.EPOCH_BLOCKS - 1));
        assertEquals(1, EtheraDag.epochOf(EtheraDag.EPOCH_BLOCKS));
        assertEquals(0, EtheraDag.epochOf(-5));
    }
}
