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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;
import org.junit.jupiter.api.Test;

class QueryEvaluatorTest {

    private static final String DIAMOND = "minecraft:diamond";
    private static final String IRON = "minecraft:iron_ingot";
    private static final String PLANKS = "minecraft:oak_planks";
    private static final String GOLD = "minecraft:gold_ingot";
    private static final String OSMIUM = "mekanism:ingot_osmium";
    /* How far a query taken further, as by a supercomputer, may read. */
    private static final int FURTHER = 1_000_000;

    @Test
    void run_selectsColumnsWhere() {
        assertEquals(List.of(List.of(DIAMOND, "8.5")), shown("QUERY item, price FROM prices WHERE price > 1"));
    }

    @Test
    void run_worksOutArithmeticAndFunctions() {
        assertEquals(List.of(List.of("RARE", "17")),
                shown("QUERY UPPER(note), price * 2 FROM prices WHERE price > 1"));
    }

    @Test
    void run_joinsTwoTables() {
        assertEquals(List.of(List.of(DIAMOND, "64"), List.of(IRON, "500")),
                shown("QUERY p.item, i.qty FROM prices p JOIN items i ON i.item = p.item WHERE i.qty > 20"
                        + " ORDER BY i.qty"));
    }

    @Test
    void run_leftJoinKeepsARowWithNoMatch() {
        assertEquals(List.of(List.of(PLANKS)),
                shown("QUERY p.item FROM prices p LEFT JOIN items i ON i.item = p.item WHERE i.qty IS NULL"));
    }

    @Test
    void run_groupsSumsAndCounts() {
        assertEquals(List.of(List.of(IRON, "500", "1"), List.of(DIAMOND, "74", "2")),
                shown("QUERY item, SUM(qty) AS total, COUNT(*) AS n FROM items GROUP BY item"
                        + " HAVING SUM(qty) > 50 ORDER BY total DESC"));
    }

    @Test
    void run_distinctDropsRepeatedRows() {
        assertEquals(List.of(List.of("srv-1"), List.of("srv-2")),
                shown("QUERY DISTINCT server FROM items ORDER BY server"));
    }

    @Test
    void run_caseChoosesAValue() {
        assertEquals(List.of(List.of("dear"), List.of("cheap"), List.of("cheap")),
                shown("QUERY CASE WHEN price > 1 THEN 'dear' ELSE 'cheap' END AS kind FROM prices"
                        + " ORDER BY price DESC"));
    }

    @Test
    void run_withNamesAQueryForTheRest() {
        assertEquals(List.of(List.of("10"), List.of("64")),
                shown("WITH dear AS (QUERY item FROM prices WHERE price > 1)"
                        + " QUERY i.qty FROM items i JOIN dear d ON d.item = i.item ORDER BY i.qty"));
    }

    @Test
    void run_inReadsASubquery() {
        assertEquals(List.of(List.of(IRON, "500")),
                shown("QUERY item, qty FROM items WHERE item IN (QUERY item FROM prices WHERE note = 'common')"));
    }

    @Test
    void run_existsSeesTheOuterRow() {
        assertEquals(List.of(List.of(IRON)),
                shown("QUERY item FROM prices p WHERE EXISTS"
                        + " (QUERY item FROM items i WHERE i.item = p.item AND i.qty > 100)"));
    }

    @Test
    void run_eachDialectLimitsInItsOwnWords() {
        assertEquals(2, run("QUERY TOP 2 item FROM items ORDER BY qty DESC", IqlDialect.MIDSOFT).rows().size());
        assertEquals(2, run("QUERY item FROM items ORDER BY qty DESC LIMIT 2", IqlDialect.NEXTGRE).rows().size());
        assertEquals(2, run("QUERY item FROM items ORDER BY qty DESC FETCH FIRST 2 ROWS ONLY", IqlDialect.PROPHET)
                .rows().size());
        assertEquals(2, run("QUERY item FROM items ORDER BY qty DESC FETCH FIRST 2", IqlDialect.PROPHET).rows()
                .size());
    }

