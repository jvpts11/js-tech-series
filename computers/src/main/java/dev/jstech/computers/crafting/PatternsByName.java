/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.LinkedHashSet;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * What a network's pattern of a given name makes, for an order that names the pattern rather than the item: the way to
 * ask for one kind of an item when its id names several (an empty server, and one built and given its firmware share
 * jsc:advanced_server). Every engine asks it the same, so a name means the same thing on every network.
 */
@TextHolder
public final class PatternsByName {

    public static final TextKey NONE_NAMED = TextKey.of("jsc.craft.pattern_name.none",
            "no pattern of the network is named %s");
    public static final TextKey NAME_SHARED = TextKey.of("jsc.craft.pattern_name.shared",
            "%s patterns that make different things are named %s: give each its own name");

    private PatternsByName() {
    }

    /**
     * What the pattern named {@code name} makes on {@code mainframe}'s network, its bench recipes and the machine and
     * pipeline recipes of its Crafting Computers alike, the name matched whatever its case; or why there is no one
     * thing: no pattern has the name, or patterns that make different things share it.
     */
    public static Found find(final MainframeBlockEntity mainframe, final String name) {
        final String wanted = name.strip();
        final Set<StorageKey> made = new LinkedHashSet<>();
        for (final CraftingPattern bench : mainframe.networkPatterns()) {
            if (bench.name().equalsIgnoreCase(wanted)) {
                made.add(StorageKey.of(bench.result()));
            }
        }
        for (final NetworkRecipe recipe : mainframe.networkMachineRecipes()) {
            if (recipe.name().equalsIgnoreCase(wanted) && recipe.resultKey() != null) {
                made.add(recipe.resultKey());
            }
        }
        if (made.isEmpty()) {
            return new Found(null, NONE_NAMED.with(wanted));
        }
        if (made.size() > 1) {
            return new Found(null, NAME_SHARED.with(made.size(), wanted));
        }
        return new Found(made.iterator().next(), Text.EMPTY);
    }

    /**
     * What a name came to.
     *
     * @param key    what the pattern makes, components and all; null when there is no one thing
     * @param reason why there is none; empty when there is
     */
    public record Found(@Nullable StorageKey key, Text reason) {
    }
}
