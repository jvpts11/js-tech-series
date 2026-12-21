/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class AiListTest {

    @Test
    void parse_readsEachItemWithItsTokens() {
        final AiList list = AiList.parse(List.of("minecraft:diamond=3000000", " Minecraft:Stone = 3000 "));
        assertEquals(3_000_000L, list.tokens("minecraft:diamond"));
        assertEquals(3_000L, list.tokens("minecraft:stone"), "spaces and case do not matter");
    }

    @Test
    void parse_leavesOutWhatDoesNotReadAndHoldsTokensToTheirRange() {
        final AiList list = AiList.parse(List.of("diamond=5", "minecraft:dirt", "minecraft:sand=lots",
                "minecraft:clay=0", "minecraft:tnt=99999999999999999"));
        assertFalse(list.has("diamond"), "an id without its namespace");
        assertFalse(list.has("minecraft:dirt"), "no tokens");
        assertFalse(list.has("minecraft:sand"), "tokens that are not a number");
        assertEquals(AiList.LEAST_TOKENS, list.tokens("minecraft:clay"));
        assertEquals(AiList.MOST_TOKENS, list.tokens("minecraft:tnt"));
    }

    @Test
    void defaults_holdTheBulkItemsAndLeaveTheUniqueOnesOff() {
        final AiList list = AiList.defaults();
        assertEquals(3_000L, list.tokens("minecraft:stone"));
        assertEquals(150_000L, list.tokens("minecraft:iron_ingot"));
        assertEquals(600_000L, list.tokens("minecraft:gold_ingot"));
        assertEquals(3_000_000L, list.tokens("minecraft:diamond"));
        assertEquals(30_000_000L, list.tokens("minecraft:netherite_ingot"));
        assertFalse(list.has("minecraft:nether_star"));
        assertTrue(list.all().size() >= 19);
    }
}
