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
 * Writes one slice of a picture. Each block is told as the last picture's pixels moved, or drawn afresh where that
 * would cost more, and what that leaves over is written in the patterns it is made of; one the foretelling got right
 * costs next to nothing. As it writes, it draws the picture a reader will draw, which the next one is foretold from.
 */
final class SliceWriter {

    private final RangeWriter out = new RangeWriter();
    private final SliceChances chances = new SliceChances();
    private final MotionSearch search = new MotionSearch();
    private final byte[] told = new byte[VideoFrame.BLOCK * VideoFrame.BLOCK];
    private final byte[] tried = new byte[VideoFrame.BLOCK * VideoFrame.BLOCK];
    private final int[] block = new int[Transform.SIZE];
    /* What each of a block's six eights has left over: its levels, and where the last is, -1 for none. */
    private final int[][] levels = new int[6][Transform.SIZE];
    private final int[] last = new int[6];

    /** What was written; its first {@link #size()} bytes count. */
    byte[] bytes() {
        return out.bytes();
    }

    int size() {
        return out.size();
    }

    /**
     * How coarse the colour of a picture kept at {@code coarseness} is: half as much more past a fine one, since a
     * grey wall tinted by a step of colour is seen long before a step of brightness is.
     */
    static int colourCoarseness(final int coarseness) {
        return coarseness <= 22 ? coarseness : 22 + (coarseness - 22) / 2;
    }

    /**
     * Writes the slice {@code slice} of {@code picture}, drawing into {@code to} what a reader will.
     *
     * @param last  what a reader has of the picture before, or null for one written with none before it
     * @param guide how the whole of the picture moves, roughly; unused when {@code last} is null
     */
    void write(final VideoFrame picture, final int coarseness, final int slice, final VideoFrame last,
               final VideoFrame to, final BlockMap map, final MotionGuide guide) {
        out.reset();
        chances.reset();
        final int firstRow = slice * BlockMap.SLICE_ROWS;
        final int endRow = Math.min(map.down, firstRow + BlockMap.SLICE_ROWS);
        for (int y = firstRow; y < endRow; y++) {
            for (int x = 0; x < map.across; x++) {
                if (last == null) {
                    map.set(x, y, 0, 0, false);
                    fresh(picture, coarseness, to, map, x, y, firstRow);
                } else {
                    block(picture, coarseness, last, to, map, guide, x, y, firstRow);
                }
            }
        }
        out.finish();
    }

    private void block(final VideoFrame picture, final int coarseness, final VideoFrame last, final VideoFrame to,
                       final BlockMap map, final MotionGuide guide, final int x, final int y, final int firstRow) {
        final int foretoldAcross = map.foretold(x, y, firstRow, 0);
        final int foretoldDown = map.foretold(x, y, firstRow, 1);
        final int step = Transform.step(coarseness);
        search.find(picture, last, map, guide, x, y, foretoldAcross, foretoldDown, step);
        final int stride = to.stride();
        final int at = (y * stride + x) * VideoFrame.BLOCK;
        // Where moving the last picture leaves a lot, a block of one colour or of its neighbours' may leave less.
        final boolean fresh = search.difference() > 6 * 256
                && spread(picture.luma(), at, stride) + 256 < search.difference();
        final int beside = map.sameBeside(x, y, firstRow);
        if (fresh) {
            out.bit(chances.same, beside, 0);
            out.bit(chances.fresh, 0, 1);
            map.set(x, y, 0, 0, false);
            fresh(picture, coarseness, to, map, x, y, firstRow);
            return;
        }
        final int across = search.across();
        final int down = search.down();
        final int half = (y * (stride / 2) + x) * 8;
        final int hx = 2 * x * VideoFrame.BLOCK + across;
        final int hy = 2 * y * VideoFrame.BLOCK + down;
        final int colour = colourCoarseness(coarseness);
        Foretelling.moved(last.luma(), stride, hx, hy, 2, 16, told);
        boolean any = false;
        for (int n = 0; n < 4; n++) {
            last16(picture.luma(), stride, at, n, coarseness, step, false);
            any |= this.last[n] >= 0;
        }
        for (int n = 0; n < 4; n++) {
            draw(n, coarseness, 16, (n >> 1) * 128 + (n & 1) * 8, to.luma(), stride,
                    at + (n >> 1) * 8 * stride + (n & 1) * 8);
        }
        any |= colour(picture.blue(), last.blue(), to.blue(), stride / 2, half, hx, hy, 4, colour);
        any |= colour(picture.red(), last.red(), to.red(), stride / 2, half, hx, hy, 5, colour);
        final boolean same = !any && across == foretoldAcross && down == foretoldDown;
        map.set(x, y, across, down, same);
        out.bit(chances.same, beside, same ? 1 : 0);
        if (same) {
            return;
        }
        out.bit(chances.fresh, 0, 0);
        chances.writeMove(out, 0, across - foretoldAcross);
        chances.writeMove(out, 1, down - foretoldDown);
        left(map, x, y, firstRow, SliceChances.FORETOLD);
    }

