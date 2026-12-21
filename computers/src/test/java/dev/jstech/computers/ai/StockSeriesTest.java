/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class StockSeriesTest {

    @Test
    void daily_withNoChangesIsFlat() {
        assertEquals(List.of(50L, 50L, 50L), StockSeries.daily(50L, List.of(), 100_000L, 3));
    }

    @Test
    void daily_worksBackFromWhatCameInAndWentOut() {
        final long now = 3 * StockSeries.TICKS_A_DAY;
        final List<StockSeries.Change> changes = List.of(
                new StockSeries.Change(now - 100L, 30L),
                new StockSeries.Change(now - StockSeries.TICKS_A_DAY - 100L, -20L));
        assertEquals(List.of(110L, 90L, 120L), StockSeries.daily(120L, changes, now, 3));
    }

    @Test
    void daily_neverReadsBelowNothing() {
        final long now = StockSeries.TICKS_A_DAY * 2;
        final List<StockSeries.Change> changes = List.of(new StockSeries.Change(now - 5L, 500L));
        assertEquals(List.of(0L, 10L), StockSeries.daily(10L, changes, now, 2));
    }

    @Test
    void daily_givesAtLeastOneReading() {
        assertEquals(List.of(7L), StockSeries.daily(7L, List.of(), 0L, 0));
    }
}
