/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Staking Pools a network has: the rack servers running the service, up (computers/docs/design/teracoin.md,
 * "Ethera"). A pool lives on the chain, as a contract does, by its server's node; its server signs for the pool's
 * validators every second it is up, and a server switched off leaves them offline.
 */
public final class StakingPools {

    private StakingPools() {
    }

    /** Every pool server on {@code network}, in the order its servers are found. */
    public static List<ServerServices.Host> on(final ServerLevel level, @Nullable final NetworkUuid network) {
        return network == null ? List.of() : ServerServices.all(level, network, Programs.STAKING_POOL);
    }

    /** The pool on the chain of the server {@code host}, made the first time it is asked for. */
    public static StakingPool state(final ServerLevel level, final ServerServices.Host host) {
        final TeracoinState state = TeracoinState.of(level.getServer());
        final StakingPool pool = state.staking().poolOn(id(host), server(host));
        state.setDirty();
        return pool;
    }

    /** The pools of {@code network}, each with its server, made on the chain the first time they are seen. */
    public static List<StakingPool> of(final ServerLevel level, @Nullable final NetworkUuid network) {
        final List<StakingPool> out = new ArrayList<>();
        for (final ServerServices.Host host : on(level, network)) {
            out.add(state(level, host));
        }
        return out;
    }

    /** The pool's identity on the chain: its server's node, or where the server sits when it has none. */
    public static String id(final ServerServices.Host host) {
        final NodeUuid node = host.machine().nodeUuid();
        return node == null ? host.id() : node.value().toString();
    }

    /** The pool's server as the network lists it: the name a player gave it, or the one it goes by. */
    public static String server(final ServerServices.Host host) {
        return host.name().isEmpty() ? host.hostname() : host.name();
    }

    /** The pool server's address on its network, or empty. */
    public static String address(final ServerLevel level, final IOsHost machine) {
        final NetworkUuid network = machine.networkUuid();
        final NodeUuid node = machine.nodeUuid();
        if (network == null || node == null) {
            return "";
        }
        return HostIndex.nodeOf(level, network, node).map(found -> found.address(level, network).ipv4().toString())
                .orElse("");
    }

    /**
     * Every pool whose server is up signs for its validators, once a second: its server found by its node in whichever
     * world it is, and checked running the service. A pool whose server is off, or gone, signs for nothing.
     */
    public static void signAll(final MinecraftServer server) {
        final TeracoinState state = TeracoinState.of(server);
        for (final StakingPool pool : state.staking().pools()) {
            final NodeUuid node = node(pool.id());
            if (node == null) {
                continue;
            }
            for (final ServerLevel level : server.getAllLevels()) {
                final NetworkSystem.ServerLocation where = NetworkSystem.get(level).locationOf(node).orElse(null);
                if (where == null) {
                    continue;
                }
                if (Loaded.blockEntity(level, BlockPos.of(where.rackPos())) instanceof IServerHost holder
                        && holder.serviceUp(where.slot(), Programs.STAKING_POOL) && holder.unitRunning(where.slot())) {
                    final ServerServices.Host host = new ServerServices.Host(holder, where.slot());
                    state.staking().poolAlive(state.ethera(), pool.id(), pool.id(), server(host),
                            address(level, host.machine()), level.getGameTime());
                }
                break;
            }
        }
    }

    @Nullable
    private static NodeUuid node(final String id) {
        try {
            return new NodeUuid(UUID.fromString(id));
        } catch (final IllegalArgumentException notANode) {
            return null;
        }
    }
}
