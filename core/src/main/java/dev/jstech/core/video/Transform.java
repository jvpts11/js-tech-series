/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

/**
 * Turns what is left of eight by eight pixels, once what was foretold is taken away, into how much of each pattern it
 * is made of, and drops what the eye would not miss: the whole-number transform and the steps H.264 uses for blocks of
 * that size, so what is written and what is read back are the same to the last bit on every machine.
 */
final class Transform {

    /** How many pixels, and how many patterns, a block has. */
    static final int SIZE = 64;
    /** The coarsest a picture is kept: its steps double every six. */
    static final int COARSEST = 51;

    /** The order the patterns are written in, from the plainest to the finest. */
    static final int[] ORDER = {
        0, 1, 8, 16, 9, 2, 3, 10, 17, 24, 32, 25, 18, 11, 4, 5, 12, 19, 26, 33, 40, 48, 41, 34, 27, 20, 13, 6, 7, 14,
        21, 28, 35, 42, 49, 56, 57, 50, 43, 36, 29, 22, 15, 23, 30, 37, 44, 51, 58, 59, 52, 45, 38, 31, 39, 46, 53,
        60, 61, 54, 47, 55, 62, 63};

    /* How much a pattern is worth in each of the six steps of a doubling, by which of the six kinds it is. */
    private static final int[][] DOWN = {
        {13107, 11428, 20972, 12222, 16777, 15481}, {11916, 10826, 19174, 11058, 14980, 14290},
        {10082, 8943, 15978, 9675, 12710, 11985}, {9362, 8228, 14913, 8931, 11984, 11259},
        {8192, 7346, 13159, 7740, 10486, 9777}, {7282, 6428, 11570, 6830, 9118, 8640}};
    private static final int[][] UP = {
        {20, 18, 32, 19, 25, 24}, {22, 19, 35, 21, 28, 26}, {26, 23, 42, 24, 33, 31}, {28, 25, 45, 26, 35, 33},
        {32, 28, 51, 30, 40, 38}, {36, 32, 58, 34, 46, 43}};
    /* Which of the six kinds a pattern is, by its row and its column within four by four. */
    private static final int[] KIND = {0, 3, 4, 3, 3, 1, 5, 1, 4, 5, 2, 5, 3, 1, 5, 1};
    /* The two tables above for each pattern in the order it is written, so the loops look nothing else up. */
    private static final int[][] DOWN_BY_ORDER = byOrder(DOWN);
    private static final int[][] UP_BY_ORDER = byOrder(UP);

    private Transform() {
    }

    /** The patterns {@code block}'s pixels are made of, in its place. */
    static void forward(final int[] block) {
        for (int n = 0; n < SIZE; n += 8) {
            forward(block, n, 1);
        }
        for (int n = 0; n < 8; n++) {
            forward(block, n, 8);
        }
    }

    /**
     * Rounds the patterns of {@code block} to the steps of {@code coarseness}, in the order they are written, into
     * {@code levels}. A block foretold from the last picture is rounded down harder than one drawn afresh.
     *
     * @return where the last one that is not nothing is, or -1 when all are
     */
    static int quantise(final int[] block, final int coarseness, final boolean fresh, final int[] levels) {
        final int[] down = DOWN_BY_ORDER[coarseness % 6];
        final int bits = 16 + coarseness / 6;
        final int half = (1 << bits) / 2;
        final int round = (1 << bits) / (fresh ? 3 : 6);
        int last = -1;
        for (int n = 0; n < SIZE; n++) {
            final int value = block[ORDER[n]];
            // The plainest pattern, how bright the whole block is, is rounded evenly: always down, it would drift.
            final int level = Math.abs(value) * down[n] + (n == 0 ? half : round) >>> bits;
            levels[n] = value < 0 ? -level : level;
            if (level != 0) {
                last = n;
            }
        }
        return last;
    }

    /** The patterns {@code levels} stand for, up to {@code last}, into {@code block}, which starts as nothing. */
    static void restore(final int[] levels, final int last, final int coarseness, final int[] block) {
        final int[] up = UP_BY_ORDER[coarseness % 6];
        final int shift = coarseness / 6;
        for (int n = 0; n <= last; n++) {
            if (levels[n] != 0) {
                block[ORDER[n]] = (levels[n] * up[n] << shift) + 2 >> 2;
            }
        }
    }

