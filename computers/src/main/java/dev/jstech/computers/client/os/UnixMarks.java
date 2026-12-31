/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.UnixTheme;
import java.util.EnumMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * The small signs GNOME, KDE Plasma and Cinnamon draw on their panels and in their menus, a pixel to each letter, and
 * the mark each distribution puts on the button that opens its menu.
 */
final class UnixMarks {

    static final String[] FIND = {".XXX...", "X...X..", "X...X..", "X...X..", ".XXX...", "....XX.", ".....XX"};
    static final String[] LEFT = {"..X", ".X.", "X..", ".X.", "..X"};
    static final String[] RIGHT = {"X..", ".X.", "..X", ".X.", "X.."};
    static final String[] DOWN = {"X...X", ".X.X.", "..X.."};
    static final String[] UP = {"..X..", ".X.X.", "X...X"};
    static final String[] LINES = {"XXXXX", ".....", "XXXXX", ".....", "XXXXX"};
    /** Every program there is, as the dock's last button and the views of a folder show it. */
    static final String[] GRID = {"XX.XX.XX", "XX.XX.XX", "........", "XX.XX.XX", "XX.XX.XX", "........", "XX.XX.XX",
        "XX.XX.XX"};
    static final String[] VIEWS = {"XX.XX.XX", "XX.XX.XX", "........", "XX.XX.XX", "XX.XX.XX"};
    static final String[] LOCK = {".XXX.", "X...X", "XXXXX", "XXXXX", "XXXXX"};
    static final String[] LEAVE = {"..XX.", "...XX", "XXXXX", "...XX", "..XX."};
    static final String[] TURN = {".XXX.", "X...X", "X.XXX", "X..X.", ".XX.."};
    static final String[] PIN = {".XXX.", ".XXX.", "XXXXX", "..X..", "..X.."};
    static final String[] HOUSE = {"..X..", ".XXX.", "XXXXX", ".X.X.", ".X.X."};
    /** How hard the desktop works at its effects: GNOME's performance. */
    static final String[] METER = {".X...", "XXXXX", "...X.", "XXXXX"};
    /** How the machine is, on Cinnamon's panel. */
    static final String[] STATUS = {"XXXXX", "X.X.X", "XXXXX", "..X.."};
    static final String[] CLOCK = {".XXX.", "X.X.X", "X.XXX", ".XXX."};
    static final String[] STAR = {"..X..", "XXXXX", ".XXX.", "X...X"};

    /** Linux Mint's letters, drawn on the green square of its menu. */
    static final String[] MINT = {"X.XX.XX", "XX.XX.X", "X..X..X", "X..X..X", "X..X..X"};
    /** Cinnamon's own, where no distribution puts one. */
    static final String[] CINNAMON = {"..XXX..", ".X...X.", "X..X..X", "X.X.X.X", "XX...XX", ".X...X.", "..XXX.."};

    private static final Map<UnixTheme, String[]> OF_THEME = ofThemes();

    private UnixMarks() {
    }

    /** The mark of the distribution whose theme that is, or null for a theme of the desktop's own. */
    @Nullable
    static String[] of(final UnixTheme theme) {
        return OF_THEME.get(theme);
    }

    private static Map<UnixTheme, String[]> ofThemes() {
        final Map<UnixTheme, String[]> out = new EnumMap<>(UnixTheme.class);
        out.put(UnixTheme.UBUNTU, new String[] {"...XXX.", "..X...X", ".XX...X", "XX....X", ".XX...X", "..X...X",
            "...XXX."});
        out.put(UnixTheme.DEBIAN, new String[] {"..XXXX.", ".X....X", "X..XX.X", "X.X...X", "X.X..X.", ".X.XX..",
            "..X...."});
        out.put(UnixTheme.FEDORA, new String[] {"...XXX.", "..X...X", "..X....", ".XXXX..", "..X....", "X.X....",
            ".XX...."});
        out.put(UnixTheme.MINT, MINT);
        out.put(UnixTheme.NIXOS, new String[] {"X..X..X", ".X.X.X.", "..XXX..", "XXXXXXX", "..XXX..", ".X.X.X.",
            "X..X..X"});
        out.put(UnixTheme.ARCH, new String[] {"...X...", "...X...", "..XXX..", "..X.X..", ".XX.XX.", ".X...X.",
            "XX...XX"});
        out.put(UnixTheme.GENTOO, new String[] {".XXX...", "X...XX.", "X.X...X", ".X...X.", "..X.X..", ".X.X...",
            "XXX...."});
        out.put(UnixTheme.CACHYOS, new String[] {"X..X...", ".X..X..", "..X..X.", "...X..X", "..X..X.", ".X..X..",
            "X..X..."});
        out.put(UnixTheme.FREEBSD, new String[] {"X.....X", "XX...XX", ".XXXXX.", "XX.X.XX", "XXXXXXX", ".XX.XX.",
            "..XXX.."});
        out.put(UnixTheme.OPENBSD, new String[] {".X.X.X.", "X.XXX.X", ".XXXXX.", "XX.XXXX", ".XXXXX.", "X.XXX.X",
            ".X.X.X."});
        out.put(UnixTheme.SOLARIX, new String[] {"X..X..X", ".X...X.", "..XXX..", "X.XXX.X", "..XXX..", ".X...X.",
            "X..X..X"});
        return Map.copyOf(out);
    }
}
