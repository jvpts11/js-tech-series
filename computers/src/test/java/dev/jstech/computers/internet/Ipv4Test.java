/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Ipv4Test {

    @Test
    void toString_writesTheDottedForm() {
        assertEquals("203.0.113.24", Ipv4.of(203, 0, 113, 24).toString());
    }

    @Test
    void parse_readsWhatToStringWrites() {
        assertEquals(Ipv4.of(10, 24, 0, 31), Ipv4.parse(" 10.24.0.31 ").orElseThrow());
    }

    @Test
    void parse_refusesWhatIsNotFourOctets() {
        assertTrue(Ipv4.parse("10.24.0").isEmpty());
        assertTrue(Ipv4.parse("10.24.0.256").isEmpty());
        assertTrue(Ipv4.parse("10.24..1").isEmpty());
        assertTrue(Ipv4.parse("10.24.0.x").isEmpty());
        assertTrue(Ipv4.parse("10.24.0.1.5").isEmpty());
    }

    @Test
    void plus_carriesIntoTheOctetAbove() {
        assertEquals("10.24.1.4", Ipv4.of(10, 24, 0, 0).plus(260).toString());
    }

    @Test
    void octet_readsEachInTurn() {
        final Ipv4 address = Ipv4.of(192, 168, 7, 200);
        assertEquals(192, address.octet(0));
        assertEquals(168, address.octet(1));
        assertEquals(7, address.octet(2));
        assertEquals(200, address.octet(3));
    }
}
