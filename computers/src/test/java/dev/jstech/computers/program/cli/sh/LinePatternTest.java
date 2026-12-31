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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class LinePatternTest {

    @Test
    void of_readsTheBasicWayWhereABracketIsALetter() {
        assertTrue(basic("oak(2)").in("an oak(2) plank"));
        assertTrue(basic("^oak").in("oak plank") && !basic("^oak").in("an oak"));
        assertTrue(basic("o.k$").in("dark oak"));
        assertTrue(basic("\\(ab\\)\\{2\\}").in("xababx"), "a backslash makes them marks");
        assertTrue(basic("a+").in("a+b") && !basic("a+").in("aab"));
    }

    @Test
    void of_readsTheExtendedWayWhereItIsAMark() {
        assertTrue(extended("^(oak|birch)$").in("birch"));
        assertTrue(extended("[0-9]{2,}").in("x64") && !extended("[0-9]{2,}").in("x6"));
        assertTrue(extended("\\(2\\)").in("oak(2)"));
        assertTrue(extended("[[:digit:]]+ [[:upper:]]").in("12 Iron"));
    }

    @Test
    void of_isNothingForWhatIsNotWrittenAsOne() {
        assertNull(LinePattern.of("a[", false, false));
        assertNull(LinePattern.of("(a", true, false));
    }

    @Test
    void plain_isTheVeryLetters() {
        assertTrue(LinePattern.plain("a.b*", false).in("xa.b*x"));
        assertFalse(LinePattern.plain("a.b*", false).in("aXb"));
        assertTrue(LinePattern.plain("OAK", true).in("an oak"));
    }

    @Test
    void replaced_putsWhatWasFoundWhereItIsAskedFor() {
        assertEquals("birch and oak", basic("oak").replaced("oak and oak", "birch", 1, false));
        assertEquals("oak and birch", basic("oak").replaced("oak and oak", "birch", 2, false));
        assertEquals("birch and birch", basic("oak").replaced("oak and oak", "birch", 1, true));
        assertEquals("[oak]", basic("oak").replaced("oak", "[&]", 1, false));
        assertEquals("b-a", extended("(a)(b)").replaced("ab", "\\2-\\1", 1, false));
        assertNull(basic("iron").replaced("oak", "x", 1, true));
    }

    @Test
    void in_givesUpOnOneThatWouldTakeForEver() {
        final LinePattern slow = extended("(a+)+$");

        assertFalse(assertTimeoutPreemptively(Duration.ofSeconds(5), () -> slow.in("a".repeat(60) + "b")));
    }

    private static LinePattern basic(final String written) {
        return LinePattern.of(written, false, false);
    }

    private static LinePattern extended(final String written) {
        return LinePattern.of(written, true, false);
    }
}
