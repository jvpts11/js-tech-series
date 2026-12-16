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

class CxlLendingTest {

    private static final long MODULE = 1024L;

    @Test
    void lend_nothingWithoutTheSwitch() {
        final CxlLending.Loans loans = CxlLending.lend(false, List.of(shortOf(0, 4000L)), pool(4), 2,
                CxlLending.Loans.NONE);

        assertEquals(CxlLending.Loans.NONE, loans);
    }

    @Test
    void memoryNeed_nothingWhileUnderNinetyPercent() {
        assertEquals(0L, CxlLending.memoryNeed(server(0, 1000L, 899L, 0, 0L, 0)));
    }

    @Test
    void memoryNeed_whatBringsItBackUnderNinetyPercent() {
        // 950 used needs 1056 at 90%: 56 more than its own 1000.
        assertEquals(56L, CxlLending.memoryNeed(server(0, 1000L, 950L, 0, 0L, 0)));
    }

    @Test
    void lend_aShortServerBorrowsModulesInPoolOrder() {
        // 2600 used on 1000 own needs 1889 pooled: two modules of 1024.
        final CxlLending.Loans loans = CxlLending.lend(true, List.of(shortOf(0, 2600L)), pool(4), 0,
                CxlLending.Loans.NONE);

        assertEquals(List.of(0, 1), loans.modulesOf(0));
    }

    @Test
    void lend_aServerWithRoomBorrowsNothing() {
        final CxlLending.Loans loans = CxlLending.lend(true, List.of(shortOf(0, 500L)), pool(4), 0,
                CxlLending.Loans.NONE);

        assertEquals(List.of(), loans.modulesOf(0));
    }

    @Test
    void lend_emptyPlacesAreNeverLent() {
        final CxlLending.Loans loans = CxlLending.lend(true, List.of(shortOf(0, 1500L)),
                new long[] {0L, MODULE, 0L, MODULE}, 0, CxlLending.Loans.NONE);

        assertEquals(List.of(1), loans.modulesOf(0));
    }

    @Test
    void lend_reservesComeBeforeTheDemand() {
        // Row 0 wants two modules, row 1 pinned one; the pool has two, so row 1's pin is served first.
        final CxlLending.Loans loans = CxlLending.lend(true,
                List.of(shortOf(0, 2600L), server(1, 1000L, 0L, 0, MODULE, 0)), pool(2), 0,
                CxlLending.Loans.NONE);

        assertEquals(List.of(0), loans.modulesOf(1));
        assertEquals(List.of(1), loans.modulesOf(0));
    }

    @Test
    void lend_aServerKeepsTheModuleItAlreadyHeld() {
        final CxlLending.Loans before = new CxlLending.Loans(Map.of(0, List.of(2)), Map.of());

        final CxlLending.Loans loans = CxlLending.lend(true, List.of(shortOf(0, 1500L)), pool(4), 0, before);

        assertEquals(List.of(2), loans.modulesOf(0));
    }

    @Test
    void lend_whatIsNoLongerNeededGoesBack() {
        final CxlLending.Loans before = new CxlLending.Loans(Map.of(0, List.of(0, 1)), Map.of());

        final CxlLending.Loans loans = CxlLending.lend(true, List.of(shortOf(0, 500L)), pool(4), 0, before);

        assertEquals(-1, loans.borrowerOfModule(0));
        assertEquals(-1, loans.borrowerOfModule(1));
    }

    @Test
    void lend_cardsGoToTheServerWhoseWorkAsksForThem() {
        final CxlLending.Loans loans = CxlLending.lend(true, List.of(server(3, 1000L, 0L, 2, 0L, 0)), pool(0), 3,
                CxlLending.Loans.NONE);

        assertEquals(List.of(0, 1), loans.cardsOf(3));
        assertEquals(3, loans.borrowerOfCard(1));
        assertEquals(-1, loans.borrowerOfCard(2));
    }

    @Test
    void lend_aPinnedCardIsLentWithoutDemand() {
        final CxlLending.Loans loans = CxlLending.lend(true, List.of(server(0, 1000L, 0L, 0, 0L, 1)), pool(0), 2,
                CxlLending.Loans.NONE);

        assertEquals(List.of(0), loans.cardsOf(0));
    }

    private static CxlLending.Borrower shortOf(final int slot, final long usedMb) {
        return server(slot, 1000L, usedMb, 0, 0L, 0);
    }

    private static CxlLending.Borrower server(final int slot, final long ownMb, final long usedMb,
                                              final int wantsCards, final long reserveMb, final int reserveCards) {
        return new CxlLending.Borrower(slot, ownMb, usedMb, wantsCards, reserveMb, reserveCards);
    }

    private static long[] pool(final int modules) {
        final long[] mb = new long[modules];
        Arrays.fill(mb, MODULE);
        return mb;
    }
}
