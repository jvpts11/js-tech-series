/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class FlowSettlementTest {

    @Test
    void settle_moveInsideCarriesEverySyntheticItem() {
        final FlowSettlement.Result result = FlowSettlement.settle(64L, 16L, new long[] {64L}, 0L);
        assertArrayEquals(new long[] {16L}, result.credited());
        assertEquals(0L, result.leaving());
        assertEquals(0L, result.entering());
    }

    @Test
    void settle_takenAndAddedNowhereLeavesTheNetworks() {
        final FlowSettlement.Result result = FlowSettlement.settle(10L, 4L, new long[0], 100L);
        assertEquals(4L, result.leaving());
        assertEquals(0L, result.drawn());
    }

    @Test
    void settle_whatComesInDrawsTheOutsideBalanceFirst() {
        final FlowSettlement.Result result = FlowSettlement.settle(0L, 0L, new long[] {20L}, 7L);
        assertArrayEquals(new long[] {7L}, result.credited());
        assertEquals(20L, result.entering());
        assertEquals(7L, result.drawn());
    }

    @Test
    void settle_creditsNoMoreThanAnAddHolds() {
        final FlowSettlement.Result result = FlowSettlement.settle(0L, 0L, new long[] {1L, 1L, 1L}, 50L);
        assertArrayEquals(new long[] {1L, 1L, 1L}, result.credited());
        assertEquals(3L, result.drawn());
    }

    @Test
    void settle_splitsTheShareExactlyOverSeveralAdds() {
        final FlowSettlement.Result result = FlowSettlement.settle(9L, 5L, new long[] {3L, 3L, 3L}, 0L);
        assertEquals(5L, Arrays.stream(result.credited()).sum());
        assertEquals(0L, result.leaving());
    }

    @Test
    void settle_partOfATakeLeavesInItsShare() {
        final FlowSettlement.Result result = FlowSettlement.settle(100L, 50L, new long[] {40L}, 0L);
        assertArrayEquals(new long[] {20L}, result.credited());
        assertEquals(30L, result.leaving());
    }

    @Test
    void settle_neverCreatesSyntheticItemsFromNothing() {
        final FlowSettlement.Result result = FlowSettlement.settle(5L, 9L, new long[] {5L}, 0L);
        assertArrayEquals(new long[] {5L}, result.credited());
        assertEquals(0L, result.leaving());
    }
}
