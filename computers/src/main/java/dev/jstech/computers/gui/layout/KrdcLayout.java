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
 * KRDC's window (computers/docs/design/programs.md), from its content's top left: the menus, the toolbar, the
 * protocol with the address and Connect, the session's tab, the session itself, and the status line at the foot.
 */
public final class KrdcLayout {

    public static final int WIDTH = 420;
    public static final int HEIGHT = 270;
    public static final int MIN_WIDTH = 400;
    public static final int MIN_HEIGHT = 200;
    public static final int PAD = 4;
    public static final int MENU_Y = 2;
    public static final int TOOL_Y = 13;
    public static final int TOOL_H = 12;
    public static final int TOOL_GAP = 3;
    /** The toolbar's buttons: New Connection, Full Screen, View Only, Screenshot and Disconnect. */
    public static final int TOOLS = 5;
    public static final int SQUARE = 6;
    public static final int RULE_Y = TOOL_Y + TOOL_H + 2;
    public static final int ADDRESS_Y = RULE_Y + 3;
    public static final int FIELD_H = 12;
    public static final int PROTOCOL_W = 30;
    public static final int CONNECT_W = 44;
    public static final int TAB_Y = ADDRESS_Y + FIELD_H + 4;
    public static final int TAB_H = 11;
    public static final int TAB_W = 96;
    public static final int SESSION_Y = TAB_Y + TAB_H;
    public static final int STATUS_H = 11;
    /** The menus: File, View, Settings and Help. */
    public static final int MENUS = 4;
    public static final int MENU_GAP = 10;
    private static final int[] TOOL_WIDTHS = {92, 76, 66, 70, 70};
    /* The menus' words, as wide as each is in characters. */
    private static final int[] MENU_CHARS = {4, 4, 8, 4};
    private static final int CHAR_W = 6;
    private static final int STATUS_CHARS = 56;

    private KrdcLayout() {
    }

    /** How wide the toolbar's {@code n}th button is. */
    public static int toolW(final int n) {
        return TOOL_WIDTHS[n];
    }

    /** Where the toolbar's {@code n}th button starts. */
    public static int toolX(final int n) {
        int x = PAD;
        for (int i = 0; i < n; i++) {
            x += TOOL_WIDTHS[i] + TOOL_GAP;
        }
        return x;
    }

    /** Where the {@code n}th menu's word starts. */
    public static int menuX(final int n) {
        int x = PAD + 2;
        for (int i = 0; i < n; i++) {
            x += MENU_CHARS[i] * CHAR_W + MENU_GAP;
        }
        return x;
    }

    /** Where the address field starts. */
    public static int fieldX() {
        return PAD + PROTOCOL_W + 4;
    }

    /** How wide the address field is, in a window {@code width} wide. */
    public static int fieldW(final int width) {
        return width - fieldX() - CONNECT_W - 4 - PAD;
    }

    /** Where Connect starts, in a window {@code width} wide. */
    public static int connectX(final int width) {
        return width - PAD - CONNECT_W;
    }

    /** How high the session is, in a window {@code height} high. */
    public static int sessionH(final int height) {
        return height - SESSION_Y - STATUS_H;
    }

    /** Every piece of the window at that size. */
    public static GuiLayout layout(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        for (int n = 0; n < MENUS; n++) {
            l.text("menu-" + n, menuX(n), MENU_Y, MENU_CHARS[n], 1.0f);
        }
        for (int n = 0; n < TOOLS; n++) {
            l.box("tool-" + n, toolX(n), TOOL_Y, TOOL_WIDTHS[n], TOOL_H);
        }
        l.box("protocol", PAD, ADDRESS_Y, PROTOCOL_W, FIELD_H);
        l.box("address", fieldX(), ADDRESS_Y, fieldW(width), FIELD_H);
        l.box("connect", connectX(width), ADDRESS_Y, CONNECT_W, FIELD_H);
        l.box("tab", PAD, TAB_Y, TAB_W, TAB_H);
        l.box("session", PAD, SESSION_Y, width - 2 * PAD, sessionH(height));
        l.text("status", PAD + 2, height - STATUS_H + 2, STATUS_CHARS, 1.0f);
        return l;
    }
}
