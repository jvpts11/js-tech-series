/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import org.jetbrains.annotations.Nullable;

/**
 * Where a QUERY finds the tables it names (computers/docs/design/databases.md): a network's system tables and every
 * database's own, by the database's name and the table's, or by the table's alone in the database in use.
 *
 * <p>Pure: no part of the game.
 */
@FunctionalInterface
public interface ITableSource {

    /** The table {@code name} of the database {@code database} (null for the one in use), or null when none is. */
    @Nullable
    QueryTable table(@Nullable String database, String name);
}
