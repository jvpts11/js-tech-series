/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The other mods' storage networks lent to each of our networks now, in one level: each block that lends one publishes
 * it every tick for the network at its back, under a node of its own, and one that stops (broken, its chunk gone, the
 * other network gone) drops out within a tick. Nothing of it is saved.
 */
public final class ForeignStores {

    private static final Map<ServerLevel, ForeignStores> BY_LEVEL = new WeakHashMap<>();
    /* How long a published store stands without being published again, in ticks. */
    private static final long STANDS_FOR = 1L;

    private final Map<NodeUuid, Mount> mounts = new LinkedHashMap<>();

    private ForeignStores() {
    }

    /** The stores of {@code level}. */
    public static ForeignStores of(final ServerLevel level) {
        return BY_LEVEL.computeIfAbsent(level, created -> new ForeignStores());
    }

    /** {@code store}, kept under {@code node}, is lent to {@code network} at {@code now}. */
    public void publish(final NodeUuid node, final NetworkUuid network, final IForeignStore store, final long now) {
        mounts.put(node, new Mount(node, network, store, now));
    }

    /**
     * The block that lends the store kept under {@code node} is gone: kept here the store would hold its level, and
     * every chunk of it, after the level closed.
     */
    public void forget(final NodeUuid node) {
        mounts.remove(node);
    }

    /** The stores lent to {@code network} at {@code now}, in the order their blocks first published. */
    public List<Mount> of(final NetworkUuid network, final long now) {
        mounts.values().removeIf(mount -> mount.at() < now - STANDS_FOR);
        final List<Mount> lent = new ArrayList<>();
        for (final Mount mount : mounts.values()) {
            if (mount.network().equals(network)) {
                lent.add(mount);
            }
        }
        return lent;
    }

    /** A store lent to a network, under its node, and the game time it was last published at. */
    public record Mount(NodeUuid node, NetworkUuid network, IForeignStore store, long at) {
    }
}
