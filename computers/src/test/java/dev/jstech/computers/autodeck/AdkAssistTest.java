/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AdkAssistTest {

    private static final String SENTENCE = "a gatehouse, nine by seven, battlements, a spruce floor, the stone I have";

    @Test
    void read_takesTheSizeTheKindAndTheFloorFromTheSentence() {
        final AdkAssist.Request request = AdkAssist.read(SENTENCE);
        assertEquals(AdkAssist.Kind.GATEHOUSE, request.kind());
        assertEquals(9, request.width());
        assertEquals(7, request.depth());
        assertTrue(request.battlements());
        assertEquals("minecraft:spruce_planks", request.floor());
        assertEquals(AdkAssist.Kind.TOWER, AdkAssist.read("a tower 5x5, 12 tall").kind());
        assertEquals(12, AdkAssist.read("a tower 5x5, 12 tall").tall());
    }

    @Test
    void drafts_offerTheStonesTheStockHoldsMostOfFirst() {
        final Map<String, Long> stock = new HashMap<>();
        stock.put("minecraft:deepslate_bricks", 5000L);
        stock.put("minecraft:bricks", 4000L);
        stock.put("minecraft:cobblestone", 3000L);
        final List<AdkAssist.Draft> drafts = AdkAssist.drafts(SENTENCE, stock);
        assertEquals(AdkAssist.DRAFTS, drafts.size());
        assertEquals("minecraft:deepslate_bricks", drafts.getFirst().stone());
        assertTrue(drafts.getFirst().drawing().count() > 0);
    }

    @Test
    void drafts_sayWhatTheStockIsShortOf() {
        final List<AdkAssist.Draft> drafts = AdkAssist.drafts(SENTENCE, Map.of());
        assertTrue(drafts.getFirst().shortBy() > 0);
        assertEquals(drafts.getFirst().drawing().count(), drafts.getFirst().shortBy());
    }
}
