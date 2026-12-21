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

import org.junit.jupiter.api.Test;

class SyntheticLedgerTest {

    private static final String DIAMOND = "minecraft:diamond";

    @Test
    void take_takesTheSyntheticShareOfWhatWasThere() {
        final SyntheticLedger ledger = new SyntheticLedger();
        ledger.add(DIAMOND, 250L);
        assertEquals(25L, ledger.take(DIAMOND, 100L, 1_000L));
        assertEquals(225L, ledger.synthetic(DIAMOND));
    }

    @Test
    void take_carriesTheFractionSoManySmallTakesAddUpExactly() {
        final SyntheticLedger ledger = new SyntheticLedger();
        ledger.add(DIAMOND, 1L);
        assertEquals(0L, ledger.take(DIAMOND, 1L, 3L), "a third of one");
        assertEquals(0L, ledger.take(DIAMOND, 1L, 2L), "a half, with the third carried: still under one");
        assertEquals(1L, ledger.take(DIAMOND, 1L, 1L), "the last one takes what is left");
        assertTrue(ledger.isEmpty());
    }

    @Test
    void take_ofEverythingTakesEverySyntheticOne() {
        final SyntheticLedger ledger = new SyntheticLedger();
        ledger.add(DIAMOND, 7L);
        assertEquals(7L, ledger.take(DIAMOND, 10L, 10L));
        assertEquals(0L, ledger.take(DIAMOND, 5L, 5L), "nothing left to take");
    }

    @Test
    void restore_bringsBackWhatTheStoreSaved() {
        final SyntheticLedger ledger = new SyntheticLedger();
        ledger.restore(DIAMOND, 40L, 333_333L);
        assertEquals(40L, ledger.synthetic(DIAMOND));
        assertEquals(333_333L, ledger.carriedMicro(DIAMOND));
        assertEquals(40L, ledger.all().get(DIAMOND));
        ledger.restore(DIAMOND, 0L, 0L);
        assertTrue(ledger.isEmpty(), "none saved: none kept");
    }
}
