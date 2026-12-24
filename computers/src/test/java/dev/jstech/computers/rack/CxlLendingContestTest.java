/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Two servers after the same modules and cards of a rack's CXL pools: who keeps them. */
class CxlLendingContestTest {

    private static final long MODULE = 1024L;
    private static final long OWN = 1000L;

    @Test
    void lend_aHigherRowTakesNothingALowerOneStillNeeds() {
        final CxlLending.Loans before = new CxlLending.Loans(Map.of(1, List.of(0, 1)), Map.of());

        // Row 0 is a little short; row 1 runs on both modules of the pool, which has no other.
        final CxlLending.Loans loans = CxlLending.lend(true, List.of(using(0, 1100L), using(1, 2600L)), pool(2), 0,
                before);

        assertEquals(List.of(0, 1), loans.modulesOf(1));
        assertEquals(List.of(), loans.modulesOf(0));
    }

    @Test
    void lend_aHigherRowTakesWhatIsLeftInThePool() {
        final CxlLending.Loans before = new CxlLending.Loans(Map.of(1, List.of(0, 1)), Map.of());

        final CxlLending.Loans loans = CxlLending.lend(true, List.of(using(0, 1100L), using(1, 2600L)), pool(3), 0,
                before);

        assertEquals(List.of(0, 1), loans.modulesOf(1));
        assertEquals(List.of(2), loans.modulesOf(0));
    }

    @Test
    void lend_aHigherRowTakesNoCardALowerOneWorksOn() {
        final CxlLending.Loans before = new CxlLending.Loans(Map.of(), Map.of(1, List.of(0, 1)));

        final CxlLending.Loans loans = CxlLending.lend(true, List.of(server(0, 0L, 1, 0L), server(1, 0L, 2, 0L)),
                pool(0), 2, before);

        assertEquals(List.of(0, 1), loans.cardsOf(1));
        assertEquals(List.of(), loans.cardsOf(0));
    }

    @Test
    void lend_aNewReserveTakesAModuleNobodyHeld() {
        final CxlLending.Loans before = new CxlLending.Loans(Map.of(1, List.of(0)), Map.of());

        final CxlLending.Loans loans = CxlLending.lend(true, List.of(server(0, 0L, 0, MODULE), using(1, 1500L)),
                pool(2), 0, before);

        assertEquals(List.of(1), loans.modulesOf(0));
        assertEquals(List.of(0), loans.modulesOf(1));
    }

    @Test
    void lend_aReserveTakesTheLastModuleFromADemand() {
        final CxlLending.Loans before = new CxlLending.Loans(Map.of(1, List.of(0)), Map.of());

        final CxlLending.Loans loans = CxlLending.lend(true, List.of(server(0, 0L, 0, MODULE), using(1, 1500L)),
                pool(1), 0, before);

        assertEquals(List.of(0), loans.modulesOf(0));
        assertEquals(List.of(), loans.modulesOf(1));
    }

    private static CxlLending.Borrower using(final int slot, final long usedMb) {
        return server(slot, usedMb, 0, 0L);
    }

    private static CxlLending.Borrower server(final int slot, final long usedMb, final int wantsCards,
                                              final long reserveMb) {
        return new CxlLending.Borrower(slot, OWN, usedMb, wantsCards, reserveMb, 0);
    }

    private static long[] pool(final int modules) {
        final long[] mb = new long[modules];
        Arrays.fill(mb, MODULE);
        return mb;
    }
}
