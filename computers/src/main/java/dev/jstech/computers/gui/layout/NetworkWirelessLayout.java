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
 * Where everything on the Network Manager's Wireless tab sits, down its scrolling content: the network's Wi-Fi, its
 * name and password fields with Show beside the password, the box that makes it ask for the password with Apply at
 * the line's end and what an open Wi-Fi means under it, then the access points of the network as a table and a note
 * under them. The tab draws from these numbers and its test checks them.
 */
public final class NetworkWirelessLayout {

    public static final int PAD = 4;
    public static final int LINE_H = 10;
    public static final int ROW_H = 11;
    public static final int HEADING_H = 12;
    public static final int COLUMNS_H = 12;
    public static final int FIELD_H = 12;
    public static final int BUTTON_H = 12;
    /** The side of a checkbox, the series' dense size, and the gap before its word. */
    public static final int BOX = 7;
    public static final int BOX_GAP = 4;
    /** The labels' column, before the fields. */
    public static final int LABEL_X = PAD + 4;
    public static final int FIELD_X = LABEL_X + 72;
    public static final int MOST_FIELD_W = 160;
    /** The room the Show box takes after the password field: the gap, the box and its word. */
    public static final int SHOW_ROOM = 8 + BOX + BOX_GAP + 30;

    public static final int WIFI_HEADING_Y = 0;
    public static final int NAME_Y = WIFI_HEADING_Y + HEADING_H + 4;
    public static final int PASSWORD_Y = NAME_Y + FIELD_H + 4;
    public static final int ASK_Y = PASSWORD_Y + FIELD_H + 6;
    public static final int APPLY_Y = ASK_Y - 2;
    public static final int OPEN_NOTE_Y = ASK_Y + LINE_H + 1;
    public static final int POINTS_HEADING_Y = OPEN_NOTE_Y + LINE_H + 6;
    public static final int COLUMNS_Y = POINTS_HEADING_Y + HEADING_H + 2;
    public static final int ROWS_Y = COLUMNS_Y + COLUMNS_H + 1;
    /** The note under the table, at most this many lines. */
    public static final int NOTE_LINES = 3;
    /** The square before an access point's name. */
    public static final int SQUARE = 4;

    /*
     * Where each column starts, in thousandths of the content's width: name, where, era, reach, devices, state; each
     * wide enough for its heading and its longest value at the window's default width ("Access point", "Transition",
     * "Devices"), the place's three numbers taking what is left.
     */
    private static final int[] COLUMN_PERMILLE = {0, 250, 505, 675, 780, 910};

    private NetworkWirelessLayout() {
    }

    /** How wide the name and password fields are, for content {@code width} wide. */
    public static int fieldWidth(final int width) {
        return Math.max(40, Math.min(MOST_FIELD_W, width - FIELD_X - SHOW_ROOM - PAD));
    }

    /** Where the Show box starts, after the password field. */
    public static int showX(final int width) {
        return FIELD_X + fieldWidth(width) + 8;
    }

    /** Where column {@code column} of the table starts, for content {@code width} wide. */
    public static int columnX(final int width, final int column) {
        return PAD + (width - 2 * PAD) * COLUMN_PERMILLE[column] / 1000;
    }

    /** How many columns the table has. */
    public static int columns() {
        return COLUMN_PERMILLE.length;
    }

    /** Where the note under the table starts, after {@code points} rows, or the line that says there are none. */
    public static int noteY(final int points) {
        return ROWS_Y + Math.max(1, points) * ROW_H + 6;
    }

    /** How tall the content is with {@code points} access points. */
    public static int height(final int points) {
        return noteY(points) + NOTE_LINES * LINE_H + PAD;
    }

    /**
     * Everything solid on the tab and every line of text, for content {@code width} wide, {@code points} access
     * points, an Apply button {@code applyW} wide and a box that asks for the password {@code askW} wide.
     */
    public static GuiLayout layout(final int width, final int points, final int applyW, final int askW) {
        final GuiLayout layout = new GuiLayout(width, height(points));
        layout.box("wifiHeading", 0, WIFI_HEADING_Y, width, HEADING_H);
        final int fieldW = fieldWidth(width);
        layout.text("nameLabel", LABEL_X, NAME_Y + 2, (FIELD_X - LABEL_X - 4) / (int) GuiLayout.GLYPH_WIDTH, 1.0f);
        layout.box("nameField", FIELD_X, NAME_Y, fieldW, FIELD_H);
        layout.text("passwordLabel", LABEL_X, PASSWORD_Y + 2, (FIELD_X - LABEL_X - 4) / (int) GuiLayout.GLYPH_WIDTH,
                1.0f);
        layout.box("passwordField", FIELD_X, PASSWORD_Y, fieldW, FIELD_H);
        layout.box("show", showX(width), PASSWORD_Y + 2, SHOW_ROOM - 8, LINE_H);
        final int applyX = width - PAD - applyW;
        layout.box("ask", LABEL_X, ASK_Y, Math.min(askW, applyX - 4 - LABEL_X), LINE_H);
        layout.box("apply", applyX, APPLY_Y, applyW, BUTTON_H);
        layout.textBox("openNote", LABEL_X + BOX + BOX_GAP, OPEN_NOTE_Y, width - LABEL_X - BOX - BOX_GAP - PAD,
                LINE_H);
        layout.box("pointsHeading", 0, POINTS_HEADING_Y, width, HEADING_H);
        layout.box("columns", 0, COLUMNS_Y, width, COLUMNS_H);
        for (int i = 0; i < Math.max(1, points); i++) {
            layout.box("row" + i, 0, ROWS_Y + i * ROW_H, width, ROW_H);
        }
        for (int i = 0; i < NOTE_LINES; i++) {
            layout.textBox("note" + i, PAD, noteY(points) + i * LINE_H, width - 2 * PAD, LINE_H);
        }
        return layout;
    }
}
