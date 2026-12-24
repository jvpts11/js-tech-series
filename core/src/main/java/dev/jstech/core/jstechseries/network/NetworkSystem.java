/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.network;

import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;
import java.util.Optional;

/**
 * Central facade for spatial connectivity, UUID lookup, and orchestration capacity queries on a J's Computers network.
 */
public final class NetworkSystem {

    private final ConnectivityIndex connectivity = new ConnectivityIndex();

    /* When each network's roster last changed, told by every registry of nodes below as a node joins or leaves. */
    private final RosterClock rosters = new RosterClock();

    private final Map<NetworkUuid, MainframeNode> mainframesByNetwork = new HashMap<>();

    private final Map<NetworkUuid, Long> mainframePosByNetwork = new HashMap<>();

    private final NodeRegistry<NodeUuid, SubframeNode> subframes = new NodeRegistry<>(rosters);

    private final NodeRegistry<NodeUuid, ServerNode> servers = new NodeRegistry<>(rosters);

    private final Map<NodeUuid, ServerLocation> serverLocations = new HashMap<>();

    private final NodeRegistry<NodeUuid, PersonalComputerNode> personalComputers = new NodeRegistry<>(rosters);

    private final NodeRegistry<NodeUuid, CraftingComputerNode> craftingComputers = new NodeRegistry<>(rosters);

    private final NodeRegistry<NodeUuid, SupercomputerNode> supercomputers = new NodeRegistry<>(rosters);

    /* The nodes of the supercomputers, computers of the network and never its servers, and each by who it is. */
    private final NodeRegistry<NodeUuid, ClusterNode> clusterNodes = new NodeRegistry<>(rosters);

    private final Map<NodeUuid, ClusterNode> clusterNodeById = new HashMap<>();

    private final NodeRegistry<Long, ServerRouterElement> routers = new NodeRegistry<>();

    /* The machines of any mod on a network through the Core, by network, and each by where it stands. */
    private final NodeRegistry<NodeUuid, MemberNode> members = new NodeRegistry<>(rosters);

    private final Map<Long, MemberNode> memberByPos = new HashMap<>();

    /* Every member block loaded in the level, by where it stands, whether or not it is on a network now. */
    private final Map<Long, NetworkMembership> keptMembers = new LinkedHashMap<>();

    /*
     * Every per-network / per-node registry, collected so clear() resets them all together and a newly
     * added one can never be left out again (crafting and supercomputer nodes once were).
     */
    private final List<Map<?, ?>> registries = List.of(
            mainframesByNetwork, mainframePosByNetwork, serverLocations, clusterNodeById, memberByPos, keptMembers);
    private final List<NodeRegistry<?, ?>> nodeRegistries = List.of(
            subframes, servers, personalComputers, craftingComputers, supercomputers, clusterNodes, routers, members);

    /**
     * A machine of any mod on a network through the Core ({@link INetworkMember}): who it is, which network it is
     * on, where it stands, what the network may do with it, the ids of the kinds of Operation it carries out, and
     * the state tables it has a row in.
     */
    public record MemberNode(NodeUuid nodeUuid, NetworkUuid networkUuid, long pos, NetworkCategory category,
                             List<String> operations, List<ResourceLocation> tables) {

        public MemberNode {
            Objects.requireNonNull(nodeUuid, "nodeUuid");
            Objects.requireNonNull(networkUuid, "networkUuid");
            Objects.requireNonNull(category, "category");
            operations = List.copyOf(operations);
            tables = List.copyOf(tables);
        }

        /** Whether it carries out the kind of Operation {@code id}. */
        public boolean carriesOut(final String id) {
            return this.operations.contains(id);
        }
    }

    /**
     * A Personal Computer attached to a network: a Category-C node that issues, but never orchestrates, Operations.
     */
    public record PersonalComputerNode(NodeUuid nodeUuid, NetworkUuid networkUuid, long capacity, long pos) {
    }

    /**
     * A Crafting Computer attached to a network: a Category-C node that executes recipes.
     */
    public record CraftingComputerNode(NodeUuid nodeUuid, NetworkUuid networkUuid, long capacity, long pos) {
    }

    /**
     * A Supercomputer attached to a network: the orchestration upgrade that runs the network's CRAFT Operations in parallel.
     */
    public record SupercomputerNode(NodeUuid nodeUuid, NetworkUuid networkUuid, long parallelCrafts, long pos) {
    }

    /**
     * The Rack block and internal slot that house a Server, for storage resolution.
     */
    public record ServerLocation(long rackPos, int slot) {
    }

    // Per-level acquisition (Phase 1+)

    public static NetworkSystem get(final ServerLevel level) {
        return level.getData(NetworkAttachments.NETWORK_SYSTEM.get());
    }

    // ConnectivityIndex facade, works in Phase 0

    public ConnectivityIndex connectivity() {
        return connectivity;
    }

    public Optional<NetworkUuid> networkOf(long encodedPos) {
        return connectivity.networkOf(encodedPos);
    }

    public boolean inSameNetwork(long a, long b) {
        return connectivity.inSameNetwork(a, b);
    }

