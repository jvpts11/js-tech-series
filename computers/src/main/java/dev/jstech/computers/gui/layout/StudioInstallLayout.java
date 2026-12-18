/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;

/**
 * The geometry of Virtual Studio's Install as Service window, in desktop units from the window's top left: a label
 * and its field on each row (the server, the service's name, the name it is shown as, what it listens on, its memory
 * limit), the line saying how many sessions the limit holds, the two choices of start and restart, and Install and
 * Cancel at the foot. The window and its test both read it.
 */
public final class StudioInstallLayout {

    public static final int WIDTH = 300;
    public static final int HEIGHT = 168;
    public static final int PAD = 6;
    /** Where the rows start, under the window's title. */
    public static final int CONTENT_Y = 18;
    public static final int ROW = 16;
    public static final int BOX_H = 12;
    public static final int LABEL_W = 76;
    public static final int FIELD_X = PAD + LABEL_W;
    public static final int FIELD_W = WIDTH - FIELD_X - PAD;
    /** The rows, in order. */
    public static final int SERVER = 0;
    public static final int NAME = 1;
    public static final int SHOWN = 2;
    public static final int LISTEN = 3;
    public static final int LIMIT = 4;
    public static final int ROWS = 5;
    public static final int NOTE_Y = CONTENT_Y + ROWS * ROW + 1;
    /** The note runs the window's width from the left margin: its longest is wider than a field. */
    public static final int NOTE_X = PAD;
    public static final int NOTE_W = WIDTH - 2 * PAD;
    public static final int START_Y = NOTE_Y + 11;
    public static final int RESTART_Y = START_Y + 14;
    public static final int CHOICE_W = 160;
    public static final int BUTTON_W = 50;
    public static final int BUTTON_Y = HEIGHT - BOX_H - PAD;
    /** The longest label, in glyph widths: "Memory limit". */
    private static final int LABEL_CHARS = 12;
    /** The longest note, in glyph widths: "66 sessions of 6.2 MB; the 67th gets 503". */
    private static final int NOTE_CHARS = 42;

    private StudioInstallLayout() {
    }

    /** Where the row {@code row} starts, down the window. */
    public static int rowY(final int row) {
        return CONTENT_Y + row * ROW;
    }

    /** Where Install starts, the second button from the right. */
    public static int installX() {
        return WIDTH - PAD - 2 * BUTTON_W - 4;
    }

    /** Where Cancel starts, at the right. */
    public static int cancelX() {
        return WIDTH - PAD - BUTTON_W;
    }

    /** Every piece of the window: the fields, the choices and the buttons solid, the labels and the note as text. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        for (int row = 0; row < ROWS; row++) {
            l.text("label-" + row, PAD, rowY(row) + 2, LABEL_CHARS, 1.0f);
            l.box("field-" + row, FIELD_X, rowY(row), FIELD_W, BOX_H);
        }
        l.text("note", NOTE_X, NOTE_Y, NOTE_CHARS, 1.0f);
        l.box("start", FIELD_X, START_Y, CHOICE_W, BOX_H);
        l.box("restart", FIELD_X, RESTART_Y, CHOICE_W, BOX_H);
        l.box("install", installX(), BUTTON_Y, BUTTON_W, BOX_H);
        l.box("cancel", cancelX(), BUTTON_Y, BUTTON_W, BOX_H);
        return l;
    }
}
