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
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The AI's list in the server's settings, apart from the 3D Printer's (computers/docs/design/ai.md): only what is on it
 * can be generated, and every item has its tokens per item, its difficulty. Each entry reads {@code item=tokens}; an
 * entry that does not read so is left out, and tokens are held to their range rather than taken blindly.
 *
 * <p>Pure: no part of the game.
 */
public final class AiList {

    private final Map<String, Long> tokens;

    /** The fewest tokens an item may cost. */
    public static final long LEAST_TOKENS = 1L;
    /** The most tokens an item may cost. */
    public static final long MOST_TOKENS = 1_000_000_000_000L;
    /**
     * The list as it ships (estimates): stone, dirt, sand and wood 3,000; iron, copper, coal and redstone 150,000;
     * gold, lapis lazuli and quartz 600,000; diamond and emerald 3 million; netherite, ancient debris and shulker
     * shells 30 million. The Nether Star, the elytra and the heart of the sea stay off: the AI is the bulk generator.
     */
    public static final List<String> DEFAULTS = List.of(
            "minecraft:stone=3000", "minecraft:cobblestone=3000", "minecraft:dirt=3000", "minecraft:sand=3000",
            "minecraft:oak_log=3000", "minecraft:spruce_log=3000", "minecraft:birch_log=3000",
            "minecraft:iron_ingot=150000", "minecraft:copper_ingot=150000", "minecraft:coal=150000",
            "minecraft:redstone=150000", "minecraft:gold_ingot=600000", "minecraft:lapis_lazuli=600000",
            "minecraft:quartz=600000", "minecraft:diamond=3000000", "minecraft:emerald=3000000",
            "minecraft:netherite_ingot=30000000", "minecraft:ancient_debris=30000000",
            "minecraft:shulker_shell=30000000");

    private AiList(final Map<String, Long> tokens) {
        this.tokens = tokens;
    }

    /** The list its {@code entries} make, each {@code item=tokens}. */
    public static AiList parse(final List<String> entries) {
        final Map<String, Long> out = new LinkedHashMap<>();
        for (final String entry : entries) {
            final int equals = entry.indexOf('=');
            if (equals <= 0) {
                continue;
            }
            final String item = entry.substring(0, equals).strip().toLowerCase(Locale.ROOT);
            if (item.indexOf(':') <= 0) {
                continue;
            }
            try {
                final long cost = Long.parseLong(entry.substring(equals + 1).strip());
                out.put(item, Math.max(LEAST_TOKENS, Math.min(MOST_TOKENS, cost)));
            } catch (final NumberFormatException unreadable) {
                // An entry that does not read as item=tokens is left out.
            }
        }
        return new AiList(Collections.unmodifiableMap(out));
    }

    /** The list as it ships. */
    public static AiList defaults() {
        return parse(DEFAULTS);
    }

    /** {@code item}'s tokens per item, or 0 when it is not on the list and cannot be generated. */
    public long tokens(final String item) {
        return tokens.getOrDefault(item, 0L);
    }

    public boolean has(final String item) {
        return tokens.containsKey(item);
    }

    public Map<String, Long> all() {
        return tokens;
    }
}
