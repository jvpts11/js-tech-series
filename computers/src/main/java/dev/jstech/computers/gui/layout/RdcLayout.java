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
 * The geometry of Remote Desktop Connection, in desktop units from its content's top left: the blue band with its
 * name, the computer's field and the list of computers to pick (the last connected to first), who connects, the note
 * on what may be typed, and the buttons at the foot. Show Options puts its tabs where the band was: General is that
 * same page, Display the choice of a window, Local Resources what of this computer the session reaches with what the
 * line gives under it, Experience that alone. The dialog that says why a connection did not start has its own. The
 * window and its test both read it.
 */
public final class RdcLayout {

    public static final int WIDTH = 336;
    public static final int HEIGHT = 234;
    public static final int PAD = 8;
    public static final int BAND_H = 30;
    public static final int ICON = 14;
    public static final int ICON_X = PAD + 2;
    public static final int ICON_Y = (BAND_H - ICON) / 2;
    public static final int TITLE_X = ICON_X + ICON + 8;
    public static final int LABEL_X = PAD;
    public static final int FIELD_X = PAD + 62;
    public static final int FIELD_W = WIDTH - FIELD_X - PAD;
    public static final int FIELD_H = 13;
    public static final int COMPUTER_Y = BAND_H + 8;
    public static final int LIST_Y = COMPUTER_Y + FIELD_H + 3;
    public static final int ROW = 20;
    public static final int ROWS = 5;
    public static final int NOTE_LINE = 10;
    public static final int NOTE_LINES = 3;
    public static final int BUTTON_H = 14;
    public static final int OPTIONS_W = 74;
    public static final int BUTTON_W = 58;
    public static final int BUTTON_GAP = 6;
    /** Show Options' tabs, in the band's place: General, Display, Local Resources, Experience, Advanced. */
    public static final int TABS = 5;
    public static final int TABS_Y = 9;
    public static final int TAB_H = 12;
    /** Where a tab's page starts, under the tabs. */
    public static final int PAGE_Y = TABS_Y + TAB_H + 6;
    public static final int CHECK_H = 10;
    public static final int CHECK_ROW = 11;
    public static final int CHECKS = 4;
    public static final int SECTION_H = 12;
    /** A line of Experience: the kind of line between, and under it what picture it gives. */
    public static final int LINE_ROW = 20;
    public static final int LINE_SECOND = 9;
    public static final int SPEEDS = 4;
    public static final int SPEED_LABEL_W = 40;
    /** Local Resources' Experience, under its four boxes. */
    public static final int RESOURCES_EXPERIENCE_Y = PAGE_Y + SECTION_H + CHECKS * CHECK_ROW + 5;
    /** The dialog that says why a connection did not start: a red mark, a headline, the reason, and OK. */
    public static final int DIALOG_W = 236;
    public static final int DIALOG_H = 92;
    public static final int MARK = 14;
    public static final int MARK_X = 10;
    public static final int MARK_Y = 12;
    public static final int DIALOG_TEXT_X = MARK_X + MARK + 10;
    public static final int HEAD_Y = 12;
    public static final int BODY_Y = 26;
    public static final int BODY_LINE = 10;
    public static final int BODY_LINES = 4;
    public static final int OK_Y = DIALOG_H - PAD - BUTTON_H;
    public static final int OK_X = DIALOG_W - PAD - BUTTON_W;
    private static final int DIALOG_CHARS = 32;
    private static final int LABEL_CHARS = 10;
    private static final int TITLE_CHARS = 20;
    private static final int NOTE_CHARS = 52;
    private static final int ROW_CHARS = 40;
    /* The tabs' words, in characters, with the room either side of them. */
    private static final int[] TAB_CHARS = {7, 7, 15, 10, 8};
    private static final int TAB_ROOM = 6;
    private static final int CHAR_W = 6;
    private static final int LINE_CHARS = 52;

    private RdcLayout() {
    }

    /** Where the {@code n}th button from the right (0 Help, 1 Connect) starts. */
    public static int buttonX(final int n) {
        return WIDTH - PAD - BUTTON_W - n * (BUTTON_W + BUTTON_GAP);
    }

    /** Where the buttons stand in a window whose content is {@code height} tall: always at its foot. */
    public static int buttonY(final int height) {
        return height - PAD - BUTTON_H;
    }

    /**
     * How many computers the list shows in a window whose content is {@code height} tall: the list gives up rows where
     * the glass is short, so the note under it ends above the buttons, and takes more where there is room.
     */
    public static int rows(final int height) {
        return Math.max(1, ROWS + Math.floorDiv(height - HEIGHT, ROW));
    }

    public static int listH(final int height) {
        return rows(height) * ROW + 2;
    }

    /** Where who connects stands, under the list. */
    public static int userY(final int height) {
        return LIST_Y + listH(height) + 6;
    }

    /** Where the note stands, under who connects. */
    public static int noteY(final int height) {
        return userY(height) + FIELD_H + 5;
    }

    /** How wide the {@code n}th tab is. */
    public static int tabW(final int n) {
        return TAB_CHARS[n] * CHAR_W + TAB_ROOM;
    }

