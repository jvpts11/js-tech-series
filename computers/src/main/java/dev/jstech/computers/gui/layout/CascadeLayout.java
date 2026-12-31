/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the panels of a cascading menu stand: each folder's panel opens beside the row it was opened from, its first
 * row level with it, and is moved up or over to the other side where it would run off the desktop. A panel with more
 * rows than the desktop is tall runs on into a second column, and a third.
 */
public final class CascadeLayout {

    /** The height of an entry, and of the gap a rule between two groups of them stands in. */
    public static final int ROW_H = 13;
    public static final int RULE_H = 4;
    /** The margin over and under a panel's rows. */
    public static final int PAD = 2;
    /** How far a panel laps over the one it opened from. */
    private static final int LAP = 2;

    private CascadeLayout() {
    }

    /**
     * A panel and where each of its items stands in it.
     *
     * @param cells the left, top, width and height of each item, rules among them, in the order they were given
     */
    public record Panel(int x, int y, int w, int h, List<int[]> cells) {

        public Panel {
            cells = List.copyOf(cells);
        }

        /** Whether the point is on the panel. */
        public boolean holds(final double px, final double py) {
            return px >= this.x && px < this.x + this.w && py >= this.y && py < this.y + this.h;
        }

        /** The item at the point, a rule included, or -1 for none. */
        public int itemAt(final double px, final double py) {
            for (int i = 0; i < this.cells.size(); i++) {
                final int[] cell = this.cells.get(i);
                if (px >= cell[0] && px < cell[0] + cell[2] && py >= cell[1] && py < cell[1] + cell[3]) {
                    return i;
                }
            }
            return -1;
        }
    }

    /**
     * The first panel, whose foot is level with {@code foot} and whose left edge is at {@code left}, moved in from the
     * right edge of a desktop {@code screenW} wide.
     *
     * @param rules whether each item is a rule rather than an entry
     * @param rowW  the width of an entry
     */
    public static Panel first(final boolean[] rules, final int rowW, final int left, final int foot,
                              final int screenW) {
        final List<int[]> at = columns(rules, rowW, foot - 2 * PAD);
        final int w = width(at) + 2;
        final int h = height(at) + 2 * PAD;
        return placed(at, Math.max(0, Math.min(left, screenW - w)), foot - h, w, h);
    }

    /**
     * A panel opened from the row whose top is {@code rowTop} in the panel {@code from}: to its right, or to its left
     * where there is no room, and no lower than {@code bottom}.
     */
    public static Panel beside(final Panel from, final boolean[] rules, final int rowW, final int rowTop,
                               final int screenW, final int bottom) {
        final List<int[]> at = columns(rules, rowW, bottom - 2 * PAD);
        final int w = width(at) + 2;
        final int h = height(at) + 2 * PAD;
        final int right = from.x() + from.w() - LAP;
        final int x = right + w <= screenW ? right : Math.max(0, from.x() + LAP - w);
        final int y = Math.max(0, Math.min(rowTop - PAD, bottom - h));
        return placed(at, x, y, w, h);
    }

    /* Each item down its column from nought, a new column begun when the next would pass {@code room}. */
    private static List<int[]> columns(final boolean[] rules, final int rowW, final int room) {
        final List<int[]> out = new ArrayList<>();
        int x = 0;
        int y = 0;
        for (final boolean rule : rules) {
            final int h = rule ? RULE_H : ROW_H;
            if (y > 0 && y + h > Math.max(room, ROW_H)) {
                x += rowW;
                y = 0;
            }
            out.add(new int[] {x, y, rowW, h});
            y += h;
        }
        return out;
    }

    private static int width(final List<int[]> at) {
        return at.stream().mapToInt(cell -> cell[0] + cell[2]).max().orElse(0);
    }

    private static int height(final List<int[]> at) {
        return at.stream().mapToInt(cell -> cell[1] + cell[3]).max().orElse(0);
    }

    private static Panel placed(final List<int[]> at, final int x, final int y, final int w, final int h) {
        final List<int[]> cells = new ArrayList<>();
        for (final int[] cell : at) {
            cells.add(new int[] {x + 1 + cell[0], y + PAD + cell[1], cell[2], cell[3]});
        }
        return new Panel(x, y, w, h, cells);
    }
}
