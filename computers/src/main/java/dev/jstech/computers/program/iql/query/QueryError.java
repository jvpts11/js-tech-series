/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import dev.jstech.core.text.Text;

/**
 * A QUERY that cannot be read or run, with what is wrong in words a player reads and where in the statement, when it
 * is a place there.
 *
 * <p>Pure: no part of the game.
 */
public final class QueryError extends IllegalArgumentException {

    private final transient Text said;
    private final int at;

    /** What is wrong, at the character {@code at} of the statement; -1 for nowhere in particular. */
    public QueryError(final Text said, final int at) {
        super(said.english());
        this.said = said;
        this.at = at;
    }

    /** What is wrong, nowhere in particular. */
    public QueryError(final Text said) {
        this(said, -1);
    }

    /** What is wrong, in words a player reads. */
    public Text said() {
        return said;
    }

    /** Where in the statement, -1 for nowhere in particular. */
    public int at() {
        return at;
    }
}
