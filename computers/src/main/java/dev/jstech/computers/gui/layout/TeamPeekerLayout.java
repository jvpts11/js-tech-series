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
 * TeamPeeker's windows (computers/docs/design/programs.md), from their content's top left. Its main window: the menus,
 * "Let someone peek" on the left with this computer's names and code, "Peek at a partner" on the right with the
 * partner, the two ways and the button, and the status bar with the licence. Its dialogs: the partner's code, the nag,
 * and the licence. Its File transfer: the two computers' folders side by side, Send and Receive between, what went
 * across at the foot.
 */
public final class TeamPeekerLayout {

    public static final int WIDTH = 426;
    public static final int HEIGHT = 222;
    public static final int MENU_H = 13;
    public static final int STATUS_H = 20;
    public static final int PANE_Y = MENU_H;
    public static final int MID = WIDTH / 2;
    public static final int PAD = 11;
    public static final float BIG = 4f / 3f;
    public static final int HEADING_Y = PANE_Y + 8;
    public static final int YOURS_Y = PANE_Y + 27;
    public static final int NAME_Y = PANE_Y + 39;
    public static final int FULL_Y = PANE_Y + 55;
    public static final int CODE_LABEL_Y = PANE_Y + 71;
    public static final int CODE_Y = PANE_Y + 82;
    public static final int NOTE_Y = PANE_Y + 100;
    public static final int NOTE_LINES = 3;
    public static final int LINE = 10;
    public static final int PARTNER_Y = PANE_Y + 28;
    public static final int FIELD_X = MID + 60;
    public static final int FIELD_W = WIDTH - FIELD_X - PAD;
    public static final int FIELD_H = 12;
    public static final int WAY_Y = PANE_Y + 48;
    public static final int WAY_ROW = 13;
    public static final int CHECK = 9;
    public static final int PEEK_Y = PANE_Y + 80;
    public static final int PEEK_H = 17;
    /** The dialogs: their width and height, a field's place, the buttons' row. */
    public static final int DIALOG_W = 280;
    public static final int DIALOG_H = 120;
    public static final int DIALOG_PAD = 10;
    public static final int MARK = 20;
    public static final int DIALOG_TEXT_X = DIALOG_PAD + MARK + 10;
    public static final int DIALOG_BUTTON_H = 14;
    public static final int DIALOG_BUTTON_W = 84;
    public static final int DIALOG_BUTTON_Y = DIALOG_H - DIALOG_PAD - DIALOG_BUTTON_H;
    /** The licence dialog is taller, for its four rows under the file. */
    public static final int LICENCE_H = 136;
    public static final int LICENCE_ROWS = 4;
    public static final int LICENCE_ROW = 11;
    public static final int LICENCE_FIELD_Y = 24;
    public static final int LICENCE_BOX_Y = 58;
    public static final int LICENCE_KEY_W = 92;
    /** The File transfer window: its lists take the height a desktop gives it over what was sent. */
    public static final int FILES_W = 480;
    public static final int FILES_H = 270;
    public static final int FILES_PAD = 7;
    public static final int FILES_HEAD_Y = 4;
    public static final int FILES_PATH_Y = 16;
    public static final int FILES_LIST_Y = 33;
    public static final int FILES_ROW = 12;
    public static final int FILES_BUTTON_W = 48;
    public static final int FILES_BUTTON_H = 27;
    public static final int FILES_LOG_LINES = 3;
    public static final int FILES_LOG_ROW = 11;
    public static final int FILES_LOG_H = 12 + FILES_LOG_LINES * FILES_LOG_ROW;
    private static final int HEADING_CHARS = 18;
    private static final int LINE_CHARS = 33;
    private static final int STATUS_CHARS = 32;

    private TeamPeekerLayout() {
    }

    /** How wide each folder's pane is in the File transfer window. */
    public static int paneW() {
        return (FILES_W - 2 * FILES_PAD - FILES_BUTTON_W - 2 * FILES_PAD) / 2;
    }

    /** Where the remote pane starts in the File transfer window. */
    public static int remoteX() {
        return FILES_W - FILES_PAD - paneW();
    }

    /** Where Send ({@code 0}) and Receive ({@code 1}) start, down the File transfer window. */
    public static int transferButtonY(final int n) {
        return FILES_LIST_Y + 40 + n * (FILES_BUTTON_H + 8);
    }

    /** Where what was sent starts, in a File transfer window whose content is {@code height} tall. */
    public static int logY(final int height) {
        return height - FILES_PAD - FILES_LOG_H;
    }

    /** How high each folder's list is in that window. */
    public static int listH(final int height) {
        return logY(height) - FILES_LIST_Y - FILES_PAD;
    }

