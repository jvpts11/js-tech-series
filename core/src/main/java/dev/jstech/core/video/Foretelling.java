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
 * What a block of a picture is foretold to be: the last picture's pixels moved by some half pixels, or the edge of the
 * blocks already drawn beside it carried across. What is written and what is read back foretell the same.
 */
final class Foretelling {

    /** The ways a block drawn afresh is foretold: one even colour, its upper neighbour's foot, its left one's edge. */
    static final int EVEN = 0;
    static final int DOWNWARDS = 1;
    static final int ACROSS = 2;
    static final int WAYS = 3;

    private Foretelling() {
    }

    /**
     * The {@code side} by {@code side} pixels of {@code plane} at {@code (x, y)}, in {@code 1 / unit} of a pixel, each
     * place between pixels the mix of those round it; into {@code out}, row by row.
     */
    static void moved(final byte[] plane, final int stride, final int x, final int y, final int unit, final int side,
                      final byte[] out) {
        final int bits = unit == 2 ? 1 : 2;
        final int across = x & unit - 1;
        final int down = y & unit - 1;
        int from = (y >> bits) * stride + (x >> bits);
        if (across == 0 && down == 0) {
            for (int row = 0; row < side; row++) {
                System.arraycopy(plane, from, out, row * side, side);
                from += stride;
            }
        } else if (down == 0) {
            mix(plane, from, stride, 1, across, bits, side, out);
        } else if (across == 0) {
            mix(plane, from, stride, stride, down, bits, side, out);
        } else {
            final int round = 1 << 2 * bits - 1;
            final int a = (unit - across) * (unit - down);
            final int b = across * (unit - down);
            final int c = (unit - across) * down;
            final int d = across * down;
            for (int row = 0; row < side; row++) {
                final int at = row * side;
                for (int n = 0; n < side; n++) {
                    out[at + n] = (byte) (a * (plane[from + n] & 0xFF) + b * (plane[from + n + 1] & 0xFF)
                            + c * (plane[from + n + stride] & 0xFF) + d * (plane[from + n + stride + 1] & 0xFF)
                            + round >> 2 * bits);
                }
                from += stride;
            }
        }
    }

    /**
     * What the {@code side} by {@code side} pixels at {@code at} are foretold as by the pixels drawn round them, the
     * way {@code way}; 128 where there are none. {@code above} and {@code left} say whether there are.
     */
    static void fresh(final byte[] plane, final int stride, final int at, final int side, final int way,
                      final boolean above, final boolean left, final byte[] out) {
        if (way == DOWNWARDS && above) {
            for (int row = 0; row < side; row++) {
                System.arraycopy(plane, at - stride, out, row * side, side);
            }
            return;
        }
        if (way == ACROSS && left) {
            for (int row = 0; row < side; row++) {
                final byte edge = plane[at + row * stride - 1];
                for (int n = 0; n < side; n++) {
                    out[row * side + n] = edge;
                }
            }
            return;
        }
        int sum = 0;
        int count = 0;
        for (int n = 0; n < side; n++) {
            if (above) {
                sum += plane[at - stride + n] & 0xFF;
                count++;
            }
            if (left) {
                sum += plane[at + n * stride - 1] & 0xFF;
                count++;
            }
        }
        Arrays.fill(out, 0, side * side, (byte) (count == 0 ? 128 : (sum + count / 2) / count));
    }

    /** Draws {@code told}, {@code side} by {@code side} pixels, at {@code at} of {@code plane}. */
    static void put(final byte[] told, final int side, final byte[] plane, final int stride, final int at) {
        for (int row = 0; row < side; row++) {
            System.arraycopy(told, row * side, plane, at + row * stride, side);
        }
    }

    /** Draws eight by eight pixels: those of {@code told} from {@code from}, plus what {@code left} says is left. */
    static void put(final byte[] told, final int side, final int from, final int[] left, final byte[] plane,
                    final int stride, final int at) {
        for (int row = 0; row < 8; row++) {
            final int source = from + row * side;
            final int target = at + row * stride;
            for (int n = 0; n < 8; n++) {
                plane[target + n] = (byte) VideoColour.clamp((told[source + n] & 0xFF) + left[row * 8 + n]);
            }
        }
    }

    /* Each pixel mixed with the one {@code next} bytes on, {@code part} parts of it. */
    private static void mix(final byte[] plane, final int start, final int stride, final int next, final int part,
                            final int bits, final int side, final byte[] out) {
        final int rest = (1 << bits) - part;
        final int round = 1 << bits - 1;
        for (int row = 0; row < side; row++) {
            final int from = start + row * stride;
            final int at = row * side;
            for (int n = 0; n < side; n++) {
                out[at + n] = (byte) (rest * (plane[from + n] & 0xFF) + part * (plane[from + n + next] & 0xFF)
                        + round >> bits);
            }
        }
    }
}
