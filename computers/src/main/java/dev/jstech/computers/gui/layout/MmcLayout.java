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
 * Where the parts of a Frames management console stand (computers/docs/design/internet.md): the menu bar along the
 * top, the tree of its pages on the left, a table in the middle and the Actions pane on the right, as the Firewall and
 * Services windows draw them. Each window says how wide its tree and its Actions pane are and where its columns start.
 */
public final class MmcLayout {

    public static final int PAD = 4;
    public static final int MENU_H = 12;
    public static final int ROW_H = 11;
    /** A tree node's or a row's picture, square: a row's height with a pixel above and below. */
    public static final int ICON = 9;
    public static final int HEADER_H = 12;
    public static final int LINK_H = 11;
    /** A line of text's height. */
    public static final int LINE_H_TEXT = 9;
    /** Where the three panes start, under the menu bar. */
    public static final int BODY_Y = MENU_H + 2;
    /**
     * Where a console's dialog's content starts down from its top: under the title band the desktop draws a dialog's
     * title in, four pixels down and a line tall.
     */
    public static final int DIALOG_TOP = 14;

    private MmcLayout() {
    }

    /** Where the table starts, past a tree {@code treeW} wide. */
    public static int tableX(final int treeW) {
        return treeW + 2;
    }

    /** How wide the table is in a window {@code width} wide. */
    public static int tableW(final int width, final int treeW, final int actionsW) {
        return width - treeW - actionsW - 4;
    }

    /** Where the Actions pane starts in a window {@code width} wide. */
    public static int actionsX(final int width, final int actionsW) {
        return width - actionsW;
    }

    /** Where a column starts inside a table {@code tableW} wide, {@code thousandths} of the way across. */
    public static int columnX(final int tableW, final int thousandths) {
        return PAD + (tableW - 2 * PAD) * thousandths / 1000;
    }

    /** Where the rows start, under the table's headings. */
    public static int rowsY() {
        return BODY_Y + HEADER_H + 1;
    }

    /** How many rows the table shows at once in a window {@code height} tall. */
    public static int rowsShown(final int height) {
        return Math.max(1, (height - rowsY() - PAD) / ROW_H);
    }

    /** Where the tree's row {@code row} stands: 0 is the computer, its pages after it. */
    public static int treeRowY(final int row) {
        return BODY_Y + PAD + row * ROW_H;
    }

    /**
     * Where the Actions pane's line {@code link} stands: the page's {@code pageLines} first, then, past the heading of
     * what is picked, its own.
     */
    public static int linkY(final int link, final int pageLines) {
        final int pickedGap = link >= pageLines ? HEADER_H + 4 : 0;
        return BODY_Y + HEADER_H + PAD + link * LINK_H + pickedGap;
    }

    /** Where the heading of what is picked stands in the Actions pane, under the page's lines. */
    public static int pickedHeadingY(final int pageLines) {
        return BODY_Y + HEADER_H + PAD + pageLines * LINK_H + 2;
    }

    /**
     * The console laid out {@code width} by {@code height}: menu, tree with {@code treeRows} rows, table, and the
     * Actions pane with the page's lines and, when something is picked, its heading and its lines.
     */
    public static GuiLayout layout(final int width, final int height, final int treeW, final int actionsW,
                                   final int treeRows, final int pageLines, final int pickedLines) {
        final GuiLayout layout = new GuiLayout(width, height);
        layout.box("menu", 0, 0, width, MENU_H);
        layout.box("tree", 0, BODY_Y, treeW, height - BODY_Y);
        for (int row = 0; row < treeRows; row++) {
            layout.textBox("treeRow" + row, PAD, treeRowY(row), treeW - 2 * PAD, LINE_H_TEXT);
        }
        final int tableW = tableW(width, treeW, actionsW);
        layout.box("headings", tableX(treeW), BODY_Y, tableW, HEADER_H);
        for (int i = 0; i < rowsShown(height); i++) {
            layout.box("row" + i, tableX(treeW), rowsY() + i * ROW_H, tableW, ROW_H);
        }
        final int actionsX = actionsX(width, actionsW);
        layout.box("actionsHeading", actionsX, BODY_Y, actionsW, HEADER_H);
        for (int link = 0; link < pageLines; link++) {
            layout.textBox("link" + link, actionsX + PAD, linkY(link, pageLines), actionsW - 2 * PAD, LINE_H_TEXT);
        }
        if (pickedLines > 0) {
            layout.box("pickedHeading", actionsX, pickedHeadingY(pageLines), actionsW, HEADER_H);
            for (int link = 0; link < pickedLines; link++) {
                layout.textBox("pickedLink" + link, actionsX + PAD, linkY(pageLines + link, pageLines),
                        actionsW - 2 * PAD, LINE_H_TEXT);
            }
        }
        return layout;
    }
}
