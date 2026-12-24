/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.term;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.cli.CliRun;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.tab.LineChoice;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChoiceRowsTest {

    private static final int COLUMNS = 80;
    private static final int MOST = 4;

    @Test
    void of_fewStandInOneRowWithTheChosenMarked() {
        final List<TermRow> rows = rows(names(3), 1, 3);
        assertEquals(1, rows.size());
        assertEquals(List.of("name1"), marked(rows));
        assertTrue(rows.getFirst().text().startsWith("name0  name1  name2"));
    }

    @Test
    void of_everyNameStartsInItsColumn() {
        final List<TermRow> rows = rows(List.of(new LineChoice("a"), new LineChoice("longest"), new LineChoice("bc")),
                0, 3);
        assertEquals("a        longest  bc", rows.getFirst().text().stripTrailing());
    }

    @Test
    void of_moreThanFitSayHowManyAreLeftOut() {
        // Ten to a row: three rows of names and one that counts the rest.
        final List<TermRow> rows = rows(names(100), 0, 100);
        assertEquals(MOST, rows.size());
        assertEquals("and " + (100 - shown(rows)) + " more", rows.getLast().text());
    }

    @Test
    void of_countsWhatWasNeverSent() {
        final List<TermRow> rows = rows(names(5), 0, 900);
        assertEquals("and 895 more", rows.getLast().text());
    }

    @Test
    void of_theRowsFollowTheChosenOne() {
        for (int chosen = 0; chosen < 100; chosen++) {
            final List<TermRow> rows = rows(names(100), chosen, 100);
            assertEquals(List.of("name" + chosen), marked(rows));
            assertTrue(rows.size() <= MOST);
        }
    }

    @Test
    void of_noRowIsWiderThanTheGlass() {
        final List<LineChoice> wide = List.of(new LineChoice("x".repeat(200)), new LineChoice("y"));
        for (final int columns : new int[] {10, 40, COLUMNS}) {
            for (final TermRow row : ChoiceRows.of(wide, 0, 2, columns, MOST, left -> "and " + left + " more")) {
                assertTrue(row.text().length() <= columns, row.text());
            }
        }
    }

    @Test
    void of_nothingWithNoChoicesOrNoRoom() {
        assertTrue(rows(List.of(), 0, 0).isEmpty());
        assertTrue(ChoiceRows.of(names(3), 0, 3, COLUMNS, 0, String::valueOf).isEmpty());
    }

    private static List<TermRow> rows(final List<LineChoice> choices, final int chosen, final int total) {
        return ChoiceRows.of(choices, chosen, total, COLUMNS, MOST, left -> "and " + left + " more");
    }

    private static List<LineChoice> names(final int count) {
        final List<LineChoice> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            out.add(new LineChoice("name" + i));
        }
        return out;
    }

    private static List<String> marked(final List<TermRow> rows) {
        return rows.stream().flatMap(row -> row.runs().stream()).filter(run -> run.style() == CliStyle.TAG)
                .map(CliRun::text).toList();
    }

    private static int shown(final List<TermRow> rows) {
        return (int) rows.stream().flatMap(row -> row.runs().stream()).filter(run -> run.text().startsWith("name"))
                .count();
    }
}
