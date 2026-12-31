/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import java.util.ArrayList;
import java.util.List;

/** The lines of a page broken into the rows it is seen in: each at its last blank that fits, or where it must. */
public final class WrappedRows {

    private WrappedRows() {
    }

    /** How wide a piece of a line is. */
    @FunctionalInterface
    public interface IMeasure {

        /** The width of the letters of {@code line} from one to before another. */
        float width(int line, int from, int to);
    }

    /**
     * A row.
     *
     * @param line the line it is of, counted from nought
     * @param from the first of its letters
     * @param to   the letter after its last
     */
    public record Row(int line, int from, int to) {
    }

    /**
     * The rows of a line.
     *
     * @param room how wide a row may be, or 0 for a line that is never broken
     */
    public static List<Row> of(final int line, final String text, final float room, final IMeasure measure) {
        final List<Row> out = new ArrayList<>();
        int from = 0;
        while (room > 0 && from < text.length() && measure.width(line, from, text.length()) > room) {
            int end = from + 1;
            int blank = -1;
            while (end < text.length() && measure.width(line, from, end + 1) <= room) {
                if (text.charAt(end) == ' ') {
                    blank = end;
                }
                end++;
            }
            // The blank a row is broken at stays on it, past its edge, so every letter is on some row.
            final int cut = text.charAt(end) == ' ' ? end + 1 : blank > from ? blank + 1 : end;
            out.add(new Row(line, from, cut));
            from = cut;
        }
        if (from < text.length() || out.isEmpty()) {
            out.add(new Row(line, from, text.length()));
        }
        return out;
    }

    /** Which of {@code rows} a letter of a line is on; one that begins a row is on that row. */
    public static int at(final List<Row> rows, final int line, final int col) {
        int found = 0;
        for (int i = 0; i < rows.size(); i++) {
            final Row row = rows.get(i);
            if (row.line() > line || row.line() == line && row.from() > col) {
                break;
            }
            found = i;
        }
        return found;
    }
}
