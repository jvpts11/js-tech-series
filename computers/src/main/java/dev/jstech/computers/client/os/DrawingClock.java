/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.work.GraphicsLoad;
import dev.jstech.computers.os.work.Workloads;
import java.util.HashMap;
import java.util.Map;

/**
 * The time a machine's games play by. While its graphics card keeps up with what is open it is the time of the day;
 * when everything drawn asks more of the card than it has, each second of it lasts longer, so a game on too old a card
 * goes slowly, as one did. One machine has one, whichever of its screens a game is seen on.
 */
final class DrawingClock {

    private long lastMs;
    private double drawnMs;

    private static final Map<IHostAddress, DrawingClock> CLOCKS = new HashMap<>();
    private static final double WHOLE_PERCENT = 100.0;

    private DrawingClock(final long now) {
        this.lastMs = now;
        this.drawnMs = now;
    }

    /** What the clock of the machine whose desktop is up reads, in milliseconds. */
    static long millis() {
        final long now = System.currentTimeMillis();
        final DesktopState desktop = DesktopScreen.current();
        if (desktop == null) {
            return now;
        }
        return CLOCKS.computeIfAbsent(desktop.host(), host -> new DrawingClock(now)).at(now, paceOf(desktop));
    }

    /** Forgets every machine's, as a world is left. */
    static void forget() {
        CLOCKS.clear();
    }

    /** The pace what is drawn on {@code desktop} goes at, in hundredths of its own: 100 while the card keeps up. */
    static int paceOf(final DesktopState desktop) {
        long asked = 0L;
        for (final DesktopWindow window : desktop.wm().all()) {
            asked += window.minimized() ? 0 : Workloads.of(window.appKey()).gpuPermille();
        }
        return GraphicsLoad.pacePercent((int) Math.min(Integer.MAX_VALUE,
                asked * desktop.drawingCost() / GraphicsLoad.WHOLE));
    }

    private long at(final long now, final int pacePercent) {
        this.drawnMs += Math.max(0L, now - this.lastMs) * pacePercent / WHOLE_PERCENT;
        this.lastMs = now;
        return (long) this.drawnMs;
    }
}