    /** Where the {@code n}th tab starts. */
    public static int tabX(final int n) {
        int x = PAD;
        for (int i = 0; i < n; i++) {
            x += tabW(i);
        }
        return x;
    }

    /** Where Experience's speed row falls, its section starting at {@code base}. */
    public static int speedY(final int base) {
        return base + SECTION_H;
    }

    /** Where Experience's {@code n}th line falls, its section starting at {@code base}. */
    public static int lineY(final int base, final int n) {
        return speedY(base) + FIELD_H + 4 + n * LINE_ROW;
    }

    /** Where Experience's last line, what the line to the computer gives now, falls. */
    public static int statusY(final int base) {
        return lineY(base, SPEEDS) + 3;
    }

    /** Every piece of the dialog, the longest words in each place. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("icon", ICON_X, ICON_Y, ICON, ICON);
        l.text("title", TITLE_X, ICON_Y, TITLE_CHARS, 1.0f);
        picker(l);
        return l;
    }

    /** The dialog that says why a connection did not start, from its own top left. */
    public static GuiLayout dialogLayout() {
        final GuiLayout l = new GuiLayout(DIALOG_W, DIALOG_H);
        l.box("mark", MARK_X, MARK_Y, MARK, MARK);
        l.text("headline", DIALOG_TEXT_X, HEAD_Y, DIALOG_CHARS, 1.0f);
        for (int line = 0; line < BODY_LINES; line++) {
            l.text("body-" + line, DIALOG_TEXT_X, BODY_Y + line * BODY_LINE, DIALOG_CHARS, 1.0f);
        }
        l.box("ok", OK_X, OK_Y, BUTTON_W, BUTTON_H);
        return l;
    }

    /** The dialog with Show Options open on the {@code tab}th tab. */
    public static GuiLayout optionsLayout(final int tab) {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        for (int n = 0; n < TABS; n++) {
            l.box("tab-" + n, tabX(n), TABS_Y, tabW(n), TAB_H);
        }
        switch (tab) {
            case 0 -> picker(l);
            case 1 -> {
                l.text("display", LABEL_X, PAGE_Y, LINE_CHARS, 1.0f);
                l.box("windowed", LABEL_X, PAGE_Y + SECTION_H, WIDTH - 2 * PAD, CHECK_H);
                buttons(l);
            }
            case 2 -> {
                l.text("resources", LABEL_X, PAGE_Y, LINE_CHARS, 1.0f);
                for (int n = 0; n < CHECKS; n++) {
                    l.box("check-" + n, LABEL_X, PAGE_Y + SECTION_H + n * CHECK_ROW, WIDTH - 2 * PAD, CHECK_H);
                }
                experience(l, RESOURCES_EXPERIENCE_Y);
                buttons(l);
            }
            default -> {
                experience(l, PAGE_Y);
                buttons(l);
            }
        }
        return l;
    }

    /* The computer, the list to pick from, who connects, the note and the buttons. */
    private static void picker(final GuiLayout l) {
        l.text("computer", LABEL_X, COMPUTER_Y + 3, LABEL_CHARS, 1.0f);
        l.box("field", FIELD_X, COMPUTER_Y, FIELD_W, FIELD_H);
        l.box("list", FIELD_X, LIST_Y, FIELD_W, listH(HEIGHT));
        for (int row = 0; row < ROWS; row++) {
            l.text("row-" + row, FIELD_X + 4, LIST_Y + 2 + row * ROW, ROW_CHARS, 1.0f);
        }
        l.text("user", LABEL_X, userY(HEIGHT) + 3, LABEL_CHARS, 1.0f);
        l.box("user-field", FIELD_X, userY(HEIGHT), FIELD_W, FIELD_H);
        for (int line = 0; line < NOTE_LINES; line++) {
            l.text("note-" + line, LABEL_X, noteY(HEIGHT) + line * NOTE_LINE, NOTE_CHARS, 1.0f);
        }
        buttons(l);
    }

    /* Experience: its title, the speed, a line for each kind of line between, and what the line gives now. */
    private static void experience(final GuiLayout l, final int base) {
        l.text("experience", LABEL_X, base, LINE_CHARS, 1.0f);
        l.text("speed-label", LABEL_X, speedY(base) + 3, 6, 1.0f);
        l.box("speed", LABEL_X + SPEED_LABEL_W, speedY(base), WIDTH - 2 * PAD - SPEED_LABEL_W, FIELD_H);
        for (int n = 0; n < SPEEDS; n++) {
            l.text("line-" + n, LABEL_X + 11, lineY(base, n), LINE_CHARS - 2, 1.0f);
            l.text("picture-" + n, LABEL_X + 11, lineY(base, n) + LINE_SECOND, LINE_CHARS - 2, 1.0f);
        }
        l.text("status", LABEL_X, statusY(base), LINE_CHARS, 1.0f);
    }

    private static void buttons(final GuiLayout l) {
        l.box("options", PAD, buttonY(HEIGHT), OPTIONS_W, BUTTON_H);
        for (int n = 0; n < 2; n++) {
            l.box("button-" + n, buttonX(n), buttonY(HEIGHT), BUTTON_W, BUTTON_H);
        }
    }
}
