/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.util.Arrays;

/**
 * The chances the choices of one slice of a picture are written by. A slice is some rows of blocks written on their
 * own, so several are worked on at once; each starts its chances afresh.
 */
final class SliceChances {

    /** The kinds of block of patterns: brightness foretold from the last picture, brightness drawn afresh, colour. */
    static final int FORETOLD = 0;
    static final int FRESH = 1;
    static final int COLOUR = 2;

    private static final int KINDS = 3;
    /** How many of the places a pattern may be in are told apart: the plain ones each, the fine ones together. */
    private static final int PLACES = 9;
    private static final int[] PLACE = place();
    /** How far a number that has no most is told by its size before its digits are written even. */
    private static final int SIZES = 24;

    /* Whether a block is as the last picture's, by how many of its neighbours are; whether one is drawn afresh. */
    final short[] same = new short[3];
    final short[] fresh = new short[1];
    final short[] mode = new short[3];
    /* Whether a block of patterns has any, by its kind and by how many of its neighbours have. */
    final short[] any = new short[KINDS * 3];
    /* How a movement differs from the one foretold: its size, across and down. */
    final short[] move = new short[2 * SIZES];
    /* Where a block's last pattern is, bit by bit. */
    private final short[] last = new short[KINDS * Transform.SIZE];
    /* Whether a pattern is there, whether there is more than one step of it, and how much more. */
    private final short[] there = new short[KINDS * PLACES * 3];
    private final short[] more = new short[KINDS * 4];
    private final short[] size = new short[KINDS * SIZES];

    void reset() {
        for (final short[] chances : new short[][] {same, fresh, mode, any, move, last, there, more, size}) {
            Arrays.fill(chances, RangeWriter.EVEN);
        }
    }

    /** Writes a movement's difference {@code value} from the one foretold, across (0) or down (1). */
    void writeMove(final RangeWriter out, final int way, final int value) {
        writeSize(out, move, way * SIZES, Math.abs(value));
        if (value != 0) {
            out.even(value < 0 ? 1 : 0, 1);
        }
    }

    int readMove(final RangeReader in, final int way) {
        final int value = readSize(in, move, way * SIZES);
        return value != 0 && in.even(1) == 1 ? -value : value;
    }

    /** Writes a block of patterns of {@code kind} whose last that is not nothing is at {@code lastAt}. */
    void writeLevels(final RangeWriter out, final int kind, final int[] levels, final int lastAt) {
        int node = 1;
        for (int bit = 5; bit >= 0; bit--) {
            final int way = lastAt >> bit & 1;
            out.bit(last, kind * Transform.SIZE + node, way);
            node = node << 1 | way;
        }
        int before = 1;
        for (int n = lastAt; n >= 0; n--) {
            final int level = Math.abs(levels[n]);
            if (n != lastAt) {
                out.bit(there, (kind * PLACES + PLACE[n]) * 3 + before, level == 0 ? 0 : 1);
            }
            if (level != 0) {
                final int larger = kind * 4 + before;
                out.bit(more, larger, level > 1 ? 1 : 0);
                if (level > 1) {
                    writeSize(out, size, kind * SIZES, level - 2);
                }
                out.even(levels[n] < 0 ? 1 : 0, 1);
            }
            before = Math.min(level, 2);
        }
    }

    /** Reads a block of patterns into {@code levels}, all nothing past its last, and says where that is. */
    int readLevels(final RangeReader in, final int kind, final int[] levels) {
        int node = 1;
        for (int bit = 5; bit >= 0; bit--) {
            node = node << 1 | in.bit(last, kind * Transform.SIZE + node);
        }
        final int lastAt = node & Transform.SIZE - 1;
        int before = 1;
        for (int n = lastAt; n >= 0; n--) {
            int level = 0;
            if (n == lastAt || in.bit(there, (kind * PLACES + PLACE[n]) * 3 + before) == 1) {
                level = 1;
                if (in.bit(more, kind * 4 + before) == 1) {
                    level = 2 + readSize(in, size, kind * SIZES);
                }
                before = Math.min(level, 2);
                levels[n] = in.even(1) == 1 ? -level : level;
            } else {
                before = 0;
                levels[n] = 0;
            }
        }
        return lastAt;
    }

    /* A number from nothing up: how many digits one more than it has, then all but the first of them. */
    private static void writeSize(final RangeWriter out, final short[] chances, final int from, final int value) {
        final int digits = 31 - Integer.numberOfLeadingZeros(value + 1);
        for (int n = 0; n < digits; n++) {
            out.bit(chances, from + n, 1);
        }
        out.bit(chances, from + digits, 0);
        out.even(value + 1, digits);
    }

    private static int readSize(final RangeReader in, final short[] chances, final int from) {
        int digits = 0;
        while (digits < 16 && in.bit(chances, from + digits) == 1) {
            digits++;
        }
        return (1 << digits | in.even(digits)) - 1;
    }

    private static int[] place() {
        final int[] made = new int[Transform.SIZE];
        for (int n = 0; n < made.length; n++) {
            made[n] = n < 3 ? n : n < 6 ? 3 : n < 10 ? 4 : n < 15 ? 5 : n < 21 ? 6 : n < 36 ? 7 : 8;
        }
        return made;
    }
}
