/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.text.Text;
import org.junit.jupiter.api.Test;

class EngineVoiceTest {

    @Test
    void done_isSaidInEachEnginesWords() {
        assertSaid(DatabaseTexts.TABLE_CREATED.with("dbo.stock"), "CREATE TABLE stock (id INT)",
                "Commands completed successfully: table dbo.stock created.", "CREATE TABLE",
                "Query OK, 0 rows affected", "Table created.");
        assertSaid(DatabaseTexts.CREATED.with("shop", "rack-1"), "CREATE DATABASE shop",
                "Commands completed successfully: database shop, its files on rack-1.",
                "CREATE DATABASE, its files on rack-1", "Query OK, 1 row affected, its files on rack-1",
                "Database created, its files on rack-1.");
        assertSaid(DatabaseTexts.CHANGED_CONTEXT.with("shop"), "USE shop", "Changed database context to 'shop'.",
                "You are now connected to database \"shop\".", "Database changed",
                "Session altered: its database is shop.");
    }

    @Test
    void done_countsRowsByTheStatementsVerb() {
        assertSaid(DatabaseTexts.ROWS_AFFECTED.with(3), "insert into stock VALUES (1)", "(3 rows affected)",
                "INSERT 0 3", "Query OK, 3 rows affected", "3 rows created.");
        assertSaid(DatabaseTexts.ROW_AFFECTED.text(), "DELETE FROM stock", "(1 row affected)", "DELETE 1",
                "Query OK, 1 row affected", "1 row deleted.");
    }

    @Test
    void done_leavesWhatNoEngineSaysItsOwnWay() {
        final Text moved = DatabaseTexts.MOVED_IN.with(4, "Iron Ingot", "stock");
        for (final IqlDialect dialect : IqlDialect.values()) {
            assertEquals(moved, EngineVoice.done(dialect, moved, "MOVE 4 iron_ingot TO stock"));
        }
    }

    @Test
    void object_isTheStatementsTagInNextgre() {
        final Text plain = Text.literal("view low created");
        assertEquals("CREATE VIEW", EngineVoice.object(IqlDialect.NEXTGRE, true, true, plain).english());
        assertEquals("DROP PROCEDURE", EngineVoice.object(IqlDialect.NEXTGRE, false, false, plain).english());
        assertEquals("view low created", EngineVoice.object(IqlDialect.MIDSOFT, true, true, plain).english());
        assertEquals("View created.", EngineVoice.object(IqlDialect.PROPHET, true, true, plain).english());
    }

    private static void assertSaid(final Text said, final String statement, final String midsoft,
                                   final String nextgre, final String yourIql, final String prophet) {
        assertEquals(midsoft, EngineVoice.done(IqlDialect.MIDSOFT, said, statement).english());
        assertEquals(nextgre, EngineVoice.done(IqlDialect.NEXTGRE, said, statement).english());
        assertEquals(yourIql, EngineVoice.done(IqlDialect.YOURIQL, said, statement).english());
        assertEquals(prophet, EngineVoice.done(IqlDialect.PROPHET, said, statement).english());
    }
}
