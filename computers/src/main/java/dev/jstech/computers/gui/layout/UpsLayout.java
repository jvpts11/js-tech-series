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
 * Where everything stands in an MF PowerGuard's window (computers/docs/design/power.md): its header; its battery drawn
 * as a cell filling up at the left; at the right, where the power goes, from the line through the UPS to its load,
 * over four readouts; under both the computers it carries, a line each; and at the bottom its alarm's switch and its
 * test's button. Only from here does the screen draw.
 */
public final class UpsLayout {

    public static final int WIDTH = 214;
    public static final int HEIGHT = 206;
    /** The header strip. */
    public static final int HEADER_X = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_W = WIDTH - 12;
    public static final int HEADER_H = 15;
    /** The battery's panel, and the cell in it. */
    public static final int BATTERY_X = 8;
    public static final int BODY_Y = 26;
    public static final int BATTERY_W = 44;
    public static final int BATTERY_H = 90;
    public static final int CELL_X = 12;
    public static final int CELL_Y = 9;
    public static final int CELL_W = 20;
    public static final int CELL_H = 62;
    public static final int PERCENT_Y = 77;
    /** The battery's bars, lit from the bottom up. */
    public static final int BARS = 10;
    /** The way the power goes: the line's picture, the UPS's and the load's, and the wires between them. */
    public static final int FLOW_X = 56;
    public static final int FLOW_W = 150;
    public static final int FLOW_H = 48;
    public static final int FLOW_ICON_Y = 7;
    public static final int FLOW_ICON = 16;
    public static final int[] FLOW_ICONS_X = {10, 67, 124};
    public static final int FLOW_WIRE_Y = 14;
    public static final int FLOW_BYPASS_Y = 3;
    public static final int FLOW_LABEL_Y = 27;
    public static final int FLOW_VALUE_Y = 36;
    /** The four readouts under it, two by two. */
    public static final int READOUT_Y = 78;
    public static final int READOUT_W = 73;
    public static final int READOUT_H = 18;
    public static final int READOUT_PITCH_X = 77;
    public static final int READOUT_PITCH_Y = 20;
    public static final int READOUTS = 4;
    /** The computers it carries: the caption, then a line each. */
    public static final int LOADS_X = 8;
    public static final int LOADS_Y = 120;
    public static final int LOADS_W = WIDTH - 16;
    public static final int LOADS_H = 56;
    public static final int LOADS_TOP = 12;
    public static final int LOAD_PITCH = 11;
    public static final int LOAD_LINES = 4;
    /** The switch and the button under everything. */
    public static final int FOOT_Y = 180;
    public static final int FOOT_W = 97;
    public static final int SWITCH_H = 13;
    public static final int BUTTON_X = WIDTH - 8 - FOOT_W;
    public static final int BUTTON_H = 16;

    private UpsLayout() {
    }

    /** Readout {@code index}'s left. */
    public static int readoutX(final int index) {
        return FLOW_X + index % 2 * READOUT_PITCH_X;
    }

    /** Readout {@code index}'s top. */
    public static int readoutY(final int index) {
        return READOUT_Y + index / 2 * READOUT_PITCH_Y;
    }

    /** The window, for its test. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("header", HEADER_X, HEADER_Y, HEADER_W, HEADER_H);
        l.box("battery", BATTERY_X, BODY_Y, BATTERY_W, BATTERY_H);
        l.box("flow", FLOW_X, BODY_Y, FLOW_W, FLOW_H);
        for (int i = 0; i < READOUTS; i++) {
            l.box("readout" + i, readoutX(i), readoutY(i), READOUT_W, READOUT_H);
        }
        l.box("loads", LOADS_X, LOADS_Y, LOADS_W, LOADS_H);
        l.box("alarm", LOADS_X, FOOT_Y, FOOT_W, SWITCH_H);
        l.box("test", BUTTON_X, FOOT_Y, FOOT_W, BUTTON_H);
        return l;
    }
}
