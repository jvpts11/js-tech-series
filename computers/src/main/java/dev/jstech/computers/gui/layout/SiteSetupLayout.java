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
 * The geometry of a ready-made website's Setup wizard, in desktop units from the window's top left: the white band
 * with the page's title, its line and the site's browser logo; then, on the first page, the address, the port and the
 * folder each with its field, the two choices and the note on the address; on the last, the address the site answers
 * at, what was set up and the choice to open it; and the buttons at the foot under a line. The window and its test
 * both read it.
 */
public final class SiteSetupLayout {

    public static final int WIDTH = 360;
    public static final int HEIGHT = 206;
    public static final int PAD = 8;
    public static final int BAND_H = 34;
    /* The title is half as large again as the line under it, whose tops its descending letters must not touch. */
    public static final int TITLE_Y = 5;
    public static final int LINE_X = PAD + 10;
    public static final int LINE_Y = 22;
    public static final int LOGO = 24;
    public static final int LOGO_X = WIDTH - PAD - LOGO;
    public static final int LOGO_Y = (BAND_H - LOGO) / 2;
    /** The first page's rows: the address, the port, the folder. */
    public static final int ROWS_Y = BAND_H + 10;
    public static final int ROW = 18;
    public static final int FIELD_H = 13;
    public static final int LABEL_X = PAD + 6;
    public static final int FIELD_X = LABEL_X + 52;
    public static final int FIELD_W = WIDTH - FIELD_X - PAD - 6;
    public static final int ADDRESS = 0;
    public static final int PORT = 1;
    public static final int FOLDER = 2;
    public static final int ROWS = 3;
    public static final int PORT_W = 44;
    public static final int CHOICE_Y = ROWS_Y + ROWS * ROW + 2;
    public static final int CHOICE = 14;
    public static final int BOX = 9;
    public static final int CHOICE_TEXT_X = LABEL_X + BOX + 5;
    public static final int NOTE_Y = CHOICE_Y + 2 * CHOICE + 6;
    public static final int NOTE_W = WIDTH - 2 * LABEL_X;
    public static final int NOTE_LINE = 10;
    public static final int NOTE_LINES = 3;
    /** The last page: the address big, then what was set up row by row, then the choice to open it. */
    public static final int LINK_Y = BAND_H + 14;
    public static final int FACTS_Y = LINK_Y + 22;
    public static final int FACT = 14;
    public static final int FACTS = 3;
    public static final int FACT_KEY_X = PAD + 10;
    public static final int FACT_VALUE_X = FACT_KEY_X + 52;
    public static final int OPEN_Y = FACTS_Y + FACTS * FACT + 8;
    /** The foot: a line, then the buttons from the right. */
    public static final int BUTTON_H = 14;
    public static final int BUTTON_W = 56;
    public static final int BUTTON_GAP = 6;
    /** The longest page title, in glyph widths, drawn twice the size: "Where the front page answers". */
    private static final int TITLE_CHARS = 28;
    private static final float TITLE_SCALE = 1.5f;
    /** The longest line under it, in glyph widths: "Setup puts the site on this server and starts it at once.". */
    private static final int LINE_CHARS = 57;
    private static final int LABEL_CHARS = 7;
    /** The longest choice, in glyph widths: the service's, with what a service does. */
    private static final int CHOICE_CHARS = 54;
    private static final int NOTE_CHARS = 56;
    private static final int FACT_CHARS = 47;

    private SiteSetupLayout() {
    }

    /** Where the row {@code row} of the first page starts, down the window. */
    public static int rowY(final int row) {
        return ROWS_Y + row * ROW;
    }

    /** Where the choice {@code index} (0 the service, 1 the sample content) starts, down the window. */
    public static int choiceY(final int index) {
        return CHOICE_Y + index * CHOICE;
    }

    /** Where the {@code n}th button from the right starts, counting from 0. */
    public static int buttonX(final int n) {
        return WIDTH - PAD - BUTTON_W - n * (BUTTON_W + BUTTON_GAP);
    }

    /** Where the buttons stand in a window whose content is {@code height} tall: always at its foot. */
    public static int buttonY(final int height) {
        return height - BUTTON_H - PAD;
    }

    /** Where the line over the buttons falls. */
    public static int footY(final int height) {
        return buttonY(height) - 6;
    }

    /** Every piece of the first page, the longest words in each place: the fields and buttons solid, the rest text. */
    public static GuiLayout first() {
        final GuiLayout l = band();
        for (int row = 0; row < ROWS; row++) {
            l.text("label-" + row, LABEL_X, rowY(row) + 3, LABEL_CHARS, 1.0f);
            l.box("field-" + row, FIELD_X, rowY(row), row == PORT ? PORT_W : FIELD_W, FIELD_H);
        }
        for (int i = 0; i < 2; i++) {
            l.box("box-" + i, LABEL_X, choiceY(i), BOX, BOX);
            l.text("choice-" + i, CHOICE_TEXT_X, choiceY(i) + 1, CHOICE_CHARS, 1.0f);
        }
        for (int line = 0; line < NOTE_LINES; line++) {
            l.text("note-" + line, LABEL_X, NOTE_Y + line * NOTE_LINE, NOTE_CHARS, 1.0f);
        }
        return buttons(l, 3);
    }

    /** Every piece of the last page. */
    public static GuiLayout last() {
        final GuiLayout l = band();
        l.text("link", FACT_KEY_X, LINK_Y, TITLE_CHARS, TITLE_SCALE);
        for (int row = 0; row < FACTS; row++) {
            l.text("key-" + row, FACT_KEY_X, FACTS_Y + row * FACT, LABEL_CHARS, 1.0f);
            l.text("value-" + row, FACT_VALUE_X, FACTS_Y + row * FACT, FACT_CHARS, 1.0f);
        }
        l.box("open-box", FACT_KEY_X, OPEN_Y, BOX, BOX);
        l.text("open", FACT_KEY_X + BOX + 5, OPEN_Y + 1, CHOICE_CHARS - 4, 1.0f);
        return buttons(l, 1);
    }

    private static GuiLayout band() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.text("title", PAD, TITLE_Y, TITLE_CHARS - 6, TITLE_SCALE);
        l.text("line", LINE_X, LINE_Y, LINE_CHARS - 6, 1.0f);
        l.box("logo", LOGO_X, LOGO_Y, LOGO, LOGO);
        return l;
    }

    private static GuiLayout buttons(final GuiLayout l, final int count) {
        for (int n = 0; n < count; n++) {
            l.box("button-" + n, buttonX(n), buttonY(HEIGHT), BUTTON_W, BUTTON_H);
        }
        return l;
    }
}
