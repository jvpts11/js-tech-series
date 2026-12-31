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
 * four buttons along the bottom, and the dialog that opens a station. The places come from the window as drawn at one
 * and a half screen pixels a desktop pixel, written as those screen pixels ({@link #x}, {@link #y}, {@link #len}).
 * Pure: the program draws from these and the layout test checks them.
 */
public final class SeismicViewerLayout {

    /** The window's content size it is drawn for, and opens at, inside its frame. */
    public static final int WIDTH = 502;
    public static final int HEIGHT = 294;
    /** The least it is ever given: the room every desktop has for a window, its frame taken off. */
    public static final int LEAST_WIDTH = 472;
    public static final int LEAST_HEIGHT = 208;
    public static final int STATUS_H = 13;
    public static final int LEFT = x(114);
    public static final int TITLE_Y = y(108);
    public static final int ROW_PITCH = 22;
    public static final int HEADER_H = len(18);
    public static final int HEADER_TEXT = len(4);
    public static final int BUTTON_H = len(22);
    public static final int BUTTON_TEXT = len(5);
    public static final int BAR_H = len(8);
    public static final int SWATCH = len(12);
    /** The bottom buttons: Save view..., Open view..., Export map... and Open station.... */
    public static final int BUTTONS = 4;
    public static final int BUTTON_W = len(140);
    public static final int BUTTON_STEP = len(150);
    // Volume
    public static final int VIEW_Y = y(106);
    public static final int PANEL_TITLE_Y = y(112);
    public static final int FOUND_ROW0 = 142;
    public static final int FOUND_PITCH = 22;
    public static final int FOUND_TEXT_X = len(20);
    public static final int NOTE_PITCH = len(18);
    public static final int IMAGING_BAR_W = len(150);
    /* The notes under what was found, from the last row: a space, the deepest body in two lines, and the grid's. */
    private static final int NOTES_DY = len(12);
    private static final int NOTES_H = NOTE_PITCH * 5 / 2 + 9;
    // Slices
    /** The side's picture, its heights written whole on its left. */
    public static final int SIDE_X = x(163);
    public static final int SIDE_Y = y(104);
    public static final int SIDE_W = len(193);
    public static final int ABOVE_X = x(380);
    public static final int ABOVE_Y = y(104);
    /** Under each picture: its x along it, then its caption; under the one from above, the yellow line's too. */
    public static final int CAPTION_DY = len(22);
    public static final int YELLOW_DY = len(38);
    public static final int DEPTH_TOP = y(144);
    public static final int SLIDER_W = len(8);
    public static final int SHOW_PITCH = len(18);
    public static final int SHOW_ROW0 = len(26);
    private static final int ABOVE_SIZE = len(257);
    private static final int ABOVE_LABELS = x(695) - ABOVE_X - ABOVE_SIZE;
    private static final int PANEL_LEAST = 80;
    // Ores
    public static final int ORES_HEADER = 134;
    public static final int ORES_ROW0 = 158;
    /** The ore, its centre, its depth, its span, its blocks, how sure in a bar, and how sure in a number. */
    public static final int[] ORES_COLUMNS = {x(118), x(253), x(410), x(520), x(610), x(690), x(780)};
    public static final int ORES_NAME_DX = len(18);
    public static final int ORES_SURE_W = len(80);
    public static final int ORE_BUTTON_W = len(170);
    public static final int ORE_BUTTON_STEP = len(180);
    public static final int ORE_BUTTON_DY = len(40);
    // Survey
    public static final int FACTS = 6;
    public static final int FACTS_ROW0 = 136;
    public static final int FACT_VALUE_X = x(220);
    public static final int[] VIEWS_COLUMNS = {x(118), x(360), x(650)};
    /** The two lines of notes under the saved views. */
    public static final int VIEW_NOTES_H = 2 * NOTE_PITCH;
    private static final int FACT_PITCH = 20;
    private static final int CLOSE_PITCH = 16;
    // The dialog that opens a station
    public static final int OPEN_X = x(200);
    public static final int OPEN_Y = y(130);
    public static final int OPEN_W = len(560);
    public static final int OPEN_TITLE_H = len(18);
    public static final int OPEN_HEADER = 160;
    public static final int OPEN_ROW0 = 189;
    public static final int[] OPEN_COLUMNS = {x(214), x(440), x(620)};
    public static final int OPEN_BUTTON_W = len(88);
    public static final int OPEN_OK_X = x(560);
    public static final int OPEN_CANCEL_X = x(656);
    private static final int OPEN_H = len(330);
    private static final int GAP = 3;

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

    /** The right edge of what a window {@code width} wide shows. */
    public static int right(final int width) {
        return width - (WIDTH - x(846));
    }

    /** The bottom buttons' top in a window {@code height} tall. */
    public static int buttonsY(final int height) {
        return height - (HEIGHT - y(470));
    }

    /** The bottom button {@code index}'s left edge. */
    public static int buttonX(final int index) {
        return LEFT + index * BUTTON_STEP;
    }

    /** The list beside the volume: its left edge. */
    public static int panelX(final int width) {
        return right(width) - (x(846) - x(650));
    }

    public static int viewW(final int width) {
        return panelX(width) - len(17) - LEFT;
    }

    public static int viewH(final int height) {
        return buttonsY(height) - GAP - VIEW_Y;
    }

    /** How many of the ores found show at once over the notes under them. */
    public static int foundRows(final int height) {
        return rowsOver(FOUND_ROW0, FOUND_PITCH, NOTES_DY + NOTES_H, buttonsY(height));
    }

    /** Where the notes start under {@code rows} of the ores found. */
    public static int foundNotesY(final int rows) {
        return row(FOUND_ROW0, FOUND_PITCH, Math.max(1, rows)) + NOTES_DY;
    }

    /** How tall the side's picture is, its x and its caption under it. */
    public static int sideH(final int height) {
        return buttonsY(height) - SIDE_Y - CAPTION_DY - 9 - GAP - 1;
    }

    /** How wide and tall the picture from above is, with room under it for its captions and beside it for the panel. */
    public static int aboveSize(final int width, final int height) {
        final int asDrawn = ABOVE_SIZE * height / HEIGHT;
        return Math.min(asDrawn, Math.min(buttonsY(height) - ABOVE_Y - YELLOW_DY - 9,
                right(width) - ABOVE_X - ABOVE_LABELS - PANEL_LEAST));
    }

    /** The depth and the ores to show, right of the picture from above and its z. */
    public static int slicesPanelX(final int width, final int height) {
        return ABOVE_X + aboveSize(width, height) + ABOVE_LABELS;
    }

    /** The depth slider's bottom: as much of the panel as the drawing gives it. */
    public static int depthBottom(final int height) {
        return DEPTH_TOP + (buttonsY(height) - 4 - DEPTH_TOP) * (y(300) - y(144)) / (y(470) - 4 - y(144));
    }

    /** The ores to show, under the slider. */
    public static int showY(final int height) {
        return depthBottom(height) + len(26);
    }

    /** How many of the ores to show have a box at once. */
    public static int showRows(final int height) {
        return Math.max(1, (buttonsY(height) - 4 - showY(height) - SHOW_ROW0) / SHOW_PITCH);
    }

    /** The table's columns in a window {@code width} wide, closer together in one narrower than the drawing. */
    public static int[] columns(final int[] drawn, final int width) {
        if (width >= WIDTH) {
            return drawn;
        }
        final int[] closer = new int[drawn.length];
        for (int i = 0; i < drawn.length; i++) {
            closer[i] = LEFT + (drawn[i] - LEFT) * (width - LEFT) / (WIDTH - LEFT);
        }
        return closer;
    }

    /** How many ore bodies show at once over the chosen one's buttons. */
    public static int oresRows(final int height) {
        return rowsOver(ORES_ROW0, ROW_PITCH, ORE_BUTTON_DY + BUTTON_H, buttonsY(height));
    }

    /** The survey's facts' pitch in screen px: closer where the drawing's would leave no room for the views. */
    public static int factPitch(final int height) {
        return height >= HEIGHT ? FACT_PITCH : CLOSE_PITCH;
    }

    /** The line under the facts. */
    public static int surveyLine(final int height) {
        return row(FACTS_ROW0, factPitch(height), FACTS) + 4;
    }

    public static int viewsTitleY(final int height) {
        return surveyLine(height) + 7;
    }

    /** The saved views' header band. */
    public static int viewsHeaderY(final int height) {
        return viewsTitleY(height) + len(26);
    }

    /** Saved view {@code index} of the ones shown. */
    public static int viewRow(final int height, final int index) {
        return viewsHeaderY(height) + len(24) + len(index * factPitch(height));
    }

    /** How many saved views show at once, over their notes where {@link #viewNotes} has them shown. */
    public static int viewRows(final int height) {
        final int bottom = buttonsY(height) - GAP - (viewNotes(height) ? VIEW_NOTES_H + len(10) : 0);
        int rows = 1;
        while (viewRow(height, rows + 1) <= bottom) {
            rows++;
        }
        return rows;
    }

    /** Whether there is room for what a view is under two of them. */
    public static boolean viewNotes(final int height) {
        return viewRow(height, 2) + len(10) + VIEW_NOTES_H + GAP <= buttonsY(height);
    }

    /** How tall the dialog that opens a station is. */
    public static int openH(final int height) {
        return Math.min(OPEN_H, height - STATUS_H - GAP - OPEN_Y);
    }

    public static int openButtonsY(final int height) {
        return OPEN_Y + openH(height) - len(39);
    }

    /** The line that says how stations are named, or why the one picked did not open, over the buttons. */
    public static int openNoteY(final int height) {
        return openButtonsY(height) - len(24);
    }

    /** How many stations show at once. */
    public static int openRows(final int height) {
        return rowsOver(OPEN_ROW0, ROW_PITCH, 0, openNoteY(height));
    }

    /** The Volume tab: the 3D view, the list beside it at its longest, and the bottom buttons. */
    public static GuiLayout volume(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        l.box("view", LEFT, VIEW_Y, viewW(width), viewH(height));
        final int rows = foundRows(height);
        l.box("found", panelX(width), PANEL_TITLE_Y, right(width) - panelX(width),
                row(FOUND_ROW0, FOUND_PITCH, rows) - PANEL_TITLE_Y);
        l.box("notes", panelX(width), foundNotesY(rows), right(width) - panelX(width), NOTES_H);
        return l;
    }

    /** The Slices tab: the side, the view from above, their captions, the depth and the ores to show. */
    public static GuiLayout slices(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int above = aboveSize(width, height);
        final int panel = slicesPanelX(width, height);
        l.box("side", SIDE_X, SIDE_Y, SIDE_W, sideH(height));
        l.box("side_caption", SIDE_X, SIDE_Y + sideH(height) + CAPTION_DY, ABOVE_X - SIDE_X - 6, 9);
        l.box("above", ABOVE_X, ABOVE_Y, above, above);
        l.box("above_captions", ABOVE_X, ABOVE_Y + above + CAPTION_DY, panel - ABOVE_X - 6, YELLOW_DY - CAPTION_DY + 7);
        l.box("depth", panel, PANEL_TITLE_Y, right(width) - panel, depthBottom(height) - PANEL_TITLE_Y);
        l.box("show", panel, showY(height), right(width) - panel, SHOW_ROW0 + showRows(height) * SHOW_PITCH);
        return l;
    }

    /** The Ores tab: every body it shows, and the chosen one's buttons. */
    public static GuiLayout ores(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int end = row(ORES_ROW0, ROW_PITCH, oresRows(height));
        l.box("table", LEFT, y(ORES_HEADER), right(width) - LEFT, end - y(ORES_HEADER));
        l.box("estimate", LEFT, end + len(12), right(width) - LEFT, 9);
        for (int i = 0; i < 3; i++) {
            l.box("ore_button_" + i, LEFT + i * ORE_BUTTON_STEP, end + ORE_BUTTON_DY, ORE_BUTTON_W, BUTTON_H);
        }
        return l;
    }

    /** The Survey tab: the facts, the saved views and, where they fit, what a view is. */
    public static GuiLayout survey(final int width, final int height) {
        final GuiLayout l = frame(width, height);
        final int wide = right(width) - LEFT;
        l.box("facts", LEFT, y(FACTS_ROW0), wide, surveyLine(height) - y(FACTS_ROW0));
        l.box("views_title", LEFT, viewsTitleY(height), wide, 9);
        l.box("views_header", LEFT, viewsHeaderY(height), wide, HEADER_H);
        final int rows = viewRows(height);
        l.box("views", LEFT, viewRow(height, 0), wide, viewRow(height, rows) - viewRow(height, 0));
        if (viewNotes(height)) {
            l.box("view_notes", LEFT, viewRow(height, rows) + len(10), wide, VIEW_NOTES_H);
        }
        return l;
    }

    /** The open dialog over the window: its stations at their most, its line and its buttons. */
    public static GuiLayout open(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        final int inside = OPEN_W - 2 * len(18);
        l.box("header", OPEN_X + len(18), y(OPEN_HEADER), inside, HEADER_H);
        l.box("stations", OPEN_X + len(18), y(OPEN_ROW0) - GAP, inside,
                row(OPEN_ROW0, ROW_PITCH, openRows(height)) - y(OPEN_ROW0));
        l.box("note", OPEN_X + len(18), openNoteY(height), inside, 9);
        l.box("open", OPEN_OK_X, openButtonsY(height), OPEN_BUTTON_W, BUTTON_H);
        l.box("cancel", OPEN_CANCEL_X, openButtonsY(height), OPEN_BUTTON_W, BUTTON_H);
        l.box("status", 0, height - STATUS_H, width, STATUS_H);
        l.textBox("dialog", OPEN_X, OPEN_Y, OPEN_W, openH(height));
        return l;
    }

    /* As many rows as leave {@code after} desktop px under them over {@code bottom}, two at least. */
    private static int rowsOver(final int row0, final int pitch, final int after, final int bottom) {
        int rows = 2;
        while (row(row0, pitch, rows + 1) + after + GAP <= bottom) {
            rows++;
        }
        return rows;
    }

    /* The bottom buttons and the status bar every tab has. */
    private static GuiLayout frame(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        for (int i = 0; i < BUTTONS; i++) {
            l.box("button_" + i, buttonX(i), buttonsY(height), BUTTON_W, BUTTON_H);
        }
        l.box("status", 0, height - STATUS_H, width, STATUS_H);
        return l;
    }
}
