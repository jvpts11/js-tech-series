/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.WifiPopupLayout.Rect;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.guide.TextTable;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The small pictures every Wi-Fi picker is drawn with (computers/docs/design/wireless.md): a signal as bars or as the
 * Wi-Fi fan, the lock of a network that asks for a password, a checkbox, a switch, a password field, and words broken
 * over lines or drawn larger for a heading. Drawn a pixel at a time, the font having none of them.
 */
final class WifiArt {

    /* The fan: 3 is its outer arc, 2 its middle one, 1 the dot. */
    private static final String[] FAN = {"  33333  ", " 3     3 ", "3  222  3", "  2   2  ", "    1    "};
    private static final String[] LOCK = {" ### ", "#   #", "#####", "## ##", "#####"};
    private static final String[] ANTENNA = {" #   # ", "#  #  #", " # # # ", "   #   ", "  ###  ", "  # #  ",
        " #   # "};
    private static final String[] KEY = {" ###     ", "#   #    ", "#   #####", "#   # # #", " ###     "};
    private static final int[][] TICK = {{0, 3}, {1, 4}, {2, 5}, {3, 4}, {4, 3}, {5, 2}, {6, 1}};
    /** A heading's words, a third larger than the rest. */
    private static final float BIG = 1.33F;
    /** The mark a password's letters are shown as while it is hidden. */
    private static final char HIDDEN = '*';

    private WifiArt() {
    }

    /** A signal as {@code count} bars rising left to right, {@code lit} of them lit, its foot on {@code y + 8}. */
    static void bars(final GuiGraphics g, final int x, final int y, final int lit, final int count, final int on,
                     final int off) {
        for (int i = 0; i < count; i++) {
            final int h = 2 + i * 6 / Math.max(1, count - 1);
            g.fill(x + i * 3, y + 8 - h, x + i * 3 + 2, y + 8, i < lit ? on : off);
        }
    }

    /** The Wi-Fi fan, its arcs lit as far as a signal of {@code bars} (one to four) reaches: four lights it all. */
    static void fan(final GuiGraphics g, final int x, final int y, final int bars, final int on, final int off) {
        final int reach = Math.max(1, bars - 1);
        for (int j = 0; j < FAN.length; j++) {
            for (int i = 0; i < FAN[j].length(); i++) {
                final char c = FAN[j].charAt(i);
                if (c != ' ') {
                    g.fill(x + i, y + j, x + i + 1, y + j + 1, c - '0' <= reach ? on : off);
                }
            }
        }
    }

    /** The lock of a network that asks for a password, five pixels a side. */
    static void lock(final GuiGraphics g, final int x, final int y, final int colour) {
        cells(g, LOCK, x, y, colour, 1);
    }

    /** Frames XP's antenna, the mark of a wireless network in its list. */
    static void antenna(final GuiGraphics g, final int x, final int y, final int colour) {
        cells(g, ANTENNA, x, y, colour, 1);
    }

    /** The key that heads nm-applet's password dialog. */
    static void key(final GuiGraphics g, final int x, final int y, final int colour) {
        cells(g, KEY, x, y, colour, 2);
    }

    /** A checkbox, ticked or not, at {@code x}, {@code y}. */
    static void box(final GuiGraphics g, final int x, final int y, final boolean ticked, final int edge,
                    final int ground, final int ink) {
        g.fill(x, y, x + 9, y + 9, ground);
        Draw.outline(g, x, y, 9, 9, edge);
        if (ticked) {
            for (final int[] p : TICK) {
                g.fill(x + 1 + p[0], y + p[1], x + 2 + p[0], y + p[1] + 1, ink);
            }
        }
    }

    /** A tick, the mark of the network the computer is on. */
    static void tick(final GuiGraphics g, final int x, final int y, final int colour) {
        for (final int[] p : TICK) {
            g.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 1, colour);
        }
    }

    /** A switch in {@code r}: its track in {@code on} or {@code off}, its knob at the end it is thrown to. */
    static void toggle(final GuiGraphics g, final Rect r, final boolean thrown, final int on, final int off,
                       final int knob) {
        g.fill(r.x(), r.y(), r.right(), r.bottom(), thrown ? on : off);
        final int k = r.h() - 2;
        final int kx = thrown ? r.right() - 1 - k : r.x() + 1;
        g.fill(kx, r.y() + 1, kx + k, r.bottom() - 1, knob);
    }

    /** A small caret pointing down, the mark of something that drops a list. */
    static void caret(final GuiGraphics g, final int cx, final int y, final int colour) {
        for (int i = 0; i < 3; i++) {
            g.fill(cx - 2 + i, y + i, cx + 3 - i, y + i + 1, colour);
        }
    }

    /** What a password field shows: the letters, or a mark for each while it is hidden. */
    static String shown(final String typed, final boolean visible) {
        return visible ? typed : String.valueOf(HIDDEN).repeat(typed.length());
    }

    /**
     * The words a field holds, kept to its room from their end so what is typed last shows, and the caret after them
     * while it has the typing.
     */
    static void fieldText(final GuiGraphics g, final Font font, final Rect r, final String text, final int ink,
                          final boolean typing) {
        String fit = text;
        while (!fit.isEmpty() && font.width(fit) > r.w() - 6) {
            fit = fit.substring(1);
        }
        final int ty = r.y() + (r.h() - 7) / 2;
        Draw.text(g, font, fit, r.x() + 3, ty, ink);
        if (typing) {
            final int cx = r.x() + 3 + font.width(fit);
            g.fill(cx, ty - 1, cx + 1, ty + 8, ink);
        }
    }

    /** Words broken over lines no wider than {@code width}; returns how many lines they took. */
    static int wrapped(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                       final int width, final int lineH, final int colour) {
        final List<String> lines = TextTable.wrap(text, width, font::width);
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(g, font, lines.get(i), x, y + i * lineH, colour);
        }
        return lines.size();
    }

    /** A heading's words, a third larger than the rest. */
    static void big(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                    final int colour) {
        Draw.textScaled(g, font, text, x, y, colour, BIG);
    }

    /** How wide a heading's words run. */
    static int bigWidth(final Font font, final String text) {
        return Math.round(font.width(text) * BIG);
    }

    /* A picture from a grid of characters, each one not a space a square {@code size} pixels a side. */
    private static void cells(final GuiGraphics g, final String[] rows, final int x, final int y, final int colour,
                              final int size) {
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                if (rows[j].charAt(i) != ' ') {
                    g.fill(x + i * size, y + j * size, x + (i + 1) * size, y + (j + 1) * size, colour);
                }
            }
        }
    }
}
