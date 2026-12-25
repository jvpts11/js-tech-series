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
 * Where everything sits in Prophet IQL Developer: the menu bar along the top, the Connections tree at the left, the
 * page at the right under its title (the pluggable catalogues, a worksheet with its plan, Data Guard, or a list), and
 * the blue status bar at the bottom. Every position is measured from the top left of the window's content.
 *
 * <p>Pure: no game types.
 */
public final class ProphetDeveloperLayout {

    /** The window at the size the desktop opens it, and at its smallest. */
    public static final int DEFAULT_W = 400;
    public static final int DEFAULT_H = 236;
    public static final int MIN_W = 320;
    public static final int MIN_H = 190;

    public static final int PAD = 3;
    public static final int MENU_H = 11;
    public static final int TREE_W = 108;
    public static final int TREE_ROW_H = 10;
    public static final int INDENT = 8;
    public static final int TITLE_H = 12;
    public static final int STATUS_H = 11;
    public static final int ROW_H = 10;
    public static final int COLUMNS_H = 10;
    public static final int BUTTON_H = 12;
    public static final int BUTTON_GAP = 3;
    /** The worksheet's editor: a few lines of statement. */
    public static final int EDITOR_H = 34;
    public static final int LINE_H = 9;
    /** Data Guard's two boxes, and the arrow with SYNC between them. */
    public static final int BOX_H = 36;
    public static final int ARROW_W = 40;
    /** Each button's width: Plug in, Unplug, Open, Close; Run, Explain Plan; Switchover, Failover, Validate. */
    public static final int[] CATALOGUE_BUTTONS = {46, 50, 34, 34};
    public static final int[] WORKSHEET_BUTTONS = {28, 66};
    public static final int[] GUARD_BUTTONS = {62, 56, 44};
    /** The share of a table's width each column takes, in hundredths, for the catalogues and for a plan. */
    public static final int[] CATALOGUE_COLUMNS = {24, 12, 24, 12, 14, 14};
    public static final int[] PLAN_COLUMNS = {37, 18, 14, 31};
    /** A vector index's page: its facts, a line each, their labels this wide; its Rebuild and Drop. */
    public static final int VECTOR_FACTS = 7;
    public static final int VECTOR_LABEL_W = 56;
    public static final int[] VECTOR_BUTTONS = {44, 34};
    /** The lines under its buttons: the statement that makes such an index, and what the search is. */
    public static final int VECTOR_NOTES = 4;

    private static final String MENU = "menu";
    private static final String TREE = "tree";
    private static final String TITLE = "title";
    private static final String PAGE = "page";
    private static final String STATUS = "status";

    private ProphetDeveloperLayout() {
    }

    /** The window at the size it opens at. */
    public static GuiLayout layout() {
        return layout(DEFAULT_W, DEFAULT_H);
    }

    /** The window's frame, its page with the worksheet's parts, at {@code w} by {@code h}. */
    public static GuiLayout layout(final int w, final int h) {
        final GuiLayout l = new GuiLayout(w, h);
        l.box(MENU, 0, 0, w, MENU_H);
        l.box(TREE, 0, MENU_H, TREE_W, statusY(h) - MENU_H);
        l.box(TITLE, pageX(), MENU_H + 1, pageW(w), TITLE_H);
        l.box(PAGE, pageX(), pageY(), pageW(w), pageH(h));
        l.box(STATUS, 0, statusY(h), w, STATUS_H);
        return l;
    }

    /** The worksheet's page laid out: its editor, its buttons and its results, at {@code w} by {@code h}. */
    public static GuiLayout worksheet(final int w, final int h) {
        final GuiLayout l = new GuiLayout(w, h);
        l.box("editor", pageX(), pageY(), pageW(w), EDITOR_H);
        final int[] xs = buttons(pageX(), WORKSHEET_BUTTONS);
        for (int i = 0; i < xs.length; i++) {
            l.box("button" + i, xs[i], worksheetButtonsY(), WORKSHEET_BUTTONS[i], BUTTON_H);
        }
        l.box("results", pageX(), resultsY(), pageW(w), resultsH(h));
        return l;
    }

    /** The Data Guard page laid out: its two boxes, its facts and its buttons, at {@code w} by {@code h}. */
    public static GuiLayout guard(final int w, final int h) {
        final GuiLayout l = new GuiLayout(w, h);
        l.box("primary", pageX(), pageY() + PAD, boxW(w), BOX_H);
        l.box("standby", standbyX(w), pageY() + PAD, boxW(w), BOX_H);
        final int[] xs = buttons(pageX(), GUARD_BUTTONS);
        for (int i = 0; i < xs.length; i++) {
            l.box("button" + i, xs[i], guardButtonsY(), GUARD_BUTTONS[i], BUTTON_H);
        }
        return l;
    }

    /** Where the page begins across. */
    public static int pageX() {
        return TREE_W + PAD;
    }

