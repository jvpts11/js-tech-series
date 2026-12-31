/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import org.jetbrains.annotations.Nullable;

/**
 * A column of a player's table (computers/docs/design/databases.md): its name, its type, and what it holds to.
 *
 * <p>Pure: no part of the game.
 *
 * @param name         its name
 * @param type         what it holds
 * @param notNull      whether it refuses none
 * @param unique       whether no two rows hold the same value in it
 * @param defaultValue what a row given nothing for it holds; null for none
 * @param references   the column of another table whose values it takes; null for any value of its type
 */
public record DbColumn(String name, IqlType type, boolean notNull, boolean unique, @Nullable IqlValue defaultValue,
                       @Nullable Reference references) {

    /** A column that references no other. */
    public DbColumn(final String name, final IqlType type, final boolean notNull, final boolean unique,
                    @Nullable final IqlValue defaultValue) {
        this(name, type, notNull, unique, defaultValue, null);
    }

    /** The column of a table of the same database another column takes its values from. */
    public record Reference(String table, String column) {

        /** As IQL writes it. */
        public String shown() {
            return this.table + "(" + this.column + ")";
        }
    }
}
