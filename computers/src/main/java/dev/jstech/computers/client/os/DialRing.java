/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/**
 * The ring of a dial: three quarters of a circle open at its foot, filled from its left end as far as a figure says.
 * How far round each of its dots stands is worked out once, and a frame draws whole runs of them.
 */
final class DialRing {

    /** How far from its middle it reaches, and how far in it begins. */
    static final int OUT = 40;
    private static final int IN = 33;
    private static final float DOT = ShellPen.THIN;
    private static final int SIDE = 2 * (int) Math.ceil(OUT / DOT) + 1;
    private static final double FROM = 135.0;
    private static final double ROUND = 270.0;
    private static final double TURN = 360.0;
    /* For each dot how far round it stands, from 0 to 1, or less than nothing for one that is not of the ring. */
    private static final float[] SHARES = shares();

    private DialRing() {
    }

    /** Draws it round that middle, {@code percent} of it in {@code on} and the rest in {@code off}. */
    static void draw(final ShellPen pen, final float cx, final float cy, final int percent, final int on,
                     final int off) {
        final float full = percent / 100F;
        for (int row = 0; row < SIDE; row++) {
            int start = 0;
            int kind = kind(row * SIDE, full);
            for (int column = 1; column <= SIDE; column++) {
                final int next = column == SIDE ? 0 : kind(row * SIDE + column, full);
                if (next == kind) {
                    continue;
                }
                if (kind != 0) {
                    pen.rect(cx + (start - SIDE / 2F) * DOT, cy + (row - SIDE / 2F) * DOT, (column - start) * DOT, DOT,
                            kind == 1 ? on : off);
                }
                start = column;
                kind = next;
            }
        }
    }

    /* Nothing, filled or not filled yet. */
    private static int kind(final int dot, final float full) {
        final float share = SHARES[dot];
        return share < 0F ? 0 : share < full ? 1 : 2;
    }

    private static float[] shares() {
        final float[] out = new float[SIDE * SIDE];
        for (int row = 0; row < SIDE; row++) {
            for (int column = 0; column < SIDE; column++) {
                final double dx = (column + 0.5 - SIDE / 2.0) * DOT;
                final double dy = (row + 0.5 - SIDE / 2.0) * DOT;
                final double away = Math.sqrt(dx * dx + dy * dy);
                final double round = (Math.toDegrees(Math.atan2(dy, dx)) - FROM + 2 * TURN) % TURN / ROUND;
                out[row * SIDE + column] = away >= IN && away <= OUT && round <= 1.0 ? (float) round : -1F;
            }
        }
        return out;
    }
}
