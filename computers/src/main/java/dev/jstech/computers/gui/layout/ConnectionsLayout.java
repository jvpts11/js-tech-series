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
 * GNOME's Connections (computers/docs/design/programs.md), from its content's top left. Its list: the address with
 * Connect, then the network's computers a row each. Its session: a band with the way back, the computer's name and
 * what the line gives, then the session under it.
 */
public final class ConnectionsLayout {

    public static final int WIDTH = 360;
    public static final int HEIGHT = 260;
    public static final int MIN_WIDTH = 300;
    public static final int MIN_HEIGHT = 200;
    public static final int PAD = 6;
    public static final int BAND_H = 15;
    public static final int BACK = 12;
    public static final int FIELD_Y = BAND_H + 6;
    public static final int FIELD_H = 12;
    public static final int CONNECT_W = 52;
    public static final int LIST_Y = FIELD_Y + FIELD_H + 6;
    public static final int ROW = 20;
    private static final int TITLE_CHARS = 12;
    private static final int ROW_CHARS = 40;
    private static final int BAND_CHARS = 44;

    private ConnectionsLayout() {
    }

    /** How many computers the list shows in a window {@code height} high. */
    public static int rows(final int height) {
        return Math.max(0, (height - LIST_Y - PAD) / ROW);
    }

    /** The list, at that size. */
    public static GuiLayout listLayout(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        l.text("title", width / 2 - TITLE_CHARS * 3, 3, TITLE_CHARS, 1.0f);
        l.box("address", PAD, FIELD_Y, width - 2 * PAD - CONNECT_W - 4, FIELD_H);
        l.box("connect", width - PAD - CONNECT_W, FIELD_Y, CONNECT_W, FIELD_H);
        for (int row = 0; row < rows(height); row++) {
            l.box("row-" + row, PAD, LIST_Y + row * ROW, width - 2 * PAD, ROW - 2);
        }
        return l;
    }

    /** The session, at that size. */
    public static GuiLayout sessionLayout(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        l.box("back", 4, (BAND_H - BACK) / 2, BACK, BACK);
        l.text("name", 4 + BACK + 8, 3, BAND_CHARS, 1.0f);
        l.box("session", 0, BAND_H + 1, width, height - BAND_H - 1);
        return l;
    }
}
