/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.sh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class SedScriptTest {

    private static final List<String> LINES = List.of("oak 4", "birch 2", "oak oak", "iron 9");

    @Test
    void run_swapsTheFirstOfALineOrEveryOne() {
        assertEquals(List.of("pine 4", "birch 2", "pine oak", "iron 9"), run("s/oak/pine/"));
        assertEquals(List.of("pine 4", "birch 2", "pine pine", "iron 9"), run("s/oak/pine/g"));
        assertEquals(List.of("oak 4", "birch 2", "oak oak", "iron: 9"), run("s|iron|&:|"));
    }

    @Test
    void run_doesItOnlyWhereItsAddressPicks() {
        assertEquals(List.of("birch 2", "oak oak", "iron 9"), run("1d"));
        assertEquals(List.of("oak 4", "birch 2", "oak oak"), run("$d"));
        assertEquals(List.of("birch 2", "iron 9"), run("/oak/d"));
        assertEquals(List.of("oak 4", "iron 9"), run("2,3d"));
        assertEquals(List.of("oak 4", "oak oak"), run("/oak/!d"));
    }

    @Test
    void run_quietPrintsOnlyWhatIsAskedFor() {
        assertEquals(List.of("birch 2", "oak oak"), SedScript.of("2,3p", false).run(LINES, true));
        assertEquals(List.of("pine 4", "pine oak"), SedScript.of("s/oak/pine/p", false).run(LINES, true));
    }

    @Test
    void run_putsLinesRoundAndInPlaceOfOne() {
        assertEquals(List.of("first", "oak 4", "birch 2", "oak oak", "iron 9"), run("1i first"));
        assertEquals(List.of("oak 4", "birch 2", "oak oak", "iron 9", "last"), run("$a last"));
        assertEquals(List.of("oak 4", "none", "oak oak", "iron 9"), run("2c none"));
        assertEquals(List.of("oak 4", "birch 2"), run("2q"));
        assertEquals(List.of("OaK 4", "birch 2", "OaK OaK", "irOn 9"), run("y/ok/OK/"));
    }

    @Test
    void run_takesSeveralOrders() {
        assertEquals(List.of("pine 4", "pine oak", "iron 9"), run("s/oak/pine/; /birch/d"));
    }

    @Test
    void of_isNothingForWhatSedWouldRefuse() {
        assertNull(SedScript.of("s/oak/pine", false));
        assertNull(SedScript.of("5", false));
        assertNull(SedScript.of("x/oak/", false));
    }

    private static List<String> run(final String script) {
        return SedScript.of(script, false).run(LINES, false);
    }
}
