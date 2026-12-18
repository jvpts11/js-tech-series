/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.core.uuid.NetworkUuid;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.jetbrains.annotations.Nullable;

/**
 * Stamps of the changes to who a network's computers are that no node joining or leaving shows: a hostname chosen, a
 * virtual machine or zone started or stopped, an address fixed. The index a network's ways are found by is kept while
 * neither its roster nor its stamp here moves (computers/docs/design/internet.md), so a change on one network rebuilds
 * that network's index alone. Pure, so the machine that makes the change tells it without knowing anything else.
 *
 * <p>Stamps only grow, from one clock, so a network's stamp never comes back to a value an index was built at.
 */
public final class HostIdentities {

    private static final AtomicLong CLOCK = new AtomicLong();
    private static final Map<NetworkUuid, Long> STAMPS = new ConcurrentHashMap<>();

    private HostIdentities() {
    }

    /** Says a computer of {@code network} changed its hostname, address or guests; nothing for a machine on none. */
    public static void changed(@Nullable final NetworkUuid network) {
        if (network != null) {
            STAMPS.put(network, CLOCK.incrementAndGet());
        }
    }

    /** {@code network}'s stamp: the same as long as no computer of it changed so; 0 for one never changed. */
    public static long of(final NetworkUuid network) {
        return STAMPS.getOrDefault(network, 0L);
    }
}
