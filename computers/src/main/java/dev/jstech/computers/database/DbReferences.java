/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

/**
 * What the columns that REFERENCE another table's hold to (computers/docs/design/databases.md): a value written in one
 * is a value the other table has, and a value something still references does not go. A reference stays inside its
 * database, and points at a column no two rows share.
 *
 * <p>Pure: no part of the game.
 */
public final class DbReferences {

    private DbReferences() {
    }

    /** Why {@code column}, of a table called {@code own} being made or changed, may not reference what it does. */
    @Nullable
    static Text wrong(final Database database, final String own, final List<DbColumn> columns,
                      final List<String> primaryKey, final DbColumn column) {
        final DbColumn.Reference to = column.references();
        if (to == null) {
            return null;
        }
        final DbTable table = to.table().equalsIgnoreCase(own) ? null : database.table(to.table());
        if (table == null && !to.table().equalsIgnoreCase(own)) {
            return DatabaseTexts.REFERENCES_NO_TABLE.with(column.name(), to.table());
        }
        if (table != null && table.items()) {
            return DatabaseTexts.REFERENCES_ITEMS.with(to.table());
        }
        final List<DbColumn> there = table == null ? columns : table.columns();
        final List<String> key = table == null ? primaryKey : table.primaryKey();
        final DbColumn target = there.stream().filter(one -> one.name().equalsIgnoreCase(to.column())).findFirst()
                .orElse(null);
        final boolean alone = target != null && (target.unique()
                || key.size() == 1 && key.getFirst().equalsIgnoreCase(target.name()));
        if (!alone) {
            return DatabaseTexts.REFERENCES_NO_KEY.with(column.name(), to.shown());
        }
        return target.type() == column.type() ? null
                : DatabaseTexts.REFERENCES_TYPE.with(column.name(), to.shown());
    }

    /** What {@code rows}, just written in {@code table}, reference that is not there; null when all of it is. */
    @Nullable
    static Text missing(final Database database, final DbTable table, final List<List<IqlValue>> rows) {
        for (int c = 0; c < table.columns().size(); c++) {
            final DbColumn column = table.columns().get(c);
            final DbColumn.Reference to = column.references();
            final DbTable there = to == null ? null : database.table(to.table());
            if (there == null) {
                continue;
            }
            final Set<String> known = values(there, to.column());
            for (final List<IqlValue> row : rows) {
                if (!row.get(c).isNull() && !known.contains(key(row.get(c)))) {
                    return DatabaseTexts.REFERENCES_NOTHING.with(column.name(), row.get(c).shown(), to.shown());
                }
            }
        }
        return null;
    }

    /** What still references a value {@code table} had in {@code gone} and has no more; null when nothing does. */
    @Nullable
    static Text held(final Database database, final DbTable table, final List<List<IqlValue>> gone) {
        for (final DbTable other : database.tables().values()) {
            for (int c = 0; c < other.columns().size(); c++) {
                final DbColumn.Reference to = other.columns().get(c).references();
                final int at = to == null || !to.table().equalsIgnoreCase(table.name()) ? -1
                        : table.columnIndex(to.column());
                if (at < 0) {
                    continue;
                }
                final Set<String> left = values(table, to.column());
                final Set<String> taken = gone.stream().map(row -> row.get(at)).filter(value -> !value.isNull())
                        .map(DbReferences::key).filter(value -> !left.contains(value)).collect(Collectors.toSet());
                for (final List<IqlValue> row : other.rows()) {
                    if (!row.get(c).isNull() && taken.contains(key(row.get(c)))) {
                        return DatabaseTexts.STILL_REFERENCED.with(other.name(), row.get(c).shown(), other.name()
                                + "." + other.columns().get(c).name());
                    }
                }
            }
        }
        return null;
    }

    /** The first other table with a column that references {@code table}, or null. */
    @Nullable
    static DbTable by(final Database database, final DbTable table) {
        return database.tables().values().stream().filter(other -> other != table && other.columns().stream()
                .anyMatch(column -> column.references() != null
                        && column.references().table().equalsIgnoreCase(table.name()))).findFirst().orElse(null);
    }

    private static Set<String> values(final DbTable table, final String column) {
        final int at = table.columnIndex(column);
        return at < 0 ? Set.of() : table.rows().stream().map(row -> row.get(at)).filter(value -> !value.isNull())
                .map(DbReferences::key).collect(Collectors.toSet());
    }

    /* Two values that differ only in their letters' case are one, as they are to a UNIQUE column. */
    private static String key(final IqlValue value) {
        return value.shown().toLowerCase(Locale.ROOT);
    }
}
