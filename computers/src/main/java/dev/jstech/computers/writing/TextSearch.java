/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import java.util.Locale;

/** Looking for words in a text: from a letter on or back, round its end and on, its capitals minded or not. */
public final class TextSearch {

    /** What a search answers when the words are nowhere. */
    public static final int NOWHERE = -1;

    private TextSearch() {
    }

    /**
     * Where the words next stand after a letter, going on from the start once the end is passed.
     *
     * @param from the letter to look from; a find already there is passed over by asking from the one after it
     */
    public static int next(final String text, final String words, final int from, final boolean matchCase) {
        if (words.isEmpty()) {
            return NOWHERE;
        }
        final String in = matchCase ? text : text.toLowerCase(Locale.ROOT);
        final String sought = matchCase ? words : words.toLowerCase(Locale.ROOT);
        final int found = in.indexOf(sought, Math.max(0, from));
        return found >= 0 ? found : in.indexOf(sought);
    }

    /** Where they last stand before a letter, going on from the end once the start is passed. */
    public static int previous(final String text, final String words, final int before, final boolean matchCase) {
        if (words.isEmpty()) {
            return NOWHERE;
        }
        final String in = matchCase ? text : text.toLowerCase(Locale.ROOT);
        final String sought = matchCase ? words : words.toLowerCase(Locale.ROOT);
        final int found = before <= 0 ? -1 : in.lastIndexOf(sought, before - 1);
        return found >= 0 ? found : in.lastIndexOf(sought);
    }

    /** How many times they stand in the text, none over another. */
    public static int count(final String text, final String words, final boolean matchCase) {
        if (words.isEmpty()) {
            return 0;
        }
        final String in = matchCase ? text : text.toLowerCase(Locale.ROOT);
        final String sought = matchCase ? words : words.toLowerCase(Locale.ROOT);
        int total = 0;
        for (int at = in.indexOf(sought); at >= 0; at = in.indexOf(sought, at + sought.length())) {
            total++;
        }
        return total;
    }

    /** The text with other words in the place of these, wherever they stand. */
    public static String replaced(final String text, final String words, final String by, final boolean matchCase) {
        if (words.isEmpty()) {
            return text;
        }
        final String in = matchCase ? text : text.toLowerCase(Locale.ROOT);
        final String sought = matchCase ? words : words.toLowerCase(Locale.ROOT);
        final StringBuilder out = new StringBuilder(text.length());
        int from = 0;
        for (int at = in.indexOf(sought); at >= 0; at = in.indexOf(sought, from)) {
            out.append(text, from, at).append(by);
            from = at + sought.length();
        }
        return out.append(text, from, text.length()).toString();
    }
}
