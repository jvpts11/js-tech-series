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

/** A server named by its IPv6 address in a connection string, whose colons are not a port's. */
class ConnectionStringIpv6Test {

    @Test
    void parse_takesABareAddressWhole() {
        final ConnectionString read = ConnectionString.parse("Server=fe80::1;Database=shop");
        assertEquals("fe80::1", read.server());
        assertEquals(0, read.port());
    }

    @Test
    void parse_readsThePortAfterTheBrackets() {
        final ConnectionString read = ConnectionString.parse("Server=[fe80::1]:1433");
        assertEquals("fe80::1", read.server());
        assertEquals(1433, read.port());
    }

    @Test
    void parse_takesTheBracketsOffAnAddressWithNoPort() {
        final ConnectionString read = ConnectionString.parse("Server=[fe80::1]");
        assertEquals("fe80::1", read.server());
        assertEquals(0, read.port());
    }

    @Test
    void parse_readsThePortAfterAComma() {
        final ConnectionString read = ConnectionString.parse("Server=fe80::1,1433");
        assertEquals("fe80::1", read.server());
        assertEquals(1433, read.port());
    }

    @Test
    void parse_refusesAPortThatIsNoneAfterTheBrackets() {
        assertThrows(IqlError.class, () -> ConnectionString.parse("Server=[fe80::1]:http"));
    }
}
