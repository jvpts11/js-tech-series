/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/**
 * How the Messenger looks on each kind of desktop, as the messengers of that system's day did, and the small pictures
 * and colours all of them share.
 */
@PaletteHolder
final class MessengerLook {

    /** Its smile, its clip, its picture, its nudge and the rest of its marks, a row a string. */
    static final String[] SMILE = {".XXXXX.", "XXXXXXX", "XX.X.XX", "XXXXXXX", "X.XXX.X", "XX...XX", ".XXXXX."};
    static final String[] SMILE_MARKS = {".......", ".......", "..X.X..", ".......", ".X...X.", "..XXX..", "......."};
    static final String[] CLIP = {"...XX..", "..X..X.", "..X..X.", ".X.X.X.", ".X.X.X.", ".X..X..", "..XX..."};
    static final String[] PIC = {"XXXXXXX", "X.....X", "X...X.X", "X.X...X", "XXXX.XX", "XXXXXXX"};
    static final String[] SHAKE = {"X.....X", ".X.X.X.", "X.XXX.X", "..XXX..", "X.XXX.X", ".X.X.X.", "X.....X"};
    static final String[] PLUS = {"...X...", "...X...", "...X...", "XXXXXXX", "...X...", "...X...", "...X..."};
    static final String[] CROWN = {"X..X..X", "XX.X.XX", "XXXXXXX", "XXXXXXX", ".XXXXX."};
    static final String[] LOCK = {"..XXX..", ".X...X.", ".X...X.", "XXXXXXX", "XXX.XXX", "XXX.XXX", "XXXXXXX"};
    static final String[] FIND = {".XXX...", "X...X..", "X...X..", "X...X..", ".XXX...", "....XX.", ".....XX"};
    static final String[] DOWN = {"X...X", ".X.X.", "..X.."};
    static final String[] ACROSS = {"X..", ".X.", "..X", ".X.", "X.."};
    static final String[] TICK = {"......X", ".....XX", "X...XX.", "XX.XX..", ".XXX...", "..X...."};
    static final String[] CROSS = {"X...X", ".X.X.", "..X..", ".X.X.", "X...X"};
    static final String[] TALK = {"XXXXXXX", "X.....X", "X.X.X.X", "X.....X", "XXXXXXX", ".XX....", ".X....."};

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/messenger",
            new Colours(0xFF34B44A, 0xFFE0402C, 0xFFE8A020, 0xFF9AA0A8, 0xFFF4C430, 0xFF4A3410, 0xFFD09A1A, 0xFFC8342A,
                    0xFFC04A1A, 0xFF1A7A3A, 0xFF1A3A9A, 0xFFA00000, 0xFF0000A0, 0xFF2A8A5A, 0xFFC0702A, 0xFF5A6AC0,
                    0xFF8A4A9A, 0xFF5AB84A, 0xFFFFF0CC, 0xFF8A4B00, 0xFFFFFFFF));
    /* What a player may write in, the reader's own colour first. */
    private static final Palette<Inks> INKS = Palettes.declare(JsComputers.MODID, "app/messenger_inks",
            new Inks(0xFF000000, 0xFFC02A2A, 0xFFD07018, 0xFF2A8A3A, 0xFF1A8A9A, 0xFF2A50C8, 0xFF8A3AB0, 0xFFC03A80));

    private MessengerLook() {
    }

    /** The way a Messenger is laid out. */
    enum Style {

        /** Frames XP's and 7's: a list of friends shaded blue, each conversation in a window with the two faces. */
        BUDDY,
        /** Frames 95's and the Unix desktops' of its time: a tree of names, and conversations all in text. */
        TREE,
        /** Quince's: a slim list, and conversations in balloons from each side. */
        GLASS,
        /** The free desktops': one window, the people as a tree beside a tab to each conversation. */
        TABS,
        /** Today's: one window, the conversations beside the one open, and who is in it beside that. */
        PANES;

        /** Whether a conversation has a window of its own, or the one window shows it. */
        boolean ownWindows() {
            return this == BUDDY || this == TREE || this == GLASS;
        }
    }

    static Style of(final OsSkin skin) {
        return switch (skin.form()) {
            case LUNA, AERO -> Style.BUDDY;
            case BEVEL, MOTIF, CTWM, OPEN_LOOK, ONE_BIT, PLATINUM -> Style.TREE;
            case PULP -> Style.GLASS;
            case KDE2, OXYGEN, GNOME1, CLEARLOOKS -> Style.TABS;
            case METRO, FLAT -> skin.quince() ? Style.GLASS
                    : skin.iconSet().startsWith("kde") || skin.iconSet().startsWith("cinnamon") ? Style.TABS
                    : Style.PANES;
        };
    }

    static Colours colours() {
        return PALETTE.get();
    }

    /** The colour a line was written in, or {@code own} for one with none. */
    static int ink(final int ink, final int own) {
        final Inks inks = INKS.get();
        return switch (ink) {
            case 1 -> inks.red();
            case 2 -> inks.orange();
            case 3 -> inks.green();
            case 4 -> inks.teal();
            case 5 -> inks.blue();
            case 6 -> inks.violet();
            case 7 -> inks.rose();
            default -> own;
        };
    }

    /** How many colours there are to write in, the reader's own among them. */
    static int inks() {
        return 8;
    }

    static int mood(final Mood mood) {
        final Colours c = PALETTE.get();
        return switch (mood) {
            case FREE -> c.free();
            case BUSY -> c.busy();
            case AWAY -> c.away();
            case OFF -> c.off();
        };
    }

    /** The colour of a room's tile, the same every time for the same room. */
    static int room(final String key) {
        final Colours c = PALETTE.get();
        return switch (Math.floorMod(key.hashCode(), 4)) {
            case 0 -> c.roomGreen();
            case 1 -> c.roomOrange();
            case 2 -> c.roomBlue();
            default -> c.roomViolet();
        };
    }

    /**
     * The colours that mean something on every system.
     *
     * @param free     available, then busy, away and not here
     * @param smile    a smile and its marks
     * @param crown    the mark of a room's owner
     * @param bad      what takes something away
     * @param asks     a friend asking
     * @param theirs   the name over what another said, and {@code mine} over one's own; the pair of the oldest systems
     * @param come     how far a file has come
     * @param nudge    a nudge's band and its words
     * @param light    words on a coloured ground
     */
    record Colours(int free, int busy, int away, int off, int smile, int smileMarks, int crown, int bad, int asks,
                   int theirs, int mine, int oldTheirs, int oldMine, int roomGreen, int roomOrange, int roomBlue,
                   int roomViolet, int come, int nudge, int nudgeInk, int light) {
    }

    private record Inks(int own, int red, int orange, int green, int teal, int blue, int violet, int rose) {
    }
}
