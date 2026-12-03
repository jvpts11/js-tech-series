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
 * Where everything of a Logistics Uplink's window stands, in a bus's device look as the approved design places it:
 * the name bar with its lamp, four tabs, and each tab's body. CONFIGURE: the name, the way it is joined drawn as a
 * line of four lit boxes, what Create is shown, how many of each it keeps, whether it takes Create's orders and whether
 * crafts order from Create. CREATE STOCK: Create's stock as a grid, and an order. ACTIVITY: its moves, newest first.
 * SOFTWARE: its address, IQL and Sigma. Pure, so the screen draws from it and a test holds it to account.
 */
public final class LogisticsUplinkLayout {

    /**
     * The window: as wide as its rows' words and the line of its joins need in the game's small letters, as tall as
     * its tallest tab.
     */
    public static final int WIDTH = 240;
    public static final int HEIGHT = 192;
    public static final int HEADER_X = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_W = WIDTH - 12;
    public static final int TITLE_X = 12;
    public static final int TITLE_Y = 11;
    public static final int LAMP_SIZE = 5;
    public static final int LAMP_X = HEADER_X + HEADER_W - 12;
    public static final int LAMP_Y = TITLE_Y;

    /** The tabs: CONFIGURE, CREATE STOCK, ACTIVITY, SOFTWARE. */
    public static final int TAB_Y = 26;
    public static final int TAB_H = 11;
    public static final int[] TAB_W = {46, 60, 40, 44};
    public static final int TAB_GAP = 3;
    public static final int TAB_CONFIGURE = 0;
    public static final int TAB_STOCK = 1;
    public static final int TAB_ACTIVITY = 2;
    public static final int TAB_SOFTWARE = 3;

    /** The columns of a tab's rows: its word, past the longest of which ("SHOWS CREATE") its control, the edge. */
    public static final int LABEL_X = 8;
    public static final int CONTROL_X = 66;
    public static final int RIGHT = WIDTH - 8;
    public static final int CONTROL_H = 10;
    public static final int LINE = 8;

    /** CONFIGURE: the name. */
    public static final int NAME_Y = 41;
    public static final int NAME_X = CONTROL_X;
    public static final int NAME_W = RIGHT - CONTROL_X;
    public static final int NAME_H = 11;
    /** CONFIGURE: the line of its joins, four boxes with arrows between. */
    public static final int FLOW_Y = 56;
    public static final int FLOW_H = 26;
    public static final int NODES = 4;
    public static final int NODE_W = 50;
    public static final int NODE_H = 20;
    public static final int NODE_GAP = 6;
    public static final int NODE_X0 = LABEL_X + 3;
    public static final int NODE_Y = FLOW_Y + 3;
    /** CONFIGURE: what Create is shown, its filter, its mode; the keep; the orders; the crafts; the hint. */
    public static final int SHOWS_Y = 86;
    public static final int CELL = 18;
    public static final int CELL_PITCH = 19;
    public static final int FILTERS = 3;
    public static final int MODE_Y = 107;
    public static final int KEEP_Y = 120;
    public static final int STEP_W = 9;
    public static final int VALUE_X = CONTROL_X + STEP_W + 2;
    public static final int VALUE_W = 28;
    public static final int PLUS_X = VALUE_X + VALUE_W + 2;
    public static final int NOTE_X = PLUS_X + STEP_W + 4;
    public static final int ORDERS_Y = 133;
    public static final int CRAFTS_Y = 146;
    public static final int HINT_Y = 159;
    public static final int HINT_LINES = 3;

    /** CREATE STOCK: its word, the grid of Create's stock with its scrollbar, the order. */
    public static final int FLOOR_Y = 41;
    public static final int GRID_Y = 51;
    public static final int GRID_COLUMNS = 9;
    public static final int GRID_ROWS = 3;
    public static final int SCROLL_X = LABEL_X + GRID_COLUMNS * CELL_PITCH + 2;
    public static final int SCROLL_W = 3;
    public static final int ORDER_Y = 113;
    public static final int ORDER_CELL_X = CONTROL_X;
    public static final int ORDER_STEP_Y = ORDER_Y + 4;
    public static final int ORDER_MINUS_X = CONTROL_X + CELL + 4;
    public static final int ORDER_VALUE_X = ORDER_MINUS_X + STEP_W + 2;
    public static final int ORDER_PLUS_X = ORDER_VALUE_X + VALUE_W + 2;
    public static final int ORDER_BUTTON_X = ORDER_PLUS_X + STEP_W + 6;
    public static final int ORDER_BUTTON_W = 40;
    public static final int ORDER_NOTE_Y = 136;

    /** ACTIVITY: a row a move, the newest first, and the note under them. */
    public static final int ACTIVITY_Y = 41;
    public static final int ACTIVITY_ROW = 11;
    public static final int ACTIVITY_ROWS = 10;
    public static final int ACTIVITY_NOTE_Y = ACTIVITY_Y + ACTIVITY_ROWS * ACTIVITY_ROW + 4;

    /** SOFTWARE: the address, the IQL, the Sigma, each a word over a box of code, and the note. */
    public static final int ADDRESS_Y = 41;
    public static final int ADDRESS_BOX_Y = 49;
    public static final int ADDRESS_BOX_H = 12;
    public static final int IQL_Y = 65;
    public static final int IQL_BOX_Y = 73;
    public static final int IQL_LINES = 3;
    public static final int SIGMA_Y = 105;
    public static final int SIGMA_BOX_Y = 113;
    public static final int SIGMA_LINES = 2;
    public static final int SOFTWARE_NOTE_Y = 138;

