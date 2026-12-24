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

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** A survey of a modpack's ground, with more kinds of ore than one number or one letter tells apart. */
class OreKindsTest {

    private static final int KINDS = 200;

    @Test
    void pack_keepsAKindPastWhatOneNumberHasRoomFor() {
        final List<Integer> numbers = new ArrayList<>();
        for (final int kind : new int[] {0, 30, 31, 199}) {
            SurveyView.pack(OreCells.pack(255, 128, 319, kind), numbers);
        }
        final SurveyView survey = SurveyView.read(List.of(head()), numbers).orElseThrow();

        assertEquals(List.of(0, 30, 31, 199), survey.cells().stream().map(SurveyView.Cell::kind).toList());
        assertTrue(survey.cells().stream().allMatch(cell -> cell.x() == 255 && cell.y() == 319 && cell.z() == 128));
    }

    @Test
    void map_showsAKindPastTheTwentySixthOfItsSurvey() {
        final SeismicMapData map = SeismicMapData.of(survey(List.of(OreCells.pack(0, 0, 10, 150),
                OreCells.pack(1, 0, 10, 2))), 0, 20);

        assertEquals(List.of("mod:ore_2", "mod:ore_150"), map.kinds(), "the kinds it shows, and no other");
        assertEquals("mod:ore_150", map.kinds().get(map.kindAt(0, 0)));
        assertEquals("mod:ore_2", map.kinds().get(map.kindAt(1, 0)));
        assertEquals(map, SeismicMapData.decode(map.encode()).orElseThrow());
    }

    @Test
    void map_tellsApartAsManyKindsAsItHasLettersFor() {
        final List<Long> cells = new ArrayList<>();
        for (int kind = 0; kind < SeismicMapData.MOST_KINDS + 1; kind++) {
            cells.add(OreCells.pack(kind % 32, kind / 32, 10, kind));
        }
        final SeismicMapData map = SeismicMapData.of(survey(cells), 0, 20);

        assertEquals(SeismicMapData.MOST_KINDS, map.kinds().size());
        for (int kind = 0; kind < SeismicMapData.MOST_KINDS; kind++) {
            assertEquals(kind, map.kindAt(kind % 32, kind / 32));
        }
        assertTrue(map.kindAt(SeismicMapData.MOST_KINDS % 32, SeismicMapData.MOST_KINDS / 32) < 0);
    }

    private static SeismicSurvey survey(final List<Long> cells) {
        final List<String> kinds = new ArrayList<>();
        for (int i = 0; i < KINDS; i++) {
            kinds.add("mod:ore_" + i);
        }
        return new SeismicSurvey(1, "mesa", 0, 0, 32, 64, 0L, kinds, cells, 1.0, 1, "SC-1", 16);
    }

    private static String head() {
        return String.join("|", "7", "mesa", "0", "0", "256", "320", "984000", "1000", "414", "SC-1", "16", "-64", "",
                "", "", "512", "720", "-1", "mesa_7.sgy", "393");
    }
}
