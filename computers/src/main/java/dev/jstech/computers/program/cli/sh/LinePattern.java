/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.sh;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.jetbrains.annotations.Nullable;

/**
 * A pattern as {@code grep} and {@code sed} write one, matched against a line at a time.
 *
 * <p>There are two ways of writing them, and always have been: the basic one, where a bracket, a brace, a plus or a
 * question mark is a letter until a backslash says otherwise, and the extended one of {@code -E}, where it is the
 * other way round. A pattern is a player's, and some take longer than the age of the world to fail; so each line is
 * given only so much looking at, and one that would need more is taken as holding nothing.
 */
public final class LinePattern {

    private final Pattern pattern;

    /* How many letters of a line may be looked at before a pattern is given up on it. */
    private static final int MOST_LOOKS = 200_000;
    /* The marks a basic pattern writes with a backslash where an extended one writes them bare. */
    private static final String TURNED = "(){}|+?";
    private static final String CLASS_OPENS = "[:";
    private static final String CLASS_CLOSES = ":]";

    private LinePattern(final Pattern pattern) {
        this.pattern = pattern;
    }

    /**
     * Reads one.
     *
     * @param extended   whether it is written the extended way
     * @param ignoreCase whether capitals and small letters are the same
     * @return it, or null when it is not written as one
     */
    @Nullable
    public static LinePattern of(final String written, final boolean extended, final boolean ignoreCase) {
        try {
            return new LinePattern(Pattern.compile(translated(written, extended),
                    ignoreCase ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0));
        } catch (final PatternSyntaxException notOne) {
            return null;
        }
    }

    /** One that is those very letters, whatever they are. */
    public static LinePattern plain(final String letters, final boolean ignoreCase) {
        return new LinePattern(Pattern.compile(Pattern.quote(letters),
                ignoreCase ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0));
    }

    /** Whether it is anywhere in {@code line}. */
    public boolean in(final String line) {
        final Matcher found = matcher(line);
        try {
            return found.find();
        } catch (final TooMuch given) {
            return false;
        }
    }

    /**
     * The line with what it finds put another way.
     *
     * @param put   what goes in its place: {@code &} is what was found, {@code \1} what its first brackets held
     * @param from  the first of them that is changed, counted from 1
     * @param every whether the ones after it are too
     * @return the line, or null when it holds none to change
     */
    @Nullable
    public String replaced(final String line, final String put, final int from, final boolean every) {
        final Matcher found = matcher(line);
        final StringBuilder out = new StringBuilder();
        int at = 0;
        int count = 0;
        boolean changed = false;
        try {
            while (found.find()) {
                count++;
                if (count < from) {
                    continue;
                }
                out.append(line, at, found.start()).append(filled(put, found));
                at = found.end();
                changed = true;
                if (!every) {
                    break;
                }
            }
        } catch (final TooMuch given) {
            return changed ? out.append(line.substring(at)).toString() : null;
        }
        return changed ? out.append(line.substring(at)).toString() : null;
    }

    private Matcher matcher(final String line) {
        return this.pattern.matcher(new Looked(line, new int[] {MOST_LOOKS}));
    }

    private static String filled(final String put, final Matcher found) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < put.length(); i++) {
            final char c = put.charAt(i);
            if (c == '&') {
                out.append(found.group());
            } else if (c != '\\' || i + 1 >= put.length()) {
                out.append(c);
            } else {
                final char next = put.charAt(++i);
                if (Character.isDigit(next)) {
                    final int group = next - '0';
                    final String held = group > found.groupCount() ? null : found.group(group);
                    out.append(held == null ? "" : held);
                } else {
                    out.append(next == 'n' ? '\n' : next == 't' ? '\t' : next);
                }
            }
        }
        return out.toString();
    }

    /* The same pattern the way the matcher underneath writes one. */
    private static String translated(final String written, final boolean extended) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < written.length(); i++) {
            final char c = written.charAt(i);
            if (c == '[') {
                i = brackets(written, i, out);
            } else if (c == '\\' && i + 1 < written.length()) {
                final char next = written.charAt(++i);
                if (TURNED.indexOf(next) >= 0 && !extended) {
                    out.append(next);
                } else {
                    // \< and \> are where a word begins and ends.
                    out.append(next == '<' || next == '>' ? "\\b" : "\\" + next);
                }
            } else if (TURNED.indexOf(c) >= 0 && !extended || c == '*' && out.isEmpty()) {
                out.append('\\').append(c);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    /* A set in square brackets, where only the bracket that ends it is a mark; gives where that one stands. */
    private static int brackets(final String written, final int from, final StringBuilder out) {
        int at = from + 1;
        out.append('[');
        if (at < written.length() && written.charAt(at) == '^') {
            out.append('^');
            at++;
        }
        final int first = at;
        while (at < written.length() && (written.charAt(at) != ']' || at == first)) {
            final char c = written.charAt(at);
            if (written.startsWith(CLASS_OPENS, at) && written.indexOf(CLASS_CLOSES, at) > 0) {
                final int end = written.indexOf(CLASS_CLOSES, at);
                final String kind = written.substring(at + 2, end);
                out.append("\\p{").append(kind.isEmpty() ? "" : Character.toUpperCase(kind.charAt(0))
                        + kind.substring(1)).append('}');
                at = end + 2;
                continue;
            }
            if ("[]\\&^".indexOf(c) >= 0) {
                out.append('\\');
            }
            out.append(c);
            at++;
        }
        out.append(']');
        return at;
    }

    /** A line that counts how often it is looked at, and ends the search when that is too often. */
    private record Looked(String line, int[] left) implements CharSequence {

        @Override
        public int length() {
            return this.line.length();
        }

        @Override
        public char charAt(final int index) {
            if (--this.left[0] < 0) {
                throw new TooMuch();
            }
            return this.line.charAt(index);
        }

        @Override
        public CharSequence subSequence(final int start, final int end) {
            return this.line.substring(start, end);
        }

        @Override
        public String toString() {
            return this.line;
        }
    }

    /** Thrown out of a search that would go on for ever. */
    private static final class TooMuch extends RuntimeException {

        private static final long serialVersionUID = 1L;

        TooMuch() {
            super(null, null, false, false);
        }
    }
}