    @Test
    void isFull_tellsAQueryInFullFromTodaysShape() {
        assertTrue(QueryParser.isFull("QUERY item, qty FROM items"));
        assertTrue(QueryParser.isFull("QUERY * FROM items"));
        assertTrue(QueryParser.isFull("QUERY COUNT(*) FROM items"));
        assertTrue(QueryParser.isFull("WITH a AS (QUERY * FROM items) QUERY * FROM a"));
        assertFalse(QueryParser.isFull("QUERY *"));
        assertFalse(QueryParser.isFull("QUERY * WHERE qty > 5"));
        assertFalse(QueryParser.isFull("QUERY items WHERE qty > 100"));
        assertFalse(QueryParser.isFull("QUERY items"));
    }

    @Test
    void parse_refusesALimitOfAnotherDialect() {
        assertThrows(QueryError.class, () -> QueryParser.parse("QUERY TOP 2 item FROM items", IqlDialect.NEXTGRE));
        assertThrows(QueryError.class, () -> QueryParser.parse(
                "QUERY item FROM items FETCH FIRST 2 ROWS ONLY", IqlDialect.MIDSOFT));
    }

    @Test
    void run_findsAnItemByItsIdItsShortIdOrItsShownName() {
        QueryEvaluator.nameItemsBy(names(Map.of(PLANKS, "Oak Planks")));
        try {
            assertEquals(List.of(List.of(PLANKS)), shown("QUERY item FROM prices WHERE item = 'Oak Planks'"));
            assertEquals(List.of(List.of(DIAMOND)), shown("QUERY item FROM prices WHERE item = 'diamond'"));
            assertEquals(List.of(List.of(IRON)), shown("QUERY item FROM prices WHERE item = 'minecraft:iron_ingot'"));
            assertEquals(List.of(List.of(PLANKS)), shown("QUERY item FROM prices WHERE item LIKE '%oak plank%'"));
        } finally {
            QueryEvaluator.nameItemsBy(IItemNames.NONE);
        }
    }

    @Test
    void run_findsAnotherModsItemByItsWholeIdAndItsShownName() {
        final QueryTable items = new QueryTable(List.of("item", "qty"), List.of(IqlType.ITEM, IqlType.INT),
                List.of(List.of(new IqlValue.Item("ingot_osmium"), IqlValue.of(3L))));
        QueryEvaluator.nameItemsBy(names(Map.of(OSMIUM, "Osmium Ingot")));
        try {
            for (final String written : List.of("= '" + OSMIUM + "'", "= 'ingot_osmium'", "= 'Osmium Ingot'",
                    "LIKE 'mekanism:%'", "LIKE '%osmium ing%'")) {
                assertEquals(1, new QueryEvaluator((database, name) -> items, Map.of(), 100).run(QueryParser.parse(
                        "QUERY qty FROM items WHERE item " + written, IqlDialect.MIDSOFT)).rows().size(), written);
            }
            assertEquals(new IqlValue.Item("ingot_osmium"), IqlValue.item(OSMIUM));
            assertEquals(new IqlValue.Item("ingot_osmium"), IqlValue.item("Osmium Ingot"));
            assertEquals(new IqlValue.Item("nothing goes by it"), IqlValue.item("nothing goes by it"));
        } finally {
            QueryEvaluator.nameItemsBy(IItemNames.NONE);
        }
    }

    @Test
    void item_keepsItsWholeIdWhereAnothersEndsTheSame() {
        final String other = "other:diamond";
        QueryEvaluator.nameItemsBy(names(Map.of(DIAMOND, "Diamond", other, "Other Diamond")));
        try {
            assertEquals(new IqlValue.Item("diamond"), IqlValue.item("Diamond"));
            assertEquals(new IqlValue.Item(other), IqlValue.item("Other Diamond"));
        } finally {
            QueryEvaluator.nameItemsBy(IItemNames.NONE);
        }
    }

