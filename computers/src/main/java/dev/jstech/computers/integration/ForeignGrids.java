/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.computers.wan.IForeignSupply;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The other mods' storage networks each of our networks reaches through its Network Bridges, as the bridges said last
 * tick: what a program's {@code MeNetwork.Nearest()} and {@code RsNetwork.Nearest()} find. A bridge that has not said
 * so for a while is gone, broken or its chunk unloaded.
 */
public final class ForeignGrids {

    private static final Map<ServerLevel, ForeignGrids> BY_LEVEL = new WeakHashMap<>();
    /* How long a bridge stands for its network after it last said so, in ticks. */
    private static final long STANDS_FOR = 20L;

    private final Map<BlockPos, Entry> bridges = new LinkedHashMap<>();

    private ForeignGrids() {
    }

    /** The bridges of that level. */
    public static ForeignGrids of(final ServerLevel level) {
        return BY_LEVEL.computeIfAbsent(level, any -> new ForeignGrids());
    }

    /** A bridge says, this tick, that it stands for that other network on ours. */
    public void publish(final BlockPos at, final NetworkUuid network, final IForeignGrid grid, final long now) {
        this.bridges.put(at.immutable(), new Entry(at.immutable(), network, grid, now));
    }

    /**
     * The bridge at that place is gone, broken or its chunk unloaded: it stands for nothing from now on. What it
     * published reaches its level, so kept here it would hold that level, and every chunk of it, after it closed.
     */
    public void forget(final BlockPos at) {
        this.bridges.remove(at);
    }

    /**
     * The other network of that mod our network reaches through the bridge nearest {@code from}, or null when it
     * reaches none.
     */
    @Nullable
    public IForeignGrid nearest(final NetworkUuid network, final String mod, final BlockPos from, final long now) {
        final List<Entry> found = new ArrayList<>();
        for (final Entry entry : this.bridges.values()) {
            if (entry.network().equals(network) && entry.grid().mod().equals(mod) && now - entry.said() <= STANDS_FOR) {
                found.add(entry);
            }
        }
        return found.stream().min(Comparator.comparingDouble(entry -> entry.at().distSqr(from)))
                .map(Entry::grid).orElse(null);
    }

    /** A craft asked of another network, as a program follows it; null for none asked. */
    @Nullable
    public static IForeignGrid.Job jobOf(@Nullable final IForeignSupply.Delivery delivery) {
        if (delivery == null) {
            return null;
        }
        return new IForeignGrid.Job() {
            @Override
            public boolean done() {
                return delivery.done();
            }

            @Override
            public long brought() {
                return delivery.brought();
            }

            @Override
            public String failure() {
                final OperationFailure failed = delivery.failure();
                return failed == null || !failed.isPresent() ? ""
                        : Component.translatable(failed.key(), failed.arguments().toArray()).getString();
            }
        };
    }

    private record Entry(BlockPos at, NetworkUuid network, IForeignGrid grid, long said) {
    }
}
