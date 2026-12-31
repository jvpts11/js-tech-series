/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.edit.CodeRuns;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Writes lines of a language in small letters and its colours, for the panels and windows that show what is made. */
final class ParadoxCode {

    /* The names of IQL's types, which stand out from its other words. */
    private static final Set<String> TYPES = Set.of("INT", "REAL", "TEXT", "BOOL", "TIME", "ITEM", "ITEMS");

    private ParadoxCode() {
    }

    /**
     * Writes {@code count} of the lines from the one at {@code first}, {@code step} apart, each cut to {@code room}.
     *
     * @param spans what each piece of them is, as the language tells
     */
    static void draw(final ParadoxPen pen, final List<String> lines, final List<CodeRuns.Span> spans, final int first,
                     final int count, final float x, final float y, final float room, final float step) {
        final ParadoxPalette.Kinds k = ParadoxPalette.kinds();
        for (int i = first; i < Math.min(lines.size(), first + count); i++) {
            final String line = lines.get(i).replace("\t", "    ");
            final int row = i + 1;
            final List<CodeRuns.Span> here = spans.stream().filter(one -> one.line() == row).toList();
            final int[] inks = new int[line.length()];
            Arrays.fill(inks, pen.page().ink());
            for (final CodeRuns.Span one : here) {
                final int from = Math.max(0, one.column() - 1);
                final int to = Math.min(line.length(), from + one.length());
                final String word = from < to ? line.substring(from, to) : "";
                final int colour = switch (one.ink()) {
                    case KEYWORD -> TYPES.contains(word) ? k.type() : k.word();
                    case NAME -> TYPES.contains(word) || !word.isEmpty() && Character.isUpperCase(word.charAt(0))
                            && !word.equals(word.toUpperCase(Locale.ROOT)) ? k.type() : pen.page().ink();
                    case NUMBER, TEXT -> k.number();
                    case COMMENT -> pen.page().dim();
                    default -> pen.page().ink();
                };
                for (int at = from; at < to; at++) {
                    inks[at] = colour;
                }
            }
            write(pen, line, inks, x, y + (i - first) * step, room);
        }
    }

    private static void write(final ParadoxPen pen, final String line, final int[] inks, final float x, final float y,
                              final float room) {
        final String shown = pen.cut(line, room, ShellPen.SMALL);
        float at = x;
        int from = 0;
        while (from < shown.length()) {
            int to = from + 1;
            while (to < shown.length() && inks[Math.min(to, inks.length - 1)] == inks[Math.min(from,
                    inks.length - 1)]) {
                to++;
            }
            at += pen.text(shown.substring(from, to), at, y, inks[Math.min(from, inks.length - 1)], ShellPen.SMALL);
            from = to;
        }
    }

    /** One statement broken into lines where its clauses begin, for a narrow panel. */
    static List<String> folded(final ParadoxPen pen, final String statement, final float room) {
        final String broken = statement.replace(" AS ", " AS\n  ").replace(" WHEN ", "\n  WHEN\n    ")
                .replace(" EVERY ", "\n  EVERY ").replace(" AND ", " AND\n    ").replace("; ", ";\n    ");
        final List<String> out = new ArrayList<>();
        for (final String line : broken.split("\n")) {
            String rest = line;
            final String indent = line.substring(0, line.length() - line.stripLeading().length());
            while (pen.wide(rest, ShellPen.SMALL) > room && rest.strip().contains(" ")) {
                int cut = rest.length();
                while (cut > indent.length() + 1 && pen.wide(rest.substring(0, cut), ShellPen.SMALL) > room) {
                    cut = rest.lastIndexOf(' ', cut - 1);
                }
                if (cut <= indent.length() + 1) {
                    break;
                }
                out.add(rest.substring(0, cut));
                rest = indent + "  " + rest.substring(cut).strip();
            }
            out.add(rest);
        }
        return out;
    }
}
