/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** What an editor's menus do to lines of text. */
public final class TextTools {

    /** How many pairs of lines are weighed against each other at most to find which changed. */
    private static final long MOST_WEIGHED = 250_000L;

    private TextTools() {
    }

    /** Every word begun with a capital and the rest of it small. */
    public static String capitalized(final String text) {
        final StringBuilder out = new StringBuilder(text.length());
        boolean begins = true;
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            out.append(begins ? Character.toUpperCase(c) : Character.toLowerCase(c));
            begins = !Character.isLetterOrDigit(c) && c != '\'';
        }
        return out.toString();
    }

    /** The lines in the order of the alphabet, their capitals no matter. */
    public static String sorted(final String text) {
        final List<String> lines = new ArrayList<>(Arrays.asList(text.split("\n", -1)));
        lines.sort((a, b) -> {
            final int order = a.toLowerCase(Locale.ROOT).compareTo(b.toLowerCase(Locale.ROOT));
            return order != 0 ? order : a.compareTo(b);
        });
        return String.join("\n", lines);
    }

    /** The lines made one, a blank between what each had. */
    public static String joined(final String text) {
        final StringBuilder out = new StringBuilder(text.length());
        for (final String line : text.split("\n", -1)) {
            final String words = line.strip();
            if (!words.isEmpty()) {
                out.append(out.isEmpty() ? "" : " ").append(out.isEmpty() ? line.stripTrailing() : words);
            }
        }
        return out.toString();
    }

    /** Every line without the blanks after its last word. */
    public static String trimmed(final String text) {
        return Arrays.stream(text.split("\n", -1)).map(String::stripTrailing).collect(Collectors.joining("\n"));
    }

    /**
     * Paragraphs filled again to a width, as CDE's Text Editor formats them: the lines of each joined and broken at
     * the blanks between words. An empty line stands between two paragraphs and stays.
     */
    public static String filled(final String text, final int columns) {
        final List<String> out = new ArrayList<>();
        final StringBuilder row = new StringBuilder();
        for (final String line : text.split("\n", -1)) {
            if (line.isBlank()) {
                flush(out, row);
                out.add("");
                continue;
            }
            for (final String word : line.strip().split("\\s+")) {
                if (!row.isEmpty() && row.length() + 1 + word.length() > columns) {
                    flush(out, row);
                }
                row.append(row.isEmpty() ? "" : " ").append(word);
            }
        }
        flush(out, row);
        return String.join("\n", out);
    }

    /** How many words there are. */
    public static int words(final String text) {
        final String all = text.strip();
        return all.isEmpty() ? 0 : all.split("\\s+").length;
    }

    /**
     * How each line stands to an older text of the same page: true for one that is not in it where it stands now, as
     * an editor marks beside the lines somebody changed.
     */
    public static List<Boolean> changed(final List<String> before, final List<String> after) {
        final int least = Math.min(before.size(), after.size());
        int head = 0;
        while (head < least && before.get(head).equals(after.get(head))) {
            head++;
        }
        int tail = 0;
        while (tail < least - head
                && before.get(before.size() - 1 - tail).equals(after.get(after.size() - 1 - tail))) {
            tail++;
        }
        final List<Boolean> out = new ArrayList<>(Collections.nCopies(after.size(), false));
        final List<String> was = before.subList(head, before.size() - tail);
        final List<String> is = after.subList(head, after.size() - tail);
        final boolean[] kept = kept(was, is);
        for (int i = 0; i < is.size(); i++) {
            out.set(head + i, !kept[i]);
        }
        return out;
    }

    /** Which lines of {@code is} stand in {@code was} too, in the longest run of them that keeps their order. */
    private static boolean[] kept(final List<String> was, final List<String> is) {
        final boolean[] out = new boolean[is.size()];
        // Two pages with nothing in common to speak of are not weighed line by line: every one of them changed.
        if ((long) was.size() * is.size() > MOST_WEIGHED) {
            return out;
        }
        final int[][] longest = new int[was.size() + 1][is.size() + 1];
        for (int i = was.size() - 1; i >= 0; i--) {
            for (int j = is.size() - 1; j >= 0; j--) {
                longest[i][j] = was.get(i).equals(is.get(j)) ? longest[i + 1][j + 1] + 1
                        : Math.max(longest[i + 1][j], longest[i][j + 1]);
            }
        }
        int i = 0;
        int j = 0;
        while (i < was.size() && j < is.size()) {
            if (was.get(i).equals(is.get(j))) {
                out[j] = true;
                i++;
                j++;
            } else if (longest[i + 1][j] >= longest[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }
        return out;
    }

    private static void flush(final List<String> out, final StringBuilder row) {
        if (!row.isEmpty()) {
            out.add(row.toString());
            row.setLength(0);
        }
    }
}
