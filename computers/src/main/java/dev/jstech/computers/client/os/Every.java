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
 * Something a window does again every so many milliseconds while it is drawn, such as asking the server for fresh rows:
 * timed by the clock, so a screen drawing many frames a second does not ask more often than one drawing few.
 */
final class Every {

    private final long periodMs;
    private long nextAt;

    /** Every {@code periodMs} milliseconds, the first time one period from now. */
    Every(final long periodMs) {
        this.periodMs = periodMs;
        this.nextAt = Util.getMillis() + periodMs;
    }

    /** Whether it is time again; when it is, the next time is one period on. */
    boolean due() {
        final long now = Util.getMillis();
        if (now < nextAt) {
            return false;
        }
        nextAt = now + periodMs;
        return true;
    }
}