    // Mainframe / Subframe registry, works in Phase 0 with snapshots

    public void registerMainframe(MainframeNode mainframe) {
        Objects.requireNonNull(mainframe, "mainframe must not be null");
        final MainframeNode before = mainframesByNetwork.put(mainframe.networkUuid(), mainframe);
        if (before == null || !before.nodeUuid().equals(mainframe.nodeUuid())) {
            rosters.changed(mainframe.networkUuid());
        }
    }

    public void recordMainframePosition(NetworkUuid network, long pos) {
        final Long before = mainframePosByNetwork.put(network, pos);
        if (before == null || before != pos) {
            rosters.changed(network);
        }
    }

    public Optional<Long> mainframePositionOf(NetworkUuid network) {
        return Optional.ofNullable(mainframePosByNetwork.get(network));
    }

    public void unregisterMainframe(NetworkUuid network, NodeUuid node) {
        final MainframeNode current = mainframesByNetwork.get(network);
        if (current != null && current.nodeUuid().equals(node)) {
            mainframesByNetwork.remove(network);
            mainframePosByNetwork.remove(network);
            rosters.changed(network);
        }
    }

    /**
     * A stamp of {@code network}'s roster: it stays the same while no node joins or leaves the network (a Mainframe, a
     * Subframe, a server, a computer, a machine of any mod) and changes as one does. A node re-registering itself, as
     * every machine does every tick, changes nothing; so what a reader keeps of a network is good while the stamp is.
     */
    @ApiStatus.Experimental
    public long rosterOf(final NetworkUuid network) {
        return rosters.of(network);
    }

    public void registerSubframe(SubframeNode subframe) {
        Objects.requireNonNull(subframe, "subframe must not be null");
        // Idempotent by node UUID: a Subframe re-registering each tick from tickNode() never duplicates.
        subframes.register(subframe.networkUuid(), subframe.nodeUuid(), subframe);
    }

    public void unregisterSubframe(NetworkUuid network, NodeUuid node) {
        subframes.unregister(network, node);
    }

    public Optional<MainframeNode> mainframeOf(NetworkUuid networkUuid) {
        return Optional.ofNullable(mainframesByNetwork.get(networkUuid));
    }

    /** The networks of this level that have a Mainframe now, which are the networks that run. */
    public List<NetworkUuid> networks() {
        return List.copyOf(mainframesByNetwork.keySet());
    }

    public List<SubframeNode> subframesOf(NetworkUuid networkUuid) {
        return subframes.of(networkUuid);
    }

    public void registerServer(ServerNode server) {
        Objects.requireNonNull(server, "server must not be null");
        /*
         * Idempotent by node UUID: a Rack re-registering each tick never duplicates, and an unchanged
         * snapshot leaves every reader's list untouched.
         */
        servers.register(server.networkUuid(), server.nodeUuid(), server);
    }

    public void registerServer(ServerNode server, long rackPos, int slot) {
        registerServer(server);
        serverLocations.put(server.nodeUuid(), new ServerLocation(rackPos, slot));
    }

    public Optional<ServerLocation> locationOf(NodeUuid node) {
        return Optional.ofNullable(serverLocations.get(node));
    }

    public void registerPersonalComputer(PersonalComputerNode pc) {
        Objects.requireNonNull(pc, "pc must not be null");
        personalComputers.register(pc.networkUuid(), pc.nodeUuid(), pc);
    }

    public void unregisterPersonalComputer(NetworkUuid network, NodeUuid node) {
        personalComputers.unregister(network, node);
    }

    public List<PersonalComputerNode> personalComputersOf(NetworkUuid networkUuid) {
        return personalComputers.of(networkUuid);
    }

    public void registerCraftingComputer(CraftingComputerNode computer) {
        Objects.requireNonNull(computer, "computer must not be null");
        craftingComputers.register(computer.networkUuid(), computer.nodeUuid(), computer);
    }

    public void unregisterCraftingComputer(NetworkUuid network, NodeUuid node) {
        craftingComputers.unregister(network, node);
    }

    public List<CraftingComputerNode> craftingComputersOf(NetworkUuid networkUuid) {
        return craftingComputers.of(networkUuid);
    }

    public void registerSupercomputer(SupercomputerNode supercomputer) {
        Objects.requireNonNull(supercomputer, "supercomputer must not be null");
        supercomputers.register(supercomputer.networkUuid(), supercomputer.nodeUuid(), supercomputer);
    }

    public void unregisterSupercomputer(NetworkUuid network, NodeUuid node) {
        supercomputers.unregister(network, node);
    }

    public List<SupercomputerNode> supercomputersOf(NetworkUuid networkUuid) {
        return supercomputers.of(networkUuid);
    }

