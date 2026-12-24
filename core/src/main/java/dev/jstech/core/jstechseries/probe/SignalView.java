/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.probe;

/**
 * The last reading the server sent this player's signal probe, as its display and the HUD show it, and the one HOLD
 * kept still. On a dedicated server it stays empty.
 */
public final class SignalView {

    private static volatile SignalReading latest = SignalReading.nothing();
    private static volatile SignalReading held = SignalReading.nothing();
    private static volatile boolean holding;
    /* Whether the server has said anything in this world. */
    private static volatile boolean heard;

    private SignalView() {
    }

    /** Takes in what the server read. */
    public static void accept(final SignalReading reading) {
        latest = reading;
        heard = true;
    }

    /** The player left the world: what was read in it, held or not, is nothing in the next. */
    public static void forget() {
        latest = SignalReading.nothing();
        held = latest;
        holding = false;
        heard = false;
    }

    /** What to show: the reading HOLD kept while it is pressed, the latest otherwise. */
    public static SignalReading shown(final boolean hold) {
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
