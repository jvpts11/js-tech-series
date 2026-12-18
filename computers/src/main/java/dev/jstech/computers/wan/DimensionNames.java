/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Locale;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * What a dimension is called in a sentence, as BorderLink says where a link reaches: the Overworld, the Nether, the
 * End, and any other by its own name, the Moon for {@code jsspace:moon}.
 */
@TextHolder
public final class DimensionNames {

    static final TextKey OVERWORLD = TextKey.of("jsc.dimension.overworld", "the Overworld");
    static final TextKey NETHER = TextKey.of("jsc.dimension.nether", "the Nether");
    static final TextKey END = TextKey.of("jsc.dimension.end", "the End");
    static final TextKey OTHER = TextKey.of("jsc.dimension.other", "the %s");
    private static final Map<ResourceKey<Level>, TextKey> KNOWN = Map.of(Level.OVERWORLD, OVERWORLD, Level.NETHER,
            NETHER, Level.END, END);

    private DimensionNames() {
    }

    /** {@code dimension} as a sentence names it. */
    public static Text of(final ResourceKey<Level> dimension) {
        final TextKey known = KNOWN.get(dimension);
        return known != null ? known.text() : OTHER.with(words(dimension.location().getPath()));
    }

    /* A path as words, each starting with a capital: system_space is System Space. */
    static String words(final String path) {
        final StringBuilder out = new StringBuilder();
        for (final String word : path.split("[_/]")) {
            if (word.isEmpty()) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append(' ');
            }
            out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return out.toString();
    }
}
