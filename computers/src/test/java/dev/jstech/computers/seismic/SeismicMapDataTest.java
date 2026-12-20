/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SeismicMapDataTest {

    @Test
    void decode_readsBackWhatEncodeWrote() {
        final SeismicMapData map = new SeismicMapData("mesa_east, y -58 to -50", 1184, -320, 2, -58, -50,
                List.of("minecraft:diamond_ore"), "a..a");
        final Optional<SeismicMapData> read = SeismicMapData.decode(map.encode());
        assertTrue(read.isPresent());
        assertEquals(map, read.get());
    }

    @Test
    void kindAt_findsTheOreOfACell() {
        final SeismicMapData map = new SeismicMapData("t", 0, 0, 2, 0, 0, List.of("minecraft:gold_ore"), ".a..");
        assertEquals(0, map.kindAt(1, 0));
        assertTrue(map.kindAt(0, 0) < 0);
    }

    @Test
    void decode_refusesATextOfTheWrongShape() {
        assertTrue(SeismicMapData.decode("not a map").isEmpty());
    }

    @Test
    void of_marksOnlyTheOresInTheBand() {
        final SeismicSurvey survey = new SeismicSurvey(1, "mesa", 0, 0, 2, 64, 0L, List.of("minecraft:iron_ore"),
                List.of(OreCells.pack(0, 0, -55, 0), OreCells.pack(1, 1, 20, 0)), 1.0, 1, "SC-1", 16);
        final SeismicMapData map = SeismicMapData.of(survey, -58, -50);
        assertEquals(0, map.kindAt(0, 0));
        assertTrue(map.kindAt(1, 1) < 0);
    }
}
