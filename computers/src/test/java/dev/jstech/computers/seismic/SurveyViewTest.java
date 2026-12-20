/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SurveyViewTest {

    @Test
    void read_takesTheHeaderKindsBodiesAndCells() {
        final String head = String.join("|", "7", "mesa", "1184", "-320", "64", "64", "984000", "1000", "414",
                "SC-1", "16", "-64", "1215", "64", "-289", "512", "720", "-1", "mesa_7.sgy", "393");
        final int cell = 3 | 5 << 9 | (-55 - SurveyView.BOTTOM) << 18 | 1 << 27;
        final Optional<SurveyView> read = SurveyView.read(List.of(head, "K|minecraft:iron_ore",
                "K|minecraft:diamond_ore", "B|1|1187|-55|-315|-57|-53|8|8|99|920"), List.of(cell));
        assertTrue(read.isPresent());
        final SurveyView survey = read.get();
        assertEquals(7, survey.id());
        assertEquals("mesa", survey.stationName());
        assertTrue(survey.whole());
        assertEquals(129, survey.layers());
        assertEquals(1215, survey.station().orElseThrow()[0]);
        assertEquals("minecraft:diamond_ore", survey.kindId(1));
        assertEquals(1, survey.bodies().size());
        assertEquals(920, survey.bodies().getFirst().sure());
        final SurveyView.Cell decoded = survey.cells().getFirst();
        assertEquals(1187, decoded.x());
        assertEquals(-55, decoded.y());
        assertEquals(-315, decoded.z());
        assertEquals(1, survey.blocksOf(1));
    }

    @Test
    void read_aStationNotLoadedHasNoPlace() {
        final String head = String.join("|", "1", "well", "0", "0", "32", "70", "0", "200", "0", "", "0", "40",
                "", "", "", "512", "-1", "-1", "well_1.sgy", "393");
        final SurveyView survey = SurveyView.read(List.of(head), List.of()).orElseThrow();
        assertTrue(survey.station().isEmpty());
        assertFalse(survey.whole());
    }

    @Test
    void read_refusesAShortAnswer() {
        assertTrue(SurveyView.read(List.of("1|2|3"), List.of()).isEmpty());
        assertTrue(SurveyView.read(List.of(), List.of()).isEmpty());
    }
}
