/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.core.text.Text;
import java.util.List;
import org.junit.jupiter.api.Test;

class IqlAnswersTest {

    private static final int WIDTH = 60;

    @Test
    void print_cutsNoColumnWhileTheConsoleHasRoomForAll() {
        final String schedule = "when forecast(cobblestone, 3) < 64";
        final List<String> lines = printed(List.of("job", "schedule", "state", "body"),
                List.of("fetch", schedule, "scheduled", "RECEIVE 64 cobblestone"));
        assertEquals(2, lines.size(), () -> "a heading and a row: " + lines);
        assertTrue(lines.get(1).contains(schedule), () -> "the schedule whole: " + lines);
    }

    @Test
    void print_cutsALongColumnWhereTheConsoleIsTooNarrowForIt() {
        final List<String> lines = printed(List.of("name", "body"), List.of("x".repeat(WIDTH + 10), "QUERY items"));
        assertEquals(2, lines.size(), () -> "a heading and a row: " + lines);
        assertTrue(lines.get(1).length() <= WIDTH, () -> "cut to fit: " + lines);
    }

    @Test
    void print_turnsATableOfTooManyColumnsOnItsSide() {
        final List<String> columns = List.of("name", "table", "loaded on", "model", "reads");
        final List<String> cells = columns.stream().map(column -> "a value of " + column + "s").toList();
        final List<String> lines = printed(columns, cells);
        assertEquals(1 + columns.size(), lines.size(), () -> "the row's number, then a line a column: " + lines);
        final int values = lines.get(1).indexOf("a value of");
        for (int at = 0; at < columns.size(); at++) {
            final String line = lines.get(at + 1);
            assertTrue(line.startsWith(columns.get(at)) && line.indexOf(cells.get(at)) == values
                    && line.length() <= WIDTH, () -> "each under its own heading, on one line: " + lines);
        }
    }

    private static List<String> printed(final List<String> columns, final List<String> row) {
        final CliOutput out = new CliOutput(WIDTH);
        IqlAnswers.print(out, List.of(new ICliComputer.StatementResult(true, Text.EMPTY, List.of(),
                new IqlTable(columns, List.of(row.stream().map(Text::literal).toList())), 0, Text.EMPTY)));
        return out.lines().stream().map(line -> line.text()).toList();
    }
}