    /**
     * Puts the supercomputer's node {@code node} on its network, off any other it was on; the same node again, as its
     * cabinet says every tick, changes nothing.
     */
    @ApiStatus.Experimental
    public void registerClusterNode(final ClusterNode node) {
        Objects.requireNonNull(node, "node must not be null");
        final ClusterNode before = clusterNodeById.put(node.nodeUuid(), node);
        if (before != null && !before.networkUuid().equals(node.networkUuid())) {
            clusterNodes.unregister(before.networkUuid(), before.nodeUuid());
        }
        clusterNodes.register(node.networkUuid(), node.nodeUuid(), node);
    }

    /** Takes the supercomputer's node {@code node} off {@code network}; nothing when it is not on it. */
    @ApiStatus.Experimental
    public void unregisterClusterNode(final NetworkUuid network, final NodeUuid node) {
        final ClusterNode now = clusterNodeById.get(node);
        if (now != null && now.networkUuid().equals(network)) {
            clusterNodeById.remove(node);
        }
        clusterNodes.unregister(network, node);
    }

    /**
     * The nodes of the network's supercomputers, in the order they joined: computers of the network that are none of
     * its servers, so whatever keeps its items or carries out its Operations never meets them.
     */
    @ApiStatus.Experimental
    public List<ClusterNode> clusterNodesOf(final NetworkUuid networkUuid) {
        return clusterNodes.of(networkUuid);
    }

    /** The supercomputer's node {@code node}, with where it stands, while it is on a network. */
    @ApiStatus.Experimental
    public Optional<ClusterNode> clusterNode(final NodeUuid node) {
        return Optional.ofNullable(clusterNodeById.get(node));
    }

    public void unregisterServer(NetworkUuid network, NodeUuid node) {
        servers.unregister(network, node);
        serverLocations.remove(node);
    }

    public List<ServerNode> serversOf(NetworkUuid networkUuid) {
        return servers.of(networkUuid);
    }

    /** The storage of every server on the network, in items, as the racks registered it. */
    public long totalStorageItemsOf(NetworkUuid networkUuid) {
        long total = 0L;
        for (var server : serversOf(networkUuid)) {
            total += server.storageItems();
        }
        return total;
    }

    public long totalOrchestrationCapacityOf(NetworkUuid networkUuid) {
        long total = mainframeOf(networkUuid)
                .map(MainframeNode::contributedCapacity)
                .orElse(0L);
        for (var subframe : subframesOf(networkUuid)) {
            total += subframe.contributedCapacity();
        }
        return total;
    }

    /** The dispatch queues the network's active Subframes add to their Mainframe (their GPUs). */
    public int subframeQueuesOf(NetworkUuid networkUuid) {
        int total = 0;
        for (var subframe : subframesOf(networkUuid)) {
            total += subframe.contributedQueues();
        }
        return total;
    }

    // Server Router (topology element) registry

    public void registerRouter(final ServerRouterElement router) {
        Objects.requireNonNull(router, "router must not be null");
        routers.register(router.networkUuid(), router.pos(), router);
    }

    public void unregisterRouter(final NetworkUuid network, final long pos) {
        routers.unregister(network, pos);
    }

    public List<ServerRouterElement> routersOf(final NetworkUuid networkUuid) {
        return routers.of(networkUuid);
    }

    // Machines of any mod on the network, through the Core

    /** Puts {@code member} on its network, off any other it was on; the same member again changes nothing. */
    public void registerMember(final MemberNode member) {
        Objects.requireNonNull(member, "member must not be null");
        final MemberNode before = memberByPos.put(member.pos(), member);
        // Under another node, as one that turned out to be a copy takes, it leaves none behind under the first.
        if (before != null && !(before.networkUuid().equals(member.networkUuid())
                && before.nodeUuid().equals(member.nodeUuid()))) {
            members.unregister(before.networkUuid(), before.nodeUuid());
        }
        members.register(member.networkUuid(), member.nodeUuid(), member);
    }

    /** Takes the member standing at {@code pos} off its network, if one is on one. */
    public void unregisterMemberAt(final long pos) {
        final MemberNode before = memberByPos.remove(pos);
        if (before != null) {
            members.unregister(before.networkUuid(), before.nodeUuid());
        }
    }

    /** The member on a network standing at {@code pos}, if there is one. */
    public Optional<MemberNode> memberAt(final long pos) {
        return Optional.ofNullable(memberByPos.get(pos));
    }

    /** The machines of any mod on the network, in the order they joined. */
    public List<MemberNode> membersOf(final NetworkUuid networkUuid) {
        return members.of(networkUuid);
    }

    /** The machines on the network that carry out the kind of Operation {@code id}, in the order they joined. */
    public List<MemberNode> membersCarryingOut(final NetworkUuid networkUuid, final String id) {
        final List<MemberNode> out = new ArrayList<>();
        for (final MemberNode member : members.of(networkUuid)) {
            if (member.carriesOut(id)) {
                out.add(member);
            }
        }
        return out;
    }

    /** Every member block loaded in the level, by where it stands, kept by {@link NetworkMembers}. */
    Map<Long, NetworkMembership> keptMembers() {
        return keptMembers;
    }

    public void clear() {
        connectivity.clear();
        registries.forEach(Map::clear);
        nodeRegistries.forEach(NodeRegistry::clear);
        rosters.clear();
    }
}
