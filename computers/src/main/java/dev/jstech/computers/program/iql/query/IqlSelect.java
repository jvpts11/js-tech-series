/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A QUERY that reads rows (computers/docs/design/databases.md), SQL's SELECT under IQL's verb, since SELECT takes
 * items: the columns of its result and their names, its tables joined, which rows, their groups and which of those,
 * their order and how many.
 *
 * <p>Pure: no part of the game.
 *
 * @param with     the named queries WITH gives it, in order, each seen by the ones after it and by the query
 * @param distinct whether a row repeated in the result is kept once
 * @param columns  the columns of its result
 * @param from     the tables it reads, the first and each joined to it; empty for a query of values alone
 * @param where    the condition a row keeps, null for every row
 * @param groupBy  what its rows are grouped by, empty for no groups
 * @param having   the condition a group keeps, null for every group
 * @param orderBy  the result's order, empty for the tables'
 * @param limit    the most rows of the result, -1 for no limit
 */
public record IqlSelect(List<Cte> with, boolean distinct, List<Item> columns, List<Source> from,
                        @Nullable IqlExpr where, List<IqlExpr> groupBy, @Nullable IqlExpr having,
                        List<Order> orderBy, long limit) {

    public IqlSelect {
        with = List.copyOf(with);
        columns = List.copyOf(columns);
        from = List.copyOf(from);
        groupBy = List.copyOf(groupBy);
        orderBy = List.copyOf(orderBy);
    }

    /** A named query WITH gives. */
    public record Cte(String name, IqlSelect query) {
    }

    /** A column of the result: what it is worked out from, and its name when one is given. */
    public record Item(IqlExpr expr, @Nullable String alias) {
    }

    /** A sort of the result: by what, and whether high first. */
    public record Order(IqlExpr expr, boolean descending) {
    }

    /** How a table joins the ones before it: rows that match, or every row of those with this one's that match. */
    public enum JoinKind {
        /** The first table, joined to nothing. */
        FIRST,
        /** Only the rows that match on both sides. */
        INNER,
        /** Every row of the tables before, with this one's that match, or none. */
        LEFT
    }

    /**
     * One table a query reads: a table by its name (a database's when {@code database} names one) or a subquery; the
     * name it goes by in the query; how it joins; and on what.
     */
    public record Source(@Nullable String database, @Nullable String table, @Nullable IqlSelect subquery,
                         String alias, JoinKind join, @Nullable IqlExpr on) {
    }
}
