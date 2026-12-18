/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.dialup.ModemReading;
import dev.jstech.core.text.Text;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * What a shell asks of a computer's modem (computers/docs/design/internet.md): wvdial and ppp dial out, poff and pppctl
 * hang up, pppd answers. A computer with no modem answers as one with none.
 */
public interface ICliModem {

    /** The modem, its number, whether it answers and the call it is in. */
    default ModemReading modemReading() {
        return ModemReading.NONE;
    }

    /** Dials {@code number}, signing in with {@code password}; why the call could not start, if it could not. */
    default Optional<Text> dialOut(final String number, final String password) {
        return Optional.empty();
    }

    /** Hangs up the call the modem is in; false when it is in none. */
    default boolean hangUpCall() {
        return false;
    }

    /**
     * Sets whether the modem answers calls, and the password a caller gives ({@code null} keeps the one set), keeping
     * what callers may do.
     */
    default void setAnswering(final boolean answer, @Nullable final String password) {
    }
}
