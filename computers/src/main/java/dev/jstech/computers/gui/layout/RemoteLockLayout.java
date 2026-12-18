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
 * Where Frames' lock screen puts things while a remote session holds the computer (computers/docs/design/programs.md):
 * the big clock and the day at the bottom left, and on the right a dark box saying the computer is in use remotely,
 * by whom, from where and since when, with Sign in under it. Positions are from the desktop's own edges, which the
 * lock covers whole.
 */
public final class RemoteLockLayout {

    /** The smallest desktop the lock is laid out for: the narrowest glass a Frames desktop comes up on. */
    public static final int MIN_WIDTH = 320;
    public static final int MIN_HEIGHT = 200;
    public static final int BOX_W = 210;
    public static final int BOX_H = 80;
    public static final int BOX_RIGHT = 12;
    public static final int BOX_TOP_PERCENT = 22;
    public static final int PAD = 8;
    public static final int LINE = 10;
    public static final int WHO_Y = PAD + LINE + 4;
    public static final int WHERE_Y = WHO_Y + LINE;
    public static final int NOTE_Y = WHERE_Y + LINE + 2;
    public static final int BUTTON_W = 60;
    public static final int BUTTON_H = 12;
    public static final int BUTTON_Y = BOX_H - PAD - BUTTON_H;
    public static final int CLOCK_X = 16;
    public static final int CLOCK_SCALE = 3;
    public static final int CLOCK_FROM_BOTTOM = 56;
    public static final int DAY_FROM_BOTTOM = 24;
    /** The most characters a line of the box holds; longer ones are cut. */
    public static final int LINE_CHARS = 32;
    private static final int CLOCK_CHARS = 5;
    private static final int DAY_CHARS = 8;

    private RemoteLockLayout() {
    }

    /** Where the box's left edge falls on a desktop {@code width} wide. */
    public static int boxX(final int width) {
        return width - BOX_RIGHT - BOX_W;
    }

    /** Where the box's top edge falls on a desktop {@code height} high. */
    public static int boxY(final int height) {
        return height * BOX_TOP_PERCENT / 100;
    }

    /** Every piece of the lock on a desktop of that size. */
    public static GuiLayout layout(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        final int bx = boxX(width);
        final int by = boxY(height);
        l.text("headline", bx + PAD, by + PAD, LINE_CHARS, 1.0f);
        l.text("who", bx + PAD, by + WHO_Y, LINE_CHARS, 1.0f);
        l.text("where", bx + PAD, by + WHERE_Y, LINE_CHARS, 1.0f);
        l.text("note", bx + PAD, by + NOTE_Y, LINE_CHARS, 1.0f);
        l.box("sign-in", bx + PAD, by + BUTTON_Y, BUTTON_W, BUTTON_H);
        l.box("clock", CLOCK_X, height - CLOCK_FROM_BOTTOM, CLOCK_CHARS * 6 * CLOCK_SCALE, 9 * CLOCK_SCALE);
        l.text("day", CLOCK_X, height - DAY_FROM_BOTTOM, DAY_CHARS, 1.0f);
        return l;
    }
}
