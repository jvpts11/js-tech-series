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
 * An expression of a QUERY (computers/docs/design/databases.md): what a column of its result, a condition or a sort
 * is worked out from, row by row.
 *
 * <p>Pure: no part of the game.
 */
public sealed interface IqlExpr permits IqlExpr.Literal, IqlExpr.Column, IqlExpr.Star, IqlExpr.Unary,
        IqlExpr.Binary, IqlExpr.Call, IqlExpr.Aggregate, IqlExpr.Case, IqlExpr.In, IqlExpr.Exists,
        IqlExpr.Scalar, IqlExpr.Between, IqlExpr.IsNull, IqlExpr.Parameter {

    /** A value written in the statement. */
    record Literal(IqlValue value) implements IqlExpr {
    }

    /** A column, by its name, of the table {@code table} names (an alias or a table's name), or of any. */
    record Column(@Nullable String table, String name) implements IqlExpr {
    }

    /** Every column, of the table {@code table} names or of all of them: {@code *} or {@code t.*}. */
    record Star(@Nullable String table) implements IqlExpr {
    }

    /** A sign or NOT before an expression. */
    record Unary(String op, IqlExpr operand) implements IqlExpr {
    }

    /** Two expressions joined by arithmetic, a comparison, LIKE, AND or OR. */
    record Binary(String op, IqlExpr left, IqlExpr right) implements IqlExpr {
    }

    /** A function of the row's values: UPPER, LENGTH, ROUND, COALESCE and the others. */
    record Call(String function, List<IqlExpr> arguments) implements IqlExpr {
    }

    /** A sum over a group's rows: COUNT, SUM, AVG, MIN or MAX, of every row or of distinct values. */
    record Aggregate(String function, @Nullable IqlExpr argument, boolean distinct) implements IqlExpr {
    }

    /** CASE: the first branch whose condition holds, or the else; with an operand, the first whose value matches. */
    record Case(@Nullable IqlExpr operand, List<When> branches, @Nullable IqlExpr otherwise) implements IqlExpr {
    }

    /** One branch of a CASE. */
    record When(IqlExpr when, IqlExpr then) {
    }

    /** Whether a value is among a list's, or a subquery's first column's; NOT IN when {@code negated}. */
    record In(IqlExpr value, List<IqlExpr> list, @Nullable IqlSelect subquery, boolean negated) implements IqlExpr {
    }

    /** Whether a subquery has any row; NOT EXISTS when {@code negated}. */
    record Exists(IqlSelect subquery, boolean negated) implements IqlExpr {
    }

    /** A subquery's one value: its first row's first column, or none. */
    record Scalar(IqlSelect subquery) implements IqlExpr {
    }

    /** Whether a value lies between two, both included; NOT BETWEEN when {@code negated}. */
    record Between(IqlExpr value, IqlExpr low, IqlExpr high, boolean negated) implements IqlExpr {
    }

    /** Whether a value is none; IS NOT NULL when {@code negated}. */
    record IsNull(IqlExpr value, boolean negated) implements IqlExpr {
    }

    /** A parameter a procedure or a program fills, {@code @name}, read as a value and never as IQL. */
    record Parameter(String name) implements IqlExpr {
    }
}
