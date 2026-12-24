/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.probe;

/**
 * The last reading the server sent this player's network probe, as its display and the HUD show it, and the one HOLD
 * kept still. On a dedicated server it stays empty.
 */
public final class ProbeView {

    private static volatile ProbeReading latest = ProbeReading.nothing();
    private static volatile ProbeReading held = ProbeReading.nothing();
    private static volatile boolean holding;
    /* Whether the server has said anything in this world. */
    private static volatile boolean heard;

    private ProbeView() {
    }

    /** Takes in what the server read. */
    public static void accept(final ProbeReading reading) {
        latest = reading;
        heard = true;
    }

    /** The player left the world: what was read in it, held or not, is nothing in the next. */
    public static void forget() {
        latest = ProbeReading.nothing();
        held = latest;
        holding = false;
        heard = false;
    }

    /** What to show: the reading HOLD kept while it is pressed, the latest otherwise. */
    public static ProbeReading shown(final boolean hold) {
        if (hold && !holding) {
            // A probe come into a world with HOLD pressed keeps the first reading it is told there.
            held = latest;
            holding = heard;
        } else if (!hold) {
            holding = false;
        }
        return hold ? held : latest;
    }
}