    @Test
    void run_anItemWrittenWithoutItsNamespaceIsTheSameItem() {
        // The network's own tables write an item without Minecraft's namespace, as stock does.
        assertEquals(List.of(List.of(DIAMOND, "12")),
                shown("QUERY p.item, s.qty FROM prices p JOIN stock s ON s.item = p.item"));
        assertEquals(List.of(List.of("diamond")), shown("QUERY item FROM stock WHERE item = 'minecraft:diamond'"));
    }

    @Test
    void run_notesWhatItReadOnTheWay() {
        final QueryReads reads = new QueryReads();
        final QueryTable answer = new QueryEvaluator(QueryEvaluatorTest::table, Map.of(), 1000).run(
                QueryParser.parse("QUERY item, SUM(qty) FROM items WHERE qty > 5 GROUP BY item ORDER BY item",
                        IqlDialect.MIDSOFT), reads);
        assertEquals(2, answer.rows().size());
        assertEquals(1, reads.scans().size());
        assertEquals("items", reads.scans().getFirst().table());
        assertEquals(4L, reads.scannedRows());
        assertEquals(3L, reads.filtered());
        assertEquals(2L, reads.grouped());
        assertEquals(2L, reads.sorted());
        assertEquals(2L, reads.answered());
        assertEquals(-1L, reads.joined());
    }

    @Test
    void value_aFileLiteralWeighsTheFileOnTheComputer() {
        final QueryEvaluator evaluator = new QueryEvaluator(QueryEvaluatorTest::table, Map.of(), 1000);
        final IqlSelect query = QueryParser.parse("QUERY FILE '/home/steve/manual.pdf'", IqlDialect.MIDSOFT);
        final IqlValue file = QueryEvaluator.readingFilesBy(path -> path.endsWith("manual.pdf") ? 5_000L : -1L,
                () -> evaluator.value(query.columns().getFirst().expr()));
        assertEquals(new IqlValue.File("/home/steve/manual.pdf", 5_000L), file);
    }

    @Test
    void value_aFileNotOnTheComputerIsRefused() {
        final QueryEvaluator evaluator = new QueryEvaluator(QueryEvaluatorTest::table, Map.of(), 1000);
        final IqlSelect query = QueryParser.parse("QUERY FILE '/nowhere.txt'", IqlDialect.MIDSOFT);
        assertThrows(QueryError.class, () -> QueryEvaluator.readingFilesBy(path -> -1L,
                () -> evaluator.value(query.columns().getFirst().expr())));
        assertThrows(QueryError.class, () -> evaluator.value(query.columns().getFirst().expr()));
    }

    @Test
    void parse_aColumnNamedFileIsStillAColumn() {
        assertEquals(List.of(List.of("rare")), shown("QUERY note AS file FROM prices WHERE price > 1"));
    }

    @Test
    void run_answersNoMoreThanItsMostRows() {
        final QueryTable answer = new QueryEvaluator(QueryEvaluatorTest::table, Map.of(), 2).run(
                QueryParser.parse("QUERY item FROM items", IqlDialect.MIDSOFT));
        assertEquals(2, answer.rows().size());
    }

    @Test
    void run_refusesATableOfMoreRowsThanItReadsAlone() {
        final QueryTable numbers = numbers(QueryEvaluator.MOST_SCANNED + 1);
        assertThrows(QueryError.class, () -> new QueryEvaluator((database, name) -> numbers, Map.of(), 1000)
                .run(QueryParser.parse("QUERY COUNT(*) FROM numbers", IqlDialect.MIDSOFT)));
    }

    @Test
    void run_readsALargerTableWhereTheQueryIsTakenFurther() {
        final QueryTable numbers = numbers(QueryEvaluator.MOST_SCANNED + 1);
        final QueryTable answer = new QueryEvaluator((database, name) -> numbers, Map.of(), 1000, () -> FURTHER)
                .run(QueryParser.parse("QUERY COUNT(*) FROM numbers", IqlDialect.MIDSOFT));
        assertEquals(String.valueOf(QueryEvaluator.MOST_SCANNED + 1), answer.rows().getFirst().getFirst().shown());
    }

