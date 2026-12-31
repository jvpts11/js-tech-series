/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;

/** Where the Frames' Run box keeps its picture, its words, the name being typed and its two buttons. */
public final class RunDialogLayout {

    /** The room the box opens with, and never has less of. */
    public static final int W = 214;
    public static final int H = 74;
    public static final int PAD = 6;
    public static final int ICON = 16;
    /** The sentence beside the picture, which takes two lines in any language it is told in. */
    public static final int WORDS_X = PAD + ICON + 6;
    public static final int WORDS_Y = PAD;
    public static final int WORDS_LINE = 9;
    public static final int WORDS_LINES = 2;
    public static final int FIELD_Y = WORDS_Y + WORDS_LINES * WORDS_LINE + 6;
    public static final int FIELD_H = 13;
    public static final int BUTTON_W = 46;
    public static final int BUTTON_H = 13;

    private RunDialogLayout() {
    }

    /** Where the field begins, past the word before it. */
    public static int fieldX(final int labelW) {
        return PAD + labelW + 5;
    }

    /** The box laid out in {@code width} by {@code height}, with a caption {@code labelW} wide before the field. */
    public static GuiLayout layout(final int width, final int height, final int labelW) {
        final GuiLayout layout = new GuiLayout(width, height);
        layout.box("icon", PAD, PAD, ICON, ICON);
        layout.box("words", WORDS_X, WORDS_Y, width - WORDS_X - PAD, WORDS_LINES * WORDS_LINE);
        layout.box("label", PAD, FIELD_Y, labelW, FIELD_H);
        layout.box("field", fieldX(labelW), FIELD_Y, width - fieldX(labelW) - PAD, FIELD_H);
        layout.box("ok", width - 2 * BUTTON_W - PAD - 4, height - BUTTON_H - PAD, BUTTON_W, BUTTON_H);
        layout.box("cancel", width - BUTTON_W - PAD, height - BUTTON_H - PAD, BUTTON_W, BUTTON_H);
        return layout;
    }
}
