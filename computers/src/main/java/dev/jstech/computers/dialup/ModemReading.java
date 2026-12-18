/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import java.util.Objects;

/**
 * A computer's modem as its system's tools read it: which it is, the number it answers at, whether it answers, and the
 * call it is in.
 *
 * @param modem     the modem's name, empty with none
 * @param port      the serial port it is on
 * @param number    the number it answers at
 * @param answering whether it answers calls
 * @param inCall    whether it is in a call, dialled or answered
 * @param up        whether that call is up, past the handshake
 * @param farName   the far end's network name, or its number
 * @param bps       the speed the call runs at
 */
public record ModemReading(String modem, String port, String number, boolean answering, boolean inCall, boolean up,
                           String farName, int bps) {

    /** A computer with no modem. */
    public static final ModemReading NONE = new ModemReading("", "", "", false, false, false, "", 0);

    public ModemReading {
        modem = Objects.requireNonNullElse(modem, "");
        port = Objects.requireNonNullElse(port, "");
        number = Objects.requireNonNullElse(number, "");
        farName = Objects.requireNonNullElse(farName, "");
    }

    /** Whether the computer has a modem at all. */
    public boolean present() {
        return !modem.isEmpty();
    }
}
