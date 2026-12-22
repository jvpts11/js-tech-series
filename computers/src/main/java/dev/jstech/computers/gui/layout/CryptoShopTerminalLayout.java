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
 * The Crypto Shop Terminal's window, as approved: the header with the shop's and the terminal's names; on the left
 * the tabs and what the terminal sells (or buys, or holds for an OpenSouk buyer), a row each; on the right the basket,
 * its total, the wallet on the stick and the button; under them the player's inventory, the tray and the stick's
 * slot, and what was sold today and whose shop it is. Pure: the screen draws from it, the menu places its slots by it.
 */
public final class CryptoShopTerminalLayout {

    public static final int WIDTH = 270;
    public static final int HEIGHT = 255;
    public static final int HEADER_X = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_W = 258;
    public static final int HEADER_H = 16;
    public static final int TITLE_X = 10;
    public static final int TITLE_Y = 11;
    /** The list on the left: its panel, its tabs, its caption and its rows. */
    public static final int LIST_X = 9;
    public static final int LIST_Y = 29;
    public static final int LIST_W = 127;
    public static final int LIST_H = 137;
    public static final int TAB_Y = 34;
    public static final int TAB_H = 9;
    public static final int CAPTION_Y = 47;
    public static final int ROW_Y = 54;
    public static final int ROW_PITCH = 18;
    public static final int ROW_H = 17;
    public static final int ROWS = 6;
    /** The basket on the right. */
    public static final int BASKET_X = 140;
    public static final int BASKET_Y = 29;
    public static final int BASKET_W = 121;
    public static final int BASKET_H = 137;
    public static final int BASKET_ROW_Y = 42;
    public static final int BASKET_PITCH = 13;
    public static final int BASKET_ROWS = 2;
    public static final int RULE_Y = 72;
    public static final int TOTAL_Y = 78;
    public static final int WALLET_CAPTION_Y = 94;
    public static final int WALLET_Y = 102;
    public static final int BUTTON_X = 144;
    public static final int BUTTON_Y = 111;
    public static final int BUTTON_W = 113;
    public static final int BUTTON_H = 12;
    public static final int HINT_Y = 129;
    /** The inventory, the tray and the stick's slot, and the two boxes under them. */
    public static final int INVENTORY_X = 9;
    public static final int INVENTORY_Y = 174;
    public static final int TRAY_X = 178;
    public static final int SLOT_Y = 184;
    public static final int STICK_X = 238;
    public static final int SLOT_CAPTION_Y = 175;
    public static final int BOX_X = 177;
    public static final int BOX_W = 86;
    public static final int BOX_H = 20;
    public static final int SOLD_Y = 206;
    public static final int SHOP_Y = 230;
    public static final int TRAY = 3;
    private static final int SLOT = 18;

    private CryptoShopTerminalLayout() {
    }

    /** The window's parts, the slots where the menu puts them. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("header", HEADER_X, HEADER_Y, HEADER_W, HEADER_H);
        l.box("list", LIST_X, LIST_Y, LIST_W, LIST_H);
        l.box("basket", BASKET_X, BASKET_Y, BASKET_W, BASKET_H);
        l.text("title", TITLE_X, TITLE_Y, 20, 0.75f);
        // The shop's and the terminal's names, right-aligned to the header's end: twenty letters fit.
        l.text("terminal", HEADER_X + HEADER_W - 95, TITLE_Y, 20, 0.75f);
        l.text("caption", LIST_X + 4, CAPTION_Y, 10, 0.75f);
        for (int row = 0; row < ROWS; row++) {
            l.text("row_" + row, LIST_X + 21, ROW_Y + row * ROW_PITCH + 2, 16, 0.75f);
        }
        l.text("total", BASKET_X + 4, TOTAL_Y, 6, 0.75f);
        l.text("wallet", BASKET_X + 4, WALLET_Y, 26, 0.75f);
        for (int i = 0; i < TRAY; i++) {
            l.slot("tray_" + i, TRAY_X + i * SLOT, SLOT_Y);
        }
        l.slot("stick", STICK_X, SLOT_Y);
        l.box("sold", BOX_X, SOLD_Y, BOX_W, BOX_H);
        l.box("shop", BOX_X, SHOP_Y, BOX_W, BOX_H);
        l.playerInventory(INVENTORY_X, INVENTORY_Y);
        return l;
    }
}
