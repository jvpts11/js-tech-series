/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.iql.query.IqlDialect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IqlReaderTest {

    @Test
    void unreadable_isNullForEachShapeOfStatement() {
        assertNull(read("CRAFT 64 torch"));
        assertNull(read("QUERY item, SUM(qty) FROM items GROUP BY item"));
        assertNull(read("CREATE TABLE prices (item ITEM PRIMARY KEY, price REAL)"));
        assertNull(read("UPDATE prices SET price = 2"));
        assertNull(read("WAIT FOR OPERATION @last"));
        assertNull(read("GO"));
    }

    @Test
    void unreadable_saysWhyAndWhere() {
        final IqlReader.Unreadable table = read("CREATE TABLE prices (item");
        assertNotNull(table);
        assertFalse(table.said().isEmpty());
        assertTrue(table.at() >= 0);
        assertNotNull(read("FROBNICATE 1 thing"));
        assertNotNull(read("WAIT FOR EVER"));
    }

    @Test
    void unreadable_refusesWhatOnlyAnEngineReads() {
        assertNotNull(read("KEEP iron_ingot >= 512"));
        assertNotNull(read("CREATE EXTENSION nearscan"));
    }

    @Test
    void misread_namesTheLineOfAScriptWrittenAStatementALine() {
        assertEquals("not a statement", where("LOCK 10 cobblestone\nUNLOCK cobblestone\nnot a statement\nQUERY items"));
        assertEquals("CRAFT 64", where("QUERY items\nWHERE qty < 5\nCRAFT 64\nQUERY disks"));
        assertEquals("WHERE qty <<< 5", where("QUERY items\nWHERE qty <<< 5"));
    }

    @Test
    void misread_namesTheWholeStatementWhereNoLineIsToBlame() {
        final String table = "CREATE TABLE prices (\nitem ITEM,\nprice";
        assertEquals(table, where(table));
        assertEquals("FROBNICATE 1 thing", where("FROBNICATE 1 thing"));
        final String joined = "QUERY items\nCRAFT 8 chest";
        assertEquals(joined, where(joined));
    }

    private static String where(final String script) {
        final IqlReader.Misread wrong = IqlReader.misread(script, line -> {
            final IqlReader.Unreadable unread = read(line);
            return unread == null ? null : unread.said();
        });
        assertFalse(wrong.why().isEmpty());
        return wrong.where();
    }

    private static IqlReader.Unreadable read(final String statement) {
        return IqlReader.unreadable(statement, IqlDialect.MIDSOFT);
    }
}
