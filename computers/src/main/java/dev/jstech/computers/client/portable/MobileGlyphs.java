/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/**
 * The small marks of the portables' settings, quick settings, clocks and players, drawn mark by mark as the approved
 * pictures drew them: rows of {@code X}, a pixel each, which {@link MobileCanvas#glyph} draws in any colour.
 */
final class MobileGlyphs {

    static final String[] WIFI = {"..XXXXX..", ".X.....X.", "X..XXX..X", "..X...X..", "....X...."};
    static final String[] BELL = {"...X...", "..XXX..", ".XXXXX.", ".XXXXX.", "XXXXXXX", "...X..."};
    static final String[] SPEAKER = {"...X.", "..XX.", "XXXX.", "XXXX.", "..XX.", "...X."};
    static final String[] MUTED = {"...X..X", "..XX.X.", "XXXXX..", "XXXXX..", "..XX.X.", "...X..X"};
    static final String[] SUN = {"X..X..X", "..XXX..", "X.XXX.X", "..XXX..", "X..X..X"};
    static final String[] SMALL_SUN = {"..X..", ".XXX.", "XXXXX", ".XXX.", "..X.."};
    static final String[] IMAGE = {"XXXXXXX", "X.....X", "X..X..X", "X.XXX.X", "XXXXXXX"};
    static final String[] LOCK = {".XXX.", "X...X", "XXXXX", "XX.XX", "XXXXX"};
    static final String[] BATTERY = {"XXXXXX.", "X....XX", "X....XX", "XXXXXX."};
    static final String[] HAND = {".X.X.", ".X.X.", "XXXXX", "XXXXX", ".XXX."};
    static final String[] DRIVE = {"XXXXXXX", "X.....X", "XXXXXXX", "X.XX..X", "XXXXXXX"};
    static final String[] GEAR = {".X.X.", "XXXXX", "XX.XX", "XXXXX", ".X.X."};
    static final String[] HAMMER = {"XXXX.", "XXXX.", "..X..", "..X..", "..X.."};
    static final String[] INFO = {"..X..", ".....", ".XX..", "..X..", ".XXX."};
    static final String[] CLOCK = {".XXX.", "X.X.X", "X.XXX", "X...X", ".XXX."};
    static final String[] PIN = {".XXX.", "X...X", "X...X", ".X.X.", "..X.."};
    static final String[] PLAY = {"X...", "XX..", "XXX.", "XX..", "X..."};
    static final String[] PAUSE = {"XX.XX", "XX.XX", "XX.XX", "XX.XX", "XX.XX"};
    static final String[] PREVIOUS = {"X..X", "X.XX", "XXXX", "X.XX", "X..X"};
    static final String[] NEXT = {"X..X", "XX.X", "XXXX", "XX.X", "X..X"};
    static final String[] SHUFFLE = {"XX..XX", "..XX..", "..XX..", "XX..XX"};
    static final String[] REPEAT = {".XXXX.", "X....X", "X....X", ".XXX.X", "....XX"};
    static final String[] SHARE = {"..X..", ".XXX.", "..X..", "X.X.X", "XXXXX"};
    static final String[] TRASH = {"XXXXX", ".XXX.", ".X.X.", ".X.X.", ".XXX."};
    static final String[] FLASH = {"..XX", ".XX.", "XXXX", ".XX.", "XX.."};
    static final String[] ROTATE = {".XXX.", "X...X", "X..XX", "X...X", ".XXX."};
    static final String[] MOON = {".XXX.", "XX...", "XX...", "XX...", ".XXX."};
    static final String[] LEAF = {"..XXX", ".XXXX", "XXXX.", "XXX..", "X...."};
    static final String[] RECORD = {".XXX.", "XXXXX", "XXXXX", "XXXXX", ".XXX."};
    static final String[] CAST = {"XXXXX", "X...X", "X.X.X", "..X..", ".XXX."};
    static final String[] SEARCH = {".XX..", "X..X.", "X..X.", ".XX..", "...XX"};
    static final String[] BACK = {"..X", ".X.", "X..", ".X.", "..X"};
    static final String[] CROSS = {"X.X", ".X.", "X.X"};
    static final String[] TICK = {"....X", "...X.", "X.X..", ".X..."};
    static final String[] PLUS = {"..X..", "..X..", "XXXXX", "..X..", "..X.."};
    static final String[] LETTERS = {".X...X", "X.X.XX", "XXXX.X", "X.X.XX"};
    static final String[] TORCH = {".XX.", ".XX.", "XXXX", ".XX.", ".XX."};
    static final String[] CALCULATOR = {"XXXXX", "X...X", "XXXXX", "X.X.X", "XXXXX"};
    static final String[] RUB = {"..XXXXXX", ".XX.XX.X", "XXXX..XX", ".XX.XX.X", "..XXXXXX"};

    private MobileGlyphs() {
    }

    /** How wide {@code glyph} is, in marks. */
    static int width(final String[] glyph) {
        return glyph[0].length();
    }
}
