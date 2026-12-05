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
 * Where everything of a Rotational Interface's screen stands on its steel face, as the approved design places it: its
 * name plate and its computer, the lamps of its state, the tachometer with the speed on an LCD under it, the gearbox
 * with the shaft out of it, the stress meter, and the controls along the foot: the DRIVE/READ rocker, the speed's knob
 * and the capacity's thumbwheels. Pure, so the screen draws from it and a test holds it to account.
 */
public final class RotationalInterfaceLayout {

    /** The window, and its face inside it. */
    public static final int WIDTH = 236;
    public static final int HEIGHT = 152;
    public static final int FACE_X = 7;
    public static final int FACE_Y = 17;
    public static final int FACE_W = WIDTH - 2 * FACE_X;
    public static final int FACE_H = HEIGHT - FACE_Y - FACE_X;
    public static final int TITLE_X = 8;
    public static final int TITLE_Y = 6;

    /** The name plate, and the most it widens to; its computer's lamp and name under it. */
    public static final int PLATE_X = FACE_X + 6;
    public static final int PLATE_Y = FACE_Y + 6;
    public static final int PLATE_MOST = 70;
    public static final int PLATE_H = 12;
    public static final int COMPUTER_LAMP_X = FACE_X + 8;
    public static final int COMPUTER_LAMP_Y = FACE_Y + 22;
    public static final int COMPUTER_X = FACE_X + 19;
    public static final int COMPUTER_Y = FACE_Y + 23;
    public static final int COMPUTER_W = 58;

    /** The lamps of its state, DRIVE, READ and OVER, their words under them. */
    public static final int[] LAMP_X = {FACE_X + 90, FACE_X + 114, FACE_X + 138};
    public static final int LAMP_Y = FACE_Y + 8;
    public static final int LAMP = 7;

    /** The tachometer: its middle and radius, the multiplier under its hub, the LCD under it. */
    public static final int DIAL_X = FACE_X + 40;
    public static final int DIAL_Y = FACE_Y + 70;
    public static final int DIAL_R = 26;
    public static final int SCALE_Y = FACE_Y + 86;
    public static final int LCD_X = FACE_X + 18;
    public static final int LCD_Y = FACE_Y + 102;
    public static final int LCD_W = 44;
    public static final int LCD_H = 10;

    /** The gearbox, its cog in its window, its word, the shaft out of its right side and the collar there. */
    public static final int GEARBOX_X0 = FACE_X + 84;
    public static final int GEARBOX_Y0 = FACE_Y + 40;
    public static final int GEARBOX_X1 = FACE_X + 126;
    public static final int GEARBOX_Y1 = FACE_Y + 88;
    public static final int COG_X = (GEARBOX_X0 + GEARBOX_X1) / 2;
    public static final int COG_Y = (GEARBOX_Y0 + GEARBOX_Y1 - 8) / 2;
    public static final int COG_R = 11;
    public static final int GEARBOX_LABEL_Y = GEARBOX_Y1 - 10;
    public static final int SHAFT_X1 = FACE_X + 160;
    public static final int SHAFT_Y = COG_Y - 3;

    /** The stress meter, and its word above it. */
    public static final int METER_X = FACE_X + 170;
    public static final int METER_Y = FACE_Y + 34;
    public static final int METER_W = 18;
    public static final int METER_H = 56;
    public static final int METER_LABEL_X = FACE_X + 179;
    public static final int METER_LABEL_Y = FACE_Y + 24;

    /** The rocker, up for DRIVE, and its two words beside it. */
    public static final int ROCKER_X = FACE_X + 76;
    public static final int ROCKER_Y = FACE_Y + 98;
    public static final int ROCKER_W = 14;
    public static final int ROCKER_H = 22;
    public static final int ROCKER_LABEL_X = FACE_X + 94;
    public static final int DRIVE_LABEL_Y = FACE_Y + 99;
    public static final int READ_LABEL_Y = FACE_Y + 113;

    /** The speed's knob, its skirt round it, its word under it and its signs either side. */
    public static final int KNOB_X = FACE_X + 134;
    public static final int KNOB_Y = FACE_Y + 110;
    public static final int KNOB_R = 8;
    public static final int KNOB_SKIRT = KNOB_R + 2;
    public static final int KNOB_LABEL_Y = FACE_Y + 122;
    public static final int MINUS_X = FACE_X + 122;
    public static final int PLUS_X = FACE_X + 144;
    public static final int SIGN_Y = FACE_Y + 105;

