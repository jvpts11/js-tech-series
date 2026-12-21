/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WaferScaleTest {

    @Test
    void shareOf_splitsTheWafersEvenlyBetweenTheRunningServers() {
        assertEquals(WaferScale.TOKENS_PER_TICK, WaferScale.shareOf(1, true, 1));
        assertEquals(WaferScale.TOKENS_PER_TICK / 4, WaferScale.shareOf(1, true, 4));
        assertEquals(WaferScale.TOKENS_PER_TICK, WaferScale.shareOf(2, true, 2));
    }

    @Test
    void shareOf_givesNothingWithoutACduOrAServer() {
        assertEquals(0L, WaferScale.shareOf(1, false, 2));
        assertEquals(0L, WaferScale.shareOf(1, true, 0));
        assertEquals(0L, WaferScale.shareOf(0, true, 2));
    }

    @Test
    void forModel_runsAFittingModelAtFullSpeed() {
        assertEquals(1_000L, WaferScale.forModel(1_000L, WaferScale.WAFER_BYTES, WaferScale.WAFER_BYTES));
        assertEquals(1_000L, WaferScale.forModel(1_000L, WaferScale.WAFER_BYTES, 1L << 30));
    }

    @Test
    void forModel_streamsABiggerModelAtTheShareTheWaferHolds() {
        assertEquals(500L, WaferScale.forModel(1_000L, WaferScale.WAFER_BYTES, 2 * WaferScale.WAFER_BYTES));
    }

    @Test
    void forModel_neverDropsUnderATenth() {
        assertEquals(100L, WaferScale.forModel(1_000L, WaferScale.WAFER_BYTES, 100 * WaferScale.WAFER_BYTES));
    }

    @Test
    void forModel_givesNothingWithoutAWafer() {
        assertEquals(0L, WaferScale.forModel(1_000L, 0L, 1L));
        assertEquals(0L, WaferScale.forModel(0L, WaferScale.WAFER_BYTES, 1L));
    }
}
