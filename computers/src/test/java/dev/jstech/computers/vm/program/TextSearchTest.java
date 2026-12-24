/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class TextSearchTest {

    @Test
    void indexOf_findsWhatJavaFinds() {
        final String text = "the iron ingot and the iron ingot block of the smeltery";
        for (final String found : new String[] {"iron", "the iron ingot block of", "of the smeltery", "gold", "",
                "the iron ingot and the iron ingot block of the smeltery and more"}) {
            for (int from = 0; from <= text.length(); from++) {
                assertEquals(text.indexOf(found, from), TextSearch.indexOf(text, found, from), found + " from " + from);
            }
        }
    }

    @Test
    void replace_makesWhatJavaMakes() {
        final String text = "abababababababababab-abababababababababab-ab";
        for (final String found : new String[] {"ab", "abababababababababab", "ababababababababab",
                "nothing here at all"}) {
            assertEquals(text.replace(found, "<>"), TextSearch.replace(text, found, "<>"), found);
        }
        assertEquals(2, TextSearch.count(text, "abababababababababab"));
        assertEquals(1, TextSearch.count("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaa"));
    }

    @Test
    void indexOf_takesNoLongerForTextsMadeToBeSlow() {
        final String text = "a".repeat(400_000);
        final String found = "a".repeat(200_000) + "b";

        assertEquals(-1, assertTimeoutPreemptively(Duration.ofSeconds(5), () -> TextSearch.indexOf(text, found, 0)));
    }
}