    /* Works out what one of the brightness's four eights has left over, once {@link #told} is taken away. */
    private void last16(final byte[] plane, final int stride, final int at, final int n, final int coarseness,
                        final int step, final boolean fresh) {
        measure(n, plane, stride, at + (n >> 1) * 8 * stride + (n & 1) * 8, 16, (n >> 1) * 128 + (n & 1) * 8,
                coarseness, step, fresh);
    }

    private boolean colour(final byte[] plane, final byte[] before, final byte[] to, final int stride, final int at,
                           final int hx, final int hy, final int n, final int coarseness) {
        Foretelling.moved(before, stride, hx, hy, 4, 8, told);
        measure(n, plane, stride, at, 8, 0, coarseness, Transform.step(coarseness), false);
        draw(n, coarseness, 8, 0, to, stride, at);
        return last[n] >= 0;
    }

    private void fresh(final VideoFrame picture, final int coarseness, final VideoFrame to, final BlockMap map,
                       final int x, final int y, final int firstRow) {
        final boolean above = y > firstRow;
        final boolean left = x > 0;
        final int stride = to.stride();
        final int at = (y * stride + x) * VideoFrame.BLOCK;
        final int step = Transform.step(coarseness);
        int way = Foretelling.EVEN;
        int least = Integer.MAX_VALUE;
        for (int n = 0; n < Foretelling.WAYS; n++) {
            if (n == Foretelling.DOWNWARDS && !above || n == Foretelling.ACROSS && !left) {
                continue;
            }
            Foretelling.fresh(to.luma(), stride, at, 16, n, above, left, tried);
            final int difference = MotionSearch.difference(picture.luma(), at, stride, tried, 0, 16, 1);
            if (difference < least) {
                least = difference;
                way = n;
                System.arraycopy(tried, 0, told, 0, told.length);
            }
        }
        out.bit(chances.mode, 0, way == Foretelling.EVEN ? 0 : 1);
        if (way != Foretelling.EVEN) {
            out.bit(chances.mode, 1, way == Foretelling.DOWNWARDS ? 0 : 1);
        }
        for (int n = 0; n < 4; n++) {
            last16(picture.luma(), stride, at, n, coarseness, step, true);
            draw(n, coarseness, 16, (n >> 1) * 128 + (n & 1) * 8, to.luma(), stride,
                    at + (n >> 1) * 8 * stride + (n & 1) * 8);
        }
        final int half = (y * (stride / 2) + x) * 8;
        final int colour = colourCoarseness(coarseness);
        Foretelling.fresh(to.blue(), stride / 2, half, 8, way, above, left, told);
        measure(4, picture.blue(), stride / 2, half, 8, 0, colour, Transform.step(colour), true);
        draw(4, colour, 8, 0, to.blue(), stride / 2, half);
        Foretelling.fresh(to.red(), stride / 2, half, 8, way, above, left, told);
        measure(5, picture.red(), stride / 2, half, 8, 0, colour, Transform.step(colour), true);
        draw(5, colour, 8, 0, to.red(), stride / 2, half);
        left(map, x, y, firstRow, SliceChances.FRESH);
    }

