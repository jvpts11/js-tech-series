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

class EtheraHashrateTest {

    @Test
    void card_hashesAtItsPowerWhileTheDagFits() {
        final EtheraHashrate.Card card = EtheraHashrate.card(3_210L, 1.0, 1, 6_144, 0);

        assertTrue(card.fits());
        assertEquals(3_210L * EtheraHashrate.PER_POWER, card.hashes());
    }

    @Test
    void card_stopsOnceTheDagOutgrowsItsMemory() {
        final EtheraHashrate.Card card = EtheraHashrate.card(2_980L, 1.0, 1, 4_096, 286 * EtheraDag.EPOCH_BLOCKS);

        assertFalse(card.fits());
        assertEquals(0L, card.hashes());
        assertEquals(286, card.outgrowsAt());
    }

    @Test
    void card_countsLinkedCardsEachAndItsSlotsCut() {
        assertEquals(2L * Math.round(1_000L * EtheraHashrate.PER_POWER * 0.5),
                EtheraHashrate.card(1_000L, 0.5, 2, 8_192, 0).hashes());
    }

    @Test
    void format_writesHashesAsAMinerShowsThem() {
        assertEquals("24.6 MH/s", EtheraHashrate.format(24_600_000L));
        assertEquals("950 kH/s", EtheraHashrate.format(950_000L));
        assertEquals("1.25 GH/s", EtheraHashrate.format(1_250_000_000L));
    }

    @Test
    void difficulty_writesGigaAndMega() {
        assertEquals("3.82 G", EtheraHashrate.difficulty(3_820_000_000L));
        assertEquals("450 M", EtheraHashrate.difficulty(450_000_000L));
    }
}
