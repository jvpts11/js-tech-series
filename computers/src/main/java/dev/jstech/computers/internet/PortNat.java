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
 * as a real router's translation table lets it. And what each computer's own firewall remembers of them the same way,
 * wherever they went, so an answer is let in where a message nobody asked for is not. Kept only while the server runs.
 */
public final class PortNat {

    /** How long a gateway remembers a message that went out: a minute of the game. */
    public static final long REMEMBERED_TICKS = 1200L;

    private static final Map<Key, Mapping> MAPPINGS = new HashMap<>();
    /* The messages each computer sent, with until when an answer to each is let past its own firewall. */
    private static final Map<Said, Long> SAID = new HashMap<>();
    /* When each table is next swept of what it no longer remembers: sending from many ports never piles up. */
    private static long nextSweep;
    private static long nextSaidSweep;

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

    /**
     * Remembers that {@code node} sent a message out from its port {@code port} to the computer {@code to}, on its own
     * network or another, at {@code now}: for a while its own firewall lets the answer back in, as one lets in what
     * belongs to a connection already made.
     */
    public static void said(final NodeUuid node, final int port, final NodeUuid to, final long now) {
        if (now >= nextSaidSweep) {
            SAID.values().removeIf(until -> until < now);
            nextSaidSweep = now + REMEMBERED_TICKS;
        }
        SAID.put(new Said(node, port, to), now + REMEMBERED_TICKS);
    }

    /** Whether {@code node} sent a message to {@code from} out of its port {@code port} lately, so this answers it. */
    public static boolean awaits(final NodeUuid node, final int port, final NodeUuid from, final long now) {
        final Long until = SAID.get(new Said(node, port, from));
        return until != null && until >= now;
    }

    /** Forgets everything, as a server that stops does. */
    public static void clear() {
        MAPPINGS.clear();
        SAID.clear();
        nextSweep = 0L;
        nextSaidSweep = 0L;
    }

    /* A message sent: the computer it left, the port it left from, and the computer it went to. */
    private record Said(NodeUuid node, int port, NodeUuid to) {
    }
}
