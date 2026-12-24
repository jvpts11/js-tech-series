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

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TypedWordTest {

    @Test
    void at_theEndOfALineIsTheWordBeingTyped() {
        final TypedWord word = at("cd wo|");
        assertEquals("wo", word.text());
        assertEquals(3, word.start());
        assertEquals(5, word.end());
        assertEquals(List.of("cd"), word.words());
    }

    @Test
    void at_afterASpaceIsAWordNotBegun() {
        final TypedWord word = at("cd |");
        assertEquals("", word.text());
        assertEquals(3, word.start());
        assertEquals(List.of("cd"), word.words());
    }

    @Test
    void at_insideAWordTakesWhatIsBeforeTheCaretAndEndsWhereTheWordDoes() {
        final TypedWord word = at("copy no|tes.txt b.txt");
        assertEquals("no", word.text());
        assertEquals(5, word.start());
        assertEquals(14, word.end());
    }

    @Test
    void at_afterAPipeIsAnotherCommand() {
        final TypedWord first = at("dir | mo|");
        assertEquals("mo", first.text());
        assertTrue(first.before().isEmpty());
        assertTrue(first.piped());
        assertEquals(List.of("find"), at("dir|find x|").words());
    }

    @Test
    void at_afterAnArrowIsAFile() {
        assertTrue(at("dir > no|").file());
        assertEquals("no", at("dir > no|").text());
        final TypedWord against = at("dir >no|");
        assertTrue(against.file());
        assertEquals("no", against.text());
        assertEquals(5, against.start());
        assertFalse(at("dir > notes.txt x|").file());
    }

    @Test
    void at_inAQuoteReadsTheSpacesInIt() {
        final TypedWord word = at("cd \"My Do|");
        assertEquals("My Do", word.text());
        assertEquals('"', word.quote());
        assertEquals(3, word.start());
    }

    @Test
    void follows_onlyPastTheFirstWordWhateverItsLetters() {
        final Set<String> verbs = Set.of("run");
        assertTrue(new TypedLine("RUN x", 5).follows(verbs));
        assertTrue(new TypedLine("run ", 4).follows(verbs));
        assertFalse(new TypedLine("run", 3).follows(verbs));
        assertFalse(new TypedLine("dir x", 5).follows(verbs));
        assertFalse(new TypedLine("", 0).follows(verbs));
    }

    /* The word where the bar stands; a bar with a space before it and after it is a pipe, and the last one is ours. */
    private static TypedWord at(final String marked) {
        final int caret = marked.lastIndexOf('|');
        return TypedWord.at(marked.substring(0, caret) + marked.substring(caret + 1), 0, caret);
    }
}
