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
 * The geometry of Linux Mint's Software Sources, in desktop units from its content's top left: the list of its pages
 * down the left, and on the Official Repositories page the Main and Base mirrors each with its field, the mirrors to
 * choose from (network, how complete, how far), the optional components and Update the cache at the foot. The window
 * and its test both read it.
 */
public final class SoftwareSourcesLayout {

    public static final int WIDTH = 480;
    public static final int HEIGHT = 234;
    public static final int SIDE_W = 132;
    public static final int PAGE_ROW = 16;
    public static final int PAGES = 5;
    public static final int PAGE_Y = 8;
    public static final int RIGHT_X = SIDE_W + 10;
    public static final int RIGHT_W = WIDTH - RIGHT_X - 8;
    public static final int TITLE_Y = 8;
    public static final int LINE_Y = 26;
    public static final int LINE = 18;
    public static final int FIELD_X = RIGHT_X + 72;
    public static final int FIELD_W = WIDTH - FIELD_X - 8;
    public static final int FIELD_H = 13;
    public static final int NOTE_Y = LINE_Y + 2 * LINE + 4;
    public static final int CHOICES_Y = NOTE_Y + 14;
    public static final int CHOICE = 14;
    public static final int CHOICES = 6;
    public static final int WHERE_X = RIGHT_X + 150;
    public static final int PERCENT_X = RIGHT_X + 250;
    public static final int PING_X = RIGHT_X + 290;
    public static final int OPTIONAL_Y = CHOICES_Y + CHOICES * CHOICE + 6;
    public static final int CHECK_Y = OPTIONAL_Y + 14;
    public static final int CHECK = 14;
    public static final int BOX = 9;
    public static final int BUTTON_W = 104;
    public static final int BUTTON_H = 14;
    public static final int BUTTON_X = WIDTH - 8 - BUTTON_W;
    private static final int PAGE_CHARS = 21;
    private static final int LABEL_CHARS = 11;
    private static final int NOTE_CHARS = 54;
    private static final int CHOICE_CHARS = 24;
    private static final int CHECK_CHARS = 30;

    private SoftwareSourcesLayout() {
    }

    /** Where Update the cache stands in a window whose content is {@code height} tall: always at its foot. */
    public static int buttonY(final int height) {
        return height - 8 - BUTTON_H;
    }

    /** Every piece of the Official Repositories page, the longest words in each place. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        for (int page = 0; page < PAGES; page++) {
            l.text("page-" + page, 8, PAGE_Y + page * PAGE_ROW, PAGE_CHARS, 1.0f);
        }
        for (int line = 0; line < 2; line++) {
            l.text("label-" + line, RIGHT_X, LINE_Y + line * LINE + 3, LABEL_CHARS, 1.0f);
            l.box("field-" + line, FIELD_X, LINE_Y + line * LINE, FIELD_W, FIELD_H);
        }
        l.text("note", RIGHT_X, NOTE_Y, NOTE_CHARS, 1.0f);
        for (int row = 0; row < CHOICES; row++) {
            l.text("choice-" + row, RIGHT_X + 4, CHOICES_Y + row * CHOICE, CHOICE_CHARS, 1.0f);
        }
        for (int check = 0; check < 2; check++) {
            l.box("box-" + check, RIGHT_X, CHECK_Y + check * CHECK, BOX, BOX);
            l.text("check-" + check, RIGHT_X + BOX + 5, CHECK_Y + check * CHECK + 1, CHECK_CHARS, 1.0f);
        }
        l.box("update", BUTTON_X, buttonY(HEIGHT), BUTTON_W, BUTTON_H);
        return l;
    }
}
