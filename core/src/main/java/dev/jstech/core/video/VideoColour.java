/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

/**
 * A colour as a video keeps it and as a screen shows it: BT.709's brightness, blue and red, each over the whole of a
 * byte.
 */
final class VideoColour {

    private static final int HALF = 1 << 15;
    /* The alpha of a colour nothing shows through. */
    private static final int SOLID = 0xFF << 24;

    private VideoColour() {
    }

    static int luma(final int argb) {
        final int r = argb >> 16 & 0xFF;
        final int g = argb >> 8 & 0xFF;
        final int b = argb & 0xFF;
        return 13933 * r + 46871 * g + 4732 * b + HALF >> 16;
    }

    static int blue(final int argb) {
        final int r = argb >> 16 & 0xFF;
        final int g = argb >> 8 & 0xFF;
        final int b = argb & 0xFF;
        return clamp((-7509 * r - 25259 * g + 32768 * b + HALF >> 16) + 128);
    }

    static int red(final int argb) {
        final int r = argb >> 16 & 0xFF;
        final int g = argb >> 8 & 0xFF;
        final int b = argb & 0xFF;
        return clamp((32768 * r - 29763 * g - 3005 * b + HALF >> 16) + 128);
    }

    static int argb(final int luma, final int blue, final int red) {
        final int u = blue - 128;
        final int v = red - 128;
        final int r = clamp(luma + (103206 * v + HALF >> 16));
        final int g = clamp(luma - (12276 * u + 30679 * v + HALF >> 16));
        final int b = clamp(luma + (121609 * u + HALF >> 16));
        return SOLID | r << 16 | g << 8 | b;
    }

    /** The four colours mixed evenly. */
    static int mix(final int a, final int b, final int c, final int d) {
        final int r = (a >> 16 & 0xFF) + (b >> 16 & 0xFF) + (c >> 16 & 0xFF) + (d >> 16 & 0xFF) + 2 >> 2;
        final int g = (a >> 8 & 0xFF) + (b >> 8 & 0xFF) + (c >> 8 & 0xFF) + (d >> 8 & 0xFF) + 2 >> 2;
        final int blue = (a & 0xFF) + (b & 0xFF) + (c & 0xFF) + (d & 0xFF) + 2 >> 2;
        return r << 16 | g << 8 | blue;
    }

    static int clamp(final int value) {
        return value < 0 ? 0 : Math.min(value, 255);
    }
}
