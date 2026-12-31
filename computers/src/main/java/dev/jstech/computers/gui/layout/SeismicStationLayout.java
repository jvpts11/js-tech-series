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
 * Where a Seismic Survey Station's window puts things, as approved: the header with the station's shown name, its
 * names and place, the squares it surveys and what each needs, the supercomputers it may image on, the survey under way
 * with its button, and a strip below with its network, its last survey and its geophones. Pure: the screen draws from
 * these and the layout test checks them.
 */
public final class SeismicStationLayout {

    public static final int WIDTH = 300;
    public static final int HEIGHT = 207;
    public static final int MARGIN = 6;
    public static final int GAP = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_H = 16;
    public static final int TOP_Y = 28;
    /* The station's own rows: its name, the name it is shown by, its address over two, and where it stands. */
    public static final int STATION_ROWS = 5;
    public static final int TOP_H = 73;
    public static final int MIDDLE_Y = TOP_Y + TOP_H + GAP;
    public static final int MIDDLE_H = 56;
    public static final int STRIP_Y = MIDDLE_Y + MIDDLE_H + GAP;
    public static final int STRIP_H = HEIGHT - STRIP_Y - MARGIN;
    public static final int LEFT_X = MARGIN;
    public static final int COLUMN_W = (WIDTH - 2 * MARGIN - GAP) / 2;
    public static final int RIGHT_X = LEFT_X + COLUMN_W + GAP;
    /* A box's caption and its first row below it, and the rows' pitch. */
    public static final int CAPTION_DY = 4;
    public static final int ROW_DY = 15;
    public static final int ROW_PITCH = 11;
    /* The survey's button, in the survey's box. */
    public static final int BUTTON_W = 54;
    public static final int BUTTON_H = 14;
    public static final int BUTTON_X = RIGHT_X + COLUMN_W - BUTTON_W - 6;
    public static final int BUTTON_Y = MIDDLE_Y + MIDDLE_H - BUTTON_H - 5;
    /* The strip's three boxes. */
    public static final int STRIP_W = (WIDTH - 2 * MARGIN - 2 * GAP) / 3;
    public static final int SIDES = 4;
    public static final int MACHINES = 3;

    private SeismicStationLayout() {
    }

    /** The left edge of the strip's box {@code index}. */
    public static int stripX(final int index) {
        return MARGIN + index * (STRIP_W + GAP);
    }

    /** The top of the reach box's row {@code index}, or the machines box's. */
    public static int rowY(final int boxY, final int index) {
        return boxY + ROW_DY + index * ROW_PITCH;
    }

    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("header", MARGIN, HEADER_Y, WIDTH - 2 * MARGIN, HEADER_H);
        l.box("station", LEFT_X, TOP_Y, COLUMN_W, TOP_H);
        l.box("reach", RIGHT_X, TOP_Y, COLUMN_W, TOP_H);
        l.box("imaged", LEFT_X, MIDDLE_Y, COLUMN_W, MIDDLE_H);
        l.box("survey", RIGHT_X, MIDDLE_Y, COLUMN_W, MIDDLE_H);
        for (int i = 0; i < 3; i++) {
            l.box("strip_" + i, stripX(i), STRIP_Y, STRIP_W, STRIP_H);
        }
        l.text("title", MARGIN + 4, HEADER_Y + 4, 24, 1.0F);
        for (int i = 0; i < STATION_ROWS; i++) {
            l.text("station_" + i, LEFT_X + 4, rowY(TOP_Y, i), 30, 0.75F);
        }
        for (int i = 0; i < SIDES; i++) {
            l.text("side_" + i, RIGHT_X + 4, rowY(TOP_Y, i), 30, 0.75F);
        }
        for (int i = 0; i < MACHINES; i++) {
            l.text("machine_" + i, LEFT_X + 4, rowY(MIDDLE_Y, i), 30, 0.75F);
        }
        return l;
    }
}
