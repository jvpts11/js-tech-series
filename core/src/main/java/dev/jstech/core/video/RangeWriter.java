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
 * Writes choices of two so that the likely ones cost almost nothing: a range coder over chances that learn as they
 * are used, the way LZMA's works. {@link RangeReader} reads them back with the same chances.
 */
final class RangeWriter {

    /** How finely a chance is kept: out of 2048. */
    static final int CHANCE_BITS = 11;
    /** An even chance, which every one starts as. */
    static final short EVEN = 1 << CHANCE_BITS - 1;
    /** How fast a chance follows what comes: a sixteenth of the way each time. */
    static final int LEARN = 4;

    private static final int TOP = 1 << 24;

    private byte[] out = new byte[1 << 14];
    private int size;
    private long low;
    private int range;
    private int held;
    private int waiting;

    /** Starts afresh, keeping its buffer. */
    void reset() {
        size = 0;
        low = 0;
        range = -1;
        held = 0;
        waiting = 1;
    }

    /** Writes {@code bit}, 0 or 1, by the chance at {@code at} of {@code chances}, which learns from it. */
    void bit(final short[] chances, final int at, final int bit) {
        final int chance = chances[at];
        final int bound = (range >>> CHANCE_BITS) * chance;
        if (bit == 0) {
            range = bound;
            chances[at] = (short) (chance + ((1 << CHANCE_BITS) - chance >> LEARN));
        } else {
            low += bound & 0xFFFFFFFFL;
            range -= bound;
            chances[at] = (short) (chance - (chance >> LEARN));
        }
        while (Integer.compareUnsigned(range, TOP) < 0) {
            range <<= 8;
            shift();
        }
    }

    /** Writes the lowest {@code count} bits of {@code value}, highest first, each as likely as not. */
    void even(final int value, final int count) {
        for (int n = count - 1; n >= 0; n--) {
            range >>>= 1;
            if ((value >> n & 1) != 0) {
                low += range & 0xFFFFFFFFL;
            }
            while (Integer.compareUnsigned(range, TOP) < 0) {
                range <<= 8;
                shift();
            }
        }
    }

    /** Ends it, so that everything written can be read back. */
    void finish() {
        for (int n = 0; n < 5; n++) {
            shift();
        }
    }

    /** What was written so far; the first {@link #size()} bytes of it count. */
    byte[] bytes() {
        return out;
    }

    int size() {
        return size;
    }

    private void shift() {
        if (low < 0xFF000000L || low > 0xFFFFFFFFL) {
            final int carry = (int) (low >>> 32);
            int next = held;
            do {
                put((byte) (next + carry));
                next = 0xFF;
            } while (--waiting != 0);
            held = (int) (low >>> 24) & 0xFF;
        }
        waiting++;
        low = (low & 0x00FFFFFFL) << 8;
    }

    private void put(final byte value) {
        if (size == out.length) {
            out = Arrays.copyOf(out, size * 2);
        }
        out[size++] = value;
    }
}
