/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.jstechseries.operation.OperationPriority;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IqlFederatedMoveTest {

    @Test
    void isFederatedMove_tellsAMoveToANetworkFromAnyOtherMove() {
        assertTrue(IqlFederatedMove.isFederatedMove("MOVE ALL TO NETWORK 'MainNetwork'"));
        assertTrue(IqlFederatedMove.isFederatedMove("move 64 iron_ingot to network Quince"));
        assertFalse(IqlFederatedMove.isFederatedMove("MOVE 64 iron_ingot FROM s1 TO s2"));
        assertFalse(IqlFederatedMove.isFederatedMove("MOVE 64 iron_ingot FROM s1 TO network"));
        assertFalse(IqlFederatedMove.isFederatedMove("SELECT 64 iron_ingot"));
    }

    @Test
    void parse_readsEverythingTheNetworkKeeps() {
        final IqlFederatedMove move = IqlFederatedMove.parse("MOVE ALL TO NETWORK 'MainNetwork'");

        assertTrue(move.everything());
        assertEquals(IqlOperation.ALL, move.quantity());
        assertEquals("MainNetwork", move.network());
        assertEquals(OperationPriority.DEFAULT, move.priority());
    }

    @Test
    void parse_readsAllOfOneItem() {
        final IqlFederatedMove move = IqlFederatedMove.parse("MOVE ALL minecraft:iron_ingot TO NETWORK Quince");

        assertFalse(move.everything());
        assertEquals("minecraft:iron_ingot", move.item());
        assertEquals(IqlOperation.ALL, move.quantity());
        assertEquals("Quince", move.network());
    }

    @Test
    void parse_readsACountAndThePriority() {
        final IqlFederatedMove move = IqlFederatedMove.parse("move 64 iron_ingot to network 'Main' priority high");

        assertEquals(64L, move.quantity());
        assertEquals("iron_ingot", move.item());
        assertEquals("Main", move.network());
        assertEquals(OperationPriority.HIGH, move.priority());
    }

    /* A thing named with no count is all of it, as ALL with the thing would be. */
    @Test
    void parse_readsAThingWithNoCountAsAllOfIt() {
        assertEquals(IqlOperation.ALL, IqlFederatedMove.parse("MOVE iron_ingot TO NETWORK 'Main'").quantity());
    }

    @Test
    void parse_refusesACountOfNothing() {
        assertThrows(IqlError.class, () -> IqlFederatedMove.parse("MOVE 64 TO NETWORK 'Main'"));
        assertThrows(IqlError.class, () -> IqlFederatedMove.parse("MOVE 0 iron_ingot TO NETWORK 'Main'"));
    }

    /* Everything is asked for with ALL: leaving the thing out says nothing. */
    @Test
    void parse_refusesNoThingWithoutAll() {
        assertThrows(IqlError.class, () -> IqlFederatedMove.parse("MOVE TO NETWORK 'Main'"));
    }

    @Test
    void parse_refusesAFromAnUnknownPriorityAndWordsAfterTheEnd() {
        assertThrows(IqlError.class, () -> IqlFederatedMove.parse("MOVE ALL iron_ingot FROM s1 TO NETWORK 'Main'"));
        assertThrows(IqlError.class, () -> IqlFederatedMove.parse("MOVE ALL TO NETWORK 'Main' PRIORITY SOON"));
        assertThrows(IqlError.class, () -> IqlFederatedMove.parse("MOVE ALL TO NETWORK 'Main' NOW"));
    }

    @Test
    void tryParse_givesTheMoveToANetworkItsOwnResult() {
        final IqlParseResult parsed = IqlParser.tryParse("MOVE ALL TO NETWORK 'MainNetwork'");

        assertTrue(parsed.ok());
        assertTrue(parsed.isFederated());
        assertEquals("MainNetwork", parsed.federated().network());
    }
}
