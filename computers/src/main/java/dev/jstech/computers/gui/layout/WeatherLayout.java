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
 * Where the Weather program puts things in its window: a card for each of the next days (its number, its sky's
 * picture, what the sky does, how sure), the table of how far it sees on each computer, and the notes under it. The
 * places come from the window as drawn at one and a half screen pixels a desktop pixel, written as those screen pixels
 * ({@link #x}, {@link #y}, {@link #len}). Pure: the program draws from these and the layout test checks them.
 */
public final class WeatherLayout {

    /** The window's content size it is drawn for, and opens at, inside its frame. */
    public static final int WIDTH = 502;
    public static final int HEIGHT = 294;
    public static final int STATUS_H = 13;
    public static final int TITLE_X = x(114);
    public static final int TITLE_Y = y(108);
    public static final int DAYS = 5;
    public static final int CARD_TOP = y(134);
    public static final int CARD_W = len(142);
    public static final int CARD_H = len(166);
    public static final int CARD_TEXT_X = len(10);
    public static final int DAY_Y = len(8);
    public static final int DESC_Y = len(96);
    public static final int DESC_PITCH = len(16);
    public static final int SURE_Y = len(132);
    public static final int BAR_Y = len(150);
    public static final int BAR_W = len(122);
    public static final int BAR_H = len(8);
    /** The sky's picture: each of its pixels two desktop pixels, placed in the card as the drawing has it. */
    public static final int ICON_PIXEL = 2;
    public static final int[] SUN = {len(46), len(30)};
    public static final int[] CLOUD = {len(44), len(30)};
    public static final int[] DROPS = {len(50), len(50)};
    public static final int[] BOLT = {len(54), len(46)};
    public static final int REACH_Y = y(318);
    public static final int REACH_LABEL_X = x(130);
    public static final int REACH_VALUE_X = x(420);
    public static final int REACH_ROWS = 4;
    public static final int NOTE_Y = y(430);
    public static final int NOTE_PITCH = len(18);
    /** The Today and Settings tabs' rows. */
    public static final int ROW_PITCH = len(20);
    public static final int TABLE_Y = y(140);
    public static final int[] TODAY_COLUMNS = {x(114), x(240), x(366), x(520)};
    public static final int FIELD_X = x(330);
    public static final int FIELD_W = len(260);
    public static final int FIELD_H = 15;
    public static final int BUTTON_W = len(130);

    private WeatherLayout() {
    }

    /** A screen x of the drawing as a desktop x in the window's content, which starts in from the frame. */
    public static int x(final int screen) {
        return Math.round((screen - 103) / 1.5f);
    }

    /** A screen y of the drawing as a desktop y in the window's content. */
    public static int y(final int screen) {
        return Math.round((screen - 74) / 1.5f);
    }

    /** A length in screen pixels of the drawing as desktop pixels. */
    public static int len(final int screen) {
        return Math.round(screen / 1.5f);
    }

    /** Card {@code index}'s left edge. */
    public static int cardX(final int index) {
        return x(114 + index * 148);
    }

    /** Row {@code index} of the how-far table. */
    public static int reachRow(final int index) {
        return y(342 + index * 20);
    }

    /** Row {@code index} of the Today and Settings tabs, under their heading. */
    public static int row(final int index) {
        return TABLE_Y + index * ROW_PITCH;
    }

    /** The Forecast tab at its own size: every card, the how-far table, the notes and the status bar. */
    public static GuiLayout forecast(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        for (int i = 0; i < DAYS; i++) {
            l.box("card_" + i, cardX(i), CARD_TOP, CARD_W, CARD_H);
        }
        l.textBox("reach", TITLE_X, REACH_Y, width - 2 * TITLE_X, reachRow(REACH_ROWS) - REACH_Y);
        l.textBox("notes", TITLE_X, NOTE_Y, width - 2 * TITLE_X, 2 * NOTE_PITCH);
        l.box("status", 0, height - STATUS_H, width, STATUS_H);
        return l;
    }
}
