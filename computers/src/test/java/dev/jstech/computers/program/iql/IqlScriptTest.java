/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.iql.query.IqlDialect;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IqlScriptTest {

    @Test
    void split_readsEachStatementUpToItsSemicolon() {
        final List<IqlScript.Statement> statements =
                IqlScript.split("QUERY items;\nCRAFT 64 iron_ingot;\nQUERY servers");
        assertEquals(3, statements.size());
        assertEquals("QUERY items", statements.get(0).text());
        assertEquals("CRAFT 64 iron_ingot", statements.get(1).text());
        assertEquals("QUERY servers", statements.get(2).text());
    }

    @Test
    void split_keepsWhereEachStatementStands() {
        final String script = "  QUERY items;\n  CRAFT 4 torch;";
        final List<IqlScript.Statement> statements = IqlScript.split(script);
        assertEquals(2, statements.get(0).start());
        assertEquals(13, statements.get(0).end());
        assertEquals(script.indexOf("CRAFT"), statements.get(1).start());
    }

    @Test
    void split_blanksCommentsWithoutMovingAnything() {
        final String script = "-- what is short\nQUERY items -- every item\nWHERE qty < 5;";
        final List<IqlScript.Statement> statements = IqlScript.split(script);
        assertEquals(1, statements.size());
        final IqlScript.Statement statement = statements.get(0);
        assertFalse(statement.text().contains("--"));
        assertEquals(script.indexOf("WHERE"), statement.start() + statement.text().indexOf("WHERE"));
    }

    @Test
    void split_leavesOutStatementsThatAreOnlyComments() {
        assertEquals(1, IqlScript.split("-- nothing here;\n;\nQUERY items;").size());
    }

    @Test
    void split_ignoresSemicolonsInsideQuotes() {
        final List<IqlScript.Statement> statements = IqlScript.split("QUERY items WHERE name = \"a;b\"; QUERY disks");
        assertEquals(2, statements.size());
        assertEquals("QUERY items WHERE name = \"a;b\"", statements.get(0).text());
    }

    @Test
    void split_keepsAProcedureBodyWhole() {
        final List<IqlScript.Statement> statements =
                IqlScript.split("CREATE PROCEDURE restock AS { CRAFT 64 torch; CRAFT 8 chest }; QUERY items");
        assertEquals(2, statements.size());
        assertTrue(statements.get(0).text().endsWith("}"));
    }

    @Test
    void split_keepsABlockWholeUpToItsEnd() {
        final List<IqlScript.Statement> statements = IqlScript.split("""
                CREATE OR REPLACE PROCEDURE restock (n IN NUMBER) IS
                BEGIN
                  CRAFT n torch;
                  UPDATE sales SET size = CASE WHEN qty > 10 THEN 'big' ELSE 'small' END;
                  BEGIN
                    CRAFT 1 chest;
                  END;
                  WAIT 30;
                END restock;
                /
                QUERY items;""");
        assertEquals(2, statements.size());
        assertTrue(statements.get(0).text().startsWith("CREATE OR REPLACE PROCEDURE"));
        assertTrue(statements.get(0).text().endsWith("END restock"));
        assertEquals("QUERY items", statements.get(1).text());
    }

    @Test
    void split_keepsAnUnnamedBlockWhole() {
        final List<IqlScript.Statement> statements =
                IqlScript.split("QUERY items; BEGIN restock('torch'); restock('coal'); END; QUERY disks;");
        assertEquals(List.of("QUERY items", "BEGIN restock('torch'); restock('coal'); END", "QUERY disks"),
                texts(statements));
    }

    @Test
    void split_readsATransactionAStatementAtATime() {
        assertEquals(List.of("BEGIN TRANSACTION", "UPDATE prices SET price = 2", "COMMIT"),
                texts(IqlScript.split("BEGIN TRANSACTION; UPDATE prices SET price = 2; COMMIT;")));
        assertEquals(List.of("BEGIN", "UPDATE prices SET price = 2", "COMMIT"),
                texts(IqlScript.split("BEGIN; UPDATE prices SET price = 2; COMMIT;")));
    }

    @Test
    void split_takesTheWordEndOutsideABlockForAName() {
        assertEquals(List.of("QUERY end", "QUERY items"), texts(IqlScript.split("QUERY end; QUERY items;")));
    }

    @Test
    void split_readsAStatementALineWhereEveryLineReads() {
        assertEquals(List.of("CRAFT 64 torch", "QUERY items", "CRAFT 8 chest"),
                texts(IqlScript.split("CRAFT 64 torch\n-- the stock\nQUERY items\n\nCRAFT 8 chest\n",
                        IqlScriptTest::reads)));
    }

    @Test
    void split_keepsAStatementOfSeveralLinesWhole() {
        assertEquals(List.of("QUERY items\nWHERE qty < 5\nORDER BY qty", "CRAFT 8 chest"),
                texts(IqlScript.split("QUERY items\nWHERE qty < 5\nORDER BY qty;\nCRAFT 8 chest",
                        IqlScriptTest::reads)));
    }

    @Test
    void split_breaksNoLineInsideQuotesOrBrackets() {
        final String quoted = "CRAFT 1 'a\nCRAFT b'";
        assertEquals(List.of(quoted), texts(IqlScript.split(quoted, IqlScriptTest::reads)));
        final String bracketed = "CREATE TABLE t (a INT,\nb INT)";
        assertEquals(List.of(bracketed), texts(IqlScript.split(bracketed, line -> true)));
    }

    @Test
    void split_keepsWhereAStatementOfALineStands() {
        final String script = "CRAFT 64 torch\n  QUERY items\n";
        final List<IqlScript.Statement> statements = IqlScript.split(script, IqlScriptTest::reads);
        assertEquals(script.indexOf("QUERY"), statements.get(1).start());
        assertEquals("QUERY items", IqlScript.at(script, script.indexOf("items"), IqlScriptTest::reads).text());
    }

    @Test
    void at_findsTheStatementTheCaretIsIn() {
        final String script = "QUERY items;\nQUERY servers;";
        assertEquals("QUERY servers", IqlScript.at(script, script.indexOf("servers")).text());
        assertEquals("QUERY items", IqlScript.at(script, 3).text());
    }

    @Test
    void at_isNullForAScriptWithNoStatements() {
        assertNull(IqlScript.at("-- empty", 2));
    }

    @Test
    void tokenSpan_pointsAtTheTokenWithItsQuotes() {
        final String statement = "QUERY items WHERE name = \"oak log\"";
        assertArrayEquals(new int[] {6, 11}, IqlScript.tokenSpan(statement, 1));
        assertArrayEquals(new int[] {statement.indexOf('"'), statement.length()}, IqlScript.tokenSpan(statement, 5));
    }

    @Test
    void tokenSpan_isNullPastTheLastToken() {
        assertNull(IqlScript.tokenSpan("QUERY items", 2));
        assertNull(IqlScript.tokenSpan("QUERY items", -1));
    }

    @Test
    void destructive_letsADropRunWithoutAsking() {
        assertFalse(IqlScript.destructive("DROP 64 dirt"));
        assertFalse(IqlScript.destructive("DROP VIEW low_stock"));
        assertFalse(IqlScript.destructive("DROP PROCEDURE restock"));
    }

    @Test
    void destructive_asksForEverythingOfAnItemSentOut() {
        assertTrue(IqlScript.destructive("DELETE ALL cobblestone TO Trash"));
        assertFalse(IqlScript.destructive("DELETE 64 cobblestone TO Trash"));
    }

    @Test
    void destructive_letsReadsAndCraftsThrough() {
        assertFalse(IqlScript.destructive("QUERY items"));
        assertFalse(IqlScript.destructive("CRAFT 64 iron_ingot"));
        assertFalse(IqlScript.destructive("not a statement"));
    }

    @Test
    void parameters_readsEachParameterOnce() {
        final List<IqlScript.Parameter> parameters =
                IqlScript.parameters("CRAFT <count, number, 64> <item, name, torch>; CRAFT <count, number, 64> chest");
        assertEquals(2, parameters.size());
        assertEquals(new IqlScript.Parameter("count", "number", "64"), parameters.get(0));
        assertEquals("item", parameters.get(1).name());
    }

    @Test
    void parameters_doesNotMistakeComparisonsForParameters() {
        assertTrue(IqlScript.parameters("QUERY items WHERE qty < 256 AND qty > 3").isEmpty());
    }

    @Test
    void fill_putsTheValuesInAndDefaultsWhereNoneIsGiven() {
        assertEquals("CRAFT 16 torch",
                IqlScript.fill("CRAFT <count, number, 64> <item, name, torch>", Map.of("count", "16")));
    }

    @Test
    void csv_quotesTheCellsThatNeedIt() {
        assertEquals("item,qty\n\"oak, log\",4\n\"say \"\"hi\"\"\",1", IqlScript.csv(List.of("item", "qty"),
                List.of(List.of("oak, log", "4"), List.of("say \"hi\"", "1"))));
    }

    @Test
    void keyword_knowsTheVerbsAndTheClauses() {
        assertTrue(IqlScript.keyword("query"));
        assertTrue(IqlScript.keyword("WHERE"));
        assertFalse(IqlScript.keyword("iron_ingot"));
    }

    private static boolean reads(final String line) {
        return IqlReader.unreadable(line, IqlDialect.MIDSOFT) == null;
    }

    private static List<String> texts(final List<IqlScript.Statement> statements) {
        return statements.stream().map(IqlScript.Statement::text).toList();
    }
}
