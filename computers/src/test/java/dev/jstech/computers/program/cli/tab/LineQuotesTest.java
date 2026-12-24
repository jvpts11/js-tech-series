/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.cli.CliTokenizer;
import java.util.List;
import org.junit.jupiter.api.Test;

class LineQuotesTest {

    @Test
    void around_onlyAWordTheShellWouldSplitIsQuoted() {
        assertEquals(CliTokenizer.NO_QUOTE, LineQuotes.around("notes.txt", CliTokenizer.NO_QUOTE));
        for (final String word : List.of("My Docs", "a|b", "a>b", "John's", "&")) {
            final char quote = LineQuotes.around(word, CliTokenizer.NO_QUOTE);
            assertEquals(List.of(word), CliTokenizer.tokenize(quote + word + quote), word);
        }
    }

    @Test
    void around_aQuoteInTheWordTakesTheOther() {
        assertEquals('\'', LineQuotes.around("say \"hi\"", CliTokenizer.NO_QUOTE));
        assertEquals('"', LineQuotes.around("John's", '\''));
    }

    @Test
    void writable_notWithBothKindsOfQuoteInIt() {
        assertTrue(LineQuotes.writable("John's"));
        assertFalse(LineQuotes.writable("John's \"notes\""));
    }

    @Test
    void bare_takesOffOnlyAPairRoundTheWhole() {
        assertEquals("Virtual Studio", LineQuotes.bare("\"Virtual Studio\""));
        assertEquals("\"", LineQuotes.bare("\""));
        assertEquals("J's Pilot", LineQuotes.bare("J's Pilot"));
    }
}