    /*
     * What the eight by eight pixels at {@code at} of {@code plane} have left over once those of {@link #told} from
     * {@code from} are taken away, into the levels numbered {@code n}. What could not round to anything is not even
     * worked out, and a lone finest step the eye would not miss is dropped.
     */
    private void measure(final int n, final byte[] plane, final int stride, final int at, final int side,
                         final int from, final int coarseness, final int step, final boolean fresh) {
        int sum = 0;
        for (int row = 0; row < 8; row++) {
            final int source = at + row * stride;
            final int foretold = from + row * side;
            for (int c = 0; c < 8; c++) {
                final int left = (plane[source + c] & 0xFF) - (told[foretold + c] & 0xFF);
                block[row * 8 + c] = left;
                sum += Math.abs(left);
            }
        }
        if (sum * 4 < step) {
            last[n] = -1;
            return;
        }
        Transform.forward(block);
        last[n] = Transform.quantise(block, coarseness, fresh, levels[n]);
        if (!fresh && last[n] > 5 && lone(levels[n], last[n])) {
            last[n] = -1;
        }
    }

    /* Whether all a block has left over is one or two finest steps. */
    private static boolean lone(final int[] levels, final int last) {
        int sum = 0;
        for (int n = 0; n <= last; n++) {
            sum += Math.abs(levels[n]);
            if (sum > 2) {
                return false;
            }
        }
        return true;
    }

    /* Draws an eight as a reader will: as foretold, and what is left over of it added. */
    private void draw(final int n, final int coarseness, final int side, final int from, final byte[] plane,
                      final int stride, final int at) {
        if (last[n] < 0) {
            for (int row = 0; row < 8; row++) {
                System.arraycopy(told, from + row * side, plane, at + row * stride, 8);
            }
            return;
        }
        Arrays.fill(block, 0);
        Transform.restore(levels[n], last[n], coarseness, block);
        Transform.inverse(block);
        Foretelling.put(told, side, from, block, plane, stride, at);
    }

    /* Writes what each of the block's six eights has left over. */
    private void left(final BlockMap map, final int x, final int y, final int firstRow, final int kind) {
        for (int n = 0; n < 4; n++) {
            final int ex = 2 * x + (n & 1);
            final int ey = 2 * y + (n >> 1);
            final boolean any = last[n] >= 0;
            out.bit(chances.any, kind * 3 + map.lumaBeside(ex, ey, firstRow), any ? 1 : 0);
            map.luma[ey * map.across * 2 + ex] = any;
            if (any) {
                chances.writeLevels(out, kind, levels[n], last[n]);
            }
        }
        for (int n = 4; n < 6; n++) {
            final boolean[] marks = n == 4 ? map.blue : map.red;
            final boolean any = last[n] >= 0;
            out.bit(chances.any, SliceChances.COLOUR * 3 + map.colourBeside(marks, x, y, firstRow), any ? 1 : 0);
            marks[y * map.across + x] = any;
            if (any) {
                chances.writeLevels(out, SliceChances.COLOUR, levels[n], last[n]);
            }
        }
    }

    /* How far a block's brightness is from one even colour, by every other row: what drawing it afresh would leave. */
    private static int spread(final byte[] plane, final int at, final int stride) {
        int sum = 0;
        for (int row = 0; row < 16; row += 2) {
            for (int n = 0; n < 16; n++) {
                sum += plane[at + row * stride + n] & 0xFF;
            }
        }
        final int mean = sum >> 7;
        int spread = 0;
        for (int row = 0; row < 16; row += 2) {
            for (int n = 0; n < 16; n++) {
                spread += Math.abs((plane[at + row * stride + n] & 0xFF) - mean);
            }
        }
        return spread * 2;
    }
}
