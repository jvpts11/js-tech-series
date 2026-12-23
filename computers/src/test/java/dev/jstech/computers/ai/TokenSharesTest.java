/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TokenSharesTest {

    private static final String MACHINE = "ai-01";
    private static final String OTHER = "ai-02";

    private TokenShares<String> shares;
    private Object first;
    private Object second;

    @BeforeEach
    void setUp() {
        shares = new TokenShares<>();
        first = new Object();
        second = new Object();
    }

    @Test
    void shareOf_isNothingOnTheTickItFirstAsks() {
        shares.ask(MACHINE, first, 2L, 10L);

        assertEquals(0L, shares.shareOf(MACHINE, first, 10L));
    }

    @Test
    void shareOf_isTheWholeMachineForWorkAlone() {
        shares.ask(MACHINE, first, 2L, 10L);
        shares.ask(MACHINE, first, 2L, 11L);

        assertEquals(TokenShares.WHOLE, shares.shareOf(MACHINE, first, 11L));
    }

    @Test
    void shareOf_neverAddsUpToMoreThanTheMachine() {
        for (long tick = 10L; tick < 15L; tick++) {
            shares.ask(MACHINE, first, 2L, tick);
            final long one = shares.shareOf(MACHINE, first, tick);
            shares.ask(MACHINE, second, 2L, tick);
            final long two = shares.shareOf(MACHINE, second, tick);
            assertEquals(tick == 10L ? 0L : 500L, one, "the one that asks first has no more than the other");
            assertEquals(one, two);
        }
    }

    @Test
    void shareOf_followsTheWeights() {
        shares.ask(MACHINE, first, 3L, 10L);
        shares.ask(MACHINE, second, 1L, 10L);

        assertEquals(750L, shares.shareOf(MACHINE, first, 11L));
        assertEquals(250L, shares.shareOf(MACHINE, second, 11L));
    }

    @Test
    void shareOf_keepsMachinesApart() {
        shares.ask(MACHINE, first, 1L, 10L);
        shares.ask(OTHER, second, 1L, 10L);

        assertEquals(TokenShares.WHOLE, shares.shareOf(MACHINE, first, 11L));
        assertEquals(TokenShares.WHOLE, shares.shareOf(OTHER, second, 11L));
        assertEquals(0L, shares.shareOf(OTHER, first, 11L));
    }

    @Test
    void shareOf_leavesAStoppedWorksShareToTheRest() {
        shares.ask(MACHINE, first, 1L, 10L);
        shares.ask(MACHINE, second, 1L, 10L);
        shares.ask(MACHINE, first, 1L, 11L);
        shares.ask(MACHINE, first, 1L, 12L);

        assertEquals(TokenShares.WHOLE, shares.shareOf(MACHINE, first, 12L));
    }

    @Test
    void shareOf_forgetsWhatWasAskedLongAgo() {
        shares.ask(MACHINE, first, 1L, 10L);

        assertEquals(0L, shares.shareOf(MACHINE, first, 40L));
    }
}
