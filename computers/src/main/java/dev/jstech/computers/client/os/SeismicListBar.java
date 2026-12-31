/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import net.minecraft.client.gui.GuiGraphics;

/** The thin bar beside one of the Seismic Viewer's lists that says there is more of it, and where in it one is. */
final class SeismicListBar {

    /** What a list leaves the bar at its right. */
    static final int ROOM = 7;
    private static final int WIDTH = 3;
    private static final int LEAST_KNOB = 6;

    private SeismicListBar() {
    }

    /**
     * Draws it ending at {@code right}, {@code tall} from {@code top}, for a list of {@code of} rows that shows
     * {@code fits} from {@code first}; nothing for one that shows them all.
     */
    static void draw(final GuiGraphics g, final int right, final int top, final int tall, final int of, final int fits,
                     final int first, final int track, final int knob) {
        if (of <= fits || tall <= 0) {
            return;
        }
        g.fill(right - WIDTH, top, right, top + tall, track);
        final int knobH = Math.max(LEAST_KNOB, tall * fits / of);
        final int at = (tall - knobH) * Math.min(first, of - fits) / (of - fits);
        g.fill(right - WIDTH, top + at, right, top + at + knobH, knob);
    }
}
