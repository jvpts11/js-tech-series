/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.client.os.LineSelection;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import org.lwjgl.glfw.GLFW;

/**
 * The fields a program draws itself take Ctrl+A as every field does (computers/docs/design/programs.md): the whole
 * text is selected, what is typed next takes its place instead of going after it, Backspace empties it, and Control
 * going down again on its way to another key leaves the selection alone.
 */
public final class LineSelectionClientTests {

    private static final int MOST = 32;
    private static final String FIELD = "address";
    private static final String OTHER = "token";

    private LineSelectionClientTests() {
    }

    @ClientTest(timeoutTicks = 200)
    public static void selectAll_thenTyping_replacesTheText(final ClientTestContext ctx) {
        ctx.then(0, () -> {
            final LineSelection selection = new LineSelection();
            final String kept = selection.key(FIELD, "old.example", GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL, MOST,
                    false);
            ctx.assertEquals("old.example", kept, "Ctrl+A leaves the text as it is");
            ctx.assertTrue(selection.covers(FIELD) && !selection.covers(OTHER), "and selects that field alone");
            ctx.assertTrue(selection.key(FIELD, "old.example", GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_MOD_CONTROL,
                    MOST, false) == null && selection.covers(FIELD),
                    "Control going down again is no key of the field's and keeps the selection");
            // The game hands over the letter's key first and the letter after it, as it does for every letter typed.
            ctx.assertTrue(selection.key(FIELD, "old.example", GLFW.GLFW_KEY_N, 0, MOST, false) == null
                    && selection.covers(FIELD), "the letter's own key leaves the selection for the letter");
            ctx.assertEquals("n", selection.typed(FIELD, "old.example", 'n', MOST),
                    "a letter typed takes the place of the selected text");
            ctx.assertTrue(!selection.covers(FIELD), "and the selection is gone");
            ctx.assertEquals("ne", selection.typed(FIELD, "n", 'e', MOST), "the next letter goes after it");
        });
    }

    @ClientTest(timeoutTicks = 200)
    public static void selectAll_thenBackspace_emptiesTheField(final ClientTestContext ctx) {
        ctx.then(0, () -> {
            final LineSelection selection = new LineSelection();
            selection.key(FIELD, "old.example", GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL, MOST, false);
            ctx.assertEquals("", selection.key(FIELD, "old.example", GLFW.GLFW_KEY_BACKSPACE, 0, MOST, false),
                    "Backspace empties a selected field");
            ctx.assertTrue(selection.key(FIELD, "", GLFW.GLFW_KEY_BACKSPACE, 0, MOST, false) == null,
                    "with nothing selected Backspace is the program's own key again");
        });
    }

    @ClientTest(timeoutTicks = 200)
    public static void selectAll_thenAnArrowOrEnter_letsTheSelectionGo(final ClientTestContext ctx) {
        ctx.then(0, () -> {
            final LineSelection selection = new LineSelection();
            selection.key(FIELD, "old.example", GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL, MOST, false);
            ctx.assertTrue(selection.key(FIELD, "old.example", GLFW.GLFW_KEY_RIGHT, 0, MOST, false) == null
                    && !selection.covers(FIELD), "an arrow lets the selection go");
            selection.key(FIELD, "two\nlines", GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL, MOST, true);
            ctx.assertEquals("\n", selection.key(FIELD, "two\nlines", GLFW.GLFW_KEY_ENTER, 0, MOST, true),
                    "Enter in a field of several lines takes the selection's place as a line");
        });
    }
}
