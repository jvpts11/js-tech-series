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
 * Where everything of the Frames Firewall with Advanced Security window stands (computers/docs/design/internet.md):
 * the menu bar along the top, the tree of its pages on the left, the rules' table in the middle, the Actions pane on
 * the right, and the dialog that makes or changes a rule. The window draws from these numbers and its test checks them.
 */
public final class FramesFirewallLayout {

    public static final int PAD = MmcLayout.PAD;
    public static final int MENU_H = MmcLayout.MENU_H;
    public static final int ROW_H = MmcLayout.ROW_H;
    public static final int HEADER_H = MmcLayout.HEADER_H;
    public static final int LINK_H = MmcLayout.LINK_H;
    /** The tree of the pages on the left. */
    public static final int TREE_W = 127;
    /** The Actions pane on the right. */
    public static final int ACTIONS_W = 100;
    /** Where the three panes start, under the menu bar. */
    public static final int BODY_Y = MmcLayout.BODY_Y;
    /** The pages of the tree, under "Local Computer": inbound, outbound, monitoring. */
    public static final int PAGES = 3;
    /** The page's lines of the Actions pane: its name, then New Rule, the two filters, Refresh and Help. */
    public static final int PAGE_LINKS = 6;
    /** The links for the rule picked: enable or disable it, delete it, and its properties. */
    public static final int RULE_LINKS = 3;
    /** The window's default size, its content's. */
    public static final int DEFAULT_W = 480;
    public static final int DEFAULT_H = 280;
    /** The smallest the window is let be. */
    public static final int MIN_W = 420;
    public static final int MIN_H = 160;
    /** The dialog that makes or changes a rule: a label beside each of its six rows. */
    public static final int DIALOG_W = 230;
    public static final int DIALOG_H = 144;
    public static final int DIALOG_ROW = 17;
    public static final int DIALOG_ROWS = 6;
    public static final int LABEL_W = 56;
    public static final int FIELD_H = 12;
    public static final int BUTTON_H = 14;
    /** A line of text's height. */
    public static final int LINE_H_TEXT = MmcLayout.LINE_H_TEXT;
    /** The dialog's OK and Cancel buttons. */
    public static final int BUTTONS_W = 50;
    /* Where each column of the rules' table starts, in thousandths: name, profile, on, action, port. */
    private static final int[] COLUMNS = {0, 427, 618, 709, 880};

    private FramesFirewallLayout() {
    }

    /** Where the rules' table starts. */
    public static int tableX() {
        return MmcLayout.tableX(TREE_W);
    }

    /** How wide the rules' table is in a window {@code width} wide. */
    public static int tableW(final int width) {
        return MmcLayout.tableW(width, TREE_W, ACTIONS_W);
    }

    /** Where the Actions pane starts in a window {@code width} wide. */
    public static int actionsX(final int width) {
        return MmcLayout.actionsX(width, ACTIONS_W);
    }

    /** Where column {@code column} of the rules' table starts, inside a table {@code tableW} wide. */
    public static int columnX(final int tableW, final int column) {
        return MmcLayout.columnX(tableW, COLUMNS[column]);
    }

    /** How many columns the rules' table has. */
    public static int columns() {
        return COLUMNS.length;
    }

    /** Where the rules start, under the table's headings. */
    public static int rowsY() {
        return MmcLayout.rowsY();
    }

    /** Where the tree's row {@code row} stands: 0 is "Local Computer", the pages after it. */
    public static int treeRowY(final int row) {
        return MmcLayout.treeRowY(row);
    }

    /** Where the Actions pane's link {@code link} stands: the page's first, then the picked rule's under a heading. */
    public static int linkY(final int link) {
        return MmcLayout.linkY(link, PAGE_LINKS);
    }

    /** Where the heading of the picked rule's links stands in the Actions pane. */
    public static int ruleHeadingY() {
        return MmcLayout.pickedHeadingY(PAGE_LINKS);
    }

    /** Where the dialog's row {@code row} stands, under its title bar at {@code top}. */
    public static int dialogRowY(final int top, final int row) {
        return top + PAD + row * DIALOG_ROW;
    }

    /** The window laid out {@code width} by {@code height}, with a rule picked or not; for its test. */
    public static GuiLayout layout(final int width, final int height, final boolean picked) {
        return MmcLayout.layout(width, height, TREE_W, ACTIONS_W, PAGES + 1, PAGE_LINKS, picked ? RULE_LINKS : 0);
    }

    /** The dialog that makes or changes a rule, laid out alone; for its test. */
    public static GuiLayout dialog() {
        final GuiLayout layout = new GuiLayout(DIALOG_W, DIALOG_H);
        final int top = HEADER_H;
        final int fieldX = PAD + LABEL_W;
        final int fieldW = DIALOG_W - fieldX - PAD;
        final String[] rows = {"name", "port", "protocol", "action", "profile"};
        for (int row = 0; row < rows.length; row++) {
            layout.textBox(rows[row] + "Label", PAD, dialogRowY(top, row) + 2, LABEL_W - PAD, LINE_H_TEXT);
            layout.box(rows[row], fieldX, dialogRowY(top, row), fieldW, row < 2 ? FIELD_H : BUTTON_H);
        }
        layout.box("enabled", fieldX, dialogRowY(top, DIALOG_ROWS - 1), fieldW, LINE_H_TEXT);
        layout.box("ok", DIALOG_W - 2 * PAD - 2 * BUTTONS_W, DIALOG_H - PAD - BUTTON_H, BUTTONS_W, BUTTON_H);
        layout.box("cancel", DIALOG_W - PAD - BUTTONS_W, DIALOG_H - PAD - BUTTON_H, BUTTONS_W, BUTTON_H);
        return layout;
    }
}
