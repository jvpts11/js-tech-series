/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** The branches drawn beside the commits: which column each commit stands in, and the lines that leave and reach it. */
public final class KnotGraph {

    private KnotGraph() {
    }

    /**
     * A commit's row.
     *
     * @param column where its dot is, counted from the left
     * @param lines  what crosses the row
     */
    public record Row(KnotCommit commit, int column, List<Line> lines) {

        public Row {
            lines = List.copyOf(lines);
        }
    }

    /**
     * A line of a row, from its top to its foot, or to or from its dot.
     *
     * @param from   the column it comes in at, or -1 for one that begins at the dot
     * @param to     the column it leaves at, or -1 for one that ends at the dot
     * @param colour which branch's it is, counted from nought
     */
    public record Line(int from, int to, int colour) {
    }

    /**
     * The rows of {@code log}, newest first as {@link KnotHistory#log} gives them.
     *
     * @param first the commit the first column is kept for, the main branch's, or null
     */
    public static List<Row> of(final List<KnotCommit> log, @Nullable final String first) {
        // The commit each column waits for, null for one that is free; and the colour it is drawn in.
        final List<String> waits = new ArrayList<>();
        final List<Integer> colours = new ArrayList<>();
        int colour = 0;
        if (first != null) {
            waits.add(first);
            colours.add(colour++);
        }
        final List<Row> out = new ArrayList<>();
        boolean begun = first == null;
        // The colour of whatever already goes down the main branch's column above its first commit, or -1 for nothing.
        int above = -1;
        for (int row = 0; row < log.size(); row++) {
            final KnotCommit commit = log.get(row);
            begun |= commit.id().equals(first);
            int column = waits.indexOf(commit.id());
            final boolean known = column >= 0;
            if (!known) {
                column = free(waits, colours, first == null ? 0 : 1);
                waits.set(column, commit.id());
                colours.set(column, colour++);
            }
            final List<Line> lines = new ArrayList<>();
            for (int i = 0; i < waits.size(); i++) {
                final boolean head = i == 0 && commit.id().equals(first);
                final boolean over = i == 0 && (!begun || head);
                if (waits.get(i) == null || over && above < 0) {
                    continue;
                }
                final int hue = over ? above : colours.get(i);
                if (!waits.get(i).equals(commit.id())) {
                    lines.add(new Line(i, i, hue));
                } else if (known) {
                    lines.add(new Line(i, -1, hue));
                    if (i != column) {
                        waits.set(i, null);
                    }
                }
            }
            waits.set(column, null);
            for (int p = 0; p < commit.parents().size(); p++) {
                final String parent = commit.parents().get(p);
                // The main branch goes straight down its column, whatever else waits for the same commit.
                final boolean straight = p == 0 && column == 0 && first != null;
                // Any other keeps its own column until the commit it came from is the next one listed.
                final boolean next = row + 1 < log.size() && log.get(row + 1).id().equals(parent);
                int at = straight || p == 0 && !next ? -1 : waits.indexOf(parent);
                if (at < 0) {
                    at = p == 0 ? column : free(waits, colours, first == null ? 0 : 1);
                    waits.set(at, parent);
                    if (p > 0) {
                        colours.set(at, colour++);
                    }
                }
                final int hue = p == 0 ? colours.get(column) : colours.get(at);
                lines.add(new Line(-1, at, hue));
                if (at == 0 && !begun) {
                    above = hue;
                }
            }
            out.add(new Row(commit, column, lines));
        }
        return out;
    }

    private static int free(final List<String> waits, final List<Integer> colours, final int from) {
        for (int i = from; i < waits.size(); i++) {
            if (waits.get(i) == null) {
                return i;
            }
        }
        waits.add(null);
        colours.add(0);
        return waits.size() - 1;
    }
}
