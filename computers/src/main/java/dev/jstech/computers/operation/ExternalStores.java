/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.block.part.ExternalStorageBusPart;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Where each level's External Storage Buses are, so the network can count their inventories as its storage without
 * walking its cables. A bus says where it is as it ticks; one that is gone is forgotten the first time it is looked for
 * and not found. A bus in a chunk that is not loaded is skipped, never loaded to be asked.
 */
public final class ExternalStores {

    /* Each level's buses: the node each keeps the inventory under, and the cable face it sits on. */
    private static final Map<ServerLevel, Map<NodeUuid, Mount>> MOUNTS = new WeakHashMap<>();

    private ExternalStores() {
    }

    /**
     * Where an External Storage Bus sits, the network it was on when it last said so, and where the inventory it faces
     * stands, which is the same for every bus that faces it.
     */
    private record Mount(BlockPos cable, Direction face, @Nullable NetworkUuid network, long inventory) {
    }

    /**
     * Notes that the bus keeping {@code node} sits on {@code face} of the cable at {@code cable}, on {@code network}
     * as it says it now.
     */
    public static void register(final ServerLevel level, final NodeUuid node, final BlockPos cable,
                                final Direction face, @Nullable final NetworkUuid network) {
        MOUNTS.computeIfAbsent(level, l -> new LinkedHashMap<>()).put(node, new Mount(cable.immutable(), face, network,
                inventoryAt(level, cable.relative(face))));
    }

    /**
     * Whether a bus last seen on {@code network} sits in a chunk that is not loaded now: what that network stores is
     * then not all in view, and counting it would read the bus's inventory as empty.
     */
    public static boolean anyWaitingToLoad(final ServerLevel level, final NetworkUuid network) {
        final Map<NodeUuid, Mount> mounts = MOUNTS.get(level);
        if (mounts == null) {
            return false;
        }
        for (final Mount mount : mounts.values()) {
            if (network.equals(mount.network()) && !level.isLoaded(mount.cable())) {
                return true;
            }
        }
        return false;
    }

    /**
     * The External Storage Buses on {@code network} now, in the order they were first seen, each told which of those
     * before it face the same inventory, so what is in it is counted once.
     */
    public static List<ExternalStorageBusPart> of(final ServerLevel level, @Nullable final NetworkUuid network) {
        final List<ExternalStorageBusPart> found = new ArrayList<>();
        final Map<NodeUuid, Mount> mounts = MOUNTS.get(level);
        if (network == null || mounts == null) {
            return found;
        }
        final Map<Long, List<ExternalStorageBusPart>> byInventory = new HashMap<>();
        for (final NodeUuid node : new ArrayList<>(mounts.keySet())) {
            final ExternalStorageBusPart bus = resolve(level, mounts, node);
            if (bus != null && network.equals(bus.networkNow())) {
                final List<ExternalStorageBusPart> facing = byInventory.computeIfAbsent(mounts.get(node).inventory(),
                        any -> new ArrayList<>());
                bus.standBehind(List.copyOf(facing));
                facing.add(bus);
                found.add(bus);
            }
        }
        return found;
    }

    /** Whether {@code node} is an External Storage Bus still mounted on a cable whose chunk is not loaded now. */
    public static boolean waitingToLoad(final ServerLevel level, final NodeUuid node) {
        final Map<NodeUuid, Mount> mounts = MOUNTS.get(level);
        final Mount mount = mounts == null ? null : mounts.get(node);
        return mount != null && !level.isLoaded(mount.cable());
    }

    /** The External Storage Bus keeping {@code node}, or null when the node is no such bus. */
    @Nullable
    public static ExternalStorageBusPart find(final ServerLevel level, final NodeUuid node) {
        final Map<NodeUuid, Mount> mounts = MOUNTS.get(level);
        return mounts == null || !mounts.containsKey(node) ? null : resolve(level, mounts, node);
    }

    /* Where the inventory at {@code at} stands: the two halves of a double chest are one, told by one place. */
    private static long inventoryAt(final ServerLevel level, final BlockPos at) {
        if (!level.isLoaded(at)) {
            return at.asLong();
        }
        final BlockState state = level.getBlockState(at);
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            return Math.min(at.asLong(), at.relative(ChestBlock.getConnectedDirection(state)).asLong());
        }
        return at.asLong();
    }

    /* The bus a mount points at, if it is still there; a mount whose bus is gone is forgotten. */
    @Nullable
    private static ExternalStorageBusPart resolve(final ServerLevel level, final Map<NodeUuid, Mount> mounts,
                                                  final NodeUuid node) {
        final Mount mount = mounts.get(node);
        if (mount == null || !level.isLoaded(mount.cable())) {
            return null;
        }
        if (level.getBlockEntity(mount.cable()) instanceof CableBlockEntity cable
                && cable.getPart(mount.face()) instanceof ExternalStorageBusPart bus && bus.node().equals(node)) {
            return bus;
        }
        mounts.remove(node);
        return null;
    }
}
