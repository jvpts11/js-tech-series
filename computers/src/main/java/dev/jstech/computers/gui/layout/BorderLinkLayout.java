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
 * Where everything of Nouvell BorderLink's window stands on the Frames desktops: the line naming the gateway, the list
 * of its four ports, the port picked with what the far side may do here, and OK, Cancel and Apply over the count of
 * lines up. Frames 7 writes that count in a status bar of its own under the buttons. Pure, so the window draws from it
 * and a test holds it to account.
 */
public final class BorderLinkLayout {

    /** How wide the window is, and how tall: Frames 7's is taller by its status bar. */
    public static final int W = 300;
    public static final int H = 218;
    public static final int STATUS_H = 12;
    public static final int H_WITH_STATUS = H + STATUS_H;

    /** The line naming the gateway. */
    public static final int HEADER_X = 4;
    public static final int HEADER_Y = 4;

    /** The list of ports: its box, its heading row, the step from row to row, and where each column starts in it. */
    public static final int LIST_X = 4;
    public static final int LIST_Y = 16;
    public static final int LIST_W = W - 8;
    public static final int LIST_HEAD = 12;
    public static final int ROW = 11;
    public static final int ROWS = 4;
    public static final int LIST_H = LIST_HEAD + ROWS * ROW + 2;
    public static final int[] COLUMNS = {4, 18, 104, 196, 256};

    /** The port picked: its name, what its line is, and what the far side may do here. */
    public static final int DETAIL_Y = LIST_Y + LIST_H + 8;
    public static final int INFO_Y = DETAIL_Y + 11;
    public static final int RIGHTS_Y = INFO_Y + 15;
    /** The rights, two to a row in the order they are declared: eight, on four rows. */
    public static final int RIGHTS = 8;
    public static final int[] CHECK_X = {10, 160};
    public static final int[] CHECK_Y = {RIGHTS_Y + 13, RIGHTS_Y + 26, RIGHTS_Y + 39, RIGHTS_Y + 52};
    public static final int CHECK_W = 130;
    public static final int CHECK_H = 11;
    public static final int CHECK_BOX = 9;
    /** The port's own two switches, under the rights. */
    public static final int SWITCHES_Y = RIGHTS_Y + 69;
    public static final int RELAY_W = 145;
    public static final int ON_W = 80;

    /** OK, Cancel and Apply at the foot, and the count of lines up beside them. */
    public static final int BUTTON_W = 50;
    public static final int BUTTON_H = 14;
    public static final int BUTTONS_Y = H - 18;
    public static final int[] BUTTON_X = {132, 188, 244};
    public static final int FOOTER_X = 8;
    public static final int FOOTER_Y = BUTTONS_Y + 3;

    /**
     * An interdimensional port's own rows, under its name: Link to, its field and its Link or Unlink button, then two
     * lines of what the link does. The rights and everything under them stand this much lower, and a gateway with such
     * a port has a window this much taller.
     */
    public static final int ICI_EXTRA = 26;
    public static final int LINK_Y = DETAIL_Y + 12;
    public static final int LINK_LABEL_W = 40;
    public static final int LINK_FIELD_W = 148;
    public static final int LINK_FIELD_H = 12;
    public static final int LINK_BUTTON_W = 48;
    public static final int ICI_FIRST_Y = LINK_Y + 16;
    public static final int ICI_SECOND_Y = ICI_FIRST_Y + 11;

    private BorderLinkLayout() {
    }

    /** How tall the window is, with Frames 7's status bar or without. */
    public static int height(final boolean statusBar) {
        return statusBar ? H_WITH_STATUS : H;
    }

    /** The same, taller for a gateway with an interdimensional port. */
    public static int height(final boolean statusBar, final boolean ici) {
        return height(statusBar) + (ici ? ICI_EXTRA : 0);
    }

    /** How far the rights and the rows under them move down: an interdimensional port's own rows. */
    public static int shift(final boolean ici) {
        return ici ? ICI_EXTRA : 0;
    }

    /** Where column {@code index} of the list starts in a window {@code wider} than the least, its room shared out. */
    public static int column(final int index, final int wider) {
        return COLUMNS[index] + wider * COLUMNS[index] / LIST_W;
    }

    /** Where a switch in the first or the second column of them starts, in such a window. */
    public static int checkX(final int column, final int wider) {
        return CHECK_X[column] + (column == 0 ? 0 : wider / 2);
    }

    /** The window as a layout, its solid parts and the longest of its words, for a test to check. */
    public static GuiLayout layout(final boolean statusBar) {
        return layout(statusBar, false);
    }

    /** The same, with an interdimensional port picked: its Link to row and two lines, and all under them lower. */
    public static GuiLayout layout(final boolean statusBar, final boolean ici) {
        final int shift = shift(ici);
        final GuiLayout l = new GuiLayout(W, height(statusBar, ici));
        l.text("header", HEADER_X, HEADER_Y, 48, 1.0f);
        l.box("ports", LIST_X, LIST_Y, LIST_W, LIST_H);
        l.text("detail", LIST_X, DETAIL_Y, 48, 1.0f);
        if (ici) {
            l.text("linkTo", LIST_X, LINK_Y + 2, 8, 1.0f);
            l.box("linkField", LIST_X + LINK_LABEL_W, LINK_Y, LINK_FIELD_W, LINK_FIELD_H);
            l.box("linkButton", LIST_X + LINK_LABEL_W + LINK_FIELD_W + 6, LINK_Y - 1, LINK_BUTTON_W, BUTTON_H);
            l.text("iciFirst", LIST_X, ICI_FIRST_Y, 48, 1.0f);
            l.text("iciSecond", LIST_X, ICI_SECOND_Y, 48, 1.0f);
        } else {
            l.text("info", LIST_X, INFO_Y, 48, 1.0f);
        }
        l.text("rights", LIST_X, RIGHTS_Y + shift, 40, 1.0f);
        for (int i = 0; i < RIGHTS; i++) {
            l.box("right" + i, CHECK_X[i % 2], CHECK_Y[i / 2] + shift, CHECK_W, CHECK_H);
        }
        l.box("relay", CHECK_X[0], SWITCHES_Y + shift, RELAY_W, CHECK_H);
        l.box("on", CHECK_X[1], SWITCHES_Y + shift, ON_W, CHECK_H);
        for (int i = 0; i < BUTTON_X.length; i++) {
            l.box("button" + i, BUTTON_X[i], BUTTONS_Y + shift, BUTTON_W, BUTTON_H);
        }
        if (statusBar) {
            l.box("status", 0, H + shift, W, STATUS_H);
        } else {
            l.text("footer", FOOTER_X, FOOTER_Y + shift, 18, 1.0f);
        }
        return l;
    }
}
