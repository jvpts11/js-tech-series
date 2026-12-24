/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * The widths a table's columns read best at. Shared out by how much each column holds, a column of short names beside
 * one of a few numbers wraps every name while the numbers stand in room they do not use; here the columns give each
 * other room as long as the table grows shorter by it. The words are measured once, so a try costs a few additions.
 */
final class GuideColumns {

    /* The words' widths: by row, the heads first, then by column. */
    private final int[][][] words;
    private final int[] spaces;
    private final int pads;

    /** How much room one column gives another at a time, in pixels, the longest try first. */
    private static final int[] TRIES = {16, 8, 4, 2};

    private GuideColumns(final int[][][] words, final int[] spaces, final int pads) {
        this.words = words;
        this.spaces = spaces;
        this.pads = pads;
    }

    /** The columns of a table of those heads and cells, each cell with {@code pads} pixels of room at its sides. */
    static GuideColumns of(final List<String> heads, final List<List<String>> cells, final TextSize[] sizes,
                           final int pads, final IGuideText text) {
        final int[][][] words = new int[cells.size() + 1][heads.size()][];
        final int[] spaces = new int[heads.size()];
        for (int column = 0; column < heads.size(); column++) {
            final TextSize size = sizes[column];
            spaces[column] = text.width(" ", size);
            words[0][column] = measured(heads.get(column), TextSize.SMALL_BOLD, text);
            for (int row = 0; row < cells.size(); row++) {
                words[row + 1][column] = measured(cells.get(row).get(column), size, text);
            }
        }
        return new GuideColumns(words, spaces, pads);
    }

    /** Moves room between the columns of {@code widths}, none narrower than its {@code floor}, while it shortens it. */
    void balance(final int[] widths, final int[] floor) {
        int best = this.lines(widths);
        for (final int step : TRIES) {
            boolean shorter = true;
            while (shorter) {
                shorter = false;
                for (int from = 0; from < widths.length; from++) {
                    for (int to = 0; to < widths.length; to++) {
                        if (from == to || widths[from] - step < floor[from]) {
                            continue;
                        }
                        widths[from] -= step;
                        widths[to] += step;
                        final int lines = this.lines(widths);
                        if (lines < best) {
                            best = lines;
                            shorter = true;
                        } else {
                            widths[from] += step;
                            widths[to] -= step;
                        }
                    }
                }
            }
        }
    }

    /** How many lines the table runs to at those widths, its heads counted. */
    private int lines(final int[] widths) {
        int lines = 0;
        for (final int[][] row : this.words) {
            int tallest = 1;
            for (int column = 0; column < row.length; column++) {
                tallest = Math.max(tallest, wrapped(row[column], this.spaces[column], widths[column] - this.pads));
            }
            lines += tallest;
        }
        return lines;
    }

    /** How many lines words of those widths run to in {@code room}, a word wider than it broken into as many. */
    private static int wrapped(final int[] words, final int space, final int room) {
        final IntUnaryOperator broken = width -> Math.max(0, (width - 1) / Math.max(1, room));
        int lines = 1;
        int used = 0;
        for (final int word : words) {
            if (used > 0 && used + space + word > room) {
                lines++;
                used = 0;
            }
            lines += broken.applyAsInt(word);
            used += (used > 0 ? space : 0) + Math.min(word, room);
        }
        return lines;
    }

    private static int[] measured(final String cell, final TextSize size, final IGuideText text) {
        return List.of(cell.split(" ")).stream().filter(word -> !word.isEmpty())
                .mapToInt(word -> text.width(word, size)).toArray();
    }
}
