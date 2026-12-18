/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Objects;

/**
 * One network's side of a federation: a port of one of its WAN Gateway Computers whose line is up to a port of a
 * gateway on another network that has a Mainframe of its own, or a modem in a call with another network's modem
 * (computers/docs/design/internet.md). Each side publishes its own, so a federation stands while both do.
 *
 * @param from       the network this side is
 * @param to         the network at the far end of the line
 * @param gateway    where this side's gateway stands, as a packed block position
 * @param port       its port, 1 to 4
 * @param farGateway where the far side's gateway stands
 * @param farPort    its port
 * @param line       the line between them
 * @param capacity   the most items a tick this side's gateway can pass: its processors' capacity
 * @param settings   this side's port switches: what {@code to} may do on {@code from}, and whether this port passes
 *                   {@code to}'s requests on to the other networks {@code from} is federated with
 * @param pace       how often an item crosses and how long a call waits on the way: every tick and at once for a line,
 *                   slower for a telephone call
 */
public record FederationEdge(NetworkUuid from, NetworkUuid to, long gateway, int port, long farGateway, int farPort,
                             DataLink line, long capacity, PortSettings settings, Pace pace) {

    public FederationEdge {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(line, "line");
        Objects.requireNonNull(settings, "settings");
        Objects.requireNonNull(pace, "pace");
    }

    /** A side over a line, which passes items every tick and adds no wait of its own. */
    public FederationEdge(final NetworkUuid from, final NetworkUuid to, final long gateway, final int port,
                          final long farGateway, final int farPort, final DataLink line, final long capacity,
                          final PortSettings settings) {
        this(from, to, gateway, port, farGateway, farPort, line, capacity, settings, Pace.LINE);
    }

    /** The most items a tick cross this side of the line: the line's speed, or the gateway's when it is slower. */
    public long speed() {
        return Math.min(line.throughput(), capacity);
    }

    /** Whether this side is a modem's call over the telephone rather than a gateway's line. */
    public boolean byTelephone() {
        return !pace.equals(Pace.LINE);
    }

    /**
     * How a side passes its items and calls. A telephone call carries fewer than one item a tick, so it passes one
     * every few ticks, and each call across it waits a little longer, as a modem's lag is longer than a line's.
     *
     * @param ticksPerItem how many ticks pass between two items, 1 for every tick
     * @param lagTicks     how many ticks a call across it waits beyond the line's own
     */
    public record Pace(int ticksPerItem, int lagTicks) {

        /** A line's: an item every tick, no wait of its own. */
        public static final Pace LINE = new Pace(1, 0);

        public Pace {
            if (ticksPerItem < 1 || lagTicks < 0) {
                throw new IllegalArgumentException("a pace passes at least one item in some ticks and waits no less "
                        + "than nothing; got " + ticksPerItem + " and " + lagTicks);
            }
        }
    }
}
