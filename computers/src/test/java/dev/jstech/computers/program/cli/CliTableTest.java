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

import java.util.List;
import org.junit.jupiter.api.Test;

/** A tool's table: columns as wide as what they hold, apart, and narrowed to the terminal without cutting a figure. */
class CliTableTest {

    private static final int WIDE = 80;

    @Test
    void lines_keepColumnsApartWhateverTheirCellsHold() {
        final List<String> lines = CliTable.of(false, false, false)
                .row("NAME", "FILE", "STATE")
                .row("NetworkManager", "/usr/sbin/NetworkManager", "running")
                .row("systemd", "", "running")
                .lines(WIDE);

        assertEquals("NAME            FILE                      STATE", lines.get(0));
        assertEquals("NetworkManager  /usr/sbin/NetworkManager  running", lines.get(1));
        assertEquals("systemd                                   running", lines.get(2));
    }

    @Test
    void lines_standFiguresAgainstTheRightOfTheirColumn() {
        final List<String> lines = CliTable.of(false, true, false)
                .row("-rw-r--r--", "12", "a.txt")
                .row("-rw-r--r--", "5,351,742", "model.mdl")
                .lines(WIDE);

        assertEquals("-rw-r--r--         12  a.txt", lines.get(0));
        assertEquals("-rw-r--r--  5,351,742  model.mdl", lines.get(1));
    }

    @Test
    void lines_cutTheWidestWordsAndNeverAFigureOnANarrowTerminal() {
        final int narrow = 24;
        final List<String> lines = CliTable.of(false, true)
                .row("a-very-long-name-of-a-program-indeed", "5,351,742")
                .row("short", "1")
                .lines(narrow);

        assertTrue(lines.stream().allMatch(line -> line.length() <= narrow), lines.toString());
        assertTrue(lines.get(0).endsWith("5,351,742"), lines.get(0));
        assertTrue(lines.get(0).contains("~"), lines.get(0));
    }

    @Test
    void lines_leaveAFigureWholeWhenNothingIsLeftToCut() {
        final List<String> lines = CliTable.of(true).row("123456789").lines(4);

        assertEquals(List.of("123456789"), lines);
    }
}
