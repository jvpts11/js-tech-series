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
 * The immersion tank's screen (computers/docs/design/servers-and-racks.md): its header with its name and state; on the
 * left its picture, the eight seats along the top over the tub where the servers stand in the fluid, its level's
 * gauge at the side; on the right its power button over four readouts (heat against budget, level, fluid
 * temperature, where the heat goes); under them the player's inventory, the PUMP and HEAT LINE switches and the lamps.
 * The menu seats its slots from here and the screen draws from here.
 */
public final class ImmersionTankLayout {

    public static final int WIDTH = 268;
    public static final int HEIGHT = 240;
    public static final int SEATS = 8;
    /** The header strip. */
    public static final int HEADER_X = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_W = 256;
    public static final int HEADER_H = 15;
    /** Where the name well ends, short of the right column. */
    public static final int WELL_RIGHT = 182;
    /** The right column: the power button, then the readouts under it. */
    public static final int RIGHT_X = 188;
    public static final int RIGHT_W = 72;
    public static final int POWER_Y = 26;
    public static final int POWER_H = 16;
    public static final int READOUT_Y = 46;
    public static final int READOUT_PITCH = 20;
    public static final int READOUT_H = 18;
    public static final int READOUTS = 4;
    /** The picture's panel. */
    public static final int PICTURE_X = 8;
    public static final int PICTURE_Y = 30;
    public static final int PICTURE_W = 174;
    public static final int PICTURE_H = 120;
    /** The seats along the top of the picture, where a server's item sits. */
    public static final int SEAT_X = 22;
    public static final int SEAT_Y = 43;
    public static final int SEAT_PITCH = 18;
    /** The tub the servers stand in, inside the picture. */
    public static final int TUB_X0 = 18;
    public static final int TUB_Y0 = 62;
    public static final int TUB_X1 = 166;
    public static final int TUB_Y1 = 144;
    /** The level's gauge on the tub's side. */
    public static final int GAUGE_X = 172;
    public static final int GAUGE_Y = 76;
    public static final int GAUGE_W = 5;
    /** The player's inventory, its first slot's item. */
    public static final int INVENTORY_X = 9;
    public static final int INVENTORY_Y = 157;
    /** The service panel beside the inventory: the two switches and the lamps under them. */
    public static final int SERVICE_X = 176;
    public static final int SERVICE_W = 84;
    public static final int PUMP_Y = 155;
    public static final int HEAT_LINE_Y = 171;
    public static final int SWITCH_H = 13;
    public static final int LAMPS_Y = 190;
    public static final int LAMPS_H = 20;

    private ImmersionTankLayout() {
    }

    /** Where seat {@code seat}'s server item sits. */
    public static GuiLayout.SlotPosition seat(final int seat) {
        return new GuiLayout.SlotPosition(SEAT_X + seat * SEAT_PITCH, SEAT_Y);
    }

    /** Readout {@code index} under the power button. */
    public static int readoutY(final int index) {
        return READOUT_Y + index * READOUT_PITCH;
    }

    /**
     * The layout the menu seats its slots from and the tests check: the seats {@code seat<i>}, the right column, the
     * service panel and the inventory as solids, the picture and the header's words as bounds.
     */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.textBox("header", HEADER_X, HEADER_Y, HEADER_W, HEADER_H);
        l.textBox("picture", PICTURE_X, PICTURE_Y, PICTURE_W, PICTURE_H);
        for (int i = 0; i < SEATS; i++) {
            final GuiLayout.SlotPosition at = seat(i);
            l.slot("seat" + i, at.x(), at.y());
        }
        l.box("power", RIGHT_X, POWER_Y, RIGHT_W, POWER_H);
        for (int i = 0; i < READOUTS; i++) {
            l.box("readout" + i, RIGHT_X, readoutY(i), RIGHT_W, READOUT_H);
        }
        l.box("pump", SERVICE_X, PUMP_Y, SERVICE_W, SWITCH_H);
        l.box("heat_line", SERVICE_X, HEAT_LINE_Y, SERVICE_W, SWITCH_H);
        l.box("lamps", SERVICE_X, LAMPS_Y, SERVICE_W, LAMPS_H);
        l.playerInventory(INVENTORY_X, INVENTORY_Y);
        return l;
    }
}
