/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/** What a tool writes to change one cell of a grid of rows: the table the rows came from, and the UPDATE for it. */
public final class RowEdit {

    private static final Pattern ONE_TABLE = Pattern.compile(
            "(?is)^\\s*QUERY\\s+.+?\\s+FROM\\s+([\\w.]+)(?:\\s+(?:WHERE|ORDER|LIMIT)\\b.*)?\\s*;?\\s*$");
    private static final Pattern SEVERAL = Pattern.compile("(?i)\\b(JOIN|GROUP\\s+BY|UNION|DISTINCT)\\b");
    private static final List<String> BARE = List.of("INT", "REAL", "BOOL");

    private RowEdit() {
    }

    /** The one table a QUERY reads rows of, or null for one whose rows are of no single table. */
    @Nullable
    public static String table(final String statement) {
        final Matcher found = ONE_TABLE.matcher(statement);
        return found.matches() && !SEVERAL.matcher(statement).find() ? found.group(1) : null;
    }

    /** A value of a type, as IQL writes it; nothing typed is NULL. */
    public static String literal(final String type, final String typed) {
        final String bare = typed.strip();
        if (bare.isEmpty() || bare.equalsIgnoreCase("NULL")) {
            return "NULL";
        }
        return BARE.contains(type.toUpperCase(Locale.ROOT)) ? bare : "'" + typed.replace("'", "''") + "'";
    }

    /**
     * The statement that has a cell hold {@code typed}.
     *
     * @param columns the answer's columns, {@code types} the table's type of each, and {@code row} the row's cells
     * @param keys    the columns that tell the row from every other
     */
    public static String update(final String table, final List<String> columns, final List<String> types,
                                final List<String> row, final List<String> keys, final int column,
                                final String typed) {
        final List<String> where = keys.stream().map(key -> {
            final int at = place(columns, key);
            return columns.get(at) + " = " + literal(types.get(at), row.get(at));
        }).toList();
        return "UPDATE " + table + " SET " + columns.get(column) + " = " + literal(types.get(column), typed)
                + " WHERE " + String.join(" AND ", where);
    }

    /** Where a column is in an answer, or -1. */
    public static int place(final List<String> columns, final String name) {
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }
}
