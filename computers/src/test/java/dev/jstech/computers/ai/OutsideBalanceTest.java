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

class OutsideBalanceTest {

    private static final String GOLD = "minecraft:gold_nugget";

    @Test
    void enter_countsWhatComesInAsSyntheticFirstUntilTheBalanceIsSpent() {
        final OutsideBalance balance = new OutsideBalance();
        balance.leave(GOLD, 10L);
        assertEquals(4L, balance.enter(GOLD, 4L));
        assertEquals(6L, balance.of(GOLD));
        assertEquals(6L, balance.enter(GOLD, 10L), "only what is left of the balance");
        assertEquals(0L, balance.enter(GOLD, 3L), "spent: the rest comes in non-synthetic");
        assertTrue(balance.all().isEmpty());
    }

    @Test
    void leave_addsUpWhateverNetworkItLeaves() {
        final OutsideBalance balance = new OutsideBalance();
        balance.leave(GOLD, 3L);
        balance.leave(GOLD, 5L);
        assertEquals(8L, balance.of(GOLD));
        balance.leave(GOLD, 0L);
        assertEquals(8L, balance.of(GOLD), "nothing synthetic left: nothing added");
    }

    @Test
    void restore_bringsBackWhatTheWorldSaved() {
        final OutsideBalance balance = new OutsideBalance();
        balance.restore(GOLD, 12L);
        assertEquals(12L, balance.of(GOLD));
        balance.restore(GOLD, 0L);
        assertEquals(0L, balance.of(GOLD));
    }
}
