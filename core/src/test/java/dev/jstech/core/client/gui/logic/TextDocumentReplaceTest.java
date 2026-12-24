/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextDocumentReplaceTest {

    @Test
    void insertText_overASelectionIsOneStepToTakeBack() {
        final TextDocument doc = document("one two three");
        doc.select(0, 4, 0, 7);
        doc.insertText("2");
        assertEquals("one 2 three", doc.text());
        assertTrue(doc.undo());
        assertEquals("one two three", doc.text(), "one undo brings the selection back, not an empty place");
        assertFalse(doc.undo(), "nothing else was changed");
        assertTrue(doc.redo());
        assertEquals("one 2 three", doc.text());
    }

    @Test
    void insertText_overTheWholeTextIsTakenBackWhole() {
        final TextDocument doc = document("a b a\na");
        doc.breakUndo();
        doc.selectAll();
        doc.insertText("c b c\nc");
        doc.breakUndo();
        assertEquals("c b c\nc", doc.text());
        assertTrue(doc.undo());
        assertEquals("a b a\na", doc.text());
    }

    @Test
    void insertText_withNothingSelectedIsAStepOfItsOwn() {
        final TextDocument doc = document("");
        doc.insert('a');
        doc.insertText("bc");
        assertEquals("abc", doc.text());
        assertTrue(doc.undo());
        assertEquals("a", doc.text());
        assertTrue(doc.undo());
        assertEquals("", doc.text());
    }

    private static TextDocument document(final String text) {
        final TextDocument doc = new TextDocument();
        doc.setText(text);
        return doc;
    }
}
