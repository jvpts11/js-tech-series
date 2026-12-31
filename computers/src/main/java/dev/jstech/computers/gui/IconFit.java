/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

/**
 * How large a telephone draws an icon in the place it has for it. A telephone's screen is laid in halves of a pixel,
 * and a drawing of few texels looks right only with every texel as wide as the next: so it is drawn at the whole
 * number of halves a texel that comes nearest to filling its place, and stretched to it only where none comes near.
 */
public final class IconFit {

    /* How much smaller or larger than its place what shows of an icon may come out. */
    private static final float LEAST = 0.75F;
    private static final float MOST = 1.20F;

    private IconFit() {
    }

    /**
     * How wide and tall the whole picture is drawn, in pixels.
     *
     * @param place  how wide the place is, in pixels
     * @param texels how many texels a side the picture has
     * @param inside how many of them something is drawn on, the rest being an empty rim
     */
    public static float side(final float place, final int texels, final int inside) {
        final int halves = Math.max(1, Math.round(place * 2 / inside));
        final float shown = halves * inside / 2.0F;
        return shown >= place * LEAST && shown <= place * MOST ? halves * texels / 2.0F : place * texels / inside;
    }
}
