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
 * Where Dial-Up Networking's parts stand, measured from its approved pictures (drawn at three times the desktop's
 * pixels): the folder window with its menu, its icons and its status bar, and its dialogs, Connect To, Connected to
 * (and Connecting to, the same box), Dial-Up Server and Change Password. A dialog's places count from the top of its
 * content, under its title bar.
 */
public final class DialUpLayout {

    // The folder window.
    public static final int DEFAULT_W = 500;
    public static final int DEFAULT_H = 290;
    /** The smallest the window gets: as large as its largest dialog, the Dial-Up Server, which opens over it. */
    public static final int MIN_W = 330;
    public static final int MIN_H = 250;
    public static final int MENU_H = 11;
    public static final int STATUS_H = 11;
    public static final int STATUS_LEFT_W = 133;
    public static final int CELL_W = 66;
    public static final int CELL_H = 50;
    public static final int ICON = 16;
    public static final int ICONS_PAD = 6;
    /** How long a line of an icon's name is, and how many lines it takes at most. */
    public static final int NAME_LINE_H = 9;
    public static final int NAME_LINES = 3;

    // The dialogs' common parts.
    public static final int TITLE_H = 18;
    public static final int FIELD_H = 12;
    public static final int BUTTON_H = 16;
    public static final int SMALL_BUTTON_H = 15;
    public static final int LINE_H = 12;

    // Connect To.
    public static final int CONNECT_W = 280;
    public static final int CONNECT_H = 200;
    public static final int CONNECT_ICON_X = 10;
    public static final int CONNECT_ICON_Y = 6;
    public static final int CONNECT_NAME_X = 42;
    public static final int CONNECT_NAME_Y = 10;
    public static final int CONNECT_RULE_Y = 34;
    public static final int LABEL_X = 12;
    public static final int FIELD_X = 100;
    public static final int FIELD_W = 166;
    public static final int USER_Y = 44;
    public static final int PASSWORD_Y = 63;
    public static final int SAVE_Y = 82;
    public static final int NUMBER_Y = 102;
    public static final int FROM_Y = 120;
    public static final int FROM_W = 77;
    public static final int PROPERTIES_X = 181;
    public static final int PROPERTIES_W = 85;
    public static final int CONNECT_BUTTONS_Y = 159;
    public static final int CONNECT_X = 157;
    public static final int CONNECT_BUTTON_W = 54;
    public static final int CANCEL_X = 216;
    public static final int CANCEL_W = 53;

    // Connected to, and Connecting to.
    public static final int CONNECTED_W = 220;
    public static final int CONNECTED_H = 94;
    public static final int CONNECTED_ICON_X = 10;
    public static final int CONNECTED_ICON_Y = 10;
    public static final int CONNECTED_TEXT_X = 42;
    public static final int CONNECTED_LINE_Y = 9;
    public static final int CONNECTED_LINES = 3;
    public static final int CONNECTED_LINE_H = 13;
    public static final int CONNECTED_BUTTONS_Y = 55;
    public static final int OK_X = 79;
    public static final int OK_W = 53;
    public static final int DISCONNECT_X = 138;
    public static final int DISCONNECT_W = 73;

    // Dial-Up Server.
    public static final int SERVER_W = 326;
    public static final int SERVER_H = 246;
    public static final int SERVER_TEXT_X = 11;
    public static final int MODEM_Y = 5;
    public static final int ANSWERS_Y = 17;
    public static final int SERVER_RULE_Y = 31;
    public static final int NO_ACCESS_Y = 40;
    public static final int ACCESS_Y = 55;
    public static final int RADIO_X = 11;
    public static final int RADIO_W = 190;
    public static final int RADIO_H = 12;
    public static final int CHANGE_X = 213;
    public static final int CHANGE_Y = 50;
    public static final int SIDE_BUTTON_W = 101;
    public static final int RIGHTS_HEADING_Y = 77;
    public static final int RIGHTS_Y = 93;
    public static final int RIGHTS_ROW_H = 16;
    public static final int RIGHTS_ROWS = 3;
    public static final int[] RIGHTS_X = {18, 165};
    public static final int RIGHT_W = 140;
    public static final int CHECK_H = 12;
    public static final int STATUS_RULE_Y = 143;
    public static final int STATUS_Y = 152;
    public static final int STATUS_TEXT_X = 58;
    public static final int DROP_Y = 178;
    public static final int SERVER_BUTTONS_Y = 207;
    public static final int[] SERVER_BUTTON_X = {145, 204, 262};
    public static final int[] SERVER_BUTTON_W = {54, 53, 53};

