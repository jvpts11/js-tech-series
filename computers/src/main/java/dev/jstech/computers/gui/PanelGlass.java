/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

/**
 * The glass of flat monitors joined into one screen, and how wide the desktop shown on it is.
 *
 * <p>The desktop takes the shape of the glass (computers/docs/design/peripherals.md): as wide as a monitor alone shows
 * it at the least, and at the most 21 to 9, always as tall. Where the glass would be longer than that, the chin under
 * it is thinner, so the glass is taller and no black is left at its sides; two monitors side by side come to 21 to 9
 * that way, and only three or more in one row are longer still, whose picture stands in the middle.
 *
 * <p>Everything but the desktop's width is in sixty-fourths of a block, counted from the screen's top left.
 *
 * @param left    the glass's left edge
 * @param top     its top edge
 * @param right   its right edge
 * @param bottom  its bottom edge, where the chin begins
 * @param chin    how tall the chin under it is
 * @param desktop how wide the desktop on it is, in the desktop's own pixels
 */
public record PanelGlass(int left, int top, int right, int bottom, int chin, int desktop) {

    /** How many units a block's front is across. */
    public static final int FRONT = 64;
    /** The thinnest a chin goes, which still holds the power button. */
    public static final int LEAST_CHIN = 9;

    /**
     * The glass of a screen that many monitors wide and tall, each with its glass at {@code (x0, y0)} to
     * {@code (x1, y1)} of its front.
     *
     * @param leastChin the thinnest these monitors' chin may go
     */
    public static PanelGlass of(final int x0, final int y0, final int x1, final int y1, final int wide,
                                final int tall, final int leastChin) {
        final int right = wide * FRONT - (FRONT - x1);
        final int height = tall * FRONT;
        int chin = FRONT - y1;
        if (wide > 1) {
            while (chin > leastChin && tooLong(right - x0, height - chin - y0)) {
                chin--;
            }
        }
        final int bottom = height - chin;
        final int shaped = wide > 1
                ? Math.round(MonitorGlass.HEIGHT * (float) (right - x0) / Math.max(1, bottom - y0)) : MonitorGlass.WIDTH;
        return new PanelGlass(x0, y0, right, bottom, chin,
                Math.max(MonitorGlass.WIDTH, Math.min(MonitorGlass.WIDEST, shaped)));
    }

    /* Whether a glass of that size is longer than the widest desktop, whose picture would leave black at its sides. */
    private static boolean tooLong(final int across, final int down) {
        return (long) across * MonitorGlass.HEIGHT > (long) MonitorGlass.WIDEST * Math.max(1, down);
    }
}
