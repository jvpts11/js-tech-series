/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A table a QUERY reads or answers with (computers/docs/design/databases.md): its columns, each one's type, and its
 * rows, each a value for every column.
 *
 * <p>Pure: no part of the game.
 *
 * @param columns the columns' names
 * @param types   each column's type
 * @param rows    the rows, each as long as the columns
 */
public record QueryTable(List<String> columns, List<IqlType> types, List<List<IqlValue>> rows) {

    public QueryTable {
        columns = List.copyOf(columns);
        types = List.copyOf(types);
        final List<List<IqlValue>> copied = new ArrayList<>(rows.size());
        for (final List<IqlValue> row : rows) {
            copied.add(List.copyOf(row));
        }
        rows = List.copyOf(copied);
    }

    /**
     * A table of text cells, as today's tables give them, each cell read as what it looks like (a number, a truth,
     * text), each column's type its first value's. The cells of the columns in {@code names} are text whatever they
     * look like: what players call their machines.
     */
    public static QueryTable fromText(final List<String> columns, final List<List<String>> cells,
                                      final Set<String> names) {
        final List<List<IqlValue>> rows = new ArrayList<>(cells.size());
        for (final List<String> row : cells) {
            final List<IqlValue> values = new ArrayList<>(row.size());
            for (int c = 0; c < row.size(); c++) {
                final String cell = row.get(c);
                final boolean name = c < columns.size() && names.contains(columns.get(c));
                values.add(!name ? IqlValue.cell(cell) : cell.isEmpty() ? IqlValue.NULL : IqlValue.text(cell));
            }
            rows.add(values);
        }
        return new QueryTable(columns, typesOf(columns.size(), rows), rows);
    }

    /** Each column's type: its first value's that is not none, text for a column of none. */
    static List<IqlType> typesOf(final int count, final List<List<IqlValue>> rows) {
        final List<IqlType> types = new ArrayList<>(count);
        for (int c = 0; c < count; c++) {
            IqlType type = null;
            for (final List<IqlValue> row : rows) {
                if (c < row.size() && row.get(c).type() != null) {
                    type = row.get(c).type();
                    break;
                }
            }
            types.add(type == null ? IqlType.TEXT : type);
        }
        return types;
    }
}
