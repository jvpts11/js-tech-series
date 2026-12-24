/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.core.jstechseries.network.ClusterNode;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The computers of a network that are seated in a cabinet rather than blocks of their own: the servers of its racks and
 * Floor Servers, and then the nodes of its supercomputers (computers/docs/design/servers-and-racks.md). For whatever
 * is asked of every computer: its address, its name, its programs, its files. What keeps the network's items asks the
 * network for its servers alone, since a supercomputer's node keeps none of them.
 */
public final class SeatedComputers {

    private SeatedComputers() {
    }

    /**
     * One of them.
     *
     * @param node        who it is
     * @param holder      the block that holds it, packed
     * @param slot        its place there
     * @param clusterNode whether it is a supercomputer's node rather than a server
     */
    public record Seat(NodeUuid node, long holder, int slot, boolean clusterNode) {

        /** The block that holds it, while it stands in a loaded part of the world; null otherwise. */
        @Nullable
        public IServerHost host(final ServerLevel level) {
            return Loaded.blockEntity(level, BlockPos.of(this.holder)) instanceof IServerHost host ? host : null;
        }
    }

    /** Every one on {@code network}, its servers in the order they joined and then its supercomputers' nodes. */
    public static List<Seat> on(final NetworkSystem system, final NetworkUuid network) {
        final List<ServerNode> servers = system.serversOf(network);
        final List<ClusterNode> nodes = system.clusterNodesOf(network);
        final List<Seat> out = new ArrayList<>(servers.size() + nodes.size());
        for (final ServerNode server : servers) {
            system.locationOf(server.nodeUuid()).ifPresent(at -> out.add(new Seat(server.nodeUuid(), at.rackPos(),
                    at.slot(), false)));
        }
        for (final ClusterNode node : nodes) {
            out.add(new Seat(node.nodeUuid(), node.rackPos(), node.slot(), true));
        }
        return out;
    }

    /** Where {@code node} is seated, a server or a supercomputer's node, while it is on a network of the level. */
    public static Optional<Seat> find(final NetworkSystem system, final NodeUuid node) {
        return system.locationOf(node).map(at -> new Seat(node, at.rackPos(), at.slot(), false))
                .or(() -> system.clusterNode(node).map(on -> new Seat(node, on.rackPos(), on.slot(), true)));
    }
}
