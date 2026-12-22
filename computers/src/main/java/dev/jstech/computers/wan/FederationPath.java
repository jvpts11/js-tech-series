/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;

/**
 * The way from one network to another it is federated with, directly or through networks that relay for it.
 *
 * @param networks     every network on the way, the asking one first and the one reached last
 * @param out          the side of each link the way leaves by, one a link: the first leaves the asking network
 * @param grant        the reached network's port the way comes in by: what the asking network may do there
 * @param speed        the most items a tick the way carries: its slowest line or gateway
 * @param ticksPerItem how many ticks pass between two items on the way: its slowest side's, 1 when every side is a
 *                     line
 * @param lagTicks     how many ticks a call along the way waits beyond its lines': what its telephone calls add
 */
public record FederationPath(List<NetworkUuid> networks, List<FederationEdge> out, PortSettings grant, long speed,
                             int ticksPerItem, int lagTicks) {

    public FederationPath {
        networks = List.copyOf(networks);
        out = List.copyOf(out);
    }

    /**
     * The way through {@code networks} by the sides {@code out}, its pace read off those sides once here, as a route
     * is asked for its pace on every tick it carries.
     */
    public FederationPath(final List<NetworkUuid> networks, final List<FederationEdge> out, final PortSettings grant,
                          final long speed) {
        this(networks, out, grant, speed, slowestOf(out), lagOf(out));
    }

    /** The network the way reaches. */
    public NetworkUuid target() {
        return networks.getLast();
    }

    /** The network that asks: where the way starts. */
    public NetworkUuid source() {
        return networks.getFirst();
    }

    /** How many lines the way crosses. */
    public int hops() {
        return out.size();
    }

    /** The networks between the two ends, each relaying for the asking one. */
    public List<NetworkUuid> relays() {
        return networks.subList(1, networks.size() - 1);
    }

    /** Whether the asking network may do {@code right} on the one reached. */
    public boolean allows(final WanRight right) {
        return grant.allows(right);
    }

    /**
     * The most items that cross the way at game tick {@code now}: its speed, or, on a way slower than an item a tick,
     * one item on the ticks it passes one and none between.
     */
    public long speedAt(final long now) {
        if (ticksPerItem <= 1) {
            return speed;
        }
        return Math.floorMod(now, ticksPerItem) == 0 ? Math.min(1L, speed) : 0L;
    }

    private static int slowestOf(final List<FederationEdge> out) {
        int slowest = 1;
        for (final FederationEdge side : out) {
            slowest = Math.max(slowest, side.pace().ticksPerItem());
        }
        return slowest;
    }

    private static int lagOf(final List<FederationEdge> out) {
        int lag = 0;
        for (final FederationEdge side : out) {
            lag += side.pace().lagTicks();
        }
        return lag;
    }
}
