/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.Objects;

/**
 * A rule of a network's gateway that lets the other networks reach one of its computers over IPv4
 * (computers/docs/design/internet.md): what arrives at the network's public address on {@code outside} goes to the
 * computer named {@code inside}, on {@code insidePort}. The computer is kept by its hostname, so a rule still finds it
 * when its lease changes.
 *
 * @param name       what the player calls the rule ("Shop site")
 * @param outside    the port of the network's public address
 * @param protocol   connections or single messages
 * @param inside     the hostname of the computer it goes to
 * @param insidePort the port it goes to on that computer
 * @param on         whether the rule is in force
 */
public record PortForward(String name, int outside, PortProtocol protocol, String inside, int insidePort,
                          boolean on) {

    /** The lowest port a rule names. */
    public static final int FIRST_PORT = 1;
    /** The highest port there is. */
    public static final int LAST_PORT = 65535;

    public PortForward {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(protocol, "protocol");
        Objects.requireNonNull(inside, "inside");
    }

    /** Whether {@code port} is a port a rule can name. */
    public static boolean valid(final int port) {
        return port >= FIRST_PORT && port <= LAST_PORT;
    }

    /** The same rule turned on or off. */
    public PortForward turned(final boolean now) {
        return new PortForward(name, outside, protocol, inside, insidePort, now);
    }
}