    /** Where the page begins down, under its title. */
    public static int pageY() {
        return MENU_H + 1 + TITLE_H + PAD;
    }

    public static int pageW(final int w) {
        return w - pageX() - PAD;
    }

    public static int pageH(final int h) {
        return statusY(h) - PAD - pageY();
    }

    public static int statusY(final int h) {
        return h - STATUS_H;
    }

    /** Where the catalogues' table begins, under its two lines of introduction. */
    public static int cataloguesTableY() {
        return pageY() + 2 * LINE_H + 2;
    }

    /** How tall the catalogues' table is, for {@code rows} catalogues. */
    public static int cataloguesTableH(final int rows) {
        return COLUMNS_H + Math.max(1, rows) * ROW_H + 2;
    }

    /** Where the catalogues' buttons are, under a table of {@code rows}. */
    public static int catalogueButtonsY(final int rows) {
        return cataloguesTableY() + cataloguesTableH(rows) + PAD;
    }

    public static int worksheetButtonsY() {
        return pageY() + EDITOR_H + PAD;
    }

    public static int resultsY() {
        return worksheetButtonsY() + BUTTON_H + PAD;
    }

    /** How tall the results are, leaving two lines for what the plan says under them. */
    public static int resultsH(final int h) {
        return Math.max(COLUMNS_H + ROW_H, statusY(h) - PAD - 2 * LINE_H - resultsY());
    }

    public static int boxW(final int w) {
        return (pageW(w) - ARROW_W) / 2;
    }

    public static int standbyX(final int w) {
        return pageX() + boxW(w) + ARROW_W;
    }

    /** Where Data Guard's facts begin, a line each. */
    public static int factsY() {
        return pageY() + PAD + BOX_H + PAD + 2;
    }

    public static int guardButtonsY() {
        return factsY() + 5 * ROW_H + PAD;
    }

    /** Where a vector index's Rebuild and Drop are, under its facts. */
    public static int vectorButtonsY() {
        return pageY() + VECTOR_FACTS * LINE_H + PAD;
    }

    /** Where the lines under them begin. */
    public static int vectorNotesY() {
        return vectorButtonsY() + BUTTON_H + PAD;
    }

    /** A vector index's page laid out: its facts, its buttons and its notes, at {@code w} by {@code h}. */
    public static GuiLayout vector(final int w, final int h) {
        final GuiLayout l = new GuiLayout(w, h);
        l.box("facts", pageX(), pageY(), pageW(w), VECTOR_FACTS * LINE_H);
        final int[] xs = buttons(pageX(), VECTOR_BUTTONS);
        for (int i = 0; i < xs.length; i++) {
            l.box("button" + i, xs[i], vectorButtonsY(), VECTOR_BUTTONS[i], BUTTON_H);
        }
        l.box("notes", pageX(), vectorNotesY(), pageW(w), VECTOR_NOTES * LINE_H);
        return l;
    }

    /** Where each button of a row begins, from {@code x}, each as wide as {@code widths} says. */
    public static int[] buttons(final int x, final int[] widths) {
        final int[] out = new int[widths.length];
        int at = x;
        for (int i = 0; i < widths.length; i++) {
            out[i] = at;
            at += widths[i] + BUTTON_GAP;
        }
        return out;
    }

    /** Where each column of a table begins, across a table {@code width} wide starting at {@code x}. */
    public static int[] columns(final int x, final int width, final int[] shares) {
        final int[] out = new int[shares.length];
        int at = x;
        for (int i = 0; i < shares.length; i++) {
            out[i] = at;
            at += width * shares[i] / 100;
        }
        return out;
    }

    /**
     * Where each column of a table begins, across a table {@code width} wide starting at {@code x}, the widest thing in
     * each being {@code wants}: where they all fit, each has what it wants and an even share of what is left over;
     * where they do not, the narrow ones keep what they want and the wide ones share the rest evenly.
     */
    public static int[] fitted(final int x, final int width, final int[] wants) {
        final int[] given = new int[wants.length];
        int room = width;
        int left = wants.length;
        boolean settled = false;
        while (left > 0 && !settled) {
            settled = true;
            final int each = room / left;
            for (int i = 0; i < wants.length; i++) {
                if (given[i] == 0 && wants[i] <= each) {
                    given[i] = Math.max(1, wants[i]);
                    room -= given[i];
                    left--;
                    settled = false;
                }
            }
        }
        // The wide ones share the room when some do not fit; everybody shares what is over when all do.
        final int share = room / Math.max(1, left > 0 ? left : wants.length);
        final int[] out = new int[wants.length];
        int at = x;
        for (int i = 0; i < wants.length; i++) {
            out[i] = at;
            at += given[i] == 0 ? share : left == 0 ? given[i] + share : given[i];
        }
        return out;
    }

    /** How many rows of {@code rowH} fit a table {@code height} tall under its column names. */
    public static int rowsFitting(final int height, final int rowH) {
        return Math.max(1, (height - COLUMNS_H) / rowH);
    }
}
