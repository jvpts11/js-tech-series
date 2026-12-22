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
 * What one picture's blocks were, kept while it is written or read, as each block is foretold from those beside it:
 * how each moved, which were as the last picture's, and which had anything left to add. A slice looks only at its own.
 */
final class BlockMap {

    /** How many rows of blocks a slice has: enough that starting its chances afresh costs little. */
    static final int SLICE_ROWS = 4;

    final int across;
    final int down;
    /** Each block's movement across and down from the last picture, in half pixels. */
    final int[] moves;
    final boolean[] same;
    /* Which eights of brightness, two by two to a block, and which of colour, one of each to a block, had any. */
    final boolean[] luma;
    final boolean[] blue;
    final boolean[] red;

    BlockMap(final VideoFrame frame) {
        this.across = frame.stride() / VideoFrame.BLOCK;
        this.down = frame.rows() / VideoFrame.BLOCK;
        final int blocks = across * down;
        this.moves = new int[blocks * 2];
        this.same = new boolean[blocks];
        this.luma = new boolean[blocks * 4];
        this.blue = new boolean[blocks];
        this.red = new boolean[blocks];
    }

    /** How many slices the picture is written in. */
    int slices() {
        return (down + SLICE_ROWS - 1) / SLICE_ROWS;
    }

    /** How many of the blocks above and to the left are as the last picture's. */
    int sameBeside(final int x, final int y, final int firstRow) {
        final int at = y * across + x;
        return (x > 0 && same[at - 1] ? 1 : 0) + (y > firstRow && same[at - across] ? 1 : 0);
    }

    /** How many of the eights above and to the left of the brightness's eight at {@code (x, y)} had anything. */
    int lumaBeside(final int x, final int y, final int firstRow) {
        final int at = y * across * 2 + x;
        return (x > 0 && luma[at - 1] ? 1 : 0) + (y > firstRow * 2 && luma[at - across * 2] ? 1 : 0);
    }

    int colourBeside(final boolean[] any, final int x, final int y, final int firstRow) {
        final int at = y * across + x;
        return (x > 0 && any[at - 1] ? 1 : 0) + (y > firstRow && any[at - across] ? 1 : 0);
    }

    /**
     * How the block at {@code (x, y)} is foretold to move, across (0) or down (1): the middle one of its left, its
     * upper and its upper right neighbours' movements, kept inside the picture.
     */
    int foretold(final int x, final int y, final int firstRow, final int way) {
        final int at = y * across + x;
        final int left = x > 0 ? moves[2 * (at - 1) + way] : 0;
        final int move;
        if (y == firstRow) {
            move = left;
        } else {
            final int above = moves[2 * (at - across) + way];
            final int beyond = x + 1 < across ? moves[2 * (at - across + 1) + way] : 0;
            move = Math.max(Math.min(left, above), Math.min(Math.max(left, above), beyond));
        }
        return inside(way == 0 ? x : y, way == 0 ? across : down, move);
    }

    /** {@code move}, held to what keeps the block numbered {@code n} of {@code count} inside the picture. */
    static int inside(final int n, final int count, final int move) {
        final int half = VideoFrame.BLOCK * 2;
        return Math.max(-n * half, Math.min((count - 1 - n) * half, move));
    }

    /** Sets what the block at {@code (x, y)} was, with nothing left to add until {@link #luma} and the others say. */
    void set(final int x, final int y, final int moveAcross, final int moveDown, final boolean asLast) {
        final int at = y * across + x;
        moves[2 * at] = moveAcross;
        moves[2 * at + 1] = moveDown;
        same[at] = asLast;
        final int eight = 2 * y * across * 2 + 2 * x;
        Arrays.fill(luma, eight, eight + 2, false);
        Arrays.fill(luma, eight + across * 2, eight + across * 2 + 2, false);
        blue[at] = false;
        red[at] = false;
    }
}
