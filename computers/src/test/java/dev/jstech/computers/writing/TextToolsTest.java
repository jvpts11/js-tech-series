/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class TextToolsTest {

    @Test
    void capitalized_beginsEveryWordWithACapital() {
        assertEquals("North Shaft, Don't Dig", TextTools.capitalized("nORTH shaft, don't dig"));
    }

    @Test
    void sorted_putsLinesInOrderWhateverTheirCapitals() {
        assertEquals("ash\nBirch\noak", TextTools.sorted("oak\nBirch\nash"));
    }

    @Test
    void joined_makesOneLineOfSeveral() {
        assertEquals("  one two three", TextTools.joined("  one\n two \n\nthree"));
    }

    @Test
    void trimmed_takesTheBlanksAtTheEndOfEachLine() {
        assertEquals("  a\n\nb", TextTools.trimmed("  a  \n \nb "));
        assertEquals("", TextTools.trimmed("   "));
    }

    @Test
    void filled_breaksAtTheBlanksAndKeepsParagraphs() {
        assertEquals("North shaft\ngoes down\n\nRails", TextTools.filled("North\nshaft goes down\n\nRails", 11));
    }

    @Test
    void words_countsThemAll() {
        assertEquals(4, TextTools.words(" 64 rails\n41  made "));
        assertEquals(0, TextTools.words(" \n "));
    }

    @Test
    void changed_marksOnlyTheLinesThatAreNew() {
        assertEquals(List.of(false, true, false, false, true, false), TextTools.changed(
                List.of("a", "b", "c", "d", "e"), List.of("a", "B", "c", "d", "new", "e")));
    }

    @Test
    void changed_nothingIsMarkedOnTheSamePage() {
        assertEquals(List.of(false, false), TextTools.changed(List.of("a", "b"), List.of("a", "b")));
    }

    @Test
    void changed_everyLineOfAPageWithNothingInCommonIsNew() {
        assertEquals(List.of(true, true), TextTools.changed(List.of("x"), List.of("a", "b")));
    }
}
