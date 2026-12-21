/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An item's stock, one reading a day, worked back from what it holds now and what the Operations log says came in and
 * went out (computers/docs/design/ai.md): the series a {@code SAMPLE STOCK OF} reads into a dataset, without using up
 * a single item. Each day's reading is the stock at its end.
 *
 * <p>Pure: no part of the game.
 */
public final class StockSeries {

    /** A Minecraft day, in ticks. */
    public static final long TICKS_A_DAY = 24_000L;

    private StockSeries() {
    }

    /**
     * The last {@code days} days' stock, the oldest first, the last being now.
     *
     * @param stockNow what the network holds now
     * @param changes  what each settled Operation changed of it, and when
     * @param now      the game time now
     */
    public static List<Long> daily(final long stockNow, final List<Change> changes, final long now, final int days) {
        final int count = Math.max(1, days);
        final List<Long> backwards = new ArrayList<>(count);
        long stock = Math.max(0L, stockNow);
        long dayEnd = now;
        for (int day = 0; day < count; day++) {
            backwards.add(Math.max(0L, stock));
            final long dayStart = dayEnd - TICKS_A_DAY;
            for (final Change change : changes) {
                if (change.at() > dayStart && change.at() <= dayEnd) {
                    // Before the change, the stock was what it is now without it.
                    stock -= change.delta();
                }
            }
            dayEnd = dayStart;
        }
        Collections.reverse(backwards);
        return backwards;
    }

    /**
     * What one settled Operation changed of an item's stock.
     *
     * @param at    the game time it settled
     * @param delta how much it added, below zero for what it took
     */
    public record Change(long at, long delta) {
    }
}