    // Change Password.
    public static final int PASSWORD_W = 230;
    public static final int PASSWORD_H = 96;
    public static final int PASSWORD_LABEL_W = 92;
    public static final int NEW_Y = 6;
    public static final int CONFIRM_Y = 24;
    public static final int PASSWORD_BUTTONS_Y = 50;

    private DialUpLayout() {
    }

    /** How many icons a row of the folder holds in a window {@code width} wide. */
    public static int columns(final int width) {
        return Math.max(1, (width - 2 * ICONS_PAD) / CELL_W);
    }

    /** Where icon {@code index} stands in a window {@code width} wide, from the window's top left. */
    public static int[] cell(final int width, final int index) {
        final int columns = columns(width);
        return new int[] {ICONS_PAD + index % columns * CELL_W, MENU_H + ICONS_PAD + index / columns * CELL_H};
    }

    /** The icon at {@code x}, {@code y} from the window's top left, or -1 for none, with {@code icons} icons. */
    public static int iconAt(final int width, final int icons, final int x, final int y) {
        final int columns = columns(width);
        final int col = Math.floorDiv(x - ICONS_PAD, CELL_W);
        final int row = Math.floorDiv(y - MENU_H - ICONS_PAD, CELL_H);
        if (col < 0 || col >= columns || row < 0) {
            return -1;
        }
        final int index = row * columns + col;
        return index < icons ? index : -1;
    }

    /** The folder window {@code width} by {@code height} with {@code icons} icons, for its test. */
    public static GuiLayout window(final int width, final int height, final int icons) {
        final GuiLayout layout = new GuiLayout(width, height);
        layout.box("menu", 0, 0, width, MENU_H);
        for (int i = 0; i < icons; i++) {
            final int[] at = cell(width, i);
            layout.box("icon" + i, at[0], at[1], CELL_W, ICON + 3 + NAME_LINES * NAME_LINE_H);
        }
        layout.box("statusLeft", 1, height - STATUS_H + 1, STATUS_LEFT_W, STATUS_H - 2);
        layout.box("statusRight", STATUS_LEFT_W + 3, height - STATUS_H + 1, width - STATUS_LEFT_W - 4, STATUS_H - 2);
        return layout;
    }

    /** The Connect To dialog's content, for its test. */
    public static GuiLayout connectTo() {
        final GuiLayout layout = new GuiLayout(CONNECT_W, CONNECT_H - TITLE_H);
        layout.box("icon", CONNECT_ICON_X, CONNECT_ICON_Y, ICON, ICON);
        layout.textBox("name", CONNECT_NAME_X, CONNECT_NAME_Y, CONNECT_W - CONNECT_NAME_X - LABEL_X, LINE_H);
        layout.box("rule", LABEL_X, CONNECT_RULE_Y, CONNECT_W - 2 * LABEL_X, 1);
        final int[] rows = {USER_Y, PASSWORD_Y, NUMBER_Y, FROM_Y};
        for (int i = 0; i < rows.length; i++) {
            layout.textBox("label" + i, LABEL_X, rows[i] + 2, FIELD_X - LABEL_X - 4, LINE_H);
        }
        layout.box("user", FIELD_X, USER_Y, FIELD_W, FIELD_H);
        layout.box("password", FIELD_X, PASSWORD_Y, FIELD_W, FIELD_H);
        layout.box("save", FIELD_X, SAVE_Y, FIELD_W, CHECK_H);
        layout.box("number", FIELD_X, NUMBER_Y, FIELD_W, FIELD_H);
        layout.box("from", FIELD_X, FROM_Y, FROM_W, FIELD_H);
        layout.box("properties", PROPERTIES_X, FROM_Y - 1, PROPERTIES_W, SMALL_BUTTON_H);
        layout.box("connect", CONNECT_X, CONNECT_BUTTONS_Y, CONNECT_BUTTON_W, BUTTON_H);
        layout.box("cancel", CANCEL_X, CONNECT_BUTTONS_Y, CANCEL_W, BUTTON_H);
        return layout;
    }

