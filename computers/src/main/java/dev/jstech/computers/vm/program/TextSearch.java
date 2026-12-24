/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

/**
 * Finding a text inside another in a time that grows with the two of them added up, however they are made. The plain
 * search tries the whole of what it looks for at every place, which for two long texts of one letter repeated is their
 * lengths multiplied, and a program chooses both.
 */
final class TextSearch {

    /* What is looked for this short is looked for the plain way, which costs at most this many looks a letter. */
    private static final int SHORT = 16;

    private TextSearch() {
    }

    /** Where {@code found} first is in {@code text} from {@code from} on, or -1. */
    static int indexOf(final String text, final String found, final int from) {
        return found.length() <= SHORT ? text.indexOf(found, from) : indexOf(text, found, from, backOf(found));
    }

    /** {@code text} with every {@code found} made {@code with}, as Java's own replace makes it. */
    static String replace(final String text, final String found, final String with) {
        if (found.length() <= SHORT) {
            return text.replace(found, with);
        }
        final int[] back = backOf(found);
        final StringBuilder out = new StringBuilder(text.length());
        int from = 0;
        for (int at = indexOf(text, found, 0, back); at >= 0; at = indexOf(text, found, from, back)) {
            out.append(text, from, at).append(with);
            from = at + found.length();
        }
        return from == 0 ? text : out.append(text, from, text.length()).toString();
    }

    /** How many times {@code found}, which is not empty, is in {@code text}, none reaching into the next. */
    static long count(final String text, final String found) {
        final int[] back = found.length() <= SHORT ? null : backOf(found);
        long count = 0L;
        int from = 0;
        while (true) {
            final int at = back == null ? text.indexOf(found, from) : indexOf(text, found, from, back);
            if (at < 0) {
                return count;
            }
            count++;
            from = at + found.length();
        }
    }

    /* The search of Knuth, Morris and Pratt, which never looks at a letter of the text again. */
    private static int indexOf(final String text, final String found, final int from, final int[] back) {
        int matched = 0;
        for (int at = Math.max(0, from); at < text.length(); at++) {
            final char letter = text.charAt(at);
            while (matched > 0 && found.charAt(matched) != letter) {
                matched = back[matched - 1];
            }
            if (found.charAt(matched) == letter && ++matched == found.length()) {
                return at - matched + 1;
            }
        }
        return -1;
    }

    /* For each place of {@code found}, how much of its start the text up to there ends in. */
    private static int[] backOf(final String found) {
        final int[] back = new int[found.length()];
        int matched = 0;
        for (int at = 1; at < found.length(); at++) {
            while (matched > 0 && found.charAt(matched) != found.charAt(at)) {
                matched = back[matched - 1];
            }
            if (found.charAt(matched) == found.charAt(at)) {
                matched++;
            }
            back[at] = matched;
        }
        return back;
    }
}
