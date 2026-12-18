/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;

/**
 * Text broken into lines no wider than a width, at its spaces, as the desktop's notes and hints are drawn: each word
 * measured once rather than the line again for every word, and the lines of a text kept, so a window drawing the same
 * hint every frame breaks it once.
 */
final class TextWrap {

    /* The lines of the texts broken lately. Emptied when it grows past MOST: the texts drawn now come straight back. */
    private static final Map<Key, List<String>> KEPT = new HashMap<>();
    private static final int MOST = 256;

    private TextWrap() {
    }

    /** {@code text} broken into lines no wider than {@code width}, at the spaces; a word wider than that on its own. */
    static List<String> lines(final Font font, final String text, final int width) {
        final Key key = new Key(font, text, width);
        final List<String> kept = KEPT.get(key);
        if (kept != null) {
            return kept;
        }
        if (KEPT.size() >= MOST) {
            KEPT.clear();
        }
        final List<String> made = List.copyOf(breakUp(font, text, width));
        KEPT.put(key, made);
        return made;
    }

    private static List<String> breakUp(final Font font, final String text, final int width) {
        final List<String> lines = new ArrayList<>();
        final int space = font.width(" ");
        final StringBuilder line = new StringBuilder();
        int lineW = 0;
        for (final String word : text.split(" ")) {
            final int wordW = font.width(word);
            if (line.isEmpty()) {
                line.append(word);
                lineW = wordW;
            } else if (lineW + space + wordW <= width) {
                line.append(' ').append(word);
                lineW += space + wordW;
            } else {
                lines.add(line.toString());
                line.setLength(0);
                line.append(word);
                lineW = wordW;
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }

    private record Key(Font font, String text, int width) {
    }
}
