/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * The recipes that undo each other, compressing and back (a block of nine ingots and the nine ingots it gives back, an
 * ingot of nine nuggets), followed so that what leaves a network synthetic as one form and comes back as another still
 * draws on the same outside balance (computers/docs/design/ai.md). Each item of such a chain is measured in the chain's
 * smallest form, its base: a block of iron is 81 nuggets' worth.
 *
 * <p>Built once at start from the game's recipes; pure: no part of the game.
 */
public final class ReversibleRecipes {

    private final Map<String, Unit> units = new HashMap<>();

    /**
     * Records that {@code compact} is made of {@code count} {@code part} and gives them back. A pair that would make a
     * loop, or give an item two bases, is left out.
     */
    public void pair(final String compact, final String part, final long count) {
        if (count <= 1L || compact.equals(part)) {
            return;
        }
        final Unit partUnit = unit(part);
        if (partUnit.base().equals(compact) || units.containsKey(compact)) {
            return;
        }
        final long multiplier = partUnit.multiplier() > Long.MAX_VALUE / count ? 0L : partUnit.multiplier() * count;
        if (multiplier <= 0L) {
            return;
        }
        units.put(compact, new Unit(partUnit.base(), multiplier));
        // What was measured in the compact form until now is measured in the new base from here.
        units.replaceAll((item, u) -> u.base().equals(compact)
                ? new Unit(partUnit.base(), u.multiplier() * multiplier) : u);
    }

    /** The base form {@code item} is measured in, and how many of the base one of it is worth. */
    public Unit unit(final String item) {
        final Unit known = units.get(item);
        return known != null ? known : new Unit(item, 1L);
    }

    /** {@code count} of {@code item} in its base's units. */
    public long baseUnits(final String item, final long count) {
        final long multiplier = unit(item).multiplier();
        return count > Long.MAX_VALUE / multiplier ? Long.MAX_VALUE : count * multiplier;
    }

    /** The base {@code item} is measured in, or null for a base itself or an item in no chain. */
    @Nullable
    public String baseOf(final String item) {
        final Unit known = units.get(item);
        return known == null ? null : known.base();
    }

    /** An item's base form and how many of it one of the item is worth. */
    public record Unit(String base, long multiplier) {
    }
}
