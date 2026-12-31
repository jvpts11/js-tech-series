/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.core.gui.layout.GuiLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Where everything is on the window of a Mainframe's module: its picture at the left with the places of its parts in
 * it, five facts at the right, the Mainframe's rows under both, and at the foot the player's things and what the module
 * has to say. The menu seats its slots from here and the screen draws from here.
 */
public final class ModuleWindowLayout {

    public static final int WIDTH = 368;
    public static final int HEADER_X = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_W = 356;
    public static final int HEADER_H = 15;
    /** The picture. */
    public static final int ART_X = 8;
    public static final int ART_Y = 27;
    public static final int ART_W = 240;
    private static final int ART_H = 104;
    private static final int TAPE_ART_H = 118;
    /** The facts. */
    public static final int FACT_X = 254;
    public static final int FACT_W = 106;
    public static final int FACT_H = 19;
    public static final int FACT_PITCH = 21;
    public static final int FACTS = 5;
    /** The tape drive, in the facts' place, over the two facts a Tape Library has. */
    public static final int DRIVE_H = 72;
    public static final int TAPE_FACTS_Y = 76;
    public static final int TAPE_FACTS = 2;
    /** The Mainframe's rows. */
    public static final int ROW_X = 8;
    public static final int ROW_W = 352;
    public static final int ROW_H = 24;
    public static final int PLACE_W = 22;
    public static final int PLACE_H = 16;
    public static final int PLACE_PITCH = 24;
    public static final int MAINFRAME_W = 28;
    /** The player's things, their first slot's item. */
    public static final int INVENTORY_X = 9;
    /** What the module has to say. */
    public static final int NOTE_X = 178;
    public static final int NOTE_W = 182;
    public static final int NOTE_H = 78;
    /** A button at the foot of the note, and the two under the I/O Module's tray. */
    public static final int NOTE_BUTTON_W = 172;
    public static final int BUTTON_H = 13;
    public static final int TRAY_BUTTON_X = 12;
    public static final int TRAY_BUTTON_Y = 66;
    public static final int TRAY_BUTTON_W = 64;
    public static final int TRAY_BUTTON_PITCH = 68;
    /** A Storage Module's bays, across its picture. */
    public static final int BAY_X = 8;
    public static final int BAY_PITCH = 38;
    /** A Card Expansion Module's slots, across its picture. */
    public static final int CARD_X = 14;
    public static final int CARD_Y = 26;
    public static final int CARD_PITCH = 32;
    /** A Memory Expansion Module's drawers, down its picture, four sticks in each and the second one a little out. */
    public static final int DRAWERS = 4;
    public static final int DRAWER_PITCH = 24;
    public static final int DRAWER_OUT = 10;
    public static final int STICKS = 4;
    public static final int STICK_X = 56;
    public static final int STICK_PITCH = 36;
    /** A Tape Library's shelves, five down each side of its rail. */
    public static final int SHELVES = 5;
    public static final int SHELF_X = 4;
    public static final int SHELF_PITCH_X = 128;
    /** An I/O Module's two bays and its ports. */
    public static final int TRAY_X = 66;
    public static final int TRAY_Y = 35;
    public static final int SECOND_BAY_X = 118;
    public static final int SECOND_BAY_Y = 83;
    public static final int PORT_X = 162;
    public static final int PORT_Y = 20;
    public static final int PORT_PITCH_X = 38;
    public static final int PORT_PITCH_Y = 30;

    private ModuleWindowLayout() {
    }

    /** How tall the picture of a module of that kind is. */
    public static int artH(final MainframeModuleKind kind) {
        return kind == MainframeModuleKind.TAPE_LIBRARY ? TAPE_ART_H : ART_H;
    }

    public static int height(final MainframeModuleKind kind) {
        return ART_Y + artH(kind) + 121;
    }

    public static int rowY(final MainframeModuleKind kind) {
        return ART_Y + artH(kind) + 7;
    }

    public static int inventoryY(final MainframeModuleKind kind) {
        return ART_Y + artH(kind) + 34;
    }

