/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class UplinkScriptTest {

    @Test
    void address_isTheUplinksNameUnderItsScheme() {
        assertEquals("uplink://Depot uplink", UplinkScript.address("Depot uplink"));
    }

    @Test
    void iql_readsStockOrdersThroughTheUplinkAndSetsItsKeep() {
        assertEquals(List.of("QUERY create_stock WHERE item = 'Copper Ingot'",
                "ORDER 64 'Copper Ingot' FROM CREATE VIA 'Depot uplink'",
                "SET UPLINK 'Depot uplink' KEEP 32"), UplinkScript.iql("Depot uplink", "Copper Ingot", 32));
    }

    @Test
    void iql_doublesAQuoteInANameAndStandsAnIronIngotForNoItem() {
        final List<String> lines = UplinkScript.iql("Bob's uplink", "", 64);
        assertTrue(lines.get(0).endsWith("'minecraft:iron_ingot'"), lines.get(0));
        assertTrue(lines.get(2).contains("'Bob''s uplink'"), lines.get(2));
    }

    @Test
    void sigma_ordersAndSetsTheKeepWithItsStringsEscaped() {
        assertEquals(List.of("uplink(\"Depot \\\"A\\\"\").Order(\"Copper Ingot\", 64);",
                "uplink(\"Depot \\\"A\\\"\").Keep(16);"), UplinkScript.sigma("Depot \"A\"", "Copper Ingot", 16));
    }
}
