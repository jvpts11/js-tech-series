/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.block.WanGatewayPartBlock;
import dev.jstech.computers.block.WanGatewayStructure;
import dev.jstech.computers.blockentity.WanGatewayPartBlockEntity;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Finds where the long-distance line plugged into a port of a WAN Gateway Computer goes: along its run of cables, a
 * chain whose every block joins at most two, to the port of another gateway at its other end. A run that ends at the
 * back of a Portable Computational Interface docked with another goes on along the run at the back of that one, as if
 * the two were one run (computers/docs/CREATE.md).
 */
public final class WanLinks {

    private static final List<Direction> SIDES = List.of(Direction.values());
    /* How many times, in each level, a pair of interfaces has docked or parted: a line may have joined or broken. */
    private static final Map<ServerLevel, Long> DOCKS = new WeakHashMap<>();

    private WanLinks() {
    }

    /**
     * The link from port {@code port} of the gateway standing at {@code origin} facing {@code facing}, or null when no
     * long-distance cable is plugged there, or its run ends anywhere but in another gateway's port.
     */
    @Nullable
    public static WanLink find(final ServerLevel level, final BlockPos origin, final Direction facing, final int port) {
        final BlockPos block = WanGatewayStructure.portBlock(origin, facing, port);
        final List<Long> plugged = DataWires.numbersReaching(level, block, facing.getOpposite(),
                DataWires.of(DataLine.LONG_DISTANCE));
        if (plugged.isEmpty()) {
            return null;
        }
        final ConnectivityIndex index = NetworkSystem.get(level).connectivity();
        final DataLink line = index.linkOf(plugged.getFirst()).orElse(null);
        if (line == null) {
            return null;
        }
        return follow(level, index, new Near(origin, port, line), plugged.getFirst(), List.of(), Set.of());
    }

    /**
     * Where the line plugged into port {@code port} of the gateway at {@code origin} stops, for one that reaches no
     * other gateway: how many cables it goes and where the last of them is, so a gap in a long line is looked for
     * where it is. Null when no line is plugged there.
     */
    @Nullable
    public static OpenEnd openEnd(final ServerLevel level, final BlockPos origin, final Direction facing,
                                  final int port) {
        final List<Long> plugged = DataWires.numbersReaching(level, WanGatewayStructure.portBlock(origin, facing, port),
                facing.getOpposite(), DataWires.of(DataLine.LONG_DISTANCE));
        if (plugged.isEmpty()) {
            return null;
        }
        final ConnectivityIndex index = NetworkSystem.get(level).connectivity();
        final Set<Long> run = index.reachableFrom(plugged.getFirst(), Set.of());
        long last = plugged.getFirst();
        for (final long wire : run) {
            if (wire != plugged.getFirst() && index.grid().neighbours(wire).size() <= 1) {
                last = wire;
            }
        }
        final BlockPos at = Cables.blockOf(level, last);
        return at == null ? null : new OpenEnd(run.size(), at);
    }

    /** A pair of interfaces has docked or parted in {@code level}: every gateway there finds its lines again. */
    public static void docksChanged(final ServerLevel level) {
        DOCKS.merge(level, 1L, Long::sum);
    }

    /** How many times a pair of interfaces has docked or parted in {@code level}, to tell when it last did. */
    public static long docks(final ServerLevel level) {
        return DOCKS.getOrDefault(level, 0L);
    }

    /*
     * Follows the run {@code leg} is on to its far end: the port of another gateway there, or a passage on to the next
     * run, followed in turn. {@code before} are the runs crossed to get here, by one cable each, and {@code crossed}
     * their cables, so a line never comes back along a run it has crossed.
     */
    @Nullable
    private static WanLink follow(final ServerLevel level, final ConnectivityIndex index, final Near near,
                                  final long leg, final List<Long> before, final Set<Long> crossed) {
        if (crossed.contains(leg) || !near.line().equals(index.linkOf(leg).orElse(null))) {
            return null;
        }
        final Set<Long> run = index.reachableFrom(leg, Set.of());
        final List<Long> legs = new ArrayList<>(before);
        legs.add(leg);
        final Set<Long> along = new HashSet<>(crossed);
        along.addAll(run);
        for (final long wire : run) {
            // Only a run's two ends can meet a port; every other cable of it joins two cables of the run.
            if (index.grid().neighbours(wire).size() > 1) {
                continue;
            }
            final BlockPos at = Cables.blockOf(level, wire);
            if (at == null) {
                continue;
            }
            for (final Direction side : SIDES) {
                // An end in a chunk that is not loaded is no gateway answering; reading it would load the chunk.
                if (!Loaded.at(level, at.relative(side))) {
                    continue;
                }
                final WanLink link = portAt(level, at.relative(side), wire, near, legs);
                if (link != null) {
                    return link;
                }
                final WanLink beyond = Loaded.blockEntity(level, at.relative(side)) instanceof ILinePassage passage
                        ? beyond(level, index, near, passage.passesOn(level, wire), legs, along) : null;
                if (beyond != null) {
                    return beyond;
                }
            }
        }
        return null;
    }

    /* Where the line goes on past a passage, along the run {@code on} names, when it goes on at all. */
    @Nullable
    private static WanLink beyond(final ServerLevel level, final ConnectivityIndex index, final Near near,
                                  final OptionalLong on, final List<Long> legs, final Set<Long> along) {
        return on.isPresent() ? follow(level, index, near, on.getAsLong(), legs, along) : null;
    }

    /*
     * The link to the gateway port at {@code candidate}, when that block is the back of another gateway's port and the
     * run's cable {@code wire} crosses into it there.
     */
    @Nullable
    private static WanLink portAt(final ServerLevel level, final BlockPos candidate, final long wire, final Near near,
                                  final List<Long> legs) {
        final BlockState state = level.getBlockState(candidate);
        if (!(state.getBlock() instanceof WanGatewayPartBlock) || state.getValue(WanGatewayPartBlock.PORT) == 0
                || !(level.getBlockEntity(candidate) instanceof WanGatewayPartBlockEntity part)
                || part.originPos() == null) {
            return null;
        }
        final int farPort = state.getValue(WanGatewayPartBlock.PORT);
        final BlockPos far = part.originPos();
        if (far.equals(near.origin()) && farPort == near.port()) {
            return null;
        }
        final Direction back = state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        if (!DataWires.numbersReaching(level, candidate, back, DataWires.of(DataLine.LONG_DISTANCE)).contains(wire)) {
            return null;
        }
        return new WanLink(near.origin(), near.port(), far, farPort, near.line(), legs);
    }

    /**
     * Where a line stops short of a gateway.
     *
     * @param cables how many cables it goes, the one at the port among them
     * @param at     where the last of them is
     */
    public record OpenEnd(int cables, BlockPos at) {
    }

    /* The gateway port a line is followed from, and the cable it is laid with. */
    private record Near(BlockPos origin, int port, DataLink line) {
    }
}
