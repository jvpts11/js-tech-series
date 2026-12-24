/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** What a statement cannot make the machine running the game do, however it is written. */
class QueryLimitsTest {

    @Test
    void parse_refusesAStatementThatNestsWithoutEnd() {
        for (final String deep : List.of("(".repeat(5_000) + "1" + ")".repeat(5_000), "- ".repeat(10_000) + "1",
                "1" + " + 1".repeat(5_000), "CASE WHEN ".repeat(3_000) + "1", "ABS(".repeat(5_000) + "1")) {
            assertThrows(QueryError.class, () -> parse("QUERY " + deep + " FROM items"), deep.substring(0, 12));
        }
    }

    @Test
    void run_takesManyConditionsJoinedInOneStatement() {
        final StringBuilder where = new StringBuilder("qty = 1");
        for (int i = 2; i <= 3_000; i++) {
            where.append(" OR qty = ").append(i);
        }
        assertEquals(1, run("QUERY item FROM items WHERE NOT NOT (" + where + ") AND qty > 5").rows().size());
    }

    @Test
    void parse_readsANumberTooLongAsARealOneAndRefusesItAsALimit() {
        assertEquals(0, run("QUERY item FROM items WHERE qty > 99999999999999999999").rows().size());
        assertThrows(QueryError.class, () -> parse("QUERY TOP 99999999999999999999 item FROM items"));
    }

    @Test
    void parse_leavesTheNotNullAfterADefault() {
        assertTrue(RowParser.isRow("CREATE TABLE prices (note TEXT DEFAULT 'new' NOT NULL)"));
        assertInstanceOf(RowStatement.class,
                RowParser.parse("CREATE TABLE prices (note TEXT DEFAULT 'new' NOT NULL, id INT DEFAULT 0 NOT NULL)",
                        IqlDialect.MIDSOFT));
    }

    @Test
    void run_countsEveryPairAJoinCompares() {
        final QueryTable numbers = numbers(3_000);
        final QueryEvaluator evaluator = new QueryEvaluator((database, name) -> numbers, Map.of(), 1000);

        assertThrows(QueryError.class, () -> assertTimeoutPreemptively(Duration.ofSeconds(20),
                () -> evaluator.run(parse("QUERY a.n FROM numbers a JOIN numbers b ON a.n = b.n + 5000"))));
    }

    @Test
    void run_worksOutOnceASubqueryThatAsksNothingOfItsRow() {
        final QueryTable numbers = numbers(200);
        final int[] read = {0};
        final QueryEvaluator evaluator = new QueryEvaluator((database, name) -> {
            read[0]++;
            return numbers;
        }, Map.of(), 5000);

        assertEquals(1, evaluator.run(parse("QUERY n FROM numbers WHERE n = (QUERY MAX(n) FROM numbers)")).rows()
                .size());
        assertEquals(2, read[0], "once for the query, once for the subquery");
        assertEquals(199, evaluator.run(parse("QUERY n FROM few a WHERE EXISTS (QUERY n FROM numbers b "
                + "WHERE b.n > a.n AND b.n < 0) OR n > 0")).rows().size(), "one that asks its row is run for each");
    }

    @Test
    void like_matchesInOnePassHoweverManyWildcards() {
        assertTrue(QueryFunctions.like("oak_planks", "%plank_"));
        assertTrue(QueryFunctions.like("Oak Planks", "oak%"));
        assertTrue(QueryFunctions.like("aXbXc", "a%b%c"));
        assertTrue(QueryFunctions.like("", "%"));
        assertFalse(QueryFunctions.like("abc", "a%d"));
        assertFalse(QueryFunctions.like("abc", "ab"));
        assertFalse(assertTimeoutPreemptively(Duration.ofSeconds(5),
                () -> QueryFunctions.like("a".repeat(5_000), "%a".repeat(200) + "b")));
    }

    @Test
    void functions_neverMakeATextOfAnyLength() {
        assertThrows(QueryError.class, () -> run("QUERY LENGTH(" + "REPLACE(".repeat(9) + "'aaaaaaaaaaaaaaaaaaaa'"
                + ", 'a', 'aaaaaaaaaaaaaaaaaaaa')".repeat(9) + ") FROM items"));
        assertEquals("ron", run("QUERY SUBSTRING('iron', 2, 99999999999) FROM items").rows().getFirst().getFirst()
                .shown());
    }

    @Test
    void fromText_keepsANameThatReadsAsANumber() {
        final QueryTable table = QueryTable.fromText(List.of("name", "used"), List.of(List.of("007", "1,024"),
                List.of("1e3", "2F"), List.of("1,000", "0.5")), Set.of("name"));
        assertEquals(List.of("007", "1e3", "1,000"), table.rows().stream().map(row -> row.getFirst().shown()).toList());
        assertEquals(List.of("1024", "2F", "0.5"), table.rows().stream().map(row -> row.get(1).shown()).toList());
        assertInstanceOf(IqlValue.Text.class, IqlValue.cell("007"));
    }

    @Test
    void sorted_isOneOrderForNumbersAndTextsTogether() {
        final List<IqlValue> values = new ArrayList<>(List.of(IqlValue.text("1x"), IqlValue.of(10L), IqlValue.of(9L),
                IqlValue.NULL, IqlValue.text("0a")));
        values.sort(IqlValue::sorted);
        assertEquals(List.of("NULL", "9", "10", "0a", "1x"), values.stream().map(IqlValue::shown).toList());
    }

    private static IqlSelect parse(final String statement) {
        return QueryParser.parse(statement, IqlDialect.MIDSOFT);
    }

    private static QueryTable run(final String statement) {
        return new QueryEvaluator((database, name) -> new QueryTable(List.of("item", "qty"),
                List.of(IqlType.ITEM, IqlType.INT), List.of(List.of(new IqlValue.Item("minecraft:iron_ingot"),
                IqlValue.of(500L)))), Map.of(), 1000).run(parse(statement));
    }

    private static QueryTable numbers(final int count) {
        final List<List<IqlValue>> rows = new ArrayList<>(count);
        for (int n = 0; n < count; n++) {
            rows.add(List.of(IqlValue.of((long) n)));
        }
        return new QueryTable(List.of("n"), List.of(IqlType.INT), rows);
    }
}
