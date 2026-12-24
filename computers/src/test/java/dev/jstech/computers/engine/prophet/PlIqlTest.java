/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class PlIqlTest {

    @Test
    void translate_aProcedureBecomesTheNetworksOwn() {
        final PlIql.Translated read = PlIql.translate("""
                CREATE OR REPLACE PROCEDURE restock (item IN ITEM, n IN NUMBER DEFAULT 64) IS
                BEGIN
                  CRAFT n item;
                END restock;""");
        assertEquals(PlIql.Translated.Kind.PROCEDURE, read.kind());
        assertEquals(List.of("CREATE PROCEDURE restock @item ITEM, @n INT = 64 AS CRAFT @n @item"),
                read.statements());
        assertEquals("restock", read.replaces());
    }

    @Test
    void translate_withoutOrReplaceReplacesNothing() {
        final PlIql.Translated read = PlIql.translate(
                "CREATE PROCEDURE tidy IS BEGIN MOVE * FROM shop TO master.items; END;");
        assertEquals(List.of("CREATE PROCEDURE tidy AS MOVE * FROM shop TO master.items"), read.statements());
        assertEquals("", read.replaces());
    }

    @Test
    void translate_joinsABodysStatements() {
        final PlIql.Translated read = PlIql.translate(
                "CREATE PROCEDURE two (n IN INTEGER) AS BEGIN CRAFT torch TO n; WAIT 30; CRAFT coal TO n; END two;");
        assertEquals(List.of("CREATE PROCEDURE two @n INT AS CRAFT torch TO @n; WAIT 30; CRAFT coal TO @n"),
                read.statements());
    }

    @Test
    void translate_readsEachTypeAsTheNetworksType() {
        final PlIql.Translated read = PlIql.translate("CREATE PROCEDURE p (a IN FLOAT, b IN BOOLEAN, c IN DATE,"
                + " d IN VARCHAR2(32)) IS BEGIN QUERY items; END;");
        assertEquals(List.of("CREATE PROCEDURE p @a REAL, @b BOOL, @c TIME, @d TEXT AS QUERY items"),
                read.statements());
    }

    @Test
    void translate_refusesATypeTheNetworkHasNot() {
        assertThrows(IllegalArgumentException.class, () -> PlIql.translate(
                "CREATE PROCEDURE p (x IN BLOB) IS BEGIN CRAFT 1 torch; END;"));
    }

    @Test
    void translate_aBlockRunsItsStatementsAndCallsInOrder() {
        final PlIql.Translated read = PlIql.translate("BEGIN restock('torch'); restock('coal', 8); CRAFT 64 torch;"
                + " QUERY COUNT(*) FROM items; END;");
        assertEquals(PlIql.Translated.Kind.BLOCK, read.kind());
        assertEquals(List.of("EXEC restock 'torch'", "EXEC restock 'coal', 8", "CRAFT 64 torch",
                "QUERY COUNT(*) FROM items"), read.statements());
    }

    @Test
    void translate_aSemicolonInsideQuotesStaysInItsStatement() {
        final PlIql.Translated read = PlIql.translate("BEGIN INSERT INTO notes VALUES ('a;b'); END;");
        assertEquals(List.of("INSERT INTO notes VALUES ('a;b')"), read.statements());
    }

    @Test
    void translate_aCallInBracketsIsAnExec() {
        assertEquals(List.of("EXEC restock 'torch'"), PlIql.translate("EXEC restock('torch')").statements());
        assertEquals(List.of("EXEC tidy"), PlIql.translate("CALL tidy()").statements());
        assertEquals(PlIql.Translated.Kind.CALL, PlIql.translate("CALL tidy()").kind());
    }

    @Test
    void translate_aBracketInsideAValueIsNoCall() {
        assertNull(PlIql.translate("EXEC restock 'Pipe (Copper)'"));
        assertEquals(List.of("EXEC restock 'Pipe (Copper)'"),
                PlIql.translate("EXEC restock('Pipe (Copper)')").statements());
    }

    @Test
    void translate_plainIqlIsNoPlIql() {
        assertNull(PlIql.translate("QUERY items"));
        assertNull(PlIql.translate("CRAFT 64 torch"));
        assertNull(PlIql.translate("EXEC restock 64"));
    }

    @Test
    void withParameters_leavesQuotedDottedAndMarkedWordsAlone() {
        assertEquals("QUERY * FROM shop.item WHERE note = 'item' AND qty > @item AND @item < 9",
                PlIql.withParameters("QUERY * FROM shop.item WHERE note = 'item' AND qty > item AND @item < 9",
                        List.of("item")));
    }

    @Test
    void withParameters_matchesANameInAnyCase() {
        assertEquals("CRAFT torch TO @N", PlIql.withParameters("CRAFT torch TO N", List.of("n")));
    }
}
