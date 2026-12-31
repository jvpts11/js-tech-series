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
 * Where everything stands in the Frames' Event Viewer: a management console whose tree lists the logs, the events of
 * the one picked in the middle with the event picked told whole under them, and the Actions pane.
 */
public final class EventViewerLayout {

    /** The console's own row and its three logs. */
    public static final int TREE_ROWS = 4;
    /** The Actions pane's lines: the log, Refresh, the errors alone, Help. */
    public static final int LINES = 4;
    public static final int DEFAULT_W = 500;
    public static final int DEFAULT_H = 270;
    public static final int MIN_W = 400;
    public static final int MIN_H = 170;
    /** What the event picked takes under the table: its words, and three lines of particulars. */
    public static final int DETAIL_H = 76;
    /** The lines of its words shown, before its particulars. */
    public static final int WORD_LINES = 3;
    private static final int TREE_W = 104;
    private static final int ACTIONS_W = 96;
    private static final int NARROW_FROM = 460;
    private static final int NARROW_TREE_W = 78;
    private static final int NARROW_ACTIONS_W = 76;
    /* Where each column starts, in thousandths: level, date and time, source, event. */
    private static final int[] COLUMNS = {0, 230, 500, 880};

    private EventViewerLayout() {
    }

    /** How wide the tree is in a window {@code width} wide. */
    public static int treeW(final int width) {
        return width < NARROW_FROM ? NARROW_TREE_W : TREE_W;
    }

    /** How wide the Actions pane is in a window {@code width} wide. */
    public static int actionsW(final int width) {
        return width < NARROW_FROM ? NARROW_ACTIONS_W : ACTIONS_W;
    }

    /** Where column {@code column} of the table starts, inside a table {@code tableW} wide. */
    public static int columnX(final int tableW, final int column) {
        return column < COLUMNS.length ? MmcLayout.columnX(tableW, COLUMNS[column]) : tableW - MmcLayout.PAD + 3;
    }

    /** How many columns the table has. */
    public static int columns() {
        return COLUMNS.length;
    }

    /** Where the event picked is told, in a window {@code height} tall. */
    public static int detailY(final int height) {
        return height - DETAIL_H;
    }

    /** Where line {@code line} of what is told of it stands, in a window {@code height} tall. */
    public static int detailLineY(final int height, final int line) {
        return detailY(height) + MmcLayout.PAD + line * MmcLayout.ROW_H;
    }

    /** The window laid out {@code width} by {@code height}; for its test. */
    public static GuiLayout layout(final int width, final int height) {
        final int treeW = treeW(width);
        final int tableW = MmcLayout.tableW(width, treeW, actionsW(width));
        final GuiLayout layout = MmcLayout.layout(width, detailY(height), treeW, actionsW(width), TREE_ROWS, LINES,
                0);
        final GuiLayout whole = new GuiLayout(width, height);
        whole.box("detail", MmcLayout.tableX(treeW), detailY(height), tableW, DETAIL_H);
        for (int i = 0; i < WORD_LINES + 3; i++) {
            whole.textBox("detail" + i, MmcLayout.tableX(treeW) + MmcLayout.PAD, detailLineY(height, i),
                    tableW - 2 * MmcLayout.PAD, MmcLayout.LINE_H_TEXT);
        }
        return layout.isClean() ? whole : layout;
    }
}
