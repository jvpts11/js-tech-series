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
 * Where the Seismic Viewer puts things in its window: the volume's 3D view and the list beside it, the two slices of
 * the ground with the depth and the ores to show, the table of ore bodies, the survey's facts and its saved views, the
 * three buttons along the bottom, and the dialog that opens a station. The places come from the window as drawn at one
 * and a half screen pixels a desktop pixel, written as those screen pixels ({@link #x}, {@link #y}, {@link #len}).
 * Pure: the program draws from these and the layout test checks them.
 */
public final class SeismicViewerLayout {

    /** The window's content size it is drawn for, and opens at, inside its frame. */
    public static final int WIDTH = 502;
    public static final int HEIGHT = 294;
    public static final int STATUS_H = 13;
    public static final int LEFT = x(114);
    public static final int TITLE_Y = y(108);
    public static final int RIGHT = x(846);
    public static final int ROW_PITCH = 22;
    public static final int HEADER_H = len(18);
    public static final int HEADER_TEXT = len(4);
    public static final int BUTTON_H = len(22);
    public static final int BUTTON_TEXT = len(5);
    public static final int BAR_H = len(8);
    public static final int SWATCH = len(12);
    /** The bottom buttons: Save view..., Open view..., Export map.... */
    public static final int BUTTONS_Y = y(470);
    public static final int BUTTON_W = len(140);
    public static final int BUTTON_STEP = len(150);
    // Volume
    public static final int VIEW_Y = y(106);
    public static final int VIEW_W = len(520);
    public static final int VIEW_H = BUTTONS_Y - 3 - VIEW_Y;
    public static final int PANEL_X = x(650);
    public static final int PANEL_TITLE_Y = y(112);
    public static final int FOUND_ROW0 = 142;
    public static final int FOUND_TEXT_X = len(20);
    public static final int NOTE_Y = y(290);
    public static final int NOTE_PITCH = len(18);
    public static final int IMAGING_BAR_W = len(150);
    // Slices
    public static final int SIDE_X = x(150);
    public static final int SIDE_Y = y(104);
    public static final int SIDE_W = len(193);
    public static final int SIDE_H = len(324);
    public static final int ABOVE_X = x(380);
    public static final int ABOVE_Y = y(104);
    public static final int ABOVE_SIZE = len(257);
    /** The depth and the ores to show, right of the view from above and its z labels. */
    public static final int SLICES_PANEL_X = x(695);
    public static final int DEPTH_TOP = y(144);
    public static final int DEPTH_BOTTOM = y(300);
    public static final int SLIDER_W = len(8);
    public static final int SHOW_Y = y(326);
    public static final int SHOW_PITCH = len(18);
    // Ores
    public static final int ORES_HEADER = 134;
    public static final int ORES_ROW0 = 158;
    public static final int[] ORES_COLUMNS = {x(118), x(210), x(410), x(520), x(610), x(690)};
    public static final int ORES_NAME_X = x(136);
    public static final int ORES_SURE_W = len(80);
    public static final int ORES_PERCENT_X = x(780);
    public static final int ORES_ROWS = 10;
    public static final int ORE_BUTTON_W = len(170);
    public static final int ORE_BUTTON_STEP = len(180);
    // Survey
    public static final int FACTS_ROW0 = 136;
    public static final int FACT_PITCH = 20;
    public static final int FACT_VALUE_X = x(220);
    public static final int SURVEY_LINE = y(262);
    public static final int VIEWS_TITLE_Y = y(272);
    public static final int VIEWS_HEADER = 298;
    public static final int VIEWS_ROW0 = 322;
    public static final int[] VIEWS_COLUMNS = {x(118), x(360), x(650)};
    public static final int VIEWS_ROWS = 4;
    // The dialog that opens a station
    public static final int OPEN_X = x(200);
    public static final int OPEN_Y = y(130);
    public static final int OPEN_W = len(560);
    public static final int OPEN_H = len(330);
    public static final int OPEN_TITLE_H = len(18);
    public static final int OPEN_HEADER = 160;
    public static final int OPEN_ROW0 = 189;
    public static final int[] OPEN_COLUMNS = {x(214), x(440), x(620)};
    public static final int OPEN_ROWS = 6;
    public static final int OPEN_NOTE_Y = y(292);
    public static final int OPEN_BUTTON_Y = y(420);
    public static final int OPEN_BUTTON_W = len(88);
    public static final int OPEN_OK_X = x(560);
    public static final int OPEN_CANCEL_X = x(656);

    private SeismicViewerLayout() {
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

    /** Row {@code index} of a table whose first row is at screen y {@code row0}, {@code pitch} screen px apart. */
    public static int row(final int row0, final int pitch, final int index) {
        return y(row0 + index * pitch);
    }

    /** The bottom button {@code index}'s left edge. */
    public static int buttonX(final int index) {
        return LEFT + index * BUTTON_STEP;
    }

    /** The Volume tab: the 3D view, the list beside it, and the bottom buttons. */
    public static GuiLayout volume(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        l.box("view", LEFT, VIEW_Y, VIEW_W, VIEW_H);
        l.textBox("found", PANEL_X, PANEL_TITLE_Y, RIGHT - PANEL_X, NOTE_Y + 3 * NOTE_PITCH - PANEL_TITLE_Y);
        return l;
    }

    /** The Slices tab: the side, the view from above, the depth and the ores to show. */
    public static GuiLayout slices(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        l.box("side", SIDE_X, SIDE_Y, SIDE_W, SIDE_H);
        l.box("above", ABOVE_X, ABOVE_Y, ABOVE_SIZE, ABOVE_SIZE);
        l.textBox("depth", SLICES_PANEL_X, PANEL_TITLE_Y, RIGHT - SLICES_PANEL_X, DEPTH_BOTTOM - PANEL_TITLE_Y);
        l.textBox("show", SLICES_PANEL_X, SHOW_Y, RIGHT - SLICES_PANEL_X, 6 * SHOW_PITCH + len(20));
        return l;
    }

    /** The open dialog over the window. */
    public static GuiLayout open(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        l.box("dialog", OPEN_X, OPEN_Y, OPEN_W, OPEN_H);
        l.box("status", 0, height - STATUS_H, width, STATUS_H);
        return l;
    }

    /* The bottom buttons and the status bar every tab has. */
    private static GuiLayout frame(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        for (int i = 0; i < 3; i++) {
            l.box("button_" + i, buttonX(i), BUTTONS_Y, BUTTON_W, BUTTON_H);
        }
        l.box("status", 0, height - STATUS_H, width, STATUS_H);
        return l;
    }
}
