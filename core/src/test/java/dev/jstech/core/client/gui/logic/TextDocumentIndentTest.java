/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TextDocumentIndentTest {

    private TextDocument doc;

    @BeforeEach
    void setUp() {
        doc = new TextDocument();
    }

    @Test
    void outdent_withNothingToPullOutIsNoStepToTakeBack() {
        doc.setText("run");
        doc.setCursor(0, 3);
        doc.insert('!');
        final long before = doc.revision();
        doc.outdent(2);
        assertEquals(before, doc.revision(), "the text is as it was");
        assertTrue(doc.undo());
        assertEquals("run", doc.text(), "undo takes back the typing, not a change nobody made");
    }

    @Test
    void outdent_pullsOutTheLinesThatHaveSomethingToPull() {
        doc.setText("a\n  b\n c");
        doc.selectAll();
        doc.outdent(2);
        assertEquals("a\nb\nc", doc.text());
        assertTrue(doc.undo());
        assertEquals("a\n  b\n c", doc.text());
    }

    @Test
    void newlineIndented_insideTheIndentationKeepsTheTextWhereItWas() {
        doc.setText("    foo");
        doc.setCursor(0, 2);
        doc.newlineIndented(2);
        assertEquals("  \n    foo", doc.text(), "four spaces before it still, not six");
        assertEquals(1, doc.cursorLine());
        assertEquals(4, doc.cursorCol());
    }

    @Test
    void newlineIndented_atTheStartOfTheLineMovesItDownWhole() {
        doc.setText("    foo");
        doc.setCursor(0, 0);
        doc.newlineIndented(2);
        assertEquals("\n    foo", doc.text());
    }

    @Test
    void newlineIndented_pastTheIndentationCarriesItDown() {
        doc.setText("  foo bar");
        doc.setCursor(0, 5);
        doc.newlineIndented(2);
        assertEquals("  foo\n   bar", doc.text(), "the space between the words goes down with the second");
    }
}
