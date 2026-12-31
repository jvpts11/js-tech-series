/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TextSearchTest {

    private static final String TEXT = "64 rails\nRails first\n16 powered rails";

    @Test
    void next_goesOnFromWhereItIsAndRoundTheEnd() {
        assertEquals(3, TextSearch.next(TEXT, "rails", 0, true));
        assertEquals(32, TextSearch.next(TEXT, "rails", 4, true));
        assertEquals(3, TextSearch.next(TEXT, "rails", 33, true));
    }

    @Test
    void next_mindsCapitalsOnlyWhenAsked() {
        assertEquals(9, TextSearch.next(TEXT, "RAILS", 4, false));
        assertEquals(TextSearch.NOWHERE, TextSearch.next(TEXT, "RAILS", 0, true));
    }

    @Test
    void previous_goesBackAndRoundTheStart() {
        assertEquals(9, TextSearch.previous(TEXT, "rails", 32, false));
        assertEquals(3, TextSearch.previous(TEXT, "rails", 9, false));
        assertEquals(32, TextSearch.previous(TEXT, "rails", 3, false));
    }

    @Test
    void nothingSought_isNowhere() {
        assertEquals(TextSearch.NOWHERE, TextSearch.next(TEXT, "", 0, false));
        assertEquals(TextSearch.NOWHERE, TextSearch.previous(TEXT, "", 5, false));
        assertEquals(0, TextSearch.count(TEXT, "", false));
    }

    @Test
    void count_countsNoneOverAnother() {
        assertEquals(3, TextSearch.count(TEXT, "rails", false));
        assertEquals(2, TextSearch.count("aaaa", "aa", true));
    }

    @Test
    void replaced_keepsTheRestAsItIs() {
        assertEquals("64 bars\nbars first\n16 powered bars", TextSearch.replaced(TEXT, "rails", "bars", false));
        assertEquals("aba", TextSearch.replaced("aa", "a", "ab", true).substring(0, 3));
        assertEquals(TEXT, TextSearch.replaced(TEXT, "", "x", true));
    }
}
