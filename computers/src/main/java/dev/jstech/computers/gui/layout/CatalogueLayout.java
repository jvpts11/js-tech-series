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
 * Where everything of the software catalogue stands: two pages of a magazine, what the number sells on the left and
 * what is picked and the order form on the right, its numbers as tabs down its right edge. All coordinates are from the
 * top left corner of its left page.
 */
public final class CatalogueLayout {

    /** The two pages, and the leaves under them that show past their edges. */
    public static final int WIDTH = 348;
    public static final int HEIGHT = 222;
    public static final int PAGE = WIDTH / 2;
    public static final int MARGIN = 8;

    /** The numbers' tabs: where the first stands, how far apart they are, and how far the open one comes out. */
    public static final int TAB_W = 56;
    public static final int TAB_OUT = 6;
    public static final int TAB_H = 17;
    public static final int TAB_Y0 = 12;
    public static final int TAB_STEP = 21;
    /** As many numbers as eras there are. */
    public static final int MOST_TABS = 7;

    /** The left page: its band with the house's name, the line under it, and the boxes in two columns. */
    public static final int BAND_H = 22;
    public static final int UNDER_Y = 26;
    public static final int RULE_Y = 35;
    public static final int COLUMNS = 2;
    public static final int ROWS = 4;
    public static final int ON_A_PAGE = COLUMNS * ROWS;
    public static final int CELL_W = 78;
    public static final int CELL_H = 40;
    public static final int CELL_STEP_X = 80;
    public static final int CELL_STEP_Y = 42;
    public static final int CELLS_Y0 = 39;
    /** The box in a cell, and what is written beside it. */
    public static final int BOX_W = 20;
    public static final int BOX_H = 29;
    public static final int BOX_X = 3;
    public static final int BOX_Y = 4;
    public static final int WORDS_X = 28;
    public static final int WORDS_W = CELL_W - WORDS_X - 1;
    public static final int PRICE_Y = 22;
    public static final int FOOT_Y = HEIGHT - 13;
    public static final int TURN_W = 58;
    public static final int TURN_H = 11;

    /** The right page: the box picked, large, with what it is beside it, and what it comes on under it. */
    public static final int RIGHT_X = PAGE + 11;
    public static final int RIGHT_W = PAGE - 11 - MARGIN;
    public static final int LARGE_Y = 9;
    public static final int LARGE_W = 40;
    public static final int LARGE_H = 52;
    public static final int ABOUT_X = RIGHT_X + LARGE_W + 11;
    public static final int ABOUT_W = RIGHT_X + RIGHT_W - ABOUT_X;
    public static final int COMES_Y = 68;
    public static final int ADD_W = 46;
    public static final int ADD_H = 15;
    public static final int ADD_X = RIGHT_X + RIGHT_W - ADD_W;
    public static final int COMES_W = ADD_X - RIGHT_X - 20;

    /** The order form. */
    public static final int FORM_Y = 91;
    public static final int FORM_H = HEIGHT - FORM_Y - 7;
    public static final int FORM_HEAD = 12;
    public static final int LINES = 4;
    public static final int LINE_H = 11;
    public static final int LINES_Y0 = FORM_Y + FORM_HEAD + 3;
    public static final int REMOVE = 9;
    public static final int REMOVE_X = RIGHT_X + RIGHT_W - REMOVE - 5;
    public static final int COIN_X = REMOVE_X - 13;
    public static final int COUNT_X = RIGHT_X + 4;
    public static final int NAME_X = RIGHT_X + 19;
    public static final int PAY_Y = LINES_Y0 + LINES * LINE_H + 2;
    public static final int PAY = 17;
    public static final int PAY_STEP = 20;
    public static final int PAY_X = RIGHT_X + RIGHT_W - 5 - 3 * PAY_STEP + PAY_STEP - PAY;
    public static final int TOTAL_Y = PAY_Y + PAY + 5;
    public static final int SEND_W = 48;
    public static final int SEND_H = 16;
    public static final int SEND_X = RIGHT_X + RIGHT_W - SEND_W - 4;
    public static final int SEND_Y = FORM_Y + FORM_H - SEND_H - 4;
    public static final int NOTE_W = SEND_X - COUNT_X - 3;

    private CatalogueLayout() {
    }

    /** The left edge of the cell {@code index} of a page. */
    public static int cellX(final int index) {
        return MARGIN + index % COLUMNS * CELL_STEP_X;
    }

    /** The top of the cell {@code index} of a page. */
    public static int cellY(final int index) {
        return CELLS_Y0 + index / COLUMNS * CELL_STEP_Y;
    }

    /** The top of the tab {@code index}. */
    public static int tabY(final int index) {
        return TAB_Y0 + index * TAB_STEP;
    }

    /** The top of the order's line {@code index} on the form. */
    public static int lineY(final int index) {
        return LINES_Y0 + index * LINE_H;
    }

    /** The left edge of the payment {@code index}. */
    public static int payX(final int index) {
        return PAY_X + index * PAY_STEP;
    }

    /** How many pages {@code sold} things take, one at least. */
    public static int pages(final int sold) {
        return Math.max(1, Math.ceilDiv(sold, ON_A_PAGE));
    }

    /** The whole of it with every cell, tab and line filled. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH + TAB_W + TAB_OUT, HEIGHT);
        l.box("band", 0, 0, PAGE, BAND_H);
        for (int i = 0; i < ON_A_PAGE; i++) {
            l.box("cell" + i, cellX(i), cellY(i), CELL_W, CELL_H);
        }
        l.box("back", MARGIN, FOOT_Y - 1, TURN_W, TURN_H);
        l.box("next", PAGE - MARGIN - TURN_W, FOOT_Y - 1, TURN_W, TURN_H);
        l.box("large", RIGHT_X, LARGE_Y, LARGE_W, LARGE_H);
        l.textBox("about", ABOUT_X, LARGE_Y, ABOUT_W, LARGE_H);
        l.box("add", ADD_X, COMES_Y, ADD_W, ADD_H);
        l.textBox("comes", RIGHT_X + 19, COMES_Y, COMES_W, ADD_H);
        for (int i = 0; i < LINES; i++) {
            l.box("remove" + i, REMOVE_X, lineY(i), REMOVE, REMOVE);
            l.box("coin" + i, COIN_X, lineY(i) - 1, LINE_H, LINE_H - 1);
        }
        for (int i = 0; i < 3; i++) {
            l.box("pay" + i, payX(i), PAY_Y, PAY, PAY);
        }
        l.box("send", SEND_X, SEND_Y, SEND_W, SEND_H);
        for (int i = 0; i < MOST_TABS; i++) {
            l.box("tab" + i, WIDTH, tabY(i), TAB_W, TAB_H);
        }
        return l;
    }
}