    /** The Connected to dialog's content, for its test. */
    public static GuiLayout connected() {
        final GuiLayout layout = new GuiLayout(CONNECTED_W, CONNECTED_H - TITLE_H);
        layout.box("icon", CONNECTED_ICON_X, CONNECTED_ICON_Y, ICON, ICON);
        for (int i = 0; i < CONNECTED_LINES; i++) {
            layout.textBox("line" + i, CONNECTED_TEXT_X, CONNECTED_LINE_Y + i * CONNECTED_LINE_H,
                    CONNECTED_W - CONNECTED_TEXT_X - 6, LINE_H);
        }
        layout.box("ok", OK_X, CONNECTED_BUTTONS_Y, OK_W, BUTTON_H);
        layout.box("disconnect", DISCONNECT_X, CONNECTED_BUTTONS_Y, DISCONNECT_W, BUTTON_H);
        return layout;
    }

    /** The Dial-Up Server dialog's content, for its test. */
    public static GuiLayout server() {
        final GuiLayout layout = new GuiLayout(SERVER_W, SERVER_H - TITLE_H);
        final int textW = SERVER_W - 2 * SERVER_TEXT_X;
        layout.textBox("modem", SERVER_TEXT_X, MODEM_Y, textW, LINE_H);
        layout.textBox("answers", SERVER_TEXT_X, ANSWERS_Y, textW, LINE_H);
        layout.box("rule", SERVER_TEXT_X, SERVER_RULE_Y, textW, 1);
        layout.box("noAccess", RADIO_X, NO_ACCESS_Y, RADIO_W, RADIO_H);
        layout.box("access", RADIO_X, ACCESS_Y, RADIO_W, RADIO_H);
        layout.box("change", CHANGE_X, CHANGE_Y, SIDE_BUTTON_W, SMALL_BUTTON_H);
        layout.textBox("rightsHeading", SERVER_TEXT_X, RIGHTS_HEADING_Y, textW, LINE_H);
        for (int row = 0; row < RIGHTS_ROWS; row++) {
            for (int col = 0; col < RIGHTS_X.length; col++) {
                layout.box("right" + row + col, RIGHTS_X[col], RIGHTS_Y + row * RIGHTS_ROW_H, RIGHT_W, CHECK_H);
            }
        }
        layout.box("statusRule", SERVER_TEXT_X, STATUS_RULE_Y, textW, 1);
        layout.textBox("statusLabel", SERVER_TEXT_X, STATUS_Y, STATUS_TEXT_X - SERVER_TEXT_X - 4, LINE_H);
        layout.textBox("status0", STATUS_TEXT_X, STATUS_Y, SERVER_W - STATUS_TEXT_X - SERVER_TEXT_X, LINE_H);
        layout.textBox("status1", STATUS_TEXT_X, STATUS_Y + LINE_H, SERVER_W - STATUS_TEXT_X - SERVER_TEXT_X,
                LINE_H);
        layout.box("drop", CHANGE_X, DROP_Y, SIDE_BUTTON_W, SMALL_BUTTON_H);
        for (int i = 0; i < SERVER_BUTTON_X.length; i++) {
            layout.box("button" + i, SERVER_BUTTON_X[i], SERVER_BUTTONS_Y, SERVER_BUTTON_W[i], BUTTON_H);
        }
        return layout;
    }

    /** The Change Password dialog's content, for its test. */
    public static GuiLayout password() {
        final GuiLayout layout = new GuiLayout(PASSWORD_W, PASSWORD_H - TITLE_H);
        final int fieldX = LABEL_X + PASSWORD_LABEL_W;
        final int fieldW = PASSWORD_W - fieldX - LABEL_X;
        layout.textBox("newLabel", LABEL_X, NEW_Y + 2, PASSWORD_LABEL_W - 4, LINE_H);
        layout.box("new", fieldX, NEW_Y, fieldW, FIELD_H);
        layout.textBox("confirmLabel", LABEL_X, CONFIRM_Y + 2, PASSWORD_LABEL_W - 4, LINE_H);
        layout.box("confirm", fieldX, CONFIRM_Y, fieldW, FIELD_H);
        layout.box("ok", PASSWORD_W - LABEL_X - 2 * OK_W - 6, PASSWORD_BUTTONS_Y, OK_W, BUTTON_H);
        layout.box("cancel", PASSWORD_W - LABEL_X - OK_W, PASSWORD_BUTTONS_Y, OK_W, BUTTON_H);
        return layout;
    }
}
