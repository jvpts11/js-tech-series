/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.MachineAtPayload;
import dev.jstech.core.uuid.NodeUuid;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Which machine stands at each address, as the server last told this game: at a rack's, the server its screen is
 * turned to. What this game keeps for a machine is kept by it ({@link HostMemory}), so one server of a rack never
 * shows what another's screen did.
 */
public final class MachineAt {

    private static final Map<IHostAddress, NodeUuid> HERE = new HashMap<>();

    private MachineAt() {
    }

    /** Takes the server's word for which machine stands at an address now. */
    public static void accept(final MachineAtPayload payload) {
        HERE.put(payload.hostPos(), payload.machine());
    }

    /** The machine at {@code host} now, or null when the server never said. */
    @Nullable
    public static NodeUuid of(final IHostAddress host) {
        return HERE.get(host);
    }

    /**
     * Runs {@code action} as if {@code machine} still stood at {@code host}: a screen that closes as the rack turns to
     * another server keeps what it holds for the server it was opened on.
     */
    public static void as(final IHostAddress host, @Nullable final NodeUuid machine, final Runnable action) {
        final NodeUuid now = HERE.get(host);
        put(host, machine);
        try {
            action.run();
        } finally {
            put(host, now);
        }
    }

    /** Forgets every address and everything kept for the machines there, as the player leaves a world. */
    public static void leftTheWorld() {
        HERE.clear();
        HostMemory.forgetAll();
    }

    private static void put(final IHostAddress host, @Nullable final NodeUuid machine) {
        if (machine == null) {
            HERE.remove(host);
        } else {
            HERE.put(host, machine);
        }
    }
}
