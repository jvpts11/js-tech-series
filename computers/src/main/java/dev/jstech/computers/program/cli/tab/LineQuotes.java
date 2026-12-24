/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import dev.jstech.computers.program.cli.CliTokenizer;

/**
 * How a finished word is written on the line so that the shell reads it back as the one word it is. Every shell here
 * reads a word in quotes the same way, and none of them takes a backslash before a space, so quotes it is on all.
 */
public final class LineQuotes {

    private static final char DOUBLE = '"';
    private static final char SINGLE = '\'';
    /* The marks a shell takes for its own when they are written bare. */
    private static final String MARKS = "|<>";

    private LineQuotes() {
    }

    /** Whether the shell would read {@code word} as something else than that one word, written bare. */
    public static boolean needed(final String word) {
        if (word.isEmpty() || word.equals("&")) {
            return true;
        }
        for (int i = 0; i < word.length(); i++) {
            final char c = word.charAt(i);
            if (Character.isWhitespace(c) || c == DOUBLE || c == SINGLE || MARKS.indexOf(c) >= 0) {
                return true;
            }
        }
        return false;
    }

    /** What is written, without the pair of quotes round all of it when there is one. */
    public static String bare(final String written) {
        final int last = written.length() - 1;
        return last > 0 && written.charAt(0) == written.charAt(last)
                && (written.charAt(0) == DOUBLE || written.charAt(0) == SINGLE) ? written.substring(1, last) : written;
    }

    /** Whether there is any way to write {@code word}: with both kinds of quote in it there is none. */
    public static boolean writable(final String word) {
        return word.indexOf(DOUBLE) < 0 || word.indexOf(SINGLE) < 0;
    }

    /**
     * The quote {@code word} is written in: the one it was begun with, when there is one it can keep, or
     * {@link CliTokenizer#NO_QUOTE} when it needs none.
     */
    public static char around(final String word, final char begun) {
        if (begun == CliTokenizer.NO_QUOTE && !needed(word)) {
            return CliTokenizer.NO_QUOTE;
        }
        if (begun != CliTokenizer.NO_QUOTE && word.indexOf(begun) < 0) {
            return begun;
        }
        return word.indexOf(DOUBLE) < 0 ? DOUBLE : SINGLE;
    }
}
