/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ConnectionStringTest {

    @Test
    void parse_readsEveryKey() {
        final ConnectionString read = ConnectionString.parse("Server=mainframe;Port=1433;Database=shop;User=clerk");
        assertEquals("mainframe", read.server());
        assertEquals(1433, read.port());
        assertEquals("shop", read.database());
        assertEquals("clerk", read.user());
    }

    @Test
    void parse_takesTheOtherSpellingsOfTheKeys() {
        final ConnectionString read = ConnectionString.parse("Data Source=10.0.0.2;Initial Catalog=ores;UID=bob");
        assertEquals("10.0.0.2", read.server());
        assertEquals("ores", read.database());
        assertEquals("bob", read.user());
    }

    @Test
    void parse_readsAPortAfterAColonOrAComma() {
        assertEquals(5432, ConnectionString.parse("Host=db:5432").port());
        assertEquals("db", ConnectionString.parse("Host=db:5432").server());
        assertEquals(1433, ConnectionString.parse("Server=mainframe,1433").port());
    }

    @Test
    void parse_defaultsToMasterAndTheEnginesOwnPort() {
        final ConnectionString read = ConnectionString.parse("Server=mainframe");
        assertEquals("master", read.database());
        assertEquals(0, read.port());
        assertEquals("", read.user());
    }

    @Test
    void parse_ignoresCaseAndBlankPieces() {
        final ConnectionString read = ConnectionString.parse("server = mainframe ;; DATABASE=shop;");
        assertEquals("mainframe", read.server());
        assertEquals("shop", read.database());
    }

    @Test
    void parse_refusesAPieceWithoutEquals() {
        assertThrows(IqlError.class, () -> ConnectionString.parse("Server=mainframe;shop"));
    }

    @Test
    void parse_refusesAnUnknownKey() {
        assertThrows(IqlError.class, () -> ConnectionString.parse("Server=mainframe;Password=x"));
    }

    @Test
    void parse_refusesAPortOutOfRange() {
        assertThrows(IqlError.class, () -> ConnectionString.parse("Server=mainframe;Port=70000"));
        assertThrows(IqlError.class, () -> ConnectionString.parse("Server=mainframe;Port=0"));
        assertThrows(IqlError.class, () -> ConnectionString.parse("Server=mainframe:http"));
    }

    @Test
    void parse_refusesAStringWithNoServer() {
        assertThrows(IqlError.class, () -> ConnectionString.parse("Database=shop"));
    }
}
