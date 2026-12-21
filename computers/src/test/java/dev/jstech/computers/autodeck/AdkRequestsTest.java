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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AdkRequestsTest {

    private static final int MOST_PAIRS = 64;
    private static final int MOST_CHARS = 4_096;

    @Test
    void batches_asksForEveryKindOfAFullDrawingInRequestsThatFit() {
        final Map<String, Long> missing = new LinkedHashMap<>();
        for (int i = 0; i < AdkDrawing.MOST_KINDS; i++) {
            missing.put("somemod:a_block_with_a_long_enough_name_" + i, 32_768L);
        }
        final List<String> requests = AdkRequests.batches(missing, MOST_PAIRS, MOST_CHARS);
        int pairs = 0;
        for (final String request : requests) {
            final String[] each = request.split(";");
            assertTrue(each.length <= MOST_PAIRS, "a request holds at most a reply's rows");
            assertTrue(request.length() <= MOST_CHARS, "and fits a payload's text");
            pairs += each.length;
        }
        assertEquals(AdkDrawing.MOST_KINDS, pairs, "every kind is asked for, none lost");
    }

    @Test
    void batches_asksForAFewKindsInOneRequestAndForNothingInNone() {
        final Map<String, Long> missing = new LinkedHashMap<>();
        missing.put("minecraft:stone_bricks", 63L);
        missing.put("minecraft:oak_planks", 9L);
        assertEquals(List.of("minecraft:stone_bricks=63;minecraft:oak_planks=9"),
                AdkRequests.batches(missing, MOST_PAIRS, MOST_CHARS));
        assertEquals(List.of(), AdkRequests.batches(Map.of(), MOST_PAIRS, MOST_CHARS));
    }
}
