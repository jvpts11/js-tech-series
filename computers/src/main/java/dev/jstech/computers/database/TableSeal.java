/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;

/**
 * What a table of the player's is closed to, beside its types and keys (computers/docs/design/databases.md): a
 * blockchain table takes rows and never lets one change or go, each chained to the row before it and to Teracoin's
 * chain; a materialized view's rows are the engine's, refreshed from its query, and no statement writes them.
 */
public enum TableSeal implements IStableName {
    /** A table like any other. */
    NONE("none"),
    /** Rows only added, each chained; dropped only once idle long enough. */
    BLOCKCHAIN("blockchain"),
    /** Rows kept from a query and refreshed by the engine. */
    MATERIALIZED("materialized");

    private final String name;

    private static final StableNames<TableSeal> NAMES = StableNames.of(TableSeal.class);

    TableSeal(final String name) {
        this.name = name;
    }

    @Override
    public String serializedName() {
        return name;
    }

    /** The seal saved as {@code name}, or none for a name not known. */
    public static TableSeal byName(final String name) {
        final TableSeal found = NAMES.find(name);
        return found == null ? NONE : found;
    }
}