    /* The small letters' scale. */
    private static final float SMALL = 0.75F;

    private LogisticsUplinkLayout() {
    }

    /** Where tab {@code i} starts. */
    public static int tabX(final int i) {
        int x = LABEL_X;
        for (int k = 0; k < i; k++) {
            x += TAB_W[k] + TAB_GAP;
        }
        return x;
    }

    /** Where the join {@code i} of the line of joins starts, from the network to Create's floor. */
    public static int nodeX(final int i) {
        return NODE_X0 + i * (NODE_W + NODE_GAP);
    }

    /** How tall a box of {@code lines} lines of code is. */
    public static int codeHeight(final int lines) {
        return lines * LINE + 4;
    }

    /** The cell of Create's stock at ({@code x}, {@code y}) in the window, from the first shown; -1 for none. */
    public static int gridCellAt(final int x, final int y) {
        if (x < LABEL_X || y < GRID_Y) {
            return -1;
        }
        final int column = (x - LABEL_X) / CELL_PITCH;
        final int row = (y - GRID_Y) / CELL_PITCH;
        return column < GRID_COLUMNS && row < GRID_ROWS ? row * GRID_COLUMNS + column : -1;
    }

    /** The window as a layout, each tab's parts drawn over each other, for a test to check every tab's fit. */
    public static GuiLayout layout(final int tab) {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("header", HEADER_X, HEADER_Y, HEADER_W, 16);
        for (int i = 0; i < TAB_W.length; i++) {
            l.box("tab" + i, tabX(i), TAB_Y, TAB_W[i], TAB_H);
        }
        switch (tab) {
            case TAB_CONFIGURE -> configure(l);
            case TAB_STOCK -> stock(l);
            case TAB_ACTIVITY -> {
                for (int i = 0; i < ACTIVITY_ROWS; i++) {
                    l.box("row" + i, LABEL_X, ACTIVITY_Y + i * ACTIVITY_ROW, RIGHT - LABEL_X, ACTIVITY_ROW - 1);
                }
                l.text("note", LABEL_X, ACTIVITY_NOTE_Y, 40, SMALL);
            }
            default -> {
                l.box("address", LABEL_X, ADDRESS_BOX_Y, RIGHT - LABEL_X, ADDRESS_BOX_H);
                l.box("iql", LABEL_X, IQL_BOX_Y, RIGHT - LABEL_X, codeHeight(IQL_LINES));
                l.box("sigma", LABEL_X, SIGMA_BOX_Y, RIGHT - LABEL_X, codeHeight(SIGMA_LINES));
                l.text("note", LABEL_X, SOFTWARE_NOTE_Y, 40, SMALL);
            }
        }
        return l;
    }

    private static void configure(final GuiLayout l) {
        l.box("name", NAME_X, NAME_Y, NAME_W, NAME_H);
        l.box("flow", LABEL_X, FLOW_Y, RIGHT - LABEL_X, FLOW_H);
        for (int i = 0; i < FILTERS; i++) {
            l.box("filter" + i, CONTROL_X + i * CELL_PITCH, SHOWS_Y, CELL, CELL);
        }
        l.box("mode", CONTROL_X, MODE_Y, RIGHT - CONTROL_X, CONTROL_H);
        l.box("keepMinus", CONTROL_X, KEEP_Y, STEP_W, CONTROL_H);
        l.box("keepValue", VALUE_X, KEEP_Y, VALUE_W, CONTROL_H);
        l.box("keepPlus", PLUS_X, KEEP_Y, STEP_W, CONTROL_H);
        l.text("keepNote", NOTE_X, KEEP_Y + 2, (int) ((RIGHT - NOTE_X) / (6 * SMALL)), SMALL);
        l.box("orders", CONTROL_X, ORDERS_Y, RIGHT - CONTROL_X, CONTROL_H);
        l.box("crafts", CONTROL_X, CRAFTS_Y, RIGHT - CONTROL_X, CONTROL_H);
        l.text("hint", LABEL_X, HINT_Y + (HINT_LINES - 1) * LINE, 40, SMALL);
    }

    private static void stock(final GuiLayout l) {
        l.text("floor", LABEL_X, FLOOR_Y, 40, SMALL);
        l.box("grid", LABEL_X, GRID_Y, GRID_COLUMNS * CELL_PITCH, GRID_ROWS * CELL_PITCH);
        l.box("scroll", SCROLL_X, GRID_Y, SCROLL_W, GRID_ROWS * CELL_PITCH);
        l.box("orderCell", ORDER_CELL_X, ORDER_Y, CELL, CELL);
        l.box("orderMinus", ORDER_MINUS_X, ORDER_STEP_Y, STEP_W, CONTROL_H);
        l.box("orderValue", ORDER_VALUE_X, ORDER_STEP_Y, VALUE_W, CONTROL_H);
        l.box("orderPlus", ORDER_PLUS_X, ORDER_STEP_Y, STEP_W, CONTROL_H);
        l.box("orderButton", ORDER_BUTTON_X, ORDER_STEP_Y, ORDER_BUTTON_W, CONTROL_H);
        l.text("orderNote", LABEL_X, ORDER_NOTE_Y + LINE, 40, SMALL);
    }
}
