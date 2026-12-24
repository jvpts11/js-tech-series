/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Buses and servers called by a word that also names another mod's network: a request that reaches no other network
 * reads the word as the name it always was, so the jobs saved before those networks could be named keep working.
 */
class IqlNamesLikeNetworksTest {

    @Test
    void parse_readsTheWordsAsNamesWhereNoNetworkIsReached() {
        assertEquals("create", IqlParser.parse("DELETE 64 andesite_alloy TO create").to());
        final IqlOperation move = IqlParser.parse("MOVE 64 iron_ingot FROM rs TO ae2 IF qty(iron_ingot) > 10");
        assertEquals("rs", move.from());
        assertEquals("ae2", move.to());
        assertFalse(move.options().place().given());
        assertEquals("create", IqlParser.parse("SELECT 64 iron_ingot FROM create").from());
        assertEquals("network", IqlParser.parse("DELETE 64 coal TO network").to());
    }

    @Test
    void parse_stillReadsThemAsNetworksWhereOneIsReached() {
        assertEquals(IqlPlace.Kind.CREATE, IqlParser.parse("SEND 64 iron_ingot TO CREATE").options().place().kind());
        assertEquals(IqlPlace.Kind.RS, IqlParser.parse("RECEIVE 64 coal FROM rs").options().place().kind());
        assertEquals(IqlPlace.Kind.AE2, IqlParser.parse("COUNT coal ON AE2").options().place().kind());
        assertEquals(IqlPlace.Kind.CREATE,
                IqlParser.parseStep("SELECT 64 coal FROM CREATE").options().place().kind());
    }

    @Test
    void parse_refusesAnotherNetworkWrittenOutright() {
        assertThrows(IqlError.class, () -> IqlParser.parse("DELETE 64 coal TO AE2 VIA 'bridge'"));
        assertThrows(IqlError.class, () -> IqlParser.parse("DELETE 64 coal TO NETWORK 'Base B'"));
        assertThrows(IqlError.class, () -> IqlParser.parse("MOVE 64 coal FROM ANY NETWORK TO chest"));
    }
}
