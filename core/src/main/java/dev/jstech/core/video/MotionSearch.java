/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

/**
 * Finds where a block of a picture came from in the last one: from where it is foretold to have come, from where the
 * picture as a whole moved, and from where it stood, whichever is nearest, then closer in steps down to half a pixel.
 */
final class MotionSearch {

    /* Where it is worth looking no further: a difference of a brightness and a half to a pixel, over half its rows. */
    private static final int CLOSE = 128 * 3 / 2;
    private static final int[] AROUND = {1, 0, -1, 0, 0, 1, 0, -1};

    private final byte[] told = new byte[VideoFrame.BLOCK * VideoFrame.BLOCK];
    private int across;
    private int down;
    private int cost;
    /* The search in hand: where the block is, what a step in the choice of a movement costs, what it is foretold as. */
    private VideoFrame picture;
    private VideoFrame last;
    private BlockMap map;
    private int x;
    private int y;
    private int foretoldAcross;
    private int foretoldDown;
    private int step;

    /** The movement found, across, in half pixels. */
    int across() {
        return across;
    }

    int down() {
        return down;
    }

    /** How far the block is from what that movement foretells, summed over its brightness. */
    int difference() {
        return Math.max(0, cost - price(across, down)) * 2;
    }

    void find(final VideoFrame newPicture, final VideoFrame before, final BlockMap blocks, final MotionGuide guide,
              final int blockX, final int blockY, final int likelyAcross, final int likelyDown, final int stepSize) {
        picture = newPicture;
        last = before;
        map = blocks;
        x = blockX;
        y = blockY;
        foretoldAcross = likelyAcross;
        foretoldDown = likelyDown;
        step = stepSize;
        cost = Integer.MAX_VALUE;
        try_(likelyAcross, likelyDown);
        if (cost < CLOSE) {
            return;
        }
        try_(0, 0);
        final int roughAcross = guide.across(blockX, blockY);
        final int roughDown = guide.down(blockX, blockY);
        try_(roughAcross, roughDown);
        final boolean rough = across == roughAcross && down == roughDown;
        for (int by = rough ? 8 : 4; by >= 2; by >>= 1) {
            closer(by, by == 2 ? 4 : 2);
        }
        closer(1, 1);
    }

    /** How far apart two blocks of sixteen by sixteen are, by every {@code every} rows of them. */
    static int difference(final byte[] a, final int at, final int stride, final byte[] b, final int from,
                          final int side, final int every) {
        int sum = 0;
        for (int row = 0; row < VideoFrame.BLOCK; row += every) {
            final int one = at + row * stride;
            final int other = from + row * side;
            for (int n = 0; n < VideoFrame.BLOCK; n++) {
                sum += Math.abs((a[one + n] & 0xFF) - (b[other + n] & 0xFF));
            }
        }
        return sum;
    }

    /* Walks to the nearest of the four places {@code by} half pixels round the best so far, up to that many times. */
    private void closer(final int by, final int times) {
        for (int walk = 0; walk < times; walk++) {
            final int fromAcross = across;
            final int fromDown = down;
            for (int n = 0; n < AROUND.length; n += 2) {
                try_(fromAcross + AROUND[n] * by, fromDown + AROUND[n + 1] * by);
            }
            if (across == fromAcross && down == fromDown) {
                return;
            }
        }
    }

    /* Takes the movement when it is inside the picture and foretells the block better than the best so far. */
    private void try_(final int byAcross, final int byDown) {
        final int moveAcross = BlockMap.inside(x, map.across, byAcross);
        final int moveDown = BlockMap.inside(y, map.down, byDown);
        final int stride = picture.stride();
        final int hx = 2 * x * VideoFrame.BLOCK + moveAcross;
        final int hy = 2 * y * VideoFrame.BLOCK + moveDown;
        final int at = (y * stride + x) * VideoFrame.BLOCK;
        final int away;
        if (((hx | hy) & 1) == 0) {
            away = difference(picture.luma(), at, stride, last.luma(), (hy >> 1) * stride + (hx >> 1), stride, 2);
        } else {
            Foretelling.moved(last.luma(), stride, hx, hy, 2, VideoFrame.BLOCK, told);
            away = difference(picture.luma(), at, stride, told, 0, VideoFrame.BLOCK, 2);
        }
        final int all = away + price(moveAcross, moveDown);
        if (all < cost) {
            cost = all;
            across = moveAcross;
            down = moveDown;
        }
    }

    /* What writing the movement costs, told as a difference: the digits it takes, by how coarse the picture is. */
    private int price(final int moveAcross, final int moveDown) {
        final int digits = 64 - Integer.numberOfLeadingZeros(Math.abs(moveAcross - foretoldAcross) + 1)
                - Integer.numberOfLeadingZeros(Math.abs(moveDown - foretoldDown) + 1);
        return digits * step >> 5;
    }
}