    public static int noteY(final MainframeModuleKind kind) {
        return inventoryY(kind) - 1;
    }

    /** Where drawer {@code drawer}'s sticks begin across the picture. */
    public static int drawerX(final int drawer) {
        return drawer == 1 ? DRAWER_OUT : 0;
    }

    /** How far down the picture shelf {@code shelf} of a side is. */
    public static int shelfY(final int shelf) {
        return 3 + shelf * 23 - shelf / 3;
    }

    /** Where place {@code place} of a row is across the window, from 1, on the left or the right of the Mainframe. */
    public static int placeX(final boolean left, final int place) {
        final int middle = ROW_X + ROW_W / 2;
        final int out = MAINFRAME_W / 2 + 4 + (place - 1) * PLACE_PITCH;
        return left ? middle - out - PLACE_W : middle + out;
    }

    /** Where each part a module of that kind holds sits, its item's corner, in the order of its places. */
    public static List<GuiLayout.SlotPosition> parts(final MainframeModuleKind kind) {
        final List<GuiLayout.SlotPosition> out = new ArrayList<>();
        switch (kind) {
            case STORAGE -> {
                for (int bay = 0; bay < kind.places(); bay++) {
                    out.add(at(BAY_X + 9 + bay * BAY_PITCH, 30));
                }
            }
            case CARD_EXPANSION -> {
                for (int slot = 0; slot < kind.places(); slot++) {
                    out.add(at(CARD_X + slot * CARD_PITCH, CARD_Y));
                }
            }
            case MEMORY_EXPANSION -> {
                for (int bank = 0; bank < kind.places(); bank++) {
                    final int drawer = bank / STICKS;
                    out.add(at(STICK_X + bank % STICKS * STICK_PITCH + drawerX(drawer), 8 + drawer * DRAWER_PITCH));
                }
            }
            case TAPE_LIBRARY -> {
                for (int tape = 0; tape < kind.places(); tape++) {
                    out.add(at(SHELF_X + tape / SHELVES * SHELF_PITCH_X + 3, shelfY(tape % SHELVES) + 2));
                }
            }
            case IO -> {
                out.add(at(TRAY_X, TRAY_Y));
                out.add(at(SECOND_BAY_X, SECOND_BAY_Y));
                for (int port = 0; port < 4; port++) {
                    out.add(at(PORT_X + port % 2 * PORT_PITCH_X, PORT_Y + port / 2 * PORT_PITCH_Y));
                }
            }
            default -> {
            }
        }
        return out;
    }

    /** The window of a module of that kind, as its menu seats its slots from it and the tests check it. */
    public static GuiLayout layout(final MainframeModuleKind kind) {
        final GuiLayout l = new GuiLayout(WIDTH, height(kind));
        l.textBox("header", HEADER_X, HEADER_Y, HEADER_W, HEADER_H);
        l.textBox("art", ART_X, ART_Y, ART_W, artH(kind));
        final List<GuiLayout.SlotPosition> parts = parts(kind);
        for (int i = 0; i < parts.size(); i++) {
            l.slot("part" + i, parts.get(i).x(), parts.get(i).y());
        }
        final boolean tape = kind == MainframeModuleKind.TAPE_LIBRARY;
        if (tape) {
            l.box("drive", FACT_X, ART_Y, FACT_W, DRIVE_H);
        }
        for (int i = 0; i < (tape ? TAPE_FACTS : FACTS); i++) {
            l.box("fact" + i, FACT_X, ART_Y + (tape ? TAPE_FACTS_Y : 0) + i * FACT_PITCH, FACT_W, FACT_H);
        }
        l.box("row", ROW_X, rowY(kind), ROW_W, ROW_H);
        l.box("note", NOTE_X, noteY(kind), NOTE_W, NOTE_H);
        l.playerInventory(INVENTORY_X, inventoryY(kind));
        return l;
    }

    private static GuiLayout.SlotPosition at(final int x, final int y) {
        return new GuiLayout.SlotPosition(ART_X + x, ART_Y + y);
    }
}
