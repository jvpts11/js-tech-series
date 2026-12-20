/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** Reads the rows the computer answers the Cluster Manager's tabs with: each a mark, then its words. */
final class ClusterRows {

    private ClusterRows() {
    }

    /** The rows of {@code reply} marked {@code mark}, their words split; none without a reply. */
    static List<String[]> of(@Nullable final SupercomputerAppReplyPayload reply, final String mark) {
        final List<String[]> out = new ArrayList<>();
        if (reply == null) {
            return out;
        }
        for (int i = 0; i < reply.rows().size(); i++) {
            final String[] cells = reply.cells(i);
            if (cells.length > 0 && cells[0].equals(mark)) {
                out.add(cells);
            }
        }
        return out;
    }

    /** Every row of {@code reply}, its words split, for an answer whose rows carry no mark. */
    static List<String[]> all(@Nullable final SupercomputerAppReplyPayload reply) {
        final List<String[]> out = new ArrayList<>();
        if (reply != null) {
            for (int i = 0; i < reply.rows().size(); i++) {
                out.add(reply.cells(i));
            }
        }
        return out;
    }

    /** The first row marked {@code mark}, or null. */
    @Nullable
    static String[] first(@Nullable final SupercomputerAppReplyPayload reply, final String mark) {
        final List<String[]> rows = of(reply, mark);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    static String word(final String[] row, final int at) {
        return at < row.length ? row[at] : "";
    }

    static int number(final String[] row, final int at) {
        try {
            return at < row.length ? Integer.parseInt(row[at]) : 0;
        } catch (final NumberFormatException e) {
            return 0;
        }
    }

    static long longNumber(final String[] row, final int at) {
        try {
            return at < row.length ? Long.parseLong(row[at]) : 0L;
        } catch (final NumberFormatException e) {
            return 0L;
        }
    }

    static double decimal(final String[] row, final int at) {
        try {
            return at < row.length ? Double.parseDouble(row[at]) : 0.0;
        } catch (final NumberFormatException e) {
            return 0.0;
        }
    }

    static boolean yes(final String[] row, final int at) {
        return "1".equals(word(row, at));
    }
}
