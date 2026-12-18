/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import net.minecraft.Util;

/**
 * Two clicks on one row of a list close enough together to open it, timed by the clock rather than by frames drawn, so
 * a fast screen and a slow one agree on what a double click is.
 */
final class RowClicks {

    private int lastRow = -1;
    private long lastAt;

    /* As the desktop's own icons take a double click. */
    private static final long DOUBLE_CLICK_MS = 300L;

    /** Takes a click on {@code row}; whether it is the second of a double click. A third starts over. */
    boolean twice(final int row) {
        final long now = Util.getMillis();
        final boolean twice = row == lastRow && now - lastAt < DOUBLE_CLICK_MS;
        lastRow = twice ? -1 : row;
        lastAt = now;
        return twice;
    }
}
