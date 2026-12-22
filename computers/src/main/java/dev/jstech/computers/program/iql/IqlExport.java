/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import java.util.Objects;

/**
 * An EXPORT (computers/docs/design/operations.md, "Upkeep of the storage"): a table, or the network's Operations or
 * event log, written to a file on the computer that asks:
 * <pre>
 * EXPORT TABLE production.prices TO 'C:\exports\prices.csv'
 * EXPORT LOG OPERATIONS TO 'ops.txt'
 * EXPORT LOG EVENTS TO 'events.txt'
 * </pre>
 * Pure: no part of the game.
 *
 * @param what  what is written
 * @param table the table, for {@link What#TABLE}, as {@code database.table} or a table of the network; empty otherwise
 * @param file  the file it is written to, on the computer that asks
 */
public record IqlExport(What what, String table, String file) implements IIqlRequest {

    public IqlExport {
        Objects.requireNonNull(what, "what must not be null");
        table = table == null ? "" : table;
        file = file == null ? "" : file;
    }

    static IqlExport parse(final IqlCursor words) {
        words.expect("EXPORT");
        final What what;
        String table = "";
        if (words.take("TABLE")) {
            what = What.TABLE;
            table = words.name(IqlError.A_TABLE);
        } else {
            words.expect("LOG");
            if (words.take("OPERATIONS")) {
                what = What.OPERATIONS;
            } else {
                words.expect("EVENTS");
                what = What.EVENTS;
            }
        }
        words.expect("TO");
        final String file = words.name(IqlError.A_FILE);
        words.end();
        return new IqlExport(what, table, file);
    }

    /** What an EXPORT writes. */
    public enum What {
        /** A table, as comma-separated values. */
        TABLE,
        /** The network's Operations log. */
        OPERATIONS,
        /** The network's event log. */
        EVENTS
    }
}
