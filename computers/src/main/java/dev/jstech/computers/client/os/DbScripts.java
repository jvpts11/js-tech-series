/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import java.util.ArrayList;
import java.util.List;

/** The statements a database program writes for what is there already. */
final class DbScripts {

    private DbScripts() {
    }

    /** What makes the table {@code full}, as {@code database.table}, again; a comment for one that is not there. */
    static String create(final IsmsSchemaPayload schema, final String full) {
        final IsmsSchemaPayload.DbTable table = table(schema, full);
        if (table == null) {
            return "-- " + full;
        }
        if (table.items()) {
            return "CREATE TABLE " + full + " (item ITEM PRIMARY KEY, qty INT);";
        }
        final List<String> columns = new ArrayList<>();
        for (int i = 0; i < table.columns().size(); i++) {
            columns.add("  " + table.columns().get(i) + " " + (i < table.types().size() ? table.types().get(i) : "TEXT")
                    + (table.is(i, IsmsSchemaPayload.DbTable.KEY) ? " PRIMARY KEY"
                    : (table.is(i, IsmsSchemaPayload.DbTable.UNIQUE) ? " UNIQUE" : "")
                    + (table.is(i, IsmsSchemaPayload.DbTable.NOT_NULL) ? " NOT NULL" : ""))
                    + (table.defaultOf(i).isEmpty() ? "" : " DEFAULT " + table.defaultOf(i))
                    + (table.referenceOf(i).isEmpty() ? "" : " REFERENCES " + table.referenceOf(i)));
        }
        return "CREATE TABLE " + full + " (\n" + String.join(",\n", columns) + "\n);";
    }

    /** The table {@code full} as the network has it, or null for one it has not. */
    static IsmsSchemaPayload.DbTable table(final IsmsSchemaPayload schema, final String full) {
        final int dot = full.indexOf('.');
        final String database = dot < 0 ? DbSession.MASTER : full.substring(0, dot);
        final String name = full.substring(dot + 1);
        return schema.databases().stream().filter(one -> one.name().equalsIgnoreCase(database))
                .flatMap(one -> one.tables().stream()).filter(one -> one.name().equalsIgnoreCase(name)).findFirst()
                .orElse(null);
    }
}
