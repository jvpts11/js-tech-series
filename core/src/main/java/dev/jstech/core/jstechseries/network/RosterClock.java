/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.network;

import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashMap;
import java.util.Map;

/**
 * When each network's roster last changed: a node of any kind joining it or leaving it. A node re-registering an equal
 * or an updated snapshot of itself, which every machine does every tick, is no change. What a reader keeps of a
 * network (an index of its machines, say) stays good while the network's stamp stays the same, so it is rebuilt when
 * a machine comes or goes and never on a schedule.
 *
 * <p>Stamps only grow, from one clock for the whole level, so a network cleared and seen again never shows a stamp a
 * reader kept from before.
 */
final class RosterClock {

    private final Map<NetworkUuid, Long> stamps = new HashMap<>();
    private long now;

    /** Says {@code network}'s roster changed. */
    void changed(final NetworkUuid network) {
        this.now++;
        this.stamps.put(network, this.now);
    }

    /** {@code network}'s stamp: the same as long as no node joined or left it; 0 for a network never seen. */
    long of(final NetworkUuid network) {
        return this.stamps.getOrDefault(network, 0L);
    }

    /** Forgets every network's stamp; the clock goes on from where it was. */
    void clear() {
        this.stamps.clear();
    }
}
