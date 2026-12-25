/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.GreeterPayload;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * The greeters machines have sent, kept until their desktop is drawn: the greeter arrives as the desktop opens, and
 * may arrive before its screen exists to take it.
 */
public final class Greeters {

    private static final Map<IHostAddress, GreeterPayload> PENDING = HostMemory.ofAll();

    private Greeters() {
    }

    /** A machine's greeter, kept for its desktop. */
    public static void accept(final GreeterPayload payload) {
        PENDING.put(payload.hostPos(), payload);
    }

    /** That machine's greeter, taken, or null when none waits. */
    @Nullable
    static GreeterPayload take(final IHostAddress host) {
        return PENDING.remove(host);
    }
}