    /** How many files a list shows in that window. */
    public static int listRows(final int height) {
        return Math.max(1, (listH(height) - FILES_ROW) / FILES_ROW);
    }

    /** The main window. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.text("heading-left", PAD, HEADING_Y, HEADING_CHARS, BIG);
        l.text("yours", PAD, YOURS_Y, LINE_CHARS, 1.0f);
        l.text("name", PAD, NAME_Y, HEADING_CHARS, BIG);
        l.text("full", PAD, FULL_Y, LINE_CHARS, 1.0f);
        l.text("code-label", PAD, CODE_LABEL_Y, LINE_CHARS, 1.0f);
        l.text("code", PAD, CODE_Y, 7, BIG);
        for (int line = 0; line < NOTE_LINES; line++) {
            l.text("note-" + line, PAD, NOTE_Y + line * LINE, LINE_CHARS, 1.0f);
        }
        l.text("heading-right", MID + PAD, HEADING_Y, HEADING_CHARS, BIG);
        l.text("partner", MID + PAD, PARTNER_Y + 2, 8, 1.0f);
        l.box("field", FIELD_X, PARTNER_Y, FIELD_W, FIELD_H);
        for (int n = 0; n < 2; n++) {
            l.box("way-" + n, MID + PAD, WAY_Y + n * WAY_ROW, WIDTH - MID - 2 * PAD, CHECK + 1);
        }
        l.box("peek", MID + PAD, PEEK_Y, WIDTH - MID - 2 * PAD, PEEK_H);
        l.text("status", PAD + 8, HEIGHT - STATUS_H + 6, STATUS_CHARS, 1.0f);
        return l;
    }

    /** A dialog: the mark, its words, and its two buttons. */
    public static GuiLayout dialogLayout() {
        final GuiLayout l = new GuiLayout(DIALOG_W, DIALOG_H);
        l.box("mark", DIALOG_PAD, DIALOG_PAD, MARK, MARK);
        l.text("headline", DIALOG_TEXT_X, DIALOG_PAD, 26, BIG);
        for (int line = 0; line < 4; line++) {
            l.text("body-" + line, DIALOG_TEXT_X, DIALOG_PAD + 16 + line * LINE, 38, 1.0f);
        }
        for (int n = 0; n < 2; n++) {
            l.box("button-" + n, DIALOG_W - DIALOG_PAD - DIALOG_BUTTON_W - n * (DIALOG_BUTTON_W + 6),
                    DIALOG_BUTTON_Y, DIALOG_BUTTON_W, DIALOG_BUTTON_H);
        }
        return l;
    }

    /** The licence dialog: the file, its button, the licence's rows, and Close. */
    public static GuiLayout licenceLayout() {
        final GuiLayout l = new GuiLayout(DIALOG_W, LICENCE_H);
        l.text("label", DIALOG_PAD, DIALOG_PAD + 2, 14, 1.0f);
        l.box("field", DIALOG_PAD, LICENCE_FIELD_Y, DIALOG_W - 2 * DIALOG_PAD - 62, FIELD_H);
        l.box("browse", DIALOG_W - DIALOG_PAD - 58, LICENCE_FIELD_Y, 58, FIELD_H);
        l.text("hint", DIALOG_PAD, LICENCE_FIELD_Y + FIELD_H + 4, 44, 1.0f);
        l.box("rows", DIALOG_PAD, LICENCE_BOX_Y - 2, DIALOG_W - 2 * DIALOG_PAD, LICENCE_ROWS * LICENCE_ROW + 4);
        l.box("close", DIALOG_W - DIALOG_PAD - DIALOG_BUTTON_W, LICENCE_H - DIALOG_PAD - DIALOG_BUTTON_H + 2,
                DIALOG_BUTTON_W, DIALOG_BUTTON_H - 2);
        return l;
    }

    /** The File transfer window. */
    public static GuiLayout filesLayout() {
        final GuiLayout l = new GuiLayout(FILES_W, FILES_H);
        for (final int x : new int[] {FILES_PAD, remoteX()}) {
            l.text("head-" + x, x, FILES_HEAD_Y, 16, 1.0f);
            l.box("path-" + x, x, FILES_PATH_Y, paneW(), FIELD_H);
            l.box("list-" + x, x, FILES_LIST_Y, paneW(), listH(FILES_H));
        }
        final int bx = (FILES_W - FILES_BUTTON_W) / 2;
        for (int n = 0; n < 2; n++) {
            l.box("transfer-" + n, bx, transferButtonY(n), FILES_BUTTON_W, FILES_BUTTON_H);
        }
        l.box("log", FILES_PAD, logY(FILES_H), FILES_W - 2 * FILES_PAD, FILES_LOG_H);
        return l;
    }
}
