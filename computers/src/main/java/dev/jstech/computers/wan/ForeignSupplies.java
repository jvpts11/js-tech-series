/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The other mods' networks each of our networks may draw on now, in one level: each block that joins one publishes it
 * every tick for the network at its back, and one that stops publishing (broken, its chunk gone, its option off, its
 * other network gone) drops out within a tick, as a federation's sides do. Nothing of it is saved.
 */
public final class ForeignSupplies {

    private static final Map<ServerLevel, ForeignSupplies> BY_LEVEL = new WeakHashMap<>();
    /* How long a published supply stands without being published again, in ticks. */
    private static final long STANDS_FOR = 1L;

    private final Map<Long, Published> published = new LinkedHashMap<>();

    private ForeignSupplies() {
    }

    /** The supplies of {@code level}. */
    public static ForeignSupplies of(final ServerLevel level) {
        return BY_LEVEL.computeIfAbsent(level, created -> new ForeignSupplies());
    }

    /** {@code supply}, joined by the block at {@code block}, stands for {@code network} at {@code now}. */
    public void publish(final long block, final NetworkUuid network, final IForeignSupply supply, final long now) {
        published.put(block, new Published(network, supply, now));
    }

    /**
     * The block at {@code block} is gone: kept here its supply would hold its level, and every chunk of it, after the
     * level closed.
     */
    public void forget(final long block) {
        published.remove(block);
    }

    /** The supplies standing for {@code network} at {@code now}, in the order their blocks first published. */
    public List<IForeignSupply> of(final NetworkUuid network, final long now) {
        final List<IForeignSupply> standing = new ArrayList<>();
        published.values().removeIf(entry -> entry.at() < now - STANDS_FOR);
        for (final Published entry : published.values()) {
            if (entry.network().equals(network)) {
                standing.add(entry.supply());
            }
        }
        return standing;
    }

    private record Published(NetworkUuid network, IForeignSupply supply, long at) {
    }
}
