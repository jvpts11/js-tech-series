/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.Locale;
import java.util.Optional;

/**
 * How a program talks through a port (computers/docs/design/internet.md): a connection both ways, as TCP, or single
 * messages, as UDP.
 */
public enum PortProtocol {
    TCP("tcp"),
    UDP("udp");

    private final String id;

    PortProtocol(final String id) {
        this.id = id;
    }

    /** The name it is saved and typed by, in small letters. */
    public String id() {
        return id;
    }

    /** The name it is shown by, as the tables of every system write it. */
    public String shown() {
        return id.toUpperCase(Locale.ROOT);
    }

    /** The other way of talking, as a choice between the two turns over. */
    public PortProtocol other() {
        return this == TCP ? UDP : TCP;
    }

    /** The protocol {@code typed} names, in any letters. */
    public static Optional<PortProtocol> byId(final String typed) {
        for (final PortProtocol protocol : values()) {
            if (protocol.id.equalsIgnoreCase(typed)) {
                return Optional.of(protocol);
            }
        }
        return Optional.empty();
    }
}
