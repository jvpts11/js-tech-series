/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.ArrayList;
import java.util.List;

/**
 * A table a tool prints, its columns laid by what they hold and by the width of the terminal it is read on.
 *
 * <p>Each tool used to give its columns widths of its own choosing. A name longer than the width chosen ran into the
 * column after it, a figure longer than its column lost its first digits, and a table planned for a monitor folded in
 * half in a narrow window. Here a column is as wide as its widest cell, with room between it and the next, and when
 * the whole is wider than the terminal the widest column of words gives way, a cell at a time, cut with a tilde. A
 * figure is never cut: a size with its first digits gone reads as another size.
 *
 * <p>Pure, with nothing of the game in it: the rows go in as words and come out as lines.
 */
public final class CliTable {

    private final boolean[] figures;
    private final List<String[]> rows = new ArrayList<>();

    /* The room between two columns, and what it shrinks to before any column is cut. */
    private static final int GAP = 2;
    private static final int NARROW_GAP = 1;
    /* The least a column of words is cut down to: a letter, the tilde, and enough to tell two names apart. */
    private static final int LEAST = 4;
    private static final char CUT = '~';

    private CliTable(final boolean[] figures) {
        this.figures = figures;
    }

    /**
     * A table of as many columns as {@code figures} has entries.
     *
     * @param figures for each column, whether it holds figures, which stand against the right of their column and
     *                are never cut; a column of words stands against the left
     */
    public static CliTable of(final boolean... figures) {
        return new CliTable(figures.clone());
    }

    /** Adds a row: a heading or a line of the table, a cell a column, the missing ones empty. */
    public CliTable row(final String... cells) {
        final String[] row = new String[this.figures.length];
        for (int column = 0; column < row.length; column++) {
            row[column] = column < cells.length && cells[column] != null ? cells[column] : "";
        }
        this.rows.add(row);
        return this;
    }

    /** Whether nothing was added. */
    public boolean isEmpty() {
        return this.rows.isEmpty();
    }

    /** The table's lines for a terminal {@code width} characters wide, none ending in spaces. */
    public List<String> lines(final int width) {
        final int[] widths = widest();
        final int gap = fit(widths, width);
        final List<String> lines = new ArrayList<>(this.rows.size());
        for (final String[] row : this.rows) {
            lines.add(line(row, widths, gap));
        }
        return lines;
    }

    /**
     * Where each column starts on a terminal {@code width} characters wide, and, one past the last column, where the
     * table ends: for a tool that draws its heading itself, in colours or in the reader's language, over the columns
     * the rows stand in.
     */
    public int[] starts(final int width) {
        final int[] widths = widest();
        final int gap = fit(widths, width);
        final int[] starts = new int[widths.length + 1];
        for (int column = 0; column < widths.length; column++) {
            starts[column + 1] = starts[column] + widths[column] + gap;
        }
        if (widths.length > 0) {
            starts[widths.length] -= gap;
        }
        return starts;
    }

    private int[] widest() {
        final int[] widths = new int[this.figures.length];
        for (final String[] row : this.rows) {
            for (int column = 0; column < widths.length; column++) {
                widths[column] = Math.max(widths[column], row[column].length());
            }
        }
        return widths;
    }

    /* Narrows the columns until the table fits the terminal, and says the room left between two of them. */
    private int fit(final int[] widths, final int width) {
        int gap = GAP;
        if (total(widths, gap) > width) {
            gap = NARROW_GAP;
        }
        int over = total(widths, gap) - width;
        while (over > 0) {
            int widest = -1;
            for (int column = 0; column < widths.length; column++) {
                if (!this.figures[column] && widths[column] > LEAST
                        && (widest < 0 || widths[column] > widths[widest])) {
                    widest = column;
                }
            }
            if (widest < 0) {
                // Nothing left to cut: the terminal wraps the line, which is better than a figure that lies.
                break;
            }
            final int taken = Math.min(over, widths[widest] - LEAST);
            widths[widest] -= taken;
            over -= taken;
        }
        return gap;
    }

    private static int total(final int[] widths, final int gap) {
        int total = Math.max(0, widths.length - 1) * gap;
        for (final int each : widths) {
            total += each;
        }
        return total;
    }

    private String line(final String[] row, final int[] widths, final int gap) {
        final StringBuilder line = new StringBuilder();
        for (int column = 0; column < row.length; column++) {
            if (column > 0) {
                line.append(" ".repeat(gap));
            }
            final String cell = cut(row[column], widths[column]);
            final int room = widths[column] - cell.length();
            if (this.figures[column]) {
                line.append(" ".repeat(room)).append(cell);
            } else {
                line.append(cell).append(" ".repeat(room));
            }
        }
        return line.toString().stripTrailing();
    }

    private static String cut(final String cell, final int width) {
        if (cell.length() <= width) {
            return cell;
        }
        return cell.substring(0, Math.max(0, width - 1)) + CUT;
    }
}
