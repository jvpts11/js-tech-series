/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What a QUERY that cannot be read or run says, in a player's words. */
@TextHolder
public final class QueryTexts {

    public static final TextKey UNCLOSED_QUOTE = TextKey.of("jsc.iql.query.unclosed_quote",
            "a quoted text is left open");
    public static final TextKey EXPECTED = TextKey.of("jsc.iql.query.expected", "expected %s, found %s");
    public static final TextKey END = TextKey.of("jsc.iql.query.end", "the end");
    public static final TextKey AN_EXPRESSION = TextKey.of("jsc.iql.query.an_expression", "a value or a column");
    public static final TextKey A_NAME = TextKey.of("jsc.iql.query.a_name", "a name");
    public static final TextKey A_NUMBER = TextKey.of("jsc.iql.query.a_number", "a number");
    // The Prophet Database's AI Vector Search (computers/docs/design/ai.md).
    public static final TextKey NO_VECTOR = TextKey.of("jsc.iql.query.no_vector",
            "%s has no vector: load the model of one of this database's vector indexes, and ask again");
    public static final TextKey TOP_NOT_HERE = TextKey.of("jsc.iql.query.top_not_here",
            "TOP is the Midsoft IQL Server's; this engine limits with LIMIT");
    public static final TextKey FETCH_NOT_HERE = TextKey.of("jsc.iql.query.fetch_not_here",
            "FETCH FIRST is the Prophet Database's; this engine limits with LIMIT");
    public static final TextKey NO_SUCH_TABLE = TextKey.of("jsc.iql.query.no_such_table", "there is no table %s");
    public static final TextKey NO_SUCH_COLUMN = TextKey.of("jsc.iql.query.no_such_column", "there is no column %s");
    public static final TextKey AMBIGUOUS_COLUMN = TextKey.of("jsc.iql.query.ambiguous_column",
            "column %s is in more than one table: name it with its table, as t.%s");
    public static final TextKey NO_SUCH_FUNCTION = TextKey.of("jsc.iql.query.no_such_function",
            "there is no function %s");
    public static final TextKey NO_SUCH_FILE = TextKey.of("jsc.iql.query.no_such_file",
            "there is no file %s on the computer the statement runs on");
    public static final TextKey AGGREGATE_HERE = TextKey.of("jsc.iql.query.aggregate_here",
            "%s sums a group: it goes in the columns or in HAVING, not in WHERE");
    public static final TextKey TOO_MANY_ROWS = TextKey.of("jsc.iql.query.too_many_rows",
            "the query reads more than %s rows: narrow it with WHERE");
    public static final TextKey SCALAR_ROWS = TextKey.of("jsc.iql.query.scalar_rows",
            "a subquery used as a value gave more than one row");
    public static final TextKey NO_PARAMETER = TextKey.of("jsc.iql.query.no_parameter",
            "parameter @%s was given no value");
    public static final TextKey DIVIDE_BY_ZERO = TextKey.of("jsc.iql.query.divide_by_zero", "a division by zero");
    public static final TextKey TOO_DEEP = TextKey.of("jsc.iql.query.too_deep",
            "subqueries go no deeper than %s");
    public static final TextKey TOO_NESTED = TextKey.of("jsc.iql.query.too_nested",
            "the statement goes more than %s brackets deep");
    public static final TextKey TOO_MANY_SIGNS = TextKey.of("jsc.iql.query.too_many_signs",
            "the statement joins more than %s values with + - * / %% and ||");
    public static final TextKey STATEMENT_TOO_LONG = TextKey.of("jsc.iql.query.statement_too_long",
            "a statement has at most %s letters");
    public static final TextKey TEXT_TOO_LONG = TextKey.of("jsc.iql.query.text_too_long",
            "a text a statement works out has at most %s letters");
    public static final TextKey NUMBER_TOO_BIG = TextKey.of("jsc.iql.query.number_too_big",
            "%s is too big a number");
    public static final TextKey TOO_MUCH_WORK = TextKey.of("jsc.iql.query.too_much_work",
            "the query compares too much, stopped after %s steps: narrow it with WHERE, or join on fewer rows");
    public static final TextKey TRIGGER_SHAPE = TextKey.of("jsc.iql.query.trigger_shape",
            "write CREATE TRIGGER name AFTER INSERT, UPDATE or DELETE ON table AS { statements }");
    public static final TextKey DROP_TRIGGER_SHAPE = TextKey.of("jsc.iql.query.drop_trigger_shape",
            "write DROP TRIGGER and the trigger's name");

    private QueryTexts() {
    }
}
