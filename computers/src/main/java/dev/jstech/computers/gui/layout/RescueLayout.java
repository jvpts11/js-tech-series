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
 * Where the Rescue Stick puts things on the monitor's glass (computers/docs/design/storage-devices.md): first its boot
 * menu, the lifebuoy and the name over six choices, the count to the first and the keys; then its tools, a grey dialog
 * of nine tools on blue, the panel of what it found on the disks beside it, and the keys along the bottom.
 */
public final class RescueLayout {

    /** The monitor's glass the session fills. */
    public static final int WIDTH = 384;
    public static final int HEIGHT = 256;
    /** The boot menu. */
    public static final int LOGO_X = 20;
    public static final int LOGO_Y = 16;
    public static final int LOGO_SIZE = 26;
    public static final int TITLE_X = 56;
    public static final int TITLE_Y = 17;
    public static final float TITLE_SCALE = 1.75f;
    public static final int SUBTITLE_Y = 37;
    public static final int MENU_X = 20;
    public static final int MENU_Y = 54;
    public static final int MENU_W = WIDTH - 2 * MENU_X;
    public static final int MENU_ROW = 13;
    public static final int MENU_ROWS = 6;
    public static final int MENU_H = MENU_ROWS * MENU_ROW + 8;
    public static final int COUNT_Y = MENU_Y + MENU_H + 8;
    public static final int BAR_Y = COUNT_Y + 10;
    public static final int BAR_H = 3;
    public static final int KEYS_Y = BAR_Y + 10;
    public static final int MACHINE_Y = KEYS_Y + 10;
    /** The tools. */
    public static final int TOP_H = 9;
    public static final int DIALOG_X = 12;
    public static final int DIALOG_Y = 20;
    public static final int DIALOG_W = 198;
    public static final int DIALOG_H = 178;
    public static final int QUESTION_Y = DIALOG_Y + 12;
    public static final int TOOL_Y = DIALOG_Y + 24;
    public static final int TOOL_ROW = 12;
    public static final int TOOLS = 9;
    public static final int BUTTON_Y = DIALOG_Y + DIALOG_H - 16;
    public static final int BUTTON_W = 40;
    public static final int BUTTON_H = 10;
    public static final int OK_X = DIALOG_X + 28;
    public static final int CANCEL_X = DIALOG_X + DIALOG_W - 28 - BUTTON_W;
    public static final int PANEL_X = 220;
    public static final int PANEL_Y = DIALOG_Y;
    public static final int PANEL_W = WIDTH - PANEL_X - 10;
    public static final int PANEL_H = DIALOG_H;
    public static final int PANEL_ROW = 9;
    public static final int SAID_Y = DIALOG_Y + DIALOG_H + 8;
    public static final int KEYBAR_H = 10;
    public static final int KEYBAR_Y = HEIGHT - KEYBAR_H;
    /** The most characters a tool's name holds; the answer line under the dialog holds more. */
    public static final int TOOL_CHARS = 26;
    public static final int PANEL_CHARS = 26;
    public static final int SAID_CHARS = 62;

    private RescueLayout() {
    }

    /** The top of boot menu choice {@code index}. */
    public static int menuRowY(final int index) {
        return MENU_Y + 4 + index * MENU_ROW;
    }

    /** The top of tool {@code index}. */
    public static int toolY(final int index) {
        return TOOL_Y + index * TOOL_ROW;
    }

    /** The boot menu's pieces. */
    public static GuiLayout bootLayout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("logo", LOGO_X, LOGO_Y, LOGO_SIZE, LOGO_SIZE);
        l.text("title", TITLE_X, TITLE_Y, 12, TITLE_SCALE);
        l.text("subtitle", TITLE_X, SUBTITLE_Y, 52, 0.75f);
        l.box("menu", MENU_X, MENU_Y, MENU_W, MENU_H);
        l.text("count", MENU_X, COUNT_Y, 40, 0.75f);
        l.box("bar", MENU_X, BAR_Y, MENU_W, BAR_H);
        l.text("keys", MENU_X, KEYS_Y, 70, 0.75f);
        l.text("machine", MENU_X, MACHINE_Y, 70, 0.75f);
        return l;
    }

    /** The tools' pieces. */
    public static GuiLayout toolsLayout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("top", 0, 0, WIDTH, TOP_H);
        l.box("dialog", DIALOG_X, DIALOG_Y, DIALOG_W, DIALOG_H);
        l.box("panel", PANEL_X, PANEL_Y, PANEL_W, PANEL_H);
        l.text("said", DIALOG_X, SAID_Y, SAID_CHARS, 0.75f);
        l.box("keybar", 0, KEYBAR_Y, WIDTH, KEYBAR_H);
        return l;
    }
}