    @Test
    void run_asksHowFarOnceAndOnlyOfAQueryThatReadsPastItsOwnLimit() {
        final int[] asked = {0};
        final IntSupplier further = () -> {
            asked[0]++;
            return FURTHER;
        };
        new QueryEvaluator(QueryEvaluatorTest::table, Map.of(), 1000, further)
                .run(QueryParser.parse("QUERY item FROM items", IqlDialect.MIDSOFT));
        assertEquals(0, asked[0]);
        final QueryTable numbers = numbers(QueryEvaluator.MOST_SCANNED + 1);
        new QueryEvaluator((database, name) -> numbers, Map.of(), 1000, further).run(QueryParser.parse(
                "WITH copied AS (QUERY n FROM numbers) QUERY COUNT(*) FROM copied", IqlDialect.MIDSOFT));
        assertEquals(1, asked[0]);
    }

    /* The names of a game with those items alone, each by its id: the end of one Minecraft has is Minecraft's. */
    private static IItemNames names(final Map<String, String> shown) {
        return new IItemNames() {
            @Override
            public String shown(final String id) {
                return shown.getOrDefault(id(id), id);
            }

            @Override
            public String id(final String written) {
                if (shown.containsKey(written)) {
                    return written;
                }
                if (shown.containsKey("minecraft:" + written)) {
                    return "minecraft:" + written;
                }
                return shown.entrySet().stream().filter(item -> item.getKey().endsWith(":" + written)
                        || item.getValue().equals(written)).map(Map.Entry::getKey).findFirst().orElse(written);
            }
        };
    }

    private static QueryTable numbers(final int count) {
        final List<List<IqlValue>> rows = new ArrayList<>(count);
        for (int n = 0; n < count; n++) {
            rows.add(List.of(IqlValue.of((long) n)));
        }
        return new QueryTable(List.of("n"), List.of(IqlType.INT), rows);
    }

    private static QueryTable run(final String statement, final IqlDialect dialect) {
        return new QueryEvaluator(QueryEvaluatorTest::table, Map.of(), 1000).run(QueryParser.parse(statement, dialect));
    }

    private static List<List<String>> shown(final String statement) {
        final List<List<String>> out = new ArrayList<>();
        for (final List<IqlValue> row : run(statement, IqlDialect.MIDSOFT).rows()) {
            final List<String> cells = new ArrayList<>();
            for (final IqlValue value : row) {
                cells.add(value.shown());
            }
            out.add(cells);
        }
        return out;
    }

    private static QueryTable table(final String database, final String name) {
        return switch (name) {
            case "prices" -> new QueryTable(List.of("item", "price", "note"),
                    List.of(IqlType.ITEM, IqlType.REAL, IqlType.TEXT), List.of(
                    List.of(new IqlValue.Item(DIAMOND), IqlValue.of(8.5), IqlValue.text("rare")),
                    List.of(new IqlValue.Item(IRON), IqlValue.of(0.25), IqlValue.text("common")),
                    List.of(new IqlValue.Item(PLANKS), IqlValue.of(0.1), IqlValue.text("plain"))));
            case "items" -> new QueryTable(List.of("item", "qty", "server"),
                    List.of(IqlType.ITEM, IqlType.INT, IqlType.TEXT), List.of(
                    List.of(new IqlValue.Item(DIAMOND), IqlValue.of(64L), IqlValue.text("srv-1")),
                    List.of(new IqlValue.Item(DIAMOND), IqlValue.of(10L), IqlValue.text("srv-2")),
                    List.of(new IqlValue.Item(IRON), IqlValue.of(500L), IqlValue.text("srv-1")),
                    List.of(new IqlValue.Item(GOLD), IqlValue.of(3L), IqlValue.text("srv-2"))));
            case "stock" -> new QueryTable(List.of("item", "qty"), List.of(IqlType.ITEM, IqlType.INT),
                    List.of(List.of(new IqlValue.Item("diamond"), IqlValue.of(12L))));
            default -> null;
        };
    }
}
