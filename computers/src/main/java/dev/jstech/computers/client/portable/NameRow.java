/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import org.jetbrains.annotations.Nullable;

/**
 * Where the names of a row of icons stand: each under the middle of its icon as long as it can, moved aside only as far
 * as a long neighbour or the screen's edge asks, so no two of them touch.
 */
final class NameRow {

    /* How far from the screen's left edge a name keeps; at the right, the room after its last letter does for it. */
    private static final float EDGE = 1.0F;

    private NameRow() {
    }

    /**
     * The middles of names {@code widths} wide, one under each icon of a row of cells {@code cell} wide from the left
     * of a screen {@code width} wide, {@code gap} apart at least; or null when they do not fit on it so.
     */
    @Nullable
    static float[] lay(final float[] widths, final float cell, final float width, final float gap) {
        final float[] left = new float[widths.length];
        float free = EDGE;
        for (int n = 0; n < widths.length; n++) {
            left[n] = Math.max(free, cell * n + (cell - widths[n]) / 2);
            free = left[n] + widths[n] + gap;
        }
        // What the last ones ran past the right edge is taken back from the ones before them, as far as it reaches.
        float most = width;
        for (int n = widths.length - 1; n >= 0 && left[n] + widths[n] > most; n--) {
            left[n] = most - widths[n];
            most = left[n] - gap;
        }
        if (widths.length > 0 && left[0] < EDGE) {
            return null;
        }
        final float[] middles = new float[widths.length];
        for (int n = 0; n < widths.length; n++) {
            middles[n] = left[n] + widths[n] / 2;
        }
        return middles;
    }
}
