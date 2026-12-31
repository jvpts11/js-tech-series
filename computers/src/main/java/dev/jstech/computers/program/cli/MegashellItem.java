/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * One thing Megashell's pipes carry: a process, a service, a file, or a line of text, by what it is rather than by how
 * it was printed.
 *
 * <p>That is what sets this shell apart from the prompt beside it, whose pipes carry the printed lines: a list of
 * these is sorted by a figure as a figure and filtered by a name wherever the name's column stands. Nothing here
 * knows a machine, so what the filters do is tested by itself.
 *
 * @param properties what it is, by name, in the order its table shows them
 * @param text       the line it is, for a line of text; what a thing with properties says when only words are wanted
 */
record MegashellItem(Map<String, String> properties, String text) {

    private static final String LENGTH = "Length";
    private static final long KILO = 1024L;

    MegashellItem {
        properties = new LinkedHashMap<>(properties);
    }

    /** A line of text, whose only property is how long it is. */
    static MegashellItem line(final String text) {
        return new MegashellItem(Map.of(LENGTH, String.valueOf(text.length())), text);
    }

    /** Whether it is a line of text rather than a thing with a table of its own. */
    boolean isLine() {
        return this.properties.size() == 1 && this.properties.containsKey(LENGTH);
    }

    /** What the property of that name says, whatever its letters' case, or nothing for one it has not. */
    String get(final String property) {
        for (final Map.Entry<String, String> one : this.properties.entrySet()) {
            if (one.getKey().equalsIgnoreCase(property)) {
                return one.getValue();
            }
        }
        return "";
    }

    /** Only those properties of it, under the names asked for, which is what Select-Object leaves. */
    MegashellItem only(final List<String> names) {
        final Map<String, String> kept = new LinkedHashMap<>();
        for (final String name : names) {
            kept.put(name, get(name));
        }
        return new MegashellItem(kept, String.join(" ", kept.values()));
    }

    /** Orders two values as Megashell does: as figures when both are, or else as words whatever their case. */
    static int compare(final String left, final String right) {
        final Double a = figure(left);
        final Double b = figure(right);
        return a != null && b != null ? Double.compare(a, b) : left.compareToIgnoreCase(right);
    }

    /** The figure a word is, with the size after it (10MB) worked out, or null for a word that is none. */
    static Double figure(final String word) {
        String digits = word.replace(",", "").strip().toUpperCase(Locale.ROOT);
        long times = 1L;
        for (final Map.Entry<String, Long> unit : Map.of("KB", KILO, "MB", KILO * KILO, "GB", KILO * KILO * KILO)
                .entrySet()) {
            if (digits.endsWith(unit.getKey())) {
                digits = digits.substring(0, digits.length() - 2).strip();
                times = unit.getValue();
                break;
            }
        }
        if (digits.isEmpty() || digits.chars().anyMatch(c -> !Character.isDigit(c) && c != '.' && c != '-')) {
            return null;
        }
        try {
            return Double.parseDouble(digits) * times;
        } catch (final NumberFormatException notOne) {
            return null;
        }
    }

    /**
     * The table these make, heads and rules first, each column as wide as the widest thing in it: figures against
     * their right edge, and a last column of words left to run as long as it is. Lines of text are themselves.
     */
    static List<String> shown(final List<MegashellItem> items, final int width) {
        final List<String> out = new ArrayList<>();
        if (items.isEmpty()) {
            return out;
        }
        if (items.getFirst().isLine()) {
            items.forEach(item -> out.add(item.text()));
            return out;
        }
        final List<String> heads = new ArrayList<>(items.getFirst().properties().keySet());
        final int[] widths = new int[heads.size()];
        final boolean[] figures = new boolean[heads.size()];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = heads.get(i).length();
            figures[i] = true;
            for (final MegashellItem item : items) {
                final String value = item.get(heads.get(i));
                widths[i] = Math.max(widths[i], value.length());
                figures[i] &= value.isEmpty() || figure(value) != null;
            }
        }
        final List<String> rules = new ArrayList<>();
        heads.forEach(head -> rules.add("-".repeat(head.length())));
        out.add("");
        out.add(row(heads, widths, figures, width));
        out.add(row(rules, widths, figures, width));
        for (final MegashellItem item : items) {
            final List<String> cells = new ArrayList<>();
            heads.forEach(head -> cells.add(item.get(head)));
            out.add(row(cells, widths, figures, width));
        }
        return out;
    }

    private static String row(final List<String> cells, final int[] widths, final boolean[] figures, final int width) {
        final StringBuilder line = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            final String cell = cells.get(i);
            final int room = widths[i] - cell.length();
            line.append(i == 0 ? "" : " ").append(figures[i] ? " ".repeat(room) + cell
                    : i == cells.size() - 1 ? cell : cell + " ".repeat(room));
        }
        return line.length() > width && width > 1 ? line.substring(0, width) : line.toString();
    }
}
