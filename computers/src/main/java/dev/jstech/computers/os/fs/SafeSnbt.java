/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;

/**
 * SNBT read from a text a player may have written. The game's reader goes one call deeper for every list or compound
 * it opens and has no limit of its own, so a file that is a long run of brackets, which any player can write, would
 * overflow the server's stack: one nested deeper than anything this mod writes is refused before it is read.
 */
public final class SafeSnbt {

    /** The most lists and compounds one inside another: far past what any item, pattern or catalogue holds. */
    private static final int MOST_NESTING = 128;

    private SafeSnbt() {
    }

    /** What {@code text} holds, or nothing when it is not SNBT or is nested past all reason. */
    public static Optional<CompoundTag> read(final String text) {
        if (text == null || nestsTooDeep(text)) {
            return Optional.empty();
        }
        try {
            return Optional.of(TagParser.parseTag(text));
        } catch (final CommandSyntaxException | RuntimeException malformed) {
            return Optional.empty();
        }
    }

    /** Whether {@code text} opens more lists and compounds inside one another than that, quoted text aside. */
    public static boolean nestsTooDeep(final String text) {
        int depth = 0;
        char quote = 0;
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (quote != 0) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == quote) {
                    quote = 0;
                }
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '[' || c == '{') {
                if (++depth > MOST_NESTING) {
                    return true;
                }
            } else if (c == ']' || c == '}') {
                depth = Math.max(0, depth - 1);
            }
        }
        return false;
    }
}
