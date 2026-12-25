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
 * Where CachyOS Hello's parts stand in its window, counted from the top of its content: the mark and the welcome, its
 * six doors in two columns, whether it comes up at every start, and where its packages come from. The machine opens it
 * by itself at the first start and a player opens it again from the desktop, and both give it the room it says here.
 */
public final class CachyHelloLayout {

    public static final int PAD = 10;
    public static final int MARK = 24;
    /** Where the words beside the mark start, across and down. */
    public static final int WORDS_X = PAD + 32;
    public static final int WELCOME_Y = PAD + 2;
    public static final int RUNS_Y = PAD + 15;
    public static final int DOORS = 6;
    public static final int DOORS_Y = PAD + 36;
    public static final int DOOR_H = 15;
    public static final int DOOR_GAP = 5;
    /** The box that says whether it comes up at every start, and the words beside it. */
    public static final int START_Y = DOORS_Y + 3 * DOOR_H + 2 * DOOR_GAP + 8;
    public static final int START_BOX = 7;
    public static final int START_WORDS_X = PAD + 11;
    /** Where its packages come from, on two lines at the most. */
    public static final int NOTE_Y = START_Y + START_BOX + 6;
    public static final int NOTE_LINES = 2;
    public static final int NOTE_ROW = 8;
    /** What its content takes, down to the space under its last line. */
    public static final int CONTENT_H = NOTE_Y + NOTE_LINES * NOTE_ROW + PAD - 2;
    /** Its window's size, frame and title included; it never gets smaller, so nothing stands on anything else. */
    public static final int WIDTH = 250;
    public static final int HEIGHT = CONTENT_H + 22;

    private static final int COLUMNS = 2;
    /* What the frame takes across; down, the title bar takes the rest of the window's 22. */
    private static final int FRAME_W = 8;
    private static final float SMALL_TEXT = 0.75F;

    private CachyHelloLayout() {
    }

    /** How wide a door is in a content {@code width} wide. */
    public static int doorW(final int width) {
        return (width - (COLUMNS + 1) * PAD) / COLUMNS;
    }

    /** Where door {@code index} starts across, in a content {@code width} wide. */
    public static int doorX(final int index, final int width) {
        return PAD + index % COLUMNS * (doorW(width) + PAD);
    }

    /** Where door {@code index} starts down. */
    public static int doorY(final int index) {
        return DOORS_Y + index / COLUMNS * (DOOR_H + DOOR_GAP);
    }

    /** How much lower the box and the packages' lines stand in a content taller than it needs: at its foot. */
    public static int sunk(final int height) {
        return Math.max(0, height - CONTENT_H);
    }

    /** Everything it holds, at the size its window opens with. */
    public static GuiLayout layout() {
        final int width = WIDTH - FRAME_W;
        final GuiLayout layout = new GuiLayout(width, CONTENT_H);
        layout.box("mark", PAD, PAD, MARK, MARK);
        layout.text("welcome", WORDS_X, WELCOME_Y, 18, 1.0F);
        layout.text("runs", WORDS_X, RUNS_Y, 32, SMALL_TEXT);
        for (int i = 0; i < DOORS; i++) {
            layout.box("door " + i, doorX(i, width), doorY(i), doorW(width), DOOR_H);
        }
        layout.box("startBox", PAD, START_Y, width - 2 * PAD, START_BOX);
        layout.box("packages", PAD, NOTE_Y, width - 2 * PAD, NOTE_LINES * NOTE_ROW);
        return layout;
    }
}
