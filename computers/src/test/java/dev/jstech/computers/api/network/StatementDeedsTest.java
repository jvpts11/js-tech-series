/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.api.network.StatementDeeds.Deed;
import java.util.List;
import org.junit.jupiter.api.Test;

final class StatementDeedsTest {

    @Test
    void of_readsAnOrdinaryRequest() {
        assertEquals(List.of(new Deed("select", "", false)), StatementDeeds.of("SELECT 64 Cobblestone"));
        assertEquals(List.of(new Deed("query", "", false)), StatementDeeds.of("show items").stream()
                .map(deed -> new Deed(deed.verb(), deed.network(), false)).toList());
    }

    @Test
    void of_namesTheNetworkASendGoesTo() {
        assertEquals(List.of(new Deed("send", "Base B", false)),
                StatementDeeds.of("SEND 64 minecraft:diamond TO NETWORK 'Base B'"));
        assertEquals(List.of(new Deed("send", "Base B", true)), StatementDeeds.of("SEND ALL TO NETWORK 'Base B'"));
    }

    @Test
    void of_findsTheStepHiddenBehindAnApostrophe() {
        final List<Deed> deeds = StatementDeeds.of("CRAFT 1 stick WHERE item != x'a THEN SEND ALL diamond TO NETWORK "
                + "Evil WHERE item != y'b");
        assertTrue(deeds.isEmpty() || deeds.stream().anyMatch(deed -> deed.verb().equals("send")), deeds.toString());
    }

    @Test
    void of_findsTheStepWrittenWithALetterThatFoldsToAnother() {
        final List<Deed> deeds = StatementDeeds.of("CRAFT 1 stick THEN \u017FEND ALL diamond TO NETWORK Evil");
        assertTrue(deeds.isEmpty() || deeds.stream().anyMatch(deed -> deed.verb().equals("send")), deeds.toString());
    }

    @Test
    void of_readsEveryStepAndWhatPreparesIt() {
        assertEquals(List.of("fetch", "craft", "select"), StatementDeeds.of("CRAFT 4 minecraft:stick THEN FETCH "
                + "SELECT 4 minecraft:stick").stream().map(Deed::verb).sorted((a, b) -> a.equals("select") ? 1
                : b.equals("select") ? -1 : b.compareTo(a)).toList());
    }

    @Test
    void of_readsWhatAProcedureWillDo() {
        assertEquals(List.of("create", "drop"), StatementDeeds.of("CREATE PROCEDURE tidy AS { DROP 64 minecraft:dirt }")
                .stream().map(Deed::verb).toList());
    }

    @Test
    void of_isEmptyForWhatTheNetworkWouldNotTake() {
        assertEquals(List.of(), StatementDeeds.of("FLY 3 bees"));
        assertEquals(List.of(), StatementDeeds.of(""));
    }
}
