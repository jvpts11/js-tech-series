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
 * System Properties' Remote tab (computers/docs/design/programs.md), from the page's top left: Remote Desktop with its
 * Allow box, what it is by itself on each kind of computer, who may connect in two rows, Screen sharing with its box,
 * who is on the computer now, and OK and Cancel at the bottom right.
 */
public final class RemoteTabLayout {

    /** The page the tab is laid out for at least: Frames XP's System Properties at its own size. */
    public static final int MIN_WIDTH = 226;
    public static final int MIN_HEIGHT = 176;
    public static final int LINE = 9;
    public static final int CHECK = 10;
    public static final int ALLOW_Y = 12;
    public static final int HINT_Y = 24;
    public static final int HINT_LINES = 2;
    public static final int WHO_Y = HINT_Y + HINT_LINES * LINE + 3;
    public static final int ROW_Y = WHO_Y + 11;
    public static final int ROW_H = 20;
    public static final int ONLY_Y = ROW_Y + ROW_H + 2;
    public static final int ONLY_H = 27;
    public static final int FIELD_X = 4;
    public static final int FIELD_H = 13;
    public static final int VNC_TITLE_Y = ONLY_Y + ONLY_H + 5;
    public static final int VNC_Y = VNC_TITLE_Y + 12;
    public static final int NOW_Y = VNC_Y + CHECK + 4;
    public static final int BUTTON_W = 46;
    public static final int BUTTON_H = 12;
    public static final int BUTTON_GAP = 4;
    private static final int TITLE_CHARS = 22;
    private static final int LINE_CHARS = 36;

    private RemoteTabLayout() {
    }

    /** Where OK ({@code 1}) and Cancel ({@code 0}) start, on a page {@code width} wide. */
    public static int buttonX(final int width, final int n) {
        return width - BUTTON_W - n * (BUTTON_W + BUTTON_GAP);
    }

    /** Where the buttons' row starts, on a page {@code height} high. */
    public static int buttonY(final int height) {
        return height - BUTTON_H;
    }

    /** Every piece of the tab on a page of that size. */
    public static GuiLayout layout(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        l.text("remote-title", 0, 0, TITLE_CHARS, 1.0f);
        l.box("allow", 0, ALLOW_Y, width, CHECK);
        for (int line = 0; line < HINT_LINES; line++) {
            l.text("hint-" + line, 14, HINT_Y + line * LINE, LINE_CHARS - 2, 1.0f);
        }
        l.text("who", 0, WHO_Y, TITLE_CHARS, 1.0f);
        l.box("anyone", 0, ROW_Y, width, ROW_H);
        l.box("only", 0, ONLY_Y, width, ONLY_H);
        l.text("vnc-title", 0, VNC_TITLE_Y, TITLE_CHARS, 1.0f);
        l.box("vnc", 0, VNC_Y, width, CHECK);
        l.text("now", 0, NOW_Y, LINE_CHARS, 1.0f);
        for (int n = 0; n < 2; n++) {
            l.box("button-" + n, buttonX(width, n), buttonY(height), BUTTON_W, BUTTON_H);
        }
        return l;
    }
}
