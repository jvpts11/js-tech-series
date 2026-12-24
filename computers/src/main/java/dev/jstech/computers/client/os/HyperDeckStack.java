/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What a player wrote in HyperDeck's Item Catalog, the Order more button's script and the note on each card, as the
 * file on the computer's disk holds it: a line for the script and one for each note, a line break in them written so
 * that it fits on one. Nothing here knows of Minecraft.
 *
 * @param script the button's script
 * @param notes  each card's note, by the item's id; a card with none is not in it
 */
record HyperDeckStack(String script, Map<String, String> notes) {

    /** The file the stack is kept in, at the top of the computer's disk. */
    static final String FILE = "hyperdeck.cfg";
    private static final String SCRIPT = "script\t";
    private static final String NOTE = "note\t";

    HyperDeckStack {
        notes = Map.copyOf(notes);
    }

    /** The stack a file's {@code text} holds, its script {@code otherwise} where the file has none. */
    static HyperDeckStack read(final String text, final String otherwise) {
        String script = otherwise;
        final Map<String, String> notes = new LinkedHashMap<>();
        for (final String line : text.split("\n")) {
            if (line.startsWith(SCRIPT)) {
                script = IsmsQueryEscaping.unescape(line.substring(SCRIPT.length()));
            } else if (line.startsWith(NOTE)) {
                final int tab = line.indexOf('\t', NOTE.length());
                if (tab > NOTE.length()) {
                    notes.put(line.substring(NOTE.length(), tab), IsmsQueryEscaping.unescape(line.substring(tab + 1)));
                }
            }
        }
        return new HyperDeckStack(script, notes);
    }

    /** The file's text that holds the stack. */
    String write() {
        final StringBuilder out = new StringBuilder(SCRIPT).append(IsmsQueryEscaping.escape(script)).append('\n');
        notes.forEach((id, note) -> {
            if (!note.isEmpty()) {
                out.append(NOTE).append(id).append('\t').append(IsmsQueryEscaping.escape(note)).append('\n');
            }
        });
        return out.toString();
    }
}
