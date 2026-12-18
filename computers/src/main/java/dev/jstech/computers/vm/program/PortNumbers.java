/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The numbers a port may have, 1 to 65535, as on every real system (computers/docs/design/internet.md). */
@TextHolder
public final class PortNumbers {

    /** The lowest port there is. */
    public static final int FIRST = 1;
    /** The highest port there is. */
    public static final int LAST = 65535;
    /** The first of the ports a system picks for what goes out from a program that named none. */
    public static final int FIRST_PICKED = 49152;

    private static final TextKey NOT_A_PORT = TextKey.of("jsc.vm.port.not_a_port", "%s is not a port: 1 to 65535");

    private PortNumbers() {
    }

    /** {@code port} when it is a port, or the program stopped, saying why. */
    public static int checked(final int port, final int line) {
        if (port < FIRST || port > LAST) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NOT_A_PORT.with(port));
        }
        return port;
    }
}
