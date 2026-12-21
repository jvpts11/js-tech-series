/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.id.StableNames;
import java.util.Locale;
import java.util.Optional;

/**
 * The type of a column of an IQL table (computers/docs/design/databases.md): numbers whole and real, text, truth, a
 * moment of the game's time, an item of the game, and a whole file kept in the database.
 *
 * <p>Pure: no part of the game.
 */
public enum IqlType implements IStableId, IStableName {

    /** A whole number. */
    INT(1, "int"),
    /** A real number. */
    REAL(2, "real"),
    /** Text. */
    TEXT(3, "text"),
    /** True or false. */
    BOOL(4, "bool"),
    /** A moment of the game's time, in ticks. */
    TIME(5, "time"),
    /** An item of the game, by its id; comparable with the items table's item column. */
    ITEM(6, "item"),
    /** A whole file kept in the database, weighing on its disks what it weighs on a computer's. */
    FILEPOINTER(7, "filepointer"),
    /**
     * A vector of real numbers, what an embedding model makes of an item for the Prophet Database's AI Vector Search
     * (computers/docs/design/ai.md).
     */
    VECTOR(8, "vector");

    private final int id;
    private final String name;

    private static final StableIds<IqlType> IDS = StableIds.of(IqlType.class);
    private static final StableNames<IqlType> NAMES = StableNames.of(IqlType.class);

    IqlType(final int id, final String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public String serializedName() {
        return name;
    }

    /** Whether it is a number, whole or real, which arithmetic takes. */
    public boolean numeric() {
        return this == INT || this == REAL;
    }

    /** The type numbered {@code id}, or {@code fallback} for a number no type has. */
    public static IqlType byId(final int id, final IqlType fallback) {
        return IDS.byId(id, fallback);
    }

    /** The type a definition names, as IQL writes it ({@code INT}, {@code TEXT}...), if it names one. */
    public static Optional<IqlType> named(final String word) {
        return Optional.ofNullable(NAMES.find(word.toLowerCase(Locale.ROOT)));
    }
}
