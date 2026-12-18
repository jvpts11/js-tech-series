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
 * The geometry of Postie, the API explorer (computers/docs/design/internet.md), in window units from its content's
 * top left: the collections down the left, and on the right the request (its method, its address and Send, then its
 * four tabs over what each holds) above the response (its status line, its three tabs, and what the chosen one
 * shows). The window and its test both read it.
 */
public final class PostieLayout {

    public static final int PAD = 4;
    public static final int LIST_W = 112;
    public static final int ROW_H = 12;
    public static final int BOX_H = 12;
    public static final int METHOD_W = 42;
    public static final int SEND_W = 40;
    public static final int TAB_H = 11;
    /** The request: its address bar, its tabs, and the rows a tab holds. */
    public static final int BAR_Y = PAD;
    public static final int TABS_Y = BAR_Y + BOX_H + 6;
    public static final int PANE_Y = TABS_Y + TAB_H + 3;
    public static final int PANE_ROWS = 4;
    public static final int PANE_ROW = 14;
    /** The response: its status line, its tabs, and its box. */
    public static final int STATUS_Y = PANE_Y + PANE_ROWS * PANE_ROW + 4;
    public static final int RESPONSE_TABS_Y = STATUS_Y + 12;
    public static final int RESPONSE_Y = RESPONSE_TABS_Y + TAB_H + 3;
    public static final int LINE_H = 9;
    /** The smallest window that holds it all. */
    public static final int MIN_WIDTH = 360;
    public static final int MIN_HEIGHT = RESPONSE_Y + 5 * LINE_H + PAD;

    private PostieLayout() {
    }

    /** Where the right side starts, past the collections. */
    public static int rightX() {
        return LIST_W + PAD * 2;
    }

    /** Where the address starts, after the method. */
    public static int urlX() {
        return rightX() + METHOD_W + PAD;
    }

    /** How wide the address runs in a window {@code width} wide, leaving room for Send. */
    public static int urlW(final int width) {
        return width - urlX() - SEND_W - 2 * PAD;
    }

    /** Where Send starts in a window {@code width} wide. */
    public static int sendX(final int width) {
        return width - SEND_W - PAD;
    }

    /** Where a tab starts, its index among {@code widths} measured from the right side. */
    public static int tabX(final int[] widths, final int index) {
        int x = rightX();
        for (int i = 0; i < index; i++) {
            x += widths[i] + 2;
        }
        return x;
    }

    /** How wide a key's field runs, and where its value's starts, in a window {@code width} wide. */
    public static int keyW(final int width) {
        return (width - rightX() - PAD) * 2 / 5;
    }

    public static int valueX(final int width) {
        return rightX() + keyW(width) + PAD;
    }

    /** Every piece in a window {@code width} by {@code height}: boxes solid, the status line as text. */
    public static GuiLayout layout(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        l.box("collections", PAD, PAD, LIST_W, height - 2 * PAD);
        l.box("method", rightX(), BAR_Y, METHOD_W, BOX_H);
        l.box("url", urlX(), BAR_Y, urlW(width), BOX_H);
        l.box("send", sendX(width), BAR_Y, SEND_W, BOX_H);
        l.box("tabs", rightX(), TABS_Y, width - rightX() - PAD, TAB_H);
        for (int row = 0; row < PANE_ROWS; row++) {
            final int y = PANE_Y + row * PANE_ROW;
            l.box("key-" + row, rightX(), y, keyW(width), BOX_H);
            l.box("value-" + row, valueX(width), y, width - valueX(width) - PAD, BOX_H);
        }
        l.text("status", rightX(), STATUS_Y, 40, 1.0f);
        l.box("response-tabs", rightX(), RESPONSE_TABS_Y, width - rightX() - PAD, TAB_H);
        l.box("response", rightX(), RESPONSE_Y, width - rightX() - PAD, height - RESPONSE_Y - PAD);
        return l;
    }
}
