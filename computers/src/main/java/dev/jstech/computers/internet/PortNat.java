/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * What a network's gateway remembers of the single messages its computers sent out over IPv4
 * (computers/docs/design/internet.md): a message going out from a computer's port leaves the gateway on the same port
 * of the network's public address, and for a while an answer to that port comes back in to the computer, with no rule,
 * as a real router's translation table lets it. Kept only while the server runs.
 */
public final class PortNat {

    /** How long a gateway remembers a message that went out: a minute of the game. */
    public static final long REMEMBERED_TICKS = 1200L;

    private static final Map<Key, Mapping> MAPPINGS = new HashMap<>();
    /* When the table is next swept of what it no longer remembers: a network sending from many ports never piles up. */
    private static long nextSweep;

    private PortNat() {
    }

    /** Where an answer to a port of a network's public address goes: a computer of the network, and its port. */
    public record Mapping(NodeUuid node, int port, long until) {
    }

    private record Key(NetworkUuid network, PortProtocol protocol, int port) {
    }

    /** Remembers that {@code node} of {@code network} sent a message out from {@code port}, at {@code now}. */
    public static void sent(final NetworkUuid network, final PortProtocol protocol, final int port,
                            final NodeUuid node, final long now) {
        if (now >= nextSweep) {
            MAPPINGS.values().removeIf(held -> held.until() < now);
            nextSweep = now + REMEMBERED_TICKS;
        }
        MAPPINGS.put(new Key(network, protocol, port), new Mapping(node, port, now + REMEMBERED_TICKS));
    }

    /** Where an answer arriving at {@code network}'s public address on {@code port} goes, if it is remembered now. */
    public static Optional<Mapping> answer(final NetworkUuid network, final PortProtocol protocol, final int port,
                                           final long now) {
        final Key key = new Key(network, protocol, port);
        final Mapping held = MAPPINGS.get(key);
        if (held == null) {
            return Optional.empty();
        }
        if (held.until() < now) {
            MAPPINGS.remove(key);
            return Optional.empty();
        }
        return Optional.of(held);
    }

    /** Forgets everything, as a server that stops does. */
    public static void clear() {
        MAPPINGS.clear();
        nextSweep = 0L;
    }
}
