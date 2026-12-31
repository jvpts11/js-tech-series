/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import dev.jstech.computers.os.edit.CodeRuns;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What an editor open on a style sheet knows of it (computers/docs/design/internet.md): what each word is, for its
 * colour, and the colour a line gives, for the sample shown beside it.
 */
public final class CssTyping {

    private static final String EXTENSION = ".css";
    private static final Pattern PROPERTY = Pattern.compile("([A-Za-z-]+)(\\s*:\\s*)([^;{}]*)");
    private static final Pattern COLOUR = Pattern.compile("#[0-9A-Fa-f]{3,8}|rgba?\\([^)]*\\)|[A-Za-z]+");
    private static final String COMMENT = "/*";
    private static final String COMMENT_END = "*/";

    private CssTyping() {
    }

    /** Whether that path is of a style sheet. */
    public static boolean is(final String path) {
        return path.toLowerCase(Locale.ROOT).endsWith(EXTENSION);
    }

    /** The colour of each word of a sheet: its selectors, its properties, their values and its comments. */
    public static List<CodeRuns.Span> colours(final List<String> lines) {
        final List<CodeRuns.Span> out = new ArrayList<>();
        boolean commented = false;
        int depth = 0;
        for (int i = 0; i < lines.size(); i++) {
            final String line = lines.get(i);
            int at = 0;
            while (at < line.length()) {
                if (commented) {
                    final int end = line.indexOf(COMMENT_END, at);
                    final int to = end < 0 ? line.length() : end + COMMENT_END.length();
                    out.add(new CodeRuns.Span(i + 1, at + 1, to - at, CodeRuns.Ink.COMMENT));
                    commented = end < 0;
                    at = to;
                    continue;
                }
                final int comment = line.indexOf(COMMENT, at);
                final int to = comment < 0 ? line.length() : comment;
                depth = rule(line.substring(at, to), i + 1, at, depth, out);
                commented = comment >= 0;
                at = to;
            }
        }
        return out;
    }

    /** The colour each line gives something, by its number from one: a ground's, an edge's or the text's. */
    public static Map<Integer, Integer> samples(final List<String> lines) {
        final Map<Integer, Integer> out = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            final Matcher said = PROPERTY.matcher(lines.get(i));
            while (said.find()) {
                final OptionalInt colour = colourOf(said.group(1), said.group(3));
                if (colour.isPresent()) {
                    out.putIfAbsent(i + 1, colour.getAsInt());
                }
            }
        }
        return out;
    }

    /* The first colour a property's value names, for one that takes a colour. */
    private static OptionalInt colourOf(final String property, final String value) {
        final String name = property.toLowerCase(Locale.ROOT);
        if (!name.contains("color") && !name.startsWith("background") && !name.startsWith("border")
                && !name.contains("shadow")) {
            return OptionalInt.empty();
        }
        final Matcher words = COLOUR.matcher(value);
        while (words.find()) {
            final OptionalInt colour = CssColor.parse(words.group());
            if (colour.isPresent() && colour.getAsInt() != CssColor.CLEAR) {
                return colour;
            }
        }
        return OptionalInt.empty();
    }

    /* Colours a piece of a line, its braces counted: what stands outside them names what a rule is for. */
    private static int rule(final String piece, final int line, final int from, final int open,
                            final List<CodeRuns.Span> out) {
        int depth = open;
        int start = 0;
        for (int i = 0; i <= piece.length(); i++) {
            final char c = i < piece.length() ? piece.charAt(i) : '\n';
            if (c != '{' && c != '}' && c != '\n') {
                continue;
            }
            words(piece.substring(start, i), line, from + start, depth > 0, out);
            depth = Math.max(0, depth + (c == '{' ? 1 : c == '}' ? -1 : 0));
            start = i + 1;
        }
        return depth;
    }

    private static void words(final String piece, final int line, final int from, final boolean inside,
                              final List<CodeRuns.Span> out) {
        if (!inside) {
            final String bare = piece.strip();
            if (!bare.isEmpty()) {
                out.add(new CodeRuns.Span(line, from + piece.indexOf(bare) + 1, bare.length(), CodeRuns.Ink.NAME));
            }
            return;
        }
        final Matcher said = PROPERTY.matcher(piece);
        while (said.find()) {
            out.add(new CodeRuns.Span(line, from + said.start(1) + 1, said.group(1).length(), CodeRuns.Ink.KEYWORD));
            final int length = said.group(3).stripTrailing().length();
            if (length > 0) {
                out.add(new CodeRuns.Span(line, from + said.start(3) + 1, length, CodeRuns.Ink.TEXT));
            }
        }
    }
}