    /** The pixels those patterns make, in their place. */
    static void inverse(final int[] block) {
        for (int n = 0; n < SIZE; n += 8) {
            inverse(block, n, 1);
        }
        for (int n = 0; n < 8; n++) {
            inverse(block, n, 8);
        }
        for (int n = 0; n < SIZE; n++) {
            block[n] = block[n] + 32 >> 6;
        }
    }

    /** How large the steps of {@code coarseness} are, as a brightness, times sixteen. */
    static int step(final int coarseness) {
        return UP[coarseness % 6][0] << coarseness / 6 >> 1;
    }

    private static void forward(final int[] b, final int at, final int by) {
        final int s07 = b[at] + b[at + 7 * by];
        final int s16 = b[at + by] + b[at + 6 * by];
        final int s25 = b[at + 2 * by] + b[at + 5 * by];
        final int s34 = b[at + 3 * by] + b[at + 4 * by];
        final int d07 = b[at] - b[at + 7 * by];
        final int d16 = b[at + by] - b[at + 6 * by];
        final int d25 = b[at + 2 * by] - b[at + 5 * by];
        final int d34 = b[at + 3 * by] - b[at + 4 * by];
        final int a0 = s07 + s34;
        final int a1 = s16 + s25;
        final int a2 = s07 - s34;
        final int a3 = s16 - s25;
        final int a4 = d16 + d25 + d07 + (d07 >> 1);
        final int a5 = d07 - d34 - d25 - (d25 >> 1);
        final int a6 = d07 + d34 - d16 - (d16 >> 1);
        final int a7 = d16 - d25 + d34 + (d34 >> 1);
        b[at] = a0 + a1;
        b[at + by] = a4 + (a7 >> 2);
        b[at + 2 * by] = a2 + (a3 >> 1);
        b[at + 3 * by] = a5 + (a6 >> 2);
        b[at + 4 * by] = a0 - a1;
        b[at + 5 * by] = a6 - (a5 >> 2);
        b[at + 6 * by] = (a2 >> 1) - a3;
        b[at + 7 * by] = (a4 >> 2) - a7;
    }

    private static void inverse(final int[] b, final int at, final int by) {
        final int s0 = b[at];
        final int s1 = b[at + by];
        final int s2 = b[at + 2 * by];
        final int s3 = b[at + 3 * by];
        final int s4 = b[at + 4 * by];
        final int s5 = b[at + 5 * by];
        final int s6 = b[at + 6 * by];
        final int s7 = b[at + 7 * by];
        final int a0 = s0 + s4;
        final int a2 = s0 - s4;
        final int a4 = (s2 >> 1) - s6;
        final int a6 = (s6 >> 1) + s2;
        final int b0 = a0 + a6;
        final int b2 = a2 + a4;
        final int b4 = a2 - a4;
        final int b6 = a0 - a6;
        final int a1 = s5 - s3 - s7 - (s7 >> 1);
        final int a3 = s1 + s7 - s3 - (s3 >> 1);
        final int a5 = s7 - s1 + s5 + (s5 >> 1);
        final int a7 = s3 + s5 + s1 + (s1 >> 1);
        final int b1 = (a7 >> 2) + a1;
        final int b3 = a3 + (a5 >> 2);
        final int b5 = (a3 >> 2) - a5;
        final int b7 = a7 - (a1 >> 2);
        b[at] = b0 + b7;
        b[at + by] = b2 + b5;
        b[at + 2 * by] = b4 + b3;
        b[at + 3 * by] = b6 + b1;
        b[at + 4 * by] = b6 - b1;
        b[at + 5 * by] = b4 - b3;
        b[at + 6 * by] = b2 - b5;
        b[at + 7 * by] = b0 - b7;
    }

    private static int[][] byOrder(final int[][] table) {
        final int[][] made = new int[table.length][SIZE];
        for (int step = 0; step < table.length; step++) {
            for (int n = 0; n < SIZE; n++) {
                made[step][n] = table[step][KIND[(ORDER[n] >> 3 & 3) << 2 | ORDER[n] & 3]];
            }
        }
        return made;
    }
}
