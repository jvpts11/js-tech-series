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
 */
public record DbColumn(String name, IqlType type, boolean notNull, boolean unique, @Nullable IqlValue defaultValue) {
}
