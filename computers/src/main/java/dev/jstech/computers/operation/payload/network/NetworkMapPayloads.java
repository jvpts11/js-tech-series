/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.client.os.netmap.NetworkMapCache;
import dev.jstech.computers.datacenter.DatacenterSection;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.SwitchedOff;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NodeLink;
import dev.jstech.computers.operation.payload.RequestNetworkMapPayload;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wireless.AccessPoints;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerRouterElement;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Where the machines of a Mainframe's network stand and how they are, for the Network Manager's Map: each machine's
 * place in the world, what it hangs from (an optical router its fibre runs through, the datacenter section its rack is
 * in, the supercomputer it is a node of, else the Mainframe), its ring (up, busy, down, off), its load, memory and
 * address; the sections and routers as groups that open; and the federated networks past the WAN gateways. Worked out
 * each time the Map asks, never per tick.
 */
public final class NetworkMapPayloads {

    /* The load past which a machine's ring says busy. */
    private static final int BUSY_PERCENT = 80;
    /** The load and the memory of a machine that tells neither. */
    static final int NOT_TOLD = -1;
    /* What a group's id starts with: a datacenter section, an optical router. */
    private static final String SECTION = "dc:";
    private static final String ROUTER = "r:";

    private NetworkMapPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestNetworkMapPayload.TYPE, RequestNetworkMapPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestNetworkMapPayload::hostPos), NetworkMapPayloads::handleRequest);
        registrar.playToClient(NetworkMapPayload.TYPE, NetworkMapPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(NetworkMapPayloads::handleMap));
    }

    /** What the Map of the Mainframe {@code mf}'s Network Manager draws now. */
    public static NetworkMapPayload build(final ServerLevel level, final MainframeBlockEntity mf) {
        final NetworkUuid net = mf.networkUuid();
        if (net == null) {
            return new NetworkMapPayload(mf.hostAddress(), List.of(), List.of(), List.of());
        }
        final String main = ShortId.of(mf.nodeUuid().asString());
        final NodeLinks links = new NodeLinks(level, net);
        final NetworkSystem system = NetworkSystem.get(level);
        final Map<String, NetworkMapPayload.Group> groups = new LinkedHashMap<>();
        // What the machines of a cabinet hang from: a rack's section, or a node's supercomputer.
        final Map<Long, String> rackSection = sections(level, system, net, main, groups);
        rackSection.putAll(supercomputers(level, system, net));
        final Map<NodeUuid, String> addresses = new HashMap<>();
        HostIndex.of(level, net).byIpv4().forEach((ip, host) -> addresses.putIfAbsent(host.node(), ip.toString()));
        final List<NetworkMapPayload.Node> nodes = new ArrayList<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            if (host.guest() != null) {
                continue;
            }
            final BlockPos at = host.block().getBlockPos();
            final String id = ShortId.of(host.node().asString());
            final NodeLink link = NetworkPayloads.linkOf(level, links, at);
            final String parent = id.equals(main) ? "" : host.slot() >= 0 && rackSection.containsKey(at.asLong())
                    ? rackSection.get(at.asLong()) : parentOf(link, main, groups);
            final int load = loadOf(host);
            final int state = !host.running() ? NetworkMapPayload.STATE_OFF : !link.up()
                    ? NetworkMapPayload.STATE_DOWN : load >= BUSY_PERCENT ? NetworkMapPayload.STATE_BUSY
                    : NetworkMapPayload.STATE_UP;
            final int ramUsed = host.machine().map(machine -> machine.ramUsedMb()).orElse(0);
            final int ramTotal = host.machine().map(machine -> machine.ramTotalMb()).orElse(0);
            nodes.add(new NetworkMapPayload.Node(id, at.asLong(), parent, state, load, ramUsed, ramTotal,
                    addresses.getOrDefault(host.node(), ""), Block.getId(host.block().getBlockState()),
                    partsOf(host)));
        }
        // One that is off left the network's lists, and is shown where it stands all the same.
        for (final SwitchedOff.Seen off : mf.switchedOff().all()) {
            final String id = ShortId.of(off.node().asString());
            if (nodes.stream().noneMatch(node -> node.id().equals(id))) {
                nodes.add(new NetworkMapPayload.Node(id, off.pos(), parentOf(NetworkPayloads.linkOf(level, links,
                        BlockPos.of(off.pos())), main, groups), NetworkMapPayload.STATE_OFF, 0, 0, 0, off.address(),
                        blockAt(level, off.pos()), NetworkMapPayload.Parts.NONE));
            }
        }
        for (final NetworkSystem.SupercomputerNode sc : system.supercomputersOf(net)) {
            nodes.add(new NetworkMapPayload.Node(ShortId.of(sc.nodeUuid().asString()), sc.pos(), main,
                    sc.parallelCrafts() > 0 ? NetworkMapPayload.STATE_UP : NetworkMapPayload.STATE_OFF, 0, 0, 0, "",
                    blockAt(level, sc.pos()), NetworkMapPayload.Parts.NONE));
        }
        for (final AccessPointBlockEntity point : AccessPoints.on(level, net)) {
            final NodeLink link = NetworkPayloads.linkOf(level, links, point.getBlockPos());
            nodes.add(new NetworkMapPayload.Node(ShortId.of(point.nodeUuid().asString()),
                    point.getBlockPos().asLong(), parentOf(link, main, groups), point.isOn()
                    ? NetworkMapPayload.STATE_UP : NetworkMapPayload.STATE_OFF, 0, 0, 0, "", Block.getId(
                    point.getBlockState()), NetworkMapPayload.Parts.NONE));
        }
        return new NetworkMapPayload(mf.hostAddress(), nodes, List.copyOf(groups.values()),
                peers(level, net, nodes));
    }

    private static void handleRequest(final RequestNetworkMapPayload payload, final ServerPlayer player,
                                      final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof MainframeBlockEntity mf) {
            PacketDistributor.sendToPlayer(player, build(level, mf));
        }
    }

    private static void handleMap(final NetworkMapPayload payload, final Player player) {
        NetworkMapCache.accept(payload);
    }

    /*
     * The datacenter sections of the network's Server Routers, as groups hanging from the Mainframe; the racks of
     * each, mapped to its group's id.
     */
    private static Map<Long, String> sections(final ServerLevel level, final NetworkSystem system,
                                              final NetworkUuid net, final String main,
                                              final Map<String, NetworkMapPayload.Group> groups) {
        final Map<Long, String> racks = new HashMap<>();
        int letter = 0;
        for (final ServerRouterElement element : system.routersOf(net)) {
            final BlockEntity at = Loaded.blockEntity(level, BlockPos.of(element.pos()));
            if (!(at instanceof ServerRouterBlockEntity router)) {
                continue;
            }
            for (final DatacenterSection section : router.sections()) {
                final String id = SECTION + element.pos() + ":" + section.face().getSerializedName();
                final String name = String.valueOf((char) ('A' + Math.min(25, letter++)));
                groups.put(id, new NetworkMapPayload.Group(id, name, NetworkMapPayload.GROUP_SECTION, main,
                        section.serverCount(), element.pos()));
                for (final long rack : section.rackPositions()) {
                    racks.put(rack, id);
                }
            }
        }
        return racks;
    }

    /* The cabinets of the network's supercomputers, each mapped to the id of the supercomputer its nodes are of. */
    private static Map<Long, String> supercomputers(final ServerLevel level, final NetworkSystem system,
                                                    final NetworkUuid net) {
        final Map<Long, String> racks = new HashMap<>();
        for (final NetworkSystem.SupercomputerNode sc : system.supercomputersOf(net)) {
            if (Loaded.blockEntity(level, BlockPos.of(sc.pos())) instanceof HbwInterfaceBlockEntity hub) {
                for (final HbwInterfaceBlockEntity.NodeRef node : hub.clusterNodes()) {
                    racks.put(node.rack().asLong(), ShortId.of(sc.nodeUuid().asString()));
                }
            }
        }
        return racks;
    }

    /*
     * What a machine hangs from by its link: the optical router its fibre runs through, made a group, else the
     * Mainframe.
     */
    private static String parentOf(final NodeLink link, final String main,
                                   final Map<String, NetworkMapPayload.Group> groups) {
        if (link.router() == NodeLink.NO_PLACE) {
            return main;
        }
        final String id = ROUTER + link.router();
        groups.computeIfAbsent(id, made -> new NetworkMapPayload.Group(made, "", NetworkMapPayload.GROUP_ROUTER, main,
                0, link.router()));
        return id;
    }

    /* The block at {@code pos}, numbered as the game numbers its state; 0 for one whose land is not loaded. */
    private static int blockAt(final ServerLevel level, final long pos) {
        final BlockEntity at = Loaded.blockEntity(level, BlockPos.of(pos));
        return at == null ? 0 : Block.getId(at.getBlockState());
    }

    /* What a machine is made of: a server's parts in its cabinet, a computer's own. */
    private static NetworkMapPayload.Parts partsOf(final NetworkHosts.Host host) {
        final ComputerBuild build = host.slot() >= 0 && host.block() instanceof AbstractServerHostBlockEntity cabinet
                ? cabinet.buildIn(host.slot()) : host.machine().map(machine -> machine.currentBuild()).orElse(null);
        return build == null ? NetworkMapPayload.Parts.NONE : new NetworkMapPayload.Parts(
                build.motherboard() == null ? 0 : 1, build.cpus().size(), build.rams().size(),
                build.pcieCards().size(), build.allDisks().size(), build.psu() == null ? 0 : 1);
    }

    /* A machine's load, in percent: a server's in its cabinet, a computer's own. */
    static int loadOf(final NetworkHosts.Host host) {
        if (host.slot() >= 0 && host.block() instanceof AbstractServerHostBlockEntity cabinet) {
            return cabinet.loadPercent(host.slot());
        }
        return host.machine().map(machine -> machine.loadPercent()).orElse(0);
    }

    /* The federated networks this one reaches, each by the WAN gateway on the Map it is reached through. */
    private static List<NetworkMapPayload.Peer> peers(final ServerLevel level, final NetworkUuid net,
                                                      final List<NetworkMapPayload.Node> nodes) {
        final List<NetworkMapPayload.Peer> peers = new ArrayList<>();
        final Map<Long, String> byPlace = new HashMap<>();
        for (final NetworkMapPayload.Node node : nodes) {
            byPlace.putIfAbsent(node.pos(), node.id());
        }
        for (final FederationPath path : WanFederation.of(level).reachable(net, level.getGameTime())) {
            if (path.out().isEmpty()) {
                continue;
            }
            peers.add(new NetworkMapPayload.Peer(WanFederation.farNetworkName(level, path),
                    byPlace.getOrDefault(path.out().getFirst().gateway(), "")));
        }
        return peers;
    }
}
