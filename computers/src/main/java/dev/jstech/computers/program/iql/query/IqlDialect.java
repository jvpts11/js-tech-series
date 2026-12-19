/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

/**
 * Each network engine's touch of dialect (computers/docs/design/databases.md): every engine limits a QUERY with
 * LIMIT; Midsoft's IQL Server also with {@code TOP n}, as SQL Server does; the Prophet Database also with
 * {@code FETCH FIRST n ROWS ONLY}, as Oracle does.
 *
 * <p>Pure: no part of the game.
 */
public enum IqlDialect {

    /** The Midsoft IQL Server. */
    MIDSOFT(true, false),
    /** NextgreIQL. */
    NEXTGRE(false, false),
    /** Prophet YourIQL. */
    YOURIQL(false, false),
    /** The Prophet Database. */
    PROPHET(false, true);

    private final boolean top;
    private final boolean fetchFirst;

    IqlDialect(final boolean top, final boolean fetchFirst) {
        this.top = top;
        this.fetchFirst = fetchFirst;
    }

    /** Whether it limits with {@code TOP n} after QUERY. */
    public boolean top() {
        return top;
    }

    /** Whether it limits with {@code FETCH FIRST n ROWS ONLY} at the end. */
    public boolean fetchFirst() {
        return fetchFirst;
    }

    /** The dialect an engine names itself by, as its definition gives it; Midsoft's for a name none has. */
    public static IqlDialect of(final String engineDialect) {
        return switch (engineDialect) {
            case "NextgreIQL" -> NEXTGRE;
            case "YourIQL" -> YOURIQL;
            case "Prophet" -> PROPHET;
            default -> MIDSOFT;
        };
    }
}
