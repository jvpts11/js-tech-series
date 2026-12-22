/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

/** Reads back what a {@link RangeWriter} wrote. Past the end of its bytes it reads zeros, never beyond them. */
final class RangeReader {

    private static final int TOP = 1 << 24;

    private byte[] in = new byte[0];
    private int at;
    private int end;
    private int range;
    private int code;

    /** Starts reading the {@code length} bytes from {@code from} of {@code bytes}. */
    void open(final byte[] bytes, final int from, final int length) {
        in = bytes;
        at = from;
        end = from + length;
        range = -1;
        code = 0;
        for (int n = 0; n < 5; n++) {
            code = code << 8 | next();
        }
    }

    /** The next choice, by the chance at {@code at} of {@code chances}, which learns from it. */
    int bit(final short[] chances, final int index) {
        final int chance = chances[index];
        final int bound = (range >>> RangeWriter.CHANCE_BITS) * chance;
        final int bit;
        if (Integer.compareUnsigned(code, bound) < 0) {
            range = bound;
            chances[index] = (short) (chance + ((1 << RangeWriter.CHANCE_BITS) - chance >> RangeWriter.LEARN));
            bit = 0;
        } else {
            range -= bound;
            code -= bound;
            chances[index] = (short) (chance - (chance >> RangeWriter.LEARN));
            bit = 1;
        }
        while (Integer.compareUnsigned(range, TOP) < 0) {
            range <<= 8;
            code = code << 8 | next();
        }
        return bit;
    }

    /** The next {@code count} bits, highest first, each written as likely as not. */
    int even(final int count) {
        int value = 0;
        for (int n = 0; n < count; n++) {
            range >>>= 1;
            if (Integer.compareUnsigned(code, range) >= 0) {
                code -= range;
                value = value << 1 | 1;
            } else {
                value <<= 1;
            }
            while (Integer.compareUnsigned(range, TOP) < 0) {
                range <<= 8;
                code = code << 8 | next();
            }
        }
        return value;
    }

    private int next() {
        return at < end ? in[at++] & 0xFF : 0;
    }
}
