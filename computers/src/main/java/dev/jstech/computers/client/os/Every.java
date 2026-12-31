/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.Util;

/**
 * Something a window does again every so many milliseconds while it is drawn, such as asking the server for fresh rows:
 * timed by the clock, so a screen drawing many frames a second does not ask more often than one drawing few, and a
 * window drawn on a screen and on its monitor's face in the world at once asks as often as one drawn once.
 */
final class Every {

    private final long periodMs;
    private long lastAt;

    /** Every {@code periodMs} milliseconds, the first time one period from now. */
    Every(final long periodMs) {
        this(periodMs, Util.getMillis());
    }

    private Every(final long periodMs, final long lastAt) {
        this.periodMs = periodMs;
        this.lastAt = lastAt;
    }

    /** Every {@code periodMs} milliseconds, the first time at once. */
    static Every startingNow(final long periodMs) {
        return new Every(periodMs, Util.getMillis() - periodMs);
    }

    /** Whether it is time again; when it is, the next time is one period on. */
    boolean due() {
        return due(periodMs);
    }

    /**
     * Whether it is time to ask the machine at {@code host} again: on a monitor's face in the world as seldom, and from
     * as near, as {@link FaceReach} lets one ask.
     */
    boolean due(final IHostAddress host) {
        final long now = Util.getMillis();
        if (!FaceReach.due(host, lastAt, now, periodMs)) {
            return false;
        }
        lastAt = now;
        return true;
    }

    /** Whether it is {@code millis} since the last time, for something done sooner while more is going on. */
    boolean due(final long millis) {
        final long now = Util.getMillis();
        if (now - lastAt < millis) {
            return false;
        }
        lastAt = now;
        return true;
    }
}
