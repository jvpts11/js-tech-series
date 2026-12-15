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
 * The Floor Server's window, the rack's window cut to its one server: its front (the server's picture and the drive
 * bays laid as its model's trays, rows by columns), the power switch and the button that opens the server's assembly
 * under it, the card of the server on the right and the inventory below. The menu seats the bays from here and the
 * screen draws from here, so the two can never disagree.
 */
public final class FloorServerLayout {

    public static final int WIDTH = 268;
    public static final int HEIGHT = 238;
    public static final int HEADER_X = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_W = 256;
    public static final int TITLE_X = 10;
    public static final int TITLE_Y = 10;
    /** The front: where it starts and how wide it is; how tall depends on its rows of trays. */
    public static final int FRONT_X = 8;
    public static final int FRONT_Y = 26;
    public static final int FRONT_W = 180;
    /** The server's picture, at the front's left, its middle at the front's middle. */
    public static final int ICON_X = FRONT_X + 4;
    /** The first tray, and the pitch of every tray after it. */
    public static final int BAY_X = FRONT_X + 26;
    public static final int BAY_Y = FRONT_Y + 5;
    public static final int PITCH = 18;
    /** The buttons under the front, and the count of drives beside them. */
    public static final int POWER_W = 46;
    public static final int ASSEMBLY_X = FRONT_X + 50;
    public static final int ASSEMBLY_W = 74;
    public static final int BUTTON_H = 14;
    public static final int COUNT_X = FRONT_X + 130;
    /** The card of the server: its name, then a line each for its state, boot, system, network and array. */
    public static final int CARD_X = 192;
    public static final int CARD_Y = 26;
    public static final int CARD_W = 68;
    public static final int CARD_H = 122;
    public static final int CARD_LINES = 5;
    public static final int CARD_LINE_Y0 = CARD_Y + 25;
    public static final int CARD_LINE_PITCH = 19;
    public static final int INVENTORY_X = 8;
    public static final int INVENTORY_Y = 154;
    /** As many rows and columns of trays as a Floor Server's front ever shows. */
    public static final int MOST_ROWS = 3;
    public static final int MOST_COLUMNS = 8;

    private FloorServerLayout() {
    }

    /** How tall the front of a Floor Server with {@code rows} rows of trays is. */
    public static int frontHeight(final int rows) {
        return rows * PITCH + 8;
    }

    /** Where the power switch and the assembly button stand, under a front of {@code rows} rows. */
    public static int buttonsY(final int rows) {
        return FRONT_Y + frontHeight(rows) + 4;
    }

    /** The y of the card's line {@code index}, its label over its value. */
    public static int cardLineY(final int index) {
        return CARD_LINE_Y0 + index * CARD_LINE_PITCH;
    }

    /** The name of the slot of bay {@code index}. */
    public static String bay(final int index) {
        return "bay" + index;
    }

    /** The layout of a Floor Server whose front holds {@code rows} rows of {@code columns} trays. */
    public static GuiLayout layout(final int rows, final int columns) {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("header", HEADER_X, HEADER_Y, HEADER_W, 17);
        l.text("title", TITLE_X, TITLE_Y, 16, 1.0f);
        l.text("pill", HEADER_X + HEADER_W - 4 - Math.round(8 * GuiLayout.GLYPH_WIDTH), TITLE_Y, 8, 1.0f);
        // The front is drawn under its bays, so it is held to the window but not to the bays' room.
        l.textBox("front", FRONT_X, FRONT_Y, FRONT_W, frontHeight(rows));
        l.slot("icon", ICON_X, FRONT_Y + (frontHeight(rows) - 16) / 2);
        for (int i = 0; i < rows * columns; i++) {
            l.slot(bay(i), BAY_X + i % columns * PITCH, BAY_Y + i / columns * PITCH);
        }
        final int buttons = buttonsY(rows);
        l.box("power", FRONT_X, buttons, POWER_W, BUTTON_H);
        l.box("assembly", ASSEMBLY_X, buttons, ASSEMBLY_W, BUTTON_H);
        l.text("count", COUNT_X, buttons + 4, 14, 0.75f);
        l.box("card", CARD_X, CARD_Y, CARD_W, CARD_H);
        l.playerInventory(INVENTORY_X, INVENTORY_Y);
        return l;
    }
}
