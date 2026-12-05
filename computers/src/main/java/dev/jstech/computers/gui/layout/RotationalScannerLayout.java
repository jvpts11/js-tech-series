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
 * Where everything of a Rotational Scanner's screen stands on its steel face, as the approved design places it: the
 * scope on the left with the kinetic network drawn on it; on the right its name plate and how many blocks it reads,
 * the LCD of the block picked, the buttons stepping through them, the network's stress meter and its lamps. Pure, so
 * the screen draws from it and a test holds it to account.
 */
public final class RotationalScannerLayout {

    /** The window, and its face inside it, with the seam between its two plates. */
    public static final int WIDTH = 244;
    public static final int HEIGHT = 168;
    public static final int FACE_X = 7;
    public static final int FACE_Y = 17;
    public static final int FACE_W = WIDTH - 2 * FACE_X;
    public static final int FACE_H = HEIGHT - FACE_Y - FACE_X;
    public static final int TITLE_X = 8;
    public static final int TITLE_Y = 6;

    /** The scope: its middle and radius, and how far from its rim the blocks drawn on it keep. */
    public static final int SCOPE_X = FACE_X + 56;
    public static final int SCOPE_Y = FACE_Y + 66;
    public static final int SCOPE_R = 50;
    public static final int SCOPE_ROOM = SCOPE_R - 12;

    /** The name plate, the most it widens to, and the count of blocks after it. */
    public static final int PLATE_X = FACE_X + 120;
    public static final int PLATE_Y = FACE_Y + 6;
    public static final int PLATE_MOST = 60;
    public static final int PLATE_H = 12;
    public static final int COUNT_GAP = 6;
    public static final int COUNT_Y = FACE_Y + 9;

    /** The LCD of the block picked: three lines. */
    public static final int LCD_X = FACE_X + 122;
    public static final int LCD_Y = FACE_Y + 26;
    public static final int LCD_W = 96;
    public static final int LCD_H = 30;

    /** The buttons stepping through the blocks, and the words between them. */
    public static final int PREV_X = FACE_X + 120;
    public static final int NEXT_X = FACE_X + 206;
    public static final int PICK_Y = FACE_Y + 64;
    public static final int BUTTON_W = 16;
    public static final int BUTTON_H = 12;
    public static final int PICK_LABEL_X = FACE_X + 170;
    public static final int PICK_LABEL_Y = FACE_Y + 67;

    /** The network's stress: its word, the meter across, and the numbers under it. */
    public static final int STRESS_LABEL_X = FACE_X + 122;
    public static final int STRESS_LABEL_Y = FACE_Y + 84;
    public static final int BAR_X = FACE_X + 124;
    public static final int BAR_Y = FACE_Y + 94;
    public static final int BAR_W = 92;
    public static final int TOTAL_X = FACE_X + 170;
    public static final int TOTAL_Y = FACE_Y + 116;

    /** The lamps, SCAN and OVER, their words under them. */
    public static final int[] LAMP_X = {FACE_X + 130, FACE_X + 160};
    public static final int LAMP_Y = FACE_Y + 124;
    public static final int LAMP = 7;

    /* The small letters' scale on the face. */
    private static final float SMALL = 0.75F;

    private RotationalScannerLayout() {
    }

    /** Whether ({@code x}, {@code y}) in the screen's space is on the button at {@code buttonX}. */
    public static boolean onButton(final int buttonX, final int x, final int y) {
        return x >= buttonX && x < buttonX + BUTTON_W && y >= PICK_Y && y < PICK_Y + BUTTON_H;
    }

    /** Whether ({@code x}, {@code y}) is on the scope's glass. */
    public static boolean onScope(final int x, final int y) {
        return Math.hypot(x - SCOPE_X, y - SCOPE_Y) < SCOPE_R - 3;
    }

    /** The screen as a layout, every part at its largest and the longest of its words, for a test to check. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("scope", SCOPE_X - SCOPE_R - 1, SCOPE_Y - SCOPE_R - 1, 2 * SCOPE_R + 3, 2 * SCOPE_R + 3);
        l.box("plate", PLATE_X, PLATE_Y, PLATE_MOST, PLATE_H);
        l.text("count", PLATE_X + PLATE_MOST + COUNT_GAP, COUNT_Y, 9, SMALL);
        l.box("lcd", LCD_X - 3, LCD_Y - 3, LCD_W + 6, LCD_H + 6);
        l.box("prev", PREV_X, PICK_Y, BUTTON_W + 1, BUTTON_H + 1);
        l.box("next", NEXT_X, PICK_Y, BUTTON_W + 1, BUTTON_H + 1);
        l.text("pick", PICK_LABEL_X - 24, PICK_LABEL_Y, 13, SMALL);
        l.text("stressWord", STRESS_LABEL_X, STRESS_LABEL_Y, 14, SMALL);
        l.box("bar", BAR_X - 4, BAR_Y - 4, BAR_W + 9, 23);
        l.text("total", TOTAL_X - 38, TOTAL_Y, 22, SMALL);
        for (int i = 0; i < LAMP_X.length; i++) {
            l.box("lamp" + i, LAMP_X[i] - 1, LAMP_Y - 1, LAMP + 2, LAMP + 2);
            l.text("lampWord" + i, LAMP_X[i] + 3 - 12, LAMP_Y + 10, 5, SMALL);
        }
        return l;
    }
}
