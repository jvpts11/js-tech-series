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
 * The geometry of the Mirror Server program, in desktop units from its content's top left: the line naming the mirror,
 * the Repositories section with its table (each repository's name, kind, bar of how complete it is, percentage and
 * where it came from), the one repository opened under its row with what it lacks (a summary, a search field, a section
 * choice, Sync the N, and the missing packages' list), the mirror's address and last change, and the buttons at the
 * foot. The foot stands at the bottom of whatever height the window has, and the table and the missing packages' list
 * take what is left: a desktop is often shorter than the window would like. The window and its test both read it.
 */
public final class MirrorServerLayout {

    public static final int WIDTH = 470;
    /** The height it asks for, which is about what a desktop has at its tallest. */
    public static final int HEIGHT = 290;
    /** The least height it is read at: a desktop on a full screen at the game's own choice of interface size. */
    public static final int LOW = 230;
    public static final int PAD = 6;
    public static final int HEADER_Y = 5;
    public static final int SECTION_Y = 18;
    public static final int TABLE_Y = 28;
    public static final int HEAD_H = 11;
    public static final int ROWS_Y = TABLE_Y + HEAD_H + 3;
    public static final int ROW = 13;
    public static final int TRIANGLE_X = PAD + 3;
    public static final int NAME_X = PAD + 12;
    public static final int KIND_X = 150;
    public static final int BAR_X = 222;
    public static final int BAR_W = 90;
    public static final int BAR_H = 6;
    public static final int PERCENT_X = 318;
    public static final int FROM_X = 352;
    /** The block that opens under a repository's row. */
    public static final int OPEN_X = NAME_X;
    public static final int OPEN_W = WIDTH - OPEN_X - PAD - 4;
    public static final int SUMMARY_H = 13;
    public static final int CONTROLS_H = 17;
    public static final int FIELD_H = 12;
    public static final int SEARCH_W = 140;
    public static final int SECTION_W = 84;
    public static final int SYNC_W = 96;
    public static final int LIST_HEAD = 11;
    public static final int LIST_ROW = 11;
    public static final int VERSION_X = 112;
    public static final int MISSING_SECTION_X = 168;
    public static final int SIZE_X = 232;
    public static final int WHERE_X = 290;
    /** The foot: the mirror's address and last change, then the buttons. */
    public static final int BUTTON_H = 14;
    public static final int FACT = 11;
    public static final int FACT_VALUE_X = PAD + 76;
    public static final int BUTTON_W = 110;
    /** The buttons at the foot: upload from media, sync from, new repository, restore from tape. */
    public static final int BUTTONS = 4;
    /** Stop, at the end of the last change's row while the mirror is filling. */
    public static final int STOP_W = 40;
    public static final int STOP_H = 11;
    public static final int STOP_X = WIDTH - PAD - STOP_W;
    public static final int BUTTON_GAP = 6;
    /* The missing packages listed at once: as many as there is room for between the two. */
    private static final int MOST_LIST_ROWS = 6;
    private static final int LEAST_LIST_ROWS = 2;
    private static final int NAME_CHARS = 22;
    private static final int KIND_CHARS = 11;
    private static final int FROM_CHARS = 18;
    private static final int HEADER_CHARS = 74;
    private static final int FACT_CHARS = 54;

    private MirrorServerLayout() {
    }

    /** Where the {@code n}th button from the left starts. */
    public static int buttonX(final int n) {
        return PAD + n * (BUTTON_W + BUTTON_GAP);
    }

    /** Where the buttons stand in a window whose content is {@code height} tall. */
    public static int buttonY(final int height) {
        return height - PAD - BUTTON_H;
    }

    /** Where the mirror's address and last change start, above the buttons. */
    public static int factsY(final int height) {
        return buttonY(height) - 6 - 2 * FACT;
    }

    /** Where Stop stands, on the last change's row. */
    public static int stopY(final int height) {
        return factsY(height) + FACT - 2;
    }

    /** How many of the missing packages are listed at once, with their repository's own row above them. */
    public static int listRows(final int height) {
        final int room = listBottom(height) - ROWS_Y - ROW - SUMMARY_H - CONTROLS_H - 5 - LIST_HEAD - 3;
        return Math.max(LEAST_LIST_ROWS, Math.min(MOST_LIST_ROWS, room / LIST_ROW));
    }

    /** How tall the missing packages' list is, its head included. */
    public static int listH(final int height) {
        return LIST_HEAD + listRows(height) * LIST_ROW + 3;
    }

    /** How tall the block under an open repository's row is. */
    public static int openH(final int height) {
        return SUMMARY_H + CONTROLS_H + listH(height) + 5;
    }

    /** How many repository rows fit, with one of them open or none. */
    public static int rowsThatFit(final int height, final boolean open) {
        return Math.max(1, (listBottom(height) - ROWS_Y - (open ? openH(height) : 0)) / ROW);
    }

    /**
     * Every piece of a window whose content is {@code height} tall, with {@code rows} repositories listed, the first
     * open when {@code open}.
     */
    public static GuiLayout layout(final int height, final int rows, final boolean open) {
        final GuiLayout l = new GuiLayout(WIDTH, height);
        l.text("header", PAD, HEADER_Y, HEADER_CHARS, 1.0f);
        int y = ROWS_Y;
        for (int row = 0; row < Math.min(rows, rowsThatFit(height, open)); row++) {
            l.text("name-" + row, NAME_X, y, NAME_CHARS, 1.0f);
            l.text("kind-" + row, KIND_X, y, KIND_CHARS, 1.0f);
            l.box("bar-" + row, BAR_X, y + 1, BAR_W, BAR_H);
            l.text("from-" + row, FROM_X, y, FROM_CHARS, 1.0f);
            y += ROW;
            if (open && row == 0) {
                l.box("search", OPEN_X, y + SUMMARY_H, SEARCH_W, FIELD_H);
                l.box("section", OPEN_X + SEARCH_W + 6, y + SUMMARY_H, SECTION_W, FIELD_H);
                l.box("sync", OPEN_X + OPEN_W - SYNC_W, y + SUMMARY_H, SYNC_W, FIELD_H);
                l.box("missing", OPEN_X, y + SUMMARY_H + CONTROLS_H, OPEN_W, listH(height));
                y += openH(height);
            }
        }
        // The rows end above the facts, which a list of any length would otherwise run through.
        l.box("facts", PAD, factsY(height), STOP_X - PAD - 4, 2 * FACT);
        for (int fact = 0; fact < 2; fact++) {
            l.text("fact-" + fact, FACT_VALUE_X, factsY(height) + fact * FACT, FACT_CHARS, 1.0f);
        }
        l.box("stop", STOP_X, stopY(height), STOP_W, STOP_H);
        for (int n = 0; n < BUTTONS; n++) {
            l.box("button-" + n, buttonX(n), buttonY(height), BUTTON_W, BUTTON_H);
        }
        return l;
    }

    /* How far down the repositories' list may run before it scrolls, above the facts. */
    private static int listBottom(final int height) {
        return factsY(height) - 6;
    }
}
