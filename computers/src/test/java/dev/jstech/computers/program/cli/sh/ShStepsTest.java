/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.sh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ShStepsTest {

    @Test
    void of_takesALineApartAtItsMarks() {
        final ShSteps steps = read("mkdir box && cd box; ls || echo no");

        assertEquals(List.of("mkdir box", "cd box", "ls", "echo no"), words(steps));
        assertEquals(List.of(ShSteps.Join.ALWAYS, ShSteps.Join.IF_WORKED, ShSteps.Join.ALWAYS,
                ShSteps.Join.IF_FAILED), steps.steps().stream().map(ShSteps.Step::join).toList());
        assertTrue(read("ls | grep oak").simple(), "a row with pipes between is one command's");
    }

    @Test
    void of_leavesTheMarksInQuotesAlone() {
        assertEquals(List.of("echo \"a && b; c\"", "echo 'd || e'", "echo f\\;g"),
                words(read("echo \"a && b; c\"; echo 'd || e'; echo f\\;g")));
    }

    @Test
    void of_leavesTheRestToTheCommandThatTakesIt() {
        final String statement = "iql BEGIN TRANSACTION; COMMIT;";

        assertEquals(List.of(statement), words(ShSteps.of(statement, word -> word.equals("iql"))));
    }

    @Test
    void of_saysWhichMarkIsOutOfPlace() {
        assertEquals("&&", read("&& ls").badToken());
        assertEquals("newline", read("ls &&").badToken());
        assertFalse(read("ls ||; pwd").badToken().isEmpty());
        assertEquals("", read("ls;").badToken(), "one at the end of a line is no fault");
    }

    private static ShSteps read(final String line) {
        return ShSteps.of(line, word -> false);
    }

    private static List<String> words(final ShSteps steps) {
        return steps.steps().stream().map(step -> step.text().strip()).toList();
    }
}
