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
 * Where everything of a Station Monitor's screen stands on its planked board, as the approved design places it: the
 * departure board across the top, its station's name and the next two trains; the platform with the train standing at
 * it; the shown train's schedule as Create's cards; the HOLD and SEND levers and Edit. Pure, so the screen draws from
 * it and a test holds it to account.
 */
public final class StationMonitorLayout {

    /** The window, and its board inside it. */
    public static final int WIDTH = 252;
    public static final int HEIGHT = 186;
    public static final int FACE_X = 7;
    public static final int FACE_Y = 17;
    public static final int FACE_W = WIDTH - 2 * FACE_X;
    public static final int FACE_H = HEIGHT - FACE_Y - FACE_X;
    public static final int TITLE_X = 8;
    public static final int TITLE_Y = 6;

    /** The departure board: where its flaps start, how many fit a line, and its three lines. */
    public static final int BOARD_X = FACE_X + 8;
    public static final int BOARD_X1 = WIDTH - FACE_X - 8;
    public static final int FLAP = 7;
    public static final int BOARD_CHARS = (BOARD_X1 - BOARD_X) / FLAP;
    public static final int[] BOARD_Y = {FACE_Y + 8, FACE_Y + 21, FACE_Y + 32};
    public static final int FLAP_H = 11;

    /** Where the train stands at the platform. */
    public static final int TRAIN_X = FACE_X + 18;
    public static final int TRAIN_Y = FACE_Y + 62;
    public static final int TRAIN_W = 168;

    /** The schedule's cards. */
    public static final int CARD_X = FACE_X + 12;
    public static final int CARD_Y = FACE_Y + 96;
    public static final int CARD_W = 150;
    public static final int CARD_H = 14;
    public static final int CARD_PITCH = 17;
    public static final int CARDS = 4;

    /** The levers, HOLD then SEND, and Edit under them. */
    public static final int HOLD_X = FACE_X + 178;
    public static final int SEND_X = FACE_X + 206;
    public static final int LEVER_Y = FACE_Y + 98;
    public static final int LEVER_W = 14;
    public static final int LEVER_H = 30;
    public static final int EDIT_X = FACE_X + 176;
    public static final int EDIT_Y = FACE_Y + 140;
    public static final int EDIT_W = 50;
    public static final int EDIT_H = 12;

    /* The small letters' scale on the face. */
    private static final float SMALL = 0.75F;

    private StationMonitorLayout() {
    }

    /** Whether ({@code x}, {@code y}) in the screen's space is on the lever at {@code leverX}. */
    public static boolean onLever(final int leverX, final int x, final int y) {
        return x >= leverX && x < leverX + LEVER_W && y >= LEVER_Y - 2 && y < LEVER_Y + LEVER_H;
    }

    /** Whether ({@code x}, {@code y}) is on Edit. */
    public static boolean onEdit(final int x, final int y) {
        return x >= EDIT_X && x < EDIT_X + EDIT_W && y >= EDIT_Y && y < EDIT_Y + EDIT_H;
    }

    /** The screen as a layout, every part at its largest and the longest of its words, for a test to check. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        for (int i = 0; i < BOARD_Y.length; i++) {
            l.box("board" + i, BOARD_X, BOARD_Y[i], BOARD_CHARS * FLAP - 1, FLAP_H);
        }
        l.box("train", TRAIN_X, TRAIN_Y - 6, TRAIN_W, 24);
        for (int i = 0; i < CARDS; i++) {
            l.box("card" + i, CARD_X - 5, CARD_Y + i * CARD_PITCH, CARD_W + 6, CARD_H + 1);
        }
        l.box("hold", HOLD_X, LEVER_Y - 2, LEVER_W, LEVER_H - 1);
        l.box("send", SEND_X, LEVER_Y - 2, LEVER_W, LEVER_H - 1);
        l.text("holdWord", HOLD_X + 7 - 10, LEVER_Y + 30, 4, SMALL);
        l.text("sendWord", SEND_X + 7 - 10, LEVER_Y + 30, 4, SMALL);
        l.box("edit", EDIT_X, EDIT_Y, EDIT_W + 1, EDIT_H + 1);
        return l;
    }
}