    /** The capacity's thumbwheels, a drum a digit, and their word under them. */
    public static final int WHEELS_X = FACE_X + 160;
    public static final int WHEELS_Y = FACE_Y + 104;
    public static final int WHEEL_PITCH = 9;
    public static final int WHEEL_H = 12;
    public static final int WHEELS = 4;
    public static final int WHEELS_LABEL_X = FACE_X + 180;
    public static final int WHEELS_LABEL_Y = FACE_Y + 122;

    /* The small letters' scale on the face. */
    private static final float SMALL = 0.75F;

    private RotationalInterfaceLayout() {
    }

    /** Which thumbwheel ({@code x}, {@code y}) in the screen's space is on, from the left; -1 for none. */
    public static int wheelAt(final int x, final int y) {
        if (y < WHEELS_Y || y >= WHEELS_Y + WHEEL_H || x < WHEELS_X) {
            return -1;
        }
        final int wheel = (x - WHEELS_X) / WHEEL_PITCH;
        return wheel < WHEELS ? wheel : -1;
    }

    /** Whether ({@code x}, {@code y}) is on the upper half of a thumbwheel, which turns it up. */
    public static boolean upperHalf(final int y) {
        return y < WHEELS_Y + WHEEL_H / 2;
    }

    /** Whether ({@code x}, {@code y}) is on the knob's skirt or the knob. */
    public static boolean onKnob(final int x, final int y) {
        return Math.hypot(x - KNOB_X, y - KNOB_Y) <= KNOB_SKIRT;
    }

    /** Whether ({@code x}, {@code y}) is on the rocker. */
    public static boolean onRocker(final int x, final int y) {
        return x >= ROCKER_X && x < ROCKER_X + ROCKER_W && y >= ROCKER_Y && y < ROCKER_Y + ROCKER_H;
    }

    /** Whether ({@code x}, {@code y}) is on the name plate at its widest. */
    public static boolean onPlate(final int x, final int y) {
        return x >= PLATE_X && x < PLATE_X + PLATE_MOST && y >= PLATE_Y && y < PLATE_Y + PLATE_H;
    }

    /** The screen as a layout, every part at its largest and the longest of its words, for a test to check. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("plate", PLATE_X, PLATE_Y, PLATE_MOST, PLATE_H);
        l.box("computerLamp", COMPUTER_LAMP_X - 1, COMPUTER_LAMP_Y - 1, LAMP + 2, LAMP + 2);
        l.text("computer", COMPUTER_X, COMPUTER_Y, chars(COMPUTER_W), SMALL);
        for (int i = 0; i < LAMP_X.length; i++) {
            l.box("lamp" + i, LAMP_X[i] - 1, LAMP_Y - 1, LAMP + 2, LAMP + 2);
            l.text("lampWord" + i, LAMP_X[i] + 3 - 12, LAMP_Y + 10, 5, SMALL);
        }
        l.box("dial", DIAL_X - DIAL_R - 1, DIAL_Y - DIAL_R - 1, 2 * DIAL_R + 3, 2 * DIAL_R + 3);
        l.box("lcd", LCD_X - 3, LCD_Y - 3, LCD_W + 6, LCD_H + 6);
        l.box("gearbox", GEARBOX_X0, GEARBOX_Y0, GEARBOX_X1 - GEARBOX_X0 + 1, GEARBOX_Y1 - GEARBOX_Y0 + 1);
        l.box("shaft", GEARBOX_X1 + 1, SHAFT_Y, SHAFT_X1 - GEARBOX_X1 - 1, 6);
        l.box("meter", METER_X - 4, METER_Y - 4, METER_W + 9, METER_H + 9);
        l.text("meterWord", METER_LABEL_X - 22, METER_LABEL_Y, 10, SMALL);
        l.box("rocker", ROCKER_X, ROCKER_Y, ROCKER_W + 1, ROCKER_H + 1);
        l.text("driveWord", ROCKER_LABEL_X, DRIVE_LABEL_Y, 5, SMALL);
        l.text("readWord", ROCKER_LABEL_X, READ_LABEL_Y, 5, SMALL);
        l.box("knob", KNOB_X - KNOB_SKIRT, KNOB_Y - KNOB_SKIRT, 2 * KNOB_SKIRT + 2, 2 * KNOB_SKIRT + 2);
        l.text("speedWord", KNOB_X - 11, KNOB_LABEL_Y, 5, SMALL);
        l.box("wheels", WHEELS_X - 3, WHEELS_Y - 3, WHEELS * WHEEL_PITCH + 7, WHEEL_H + 6);
        l.text("wheelsWord", WHEELS_LABEL_X - 25, WHEELS_LABEL_Y, 11, SMALL);
        return l;
    }

    /* How many small letters fit {@code pixels}, at the widest a letter of the game's font is. */
    private static int chars(final int pixels) {
        return (int) (pixels / (6 * SMALL));
    }
}
