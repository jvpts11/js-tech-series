/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

/**
 * How a picture moved from the last one, roughly: both looked at an eighth of their size, a block of sixty four pixels
 * at a time, so a turn of the head, which moves everything at once and far, is found cheaply and the close search
 * starts near it.
 */
final class MotionGuide {

    private static final int SMALLER = 8;
    /* The side of what is looked for, and how far each way, in pixels of the small pictures. */
    private static final int SIDE = 8;
    private static final int REACH = 8;
    private static final int BLOCKS = SIDE * SMALLER / VideoFrame.BLOCK;

    private final int width;
    private final int height;
    private final int across;
    private final int[] moves;
    private byte[] small;
    private byte[] before;

    MotionGuide(final VideoFrame frame) {
        this.width = frame.stride() / SMALLER;
        this.height = frame.rows() / SMALLER;
        this.across = (width + SIDE - 1) / SIDE;
        this.moves = new int[across * ((height + SIDE - 1) / SIDE) * 2];
        this.small = new byte[width * height];
        this.before = new byte[width * height];
    }

    /** Another picture comes: the one it had becomes the last. */
    void next() {
        final byte[] made = before;
        before = small;
        small = made;
    }

    /** Takes slice {@code slice} of the picture that came: a slice is one row of what is looked at at a time. */
    void take(final VideoFrame picture, final int slice) {
        final byte[] luma = picture.luma();
        final int stride = picture.stride();
        for (int y = slice * SIDE; y < Math.min(height, (slice + 1) * SIDE); y++) {
            for (int x = 0; x < width; x++) {
                int sum = SMALLER * SMALLER / 2;
                for (int row = 0; row < SMALLER; row++) {
                    final int from = (y * SMALLER + row) * stride + x * SMALLER;
                    for (int n = 0; n < SMALLER; n++) {
                        sum += luma[from + n] & 0xFF;
                    }
                }
                small[y * width + x] = (byte) (sum / (SMALLER * SMALLER));
            }
        }
    }

    /** Works out how the blocks of slice {@code slice}, already taken, moved. */
    void look(final int slice) {
        final int y = slice * SIDE;
        final int h = Math.min(SIDE, height - y);
        for (int n = 0; n < across; n++) {
            final int x = n * SIDE;
            final int w = Math.min(SIDE, width - x);
            // Standing still is taken unless something else is plainly nearer.
            int least = away(x, y, x, y, w, h, Integer.MAX_VALUE);
            int bestX = 0;
            int bestY = 0;
            if (least > w * h) {
                least -= w * h / 2;
                for (int dy = Math.max(-REACH, -y); dy <= Math.min(REACH, height - h - y); dy++) {
                    for (int dx = Math.max(-REACH, -x); dx <= Math.min(REACH, width - w - x); dx++) {
                        final int away = away(x, y, x + dx, y + dy, w, h, least);
                        if (away < least) {
                            least = away;
                            bestX = dx;
                            bestY = dy;
                        }
                    }
                }
            }
            moves[(slice * across + n) * 2] = bestX * SMALLER * 2;
            moves[(slice * across + n) * 2 + 1] = bestY * SMALLER * 2;
        }
    }

    /** How the block at {@code (x, y)} moved, across, in half pixels; {@link #look} did its slice. */
    int across(final int x, final int y) {
        return moves[(y / BLOCKS * across + x / BLOCKS) * 2];
    }

    int down(final int x, final int y) {
        return moves[(y / BLOCKS * across + x / BLOCKS) * 2 + 1];
    }

    private int away(final int x, final int y, final int fromX, final int fromY, final int w, final int h,
                     final int most) {
        int sum = 0;
        for (int row = 0; row < h; row++) {
            final int a = (y + row) * width + x;
            final int b = (fromY + row) * width + fromX;
            for (int n = 0; n < w; n++) {
                sum += Math.abs((small[a + n] & 0xFF) - (before[b + n] & 0xFF));
            }
            if (sum >= most) {
                return sum;
            }
        }
        return sum;
    }
}
