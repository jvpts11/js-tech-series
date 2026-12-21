/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The world's outside balance of synthetic items (computers/docs/design/ai.md): what leaves any network synthetic is
 * added to it, item by item, and whatever enters any network counts as synthetic first, until that item's balance is
 * spent. So taking items out and putting them back, or passing them from one network to another, never makes them
 * non-synthetic again. It is the world's, not a network's or a player's: the only way no one can wash them.
 *
 * <p>Amounts are in each item's base unit ({@link ReversibleRecipes}), so a block that leaves and nine ingots that come
 * back draw on the same balance. Pure: no part of the game; the world saves it.
 */
public final class OutsideBalance {

    private final Map<String, Long> balance = new LinkedHashMap<>();

    /** {@code synthetic} units of {@code item} left a network. */
    public void leave(final String item, final long synthetic) {
        if (synthetic <= 0L) {
            return;
        }
        balance.merge(item, synthetic, (a, b) -> a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b);
    }

    /** {@code count} units of {@code item} entered a network: how many of them count as synthetic. */
    public long enter(final String item, final long count) {
        final Long held = balance.get(item);
        if (held == null || count <= 0L) {
            return 0L;
        }
        final long drawn = Math.min(held, count);
        if (drawn == held) {
            balance.remove(item);
        } else {
            balance.put(item, held - drawn);
        }
        return drawn;
    }

    /** How many units of {@code item} are out in the world synthetic. */
    public long of(final String item) {
        return balance.getOrDefault(item, 0L);
    }

    /** Every item with a balance and how much, as the world saves it. */
    public Map<String, Long> all() {
        return Collections.unmodifiableMap(balance);
    }

    /** Restores {@code item}'s balance as the world saved it. */
    public void restore(final String item, final long units) {
        if (units > 0L) {
            balance.put(item, units);
        } else {
            balance.remove(item);
        }
    }
}
