/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.ai;

import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * A language model another mod brings (computers/docs/design/ai.md): one that comes trained and is talked to, rather
 * than one the network trains to make items. J's Computers keeps its file, loads it into a machine's memory and counts
 * the tokens a conversation with it takes; what it says is the mod's own business.
 *
 * <p>Its size is what decides where it runs: its weights take two bytes a parameter, on the disk and in memory, and
 * its context window takes memory besides.
 *
 * @param id            its id
 * @param name          its name, as every list shows it
 * @param icon          its icon: {@code item:<item id>} or {@code symbol:<one of the Neural Manager's symbols>}
 * @param tile          the colour of the tile its icon sits on, by the Neural Manager's names: {@code cyan}
 * @param parameters    how many parameters it has: 8 000 000 000 for a small one of the Advanced era
 * @param largestWindow the longest context window it takes, in tokens
 * @param tokens        how many tokens a tick one conversation with it holds of its machine while it answers
 */
@ApiStatus.Experimental
public record LanguageModelDef(ResourceLocation id, String name, String icon, String tile, long parameters,
                               long largestWindow, long tokens) {

    public LanguageModelDef {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(icon, "icon");
        Objects.requireNonNull(tile, "tile");
        if (parameters < 1L || largestWindow < 1L || tokens < 1L) {
            throw new IllegalArgumentException("a language model has parameters, a window and tokens: " + id);
        }
    }
}
