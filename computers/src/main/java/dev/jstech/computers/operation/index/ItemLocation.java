/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.index;

import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.core.uuid.NodeUuid;

import java.util.Objects;

/**
 * One entry in a NetworkIndex query result: how much of an item a single server holds, on which
 * storage tier it lives, and the read latency the query actually pays for it. Latency is carried
 * separately from the tier because a server's hardware can beat the raw disk, since a read cache card in it
 * serves reads faster than the drives behind it. Its priority is which storage the network fills first:
 * the network's own is 0, and an External Storage Bus can be set above or below it.
 */
public record ItemLocation(NodeUuid server, StorageTier tier, long quantity, int latencyTicks, int priority) {

    public ItemLocation {
        Objects.requireNonNull(server, "server must not be null");
        Objects.requireNonNull(tier, "tier must not be null");
        if (quantity < 0L) {
            throw new IllegalArgumentException("quantity must be >= 0; got " + quantity);
        }
        if (latencyTicks < 0) {
            throw new IllegalArgumentException("latencyTicks must be >= 0; got " + latencyTicks);
        }
    }

    /** A location of the network's own storage, filled in its turn. */
    public ItemLocation(final NodeUuid server, final StorageTier tier, final long quantity, final int latencyTicks) {
        this(server, tier, quantity, latencyTicks, 0);
    }

    /** A location served at its tier's own latency (no cache hardware in front of it). */
    public ItemLocation(final NodeUuid server, final StorageTier tier, final long quantity) {
        this(server, tier, quantity, tier.latencyTicks());
    }

    public ItemLocation withQuantity(final long newQuantity) {
        return new ItemLocation(server, tier, newQuantity, latencyTicks, priority);
    }

    /** The same place, answering {@code more} ticks later: the hop to the frame whose part of the index holds it. */
    public ItemLocation later(final int more) {
        return more <= 0 ? this : new ItemLocation(server, tier, quantity, latencyTicks + more, priority);
    }
}
