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
 * Pure layout of the About page of ChromoOS's Settings: the system's mark and name, the card that says how it is, and
 * under them either its three rows or the question Powerwash asks. Places are from the page's own top left corner.
 */
public final class ChromoAboutLayout {

    /** The mark, with the name and the version at its right. */
    public static final int MARK_Y = 13;
    public static final int NAME_X = 20;
    public static final int VERSION_Y = 23;

    /** The card, its first line, and the two rows its words may take under it. */
    public static final int CARD_Y = 33;
    public static final int CARD_H = 30;
    public static final int CARD_PAD = 5;
    public static final int CARD_WORDS_Y = 11;

    /** A row: its name along the page, and under it its words, three rows at most, beside what is at its right. */
    public static final int ROWS_Y = 69;
    public static final int ROW_H = 34;
    public static final int WORDS_Y = 9;
    public static final int BUTTON_W = 46;
    public static final int BUTTON_H = 13;

    /** The question in the rows' place: its words, five rows at most, and the two answers. */
    public static final int ASK_WORDS_Y = 11;
    public static final int ANSWERS_Y = 56;
    public static final int ANSWER_W = 60;

    /** How many rows there are. */
    public static final int ROWS = 3;

    /** The narrowest the page is drawn at, as wide as the smallest Settings window leaves it, and its height. */
    public static final int LEAST_W = 135;
    public static final int H = ROWS_Y + ROWS * ROW_H;

    private static final int LINE = 8;

    private ChromoAboutLayout() {
    }

    /** The page with its rows, for a page {@code w} wide. */
    public static GuiLayout rows(final int w) {
        final GuiLayout l = head(w);
        for (int i = 0; i < ROWS; i++) {
            final int y = ROWS_Y + i * ROW_H;
            l.box("name " + i, 0, y, w, LINE);
            l.box("words " + i, 0, y + WORDS_Y, w - BUTTON_W - 6, LINE * 3);
            l.box("button " + i, w - BUTTON_W, y + WORDS_Y, BUTTON_W, BUTTON_H);
        }
        return l;
    }

    /** The page while it asks whether to go ahead with Powerwash, for a page {@code w} wide. */
    public static GuiLayout question(final int w) {
        final GuiLayout l = head(w);
        l.box("title", 0, ROWS_Y, w, LINE);
        l.box("words", 0, ROWS_Y + ASK_WORDS_Y, w, LINE * 5);
        l.box("cancel", 0, ROWS_Y + ANSWERS_Y, ANSWER_W, BUTTON_H);
        l.box("agree", w - ANSWER_W, ROWS_Y + ANSWERS_Y, ANSWER_W, BUTTON_H);
        return l;
    }

    private static GuiLayout head(final int w) {
        final GuiLayout l = new GuiLayout(w, H);
        l.box("heading", 0, 0, w, LINE);
        l.box("mark", 0, MARK_Y, 14, 14);
        l.box("name", NAME_X, MARK_Y, w - NAME_X, LINE);
        l.box("version", NAME_X, VERSION_Y, w - NAME_X, LINE);
        l.box("card", 0, CARD_Y, w, CARD_H);
        return l;
    }
}
