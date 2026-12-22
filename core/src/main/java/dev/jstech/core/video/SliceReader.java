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
 * Reads one slice of a picture back into it. What it reads may have come from anyone: a movement that would leave the
 * picture is refused, and nothing else it can say reaches past the picture's own arrays.
 */
final class SliceReader {

    private final RangeReader in = new RangeReader();
    private final SliceChances chances = new SliceChances();
    private final byte[] told = new byte[VideoFrame.BLOCK * VideoFrame.BLOCK];
    private final int[] levels = new int[Transform.SIZE];
    private final int[] block = new int[Transform.SIZE];

    /**
     * Reads the slice {@code slice} into {@code to}, its blocks moved from {@code last}, or all drawn afresh when
     * {@code last} is null.
     *
     * @throws VideoException when what is written is no slice of such a picture
     */
    void read(final byte[] bytes, final int from, final int length, final int coarseness, final int slice,
              final VideoFrame last, final VideoFrame to, final BlockMap map) throws VideoException {
        in.open(bytes, from, length);
        chances.reset();
        final int firstRow = slice * BlockMap.SLICE_ROWS;
        final int endRow = Math.min(map.down, firstRow + BlockMap.SLICE_ROWS);
        for (int y = firstRow; y < endRow; y++) {
            for (int x = 0; x < map.across; x++) {
                block(coarseness, last, to, map, x, y, firstRow);
            }
        }
    }

    private void block(final int coarseness, final VideoFrame last, final VideoFrame to, final BlockMap map,
                       final int x, final int y, final int firstRow) throws VideoException {
        final int moveAcross = map.foretold(x, y, firstRow, 0);
        final int moveDown = map.foretold(x, y, firstRow, 1);
        if (last != null && in.bit(chances.same, map.sameBeside(x, y, firstRow)) == 1) {
            map.set(x, y, moveAcross, moveDown, true);
            moved(last, to, x, y, moveAcross, moveDown);
            return;
        }
        if (last == null || in.bit(chances.fresh, 0) == 1) {
            map.set(x, y, 0, 0, false);
            fresh(coarseness, to, map, x, y, firstRow);
            return;
        }
        final int across = moveAcross + chances.readMove(in, 0);
        final int down = moveDown + chances.readMove(in, 1);
        if (across != BlockMap.inside(x, map.across, across) || down != BlockMap.inside(y, map.down, down)) {
            throw new VideoException("a block moved from outside the picture");
        }
        map.set(x, y, across, down, false);
        moved(last, to, x, y, across, down);
        left(coarseness, to, map, x, y, firstRow, false);
    }

    /* Draws a block as the last picture's pixels, moved. */
    private void moved(final VideoFrame last, final VideoFrame to, final int x, final int y, final int moveAcross,
                       final int moveDown) {
        final int stride = to.stride();
        final int px = x * VideoFrame.BLOCK;
        final int py = y * VideoFrame.BLOCK;
        Foretelling.moved(last.luma(), stride, 2 * px + moveAcross, 2 * py + moveDown, 2, 16, told);
        Foretelling.put(told, 16, to.luma(), stride, py * stride + px);
        final int at = py / 2 * (stride / 2) + px / 2;
        Foretelling.moved(last.blue(), stride / 2, 2 * px + moveAcross, 2 * py + moveDown, 4, 8, told);
        Foretelling.put(told, 8, to.blue(), stride / 2, at);
        Foretelling.moved(last.red(), stride / 2, 2 * px + moveAcross, 2 * py + moveDown, 4, 8, told);
        Foretelling.put(told, 8, to.red(), stride / 2, at);
    }

    /* Draws a block afresh, foretold from those beside it. */
    private void fresh(final int coarseness, final VideoFrame to, final BlockMap map, final int x, final int y,
                       final int firstRow) {
        final int way = in.bit(chances.mode, 0) == 0 ? Foretelling.EVEN
                : in.bit(chances.mode, 1) == 0 ? Foretelling.DOWNWARDS : Foretelling.ACROSS;
        final boolean above = y > firstRow;
        final boolean left = x > 0;
        final int stride = to.stride();
        final int at = (y * stride + x) * VideoFrame.BLOCK;
        Foretelling.fresh(to.luma(), stride, at, 16, way, above, left, told);
        Foretelling.put(told, 16, to.luma(), stride, at);
        final int half = (y * (stride / 2) + x) * 8;
        Foretelling.fresh(to.blue(), stride / 2, half, 8, way, above, left, told);
        Foretelling.put(told, 8, to.blue(), stride / 2, half);
        Foretelling.fresh(to.red(), stride / 2, half, 8, way, above, left, told);
        Foretelling.put(told, 8, to.red(), stride / 2, half);
        left(coarseness, to, map, x, y, firstRow, true);
    }

    /* Adds what the foretelling left over to a block already drawn as foretold. */
    private void left(final int coarseness, final VideoFrame to, final BlockMap map, final int x, final int y,
                      final int firstRow, final boolean fresh) {
        final int stride = to.stride();
        final int kind = fresh ? SliceChances.FRESH : SliceChances.FORETOLD;
        for (int n = 0; n < 4; n++) {
            final int ex = 2 * x + (n & 1);
            final int ey = 2 * y + (n >> 1);
            final boolean any = in.bit(chances.any, kind * 3 + map.lumaBeside(ex, ey, firstRow)) == 1;
            map.luma[ey * map.across * 2 + ex] = any;
            if (any) {
                add(kind, coarseness, to.luma(), stride, (ey * stride + ex) * 8);
            }
        }
        final int half = (y * (stride / 2) + x) * 8;
        colour(coarseness, to.blue(), stride / 2, half, map, map.blue, x, y, firstRow);
        colour(coarseness, to.red(), stride / 2, half, map, map.red, x, y, firstRow);
    }

    private void colour(final int coarseness, final byte[] plane, final int stride, final int at, final BlockMap map,
                        final boolean[] marks, final int x, final int y, final int firstRow) {
        final boolean any = in.bit(chances.any, SliceChances.COLOUR * 3
                + map.colourBeside(marks, x, y, firstRow)) == 1;
        marks[y * map.across + x] = any;
        if (any) {
            add(SliceChances.COLOUR, SliceWriter.colourCoarseness(coarseness), plane, stride, at);
        }
    }

    private void add(final int kind, final int coarseness, final byte[] plane, final int stride, final int at) {
        final int last = chances.readLevels(in, kind, levels);
        Arrays.fill(block, 0);
        Transform.restore(levels, last, coarseness, block);
        Transform.inverse(block);
        for (int row = 0; row < 8; row++) {
            final int target = at + row * stride;
            for (int n = 0; n < 8; n++) {
                plane[target + n] = (byte) VideoColour.clamp((plane[target + n] & 0xFF) + block[row * 8 + n]);
            }
        }
    }
}
