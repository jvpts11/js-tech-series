/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.block.part.AbstractBusPart;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.client.os.StorageInsightsApp;
import dev.jstech.computers.database.IndexMemory;
import dev.jstech.computers.database.IndexWeight;
import dev.jstech.computers.internet.FormerDomains;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.machine.NetworkLenders;
import dev.jstech.computers.menu.AbstractBusMenu;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.CraftingInterfaceMenu;
import dev.jstech.computers.menu.ServerRouterMenu;
import dev.jstech.computers.operation.NetworkStatistics;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.SwitchedOff;
import dev.jstech.computers.operation.payload.BusEditPayload;
import dev.jstech.computers.operation.payload.BusStatePayload;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.CraftingInterfaceEditPayload;
import dev.jstech.computers.operation.payload.CraftingInterfaceStatePayload;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.NetworkManagerPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NetworkServersPayload;
import dev.jstech.computers.operation.payload.NodeLink;
import dev.jstech.computers.operation.payload.RenameServerRouterPayload;
import dev.jstech.computers.operation.payload.RequestNetworkManagerPayload;
import dev.jstech.computers.operation.payload.RequestStorageInsightsPayload;
import dev.jstech.computers.operation.payload.SetBusNamePayload;
import dev.jstech.computers.operation.payload.StorageInsightsPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.storage.Corruption;
import dev.jstech.computers.storage.DiskHealth;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wireless.AccessPoints;
import dev.jstech.computers.wireless.WirelessLink;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.jstechseries.network.ClusterNode;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.jstechseries.network.SubframeNode;
import dev.jstech.core.persistence.NetworkNameKey;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static dev.jstech.computers.operation.payload.machine.MachineLabels.osLabelOf;
import static dev.jstech.computers.operation.payload.network.NetworkLookup.pcLabel;
import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.network.NetworkLookup.serverLabel;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.shown;

/**
 * The network's payloads: the Network Manager, the lists of servers and computers, Storage Insights, and renaming
 * routers and buses.
 */
public final class NetworkPayloads {

    private static final long PERMILLE = 1_000L;

    private NetworkPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        // Only reads what the window shows, so a monitor's face in sight may ask too.
        ComputerAccess.accept(registrar, RequestNetworkManagerPayload.TYPE, RequestNetworkManagerPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestNetworkManagerPayload::hostPos),
                NetworkPayloads::handleRequestNetworkManager);
        registrar.playToClient(NetworkManagerPayload.TYPE, NetworkManagerPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(NetworkPayloads::handleNetworkManager));
        ComputerAccess.accept(registrar, RenameNetworkPayload.TYPE, RenameNetworkPayload.STREAM_CODEC,
                ComputerAccess.machine(RenameNetworkPayload::hostPos), NetworkPayloads::handleRenameNetwork);
        registrar.playToClient(RenameRefusedPayload.TYPE, RenameRefusedPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        NetworkManagerApp.acceptRenameRefused(payload)));
        ComputerAccess.accept(registrar, RequestStorageInsightsPayload.TYPE, RequestStorageInsightsPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestStorageInsightsPayload::host),
                NetworkPayloads::handleRequestStorageInsights);
        registrar.playToClient(StorageInsightsPayload.TYPE, StorageInsightsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(NetworkPayloads::handleStorageInsights));
        registrar.playToClient(NetworkServersPayload.TYPE, NetworkServersPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(NetworkPayloads::handleNetworkServers));
        ComputerAccess.onMenu(registrar, RenameServerRouterPayload.TYPE, RenameServerRouterPayload.STREAM_CODEC,
                ServerRouterMenu.class, ServerRouterMenu::routerPos, RenameServerRouterPayload::routerPos,
                NetworkPayloads::handleRenameServerRouter);
        ComputerAccess.onMenu(registrar, SetBusNamePayload.TYPE, SetBusNamePayload.STREAM_CODEC,
                AbstractBusMenu.class, AbstractBusMenu::cablePos, SetBusNamePayload::cablePos,
                NetworkPayloads::handleSetBusName);
        ComputerAccess.onMenu(registrar, BusEditPayload.TYPE, BusEditPayload.STREAM_CODEC, AbstractBusMenu.class,
                (payload, menu, player, level) -> menu.edit(player, payload));
        registrar.playToClient(BusStatePayload.TYPE, BusStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(NetworkPayloads::handleBusState));
        ComputerAccess.onMenu(registrar, CraftingInterfaceEditPayload.TYPE, CraftingInterfaceEditPayload.STREAM_CODEC,
                CraftingInterfaceMenu.class, (payload, menu, player, level) -> menu.edit(player, payload));
        registrar.playToClient(CraftingInterfaceStatePayload.TYPE, CraftingInterfaceStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(NetworkPayloads::handleInterfaceState));
    }

    /* The state of the bus whose window the player has open, if it is still that window. */
    private static void handleBusState(final BusStatePayload payload, final Player player) {
        if (player.containerMenu instanceof AbstractBusMenu menu && menu.containerId == payload.containerId()) {
            menu.accept(payload);
        }
    }

    /* The state of the Crafting Interface whose window the player has open, if it is still that window. */
    private static void handleInterfaceState(final CraftingInterfaceStatePayload payload, final Player player) {
        if (player.containerMenu instanceof CraftingInterfaceMenu menu && menu.containerId == payload.containerId()) {
            menu.accept(payload.view());
        }
    }

    private static void handleRenameServerRouter(final RenameServerRouterPayload payload, final ServerRouterMenu menu,
                                                 final ServerPlayer player, final ServerLevel level) {
        if (level.getBlockEntity(menu.routerPos()) instanceof ServerRouterBlockEntity router) {
            router.setCustomName(payload.name());
        }
    }

    /*
     * The gate already proved the sender has an AbstractBusMenu open on this cable position; the face still has
     * to be checked here since one cable can carry a bus on more than one face, and only the menu's own face (not
     * whatever the payload claims) may be trusted to pick which mounted part to rename.
     */
    private static void handleSetBusName(final SetBusNamePayload payload, final AbstractBusMenu menu,
                                         final ServerPlayer player, final ServerLevel level) {
        if (menu.face().get3DDataValue() == payload.face()
                && level.getBlockEntity(menu.cablePos()) instanceof CableBlockEntity cable
                && cable.getPart(menu.face()) instanceof AbstractBusPart bus) {
            bus.setName(payload.name());
            menu.setBusNameLocal(bus.name());
        }
    }

    private static void handleNetworkServers(final NetworkServersPayload payload, final Player player) {
        if (player.containerMenu instanceof ComputerTerminalMenu menu && menu.hostAddress().equals(payload.host())) {
            menu.setNetworkServers(payload.servers());
        } else {
            // The Network Interactor desktop app (no container menu of its own) consumes the same list.
            NetworkInteractorApp.acceptServers(payload);
        }
    }

    /** The computers of {@code net} a request can go to, for the screen of the one at {@code host}. */
    public static NetworkServersPayload collectComputers(final ServerLevel level, final IHostAddress host,
                                                         final NetworkUuid net) {
        final NetworkSystem system = NetworkSystem.get(level);
        final List<NetworkServersPayload.ServerEntry> rows = new ArrayList<>();
        final MainframeBlockEntity mf = resolveMainframe(level, net);
        if (mf != null && mf.nodeUuid() != null && mf.localStorageCapacity() > 0L) {
            rows.add(new NetworkServersPayload.ServerEntry(
                    mf.nodeUuid().asString(), "Mainframe", mf.localStore().free()));
        }
        addServerRows(level, net, rows);
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(net)) {
            if (rows.size() >= NetworkServersPayload.MAX) {
                break;
            }
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos()))
                    instanceof PersonalComputerBlockEntity pcBe && pcBe.localStorageCapacity() > 0L) {
                rows.add(new NetworkServersPayload.ServerEntry(
                        pc.nodeUuid().asString(), pcLabel(pcBe, pc.nodeUuid()), pcBe.localStore().free()));
            }
        }
        return new NetworkServersPayload(host, named(level, net, rows));
    }

    private static NetworkServersPayload collectServers(final ServerLevel level, final IHostAddress host,
                                                        final NetworkUuid net) {
        final List<NetworkServersPayload.ServerEntry> rows = new ArrayList<>();
        addServerRows(level, net, rows);
        return new NetworkServersPayload(host, named(level, net, rows));
    }

    /*
     * Each computer by the name people gave it, with its full name and its address for a picker to show under it
     * (computers/docs/design/internet.md); one nobody named keeps what it is as its name.
     */
    private static List<NetworkServersPayload.ServerEntry> named(final ServerLevel level, final NetworkUuid net,
                                                                 final List<NetworkServersPayload.ServerEntry> rows) {
        final Map<String, NetworkHosts.Host> byNode = new HashMap<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            byNode.put(host.node().asString(), host);
        }
        final String zone = NetworkDns.zone(level.getServer(), net);
        final List<NetworkServersPayload.ServerEntry> out = new ArrayList<>();
        for (final NetworkServersPayload.ServerEntry row : rows) {
            final NetworkHosts.Host host = byNode.get(row.key());
            out.add(host == null ? row : new NetworkServersPayload.ServerEntry(row.key(),
                    host.description().isBlank() ? row.name() : host.description(), row.free(),
                    host.hostname() + "." + zone, host.address(level, net).ipv4().toString()));
        }
        return out;
    }

    /* One row per server of the network, with its free room, until the list is full. */
    private static void addServerRows(final ServerLevel level, final NetworkUuid net,
                                      final List<NetworkServersPayload.ServerEntry> rows) {
        final NetworkSystem system = NetworkSystem.get(level);
        for (final ServerNode server : system.serversOf(net)) {
            if (rows.size() >= NetworkServersPayload.MAX) {
                break;
            }
            final NodeUuid node = server.nodeUuid();
            final ServerStore store = storeOf(level, system, node);
            rows.add(new NetworkServersPayload.ServerEntry(node.asString(), serverLabel(level, node),
                    store == null ? 0L : store.free()));
        }
    }

    /* The storage of the server {@code node}, or null when the block holding it is unknown or not loaded. */
    @Nullable
    private static ServerStore storeOf(final ServerLevel level, final NetworkSystem system, final NodeUuid node) {
        return system.locationOf(node)
                .map(loc -> Loaded.blockEntity(level, BlockPos.of(loc.rackPos()))
                        instanceof IServerHost host ? host.getServerStorage(loc.slot()) : null)
                .orElse(null);
    }

    public static void dispatchNetworkServers(final ServerPlayer player, final IHostAddress host,
                                              final NetworkUuid net, final ServerLevel level) {
        PacketDistributor.sendToPlayer(player, collectServers(level, host, net));
    }

    private static void handleRequestNetworkManager(final RequestNetworkManagerPayload payload,
                                                    final ServerPlayer player, final ServerLevel level) {
        final MainframeBlockEntity mf = NetworkLookup.shownBy(level, payload.hostPos());
        if (mf != null) {
            PacketDistributor.sendToPlayer(player, collectNetworkManager(level, mf).told(payload.hostPos()));
        }
    }

    /*
     * Names the network of the Mainframe whose Network Manager the player has open, as its Rename network dialog
     * says, and shows the player the Network Manager again with the name.
     */
    private static void handleRenameNetwork(final RenameNetworkPayload payload, final ServerPlayer player,
                                            final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof MainframeBlockEntity mf && mf.networkUuid() != null) {
            // A name another network holds is refused (names, and so domains, are unique on the server): the dialog
            // opens again, saying so.
            if (FormerDomains.rename(level.getServer(), mf.networkUuid(), payload.name()).refused()) {
                PacketDistributor.sendToPlayer(player, new RenameRefusedPayload(payload.hostPos(), payload.name(),
                        NetworkAddressingPayloads.NAME_TAKEN.with(NetworkNames.clean(payload.name()),
                                NetworkNameKey.of(payload.name()))));
            }
            PacketDistributor.sendToPlayer(player, collectNetworkManager(level, mf));
        }
    }

    /** What the Network Manager of {@code mf} shows: its network's nodes, their links, the totals and the hour. */
    public static NetworkManagerPayload collectNetworkManager(final ServerLevel level, final MainframeBlockEntity mf) {
        final NetworkUuid net = mf.networkUuid();
        final String netId = net != null ? ShortId.of(net.asString()) : "";
        final String name = net != null ? NetworkNames.of(level.getServer(), net).orElse("") : "";
        final List<NetworkNodeInfo> nodes = collectNodes(level, mf);
        return new NetworkManagerPayload(mf.hostAddress(), netId, name, nodes, collectHardware(level, mf, nodes),
                collectStatistics(level, mf), collectIndex(level, mf));
    }

    /*
     * How the network's index lies on its frames (computers/docs/design/databases.md): the orchestrator's part and
     * each Subframe's, the run of letters each holds as large as the memory it lends, the catalog's rows in it, what
     * that takes of the memory, the cores it adds, the hop a lookup on it pays and over which cable, and the share of
     * the lookups that land there. Nothing for an index on one frame alone.
     */
    private static List<NetworkManagerPayload.IndexFrame> collectIndex(final ServerLevel level,
                                                                       final MainframeBlockEntity mf) {
        final IndexMemory.State state = mf.indexMemory();
        if (state.parts().size() <= 1 || mf.networkUuid() == null) {
            return List.of();
        }
        final long[] weights = state.weights();
        final long[] rows = new long[weights.length];
        long total = 0L;
        for (final StorageKey key : mf.networkIndex().snapshot().keySet()) {
            rows[IndexWeight.partOf(key.registryId().getPath(), weights)]++;
            total++;
        }
        final ConnectivityIndex cables = NetworkSystem.get(level).connectivity();
        final List<NetworkManagerPayload.IndexFrame> out = new ArrayList<>();
        for (int part = 0; part < state.parts().size(); part++) {
            final IndexMemory.Part frame = state.parts().get(part);
            final Optional<NetworkHosts.Host> host = part == 0 ? Optional.empty()
                    : HostIndex.nodeOf(level, mf.networkUuid(), frame.frame());
            final MainframeBlockEntity machine = part == 0 ? mf
                    : host.map(found -> found.block() instanceof MainframeBlockEntity sub ? sub : null).orElse(null);
            final String link = machine == null || part == 0 ? "" : cables.slowestBetween(
                    cables.bridgedBy(mf.getBlockPos().asLong()), cables.bridgedBy(machine.getBlockPos().asLong()))
                    .map(DataLink::serializedName).orElse("");
            final String node = part == 0 ? frame.frame().asString() : ShortId.of(frame.frame().asString());
            out.add(new NetworkManagerPayload.IndexFrame(node, IndexWeight.firstLetter(part, weights),
                    IndexWeight.lastLetter(part, weights), rows[part],
                    Math.min(frame.bytes(), rows[part] * IndexWeight.ITEM_ROW_BYTES), frame.bytes(),
                    machine == null ? 0 : machine.cpuCores(), frame.hopTicks(), link,
                    total <= 0 ? 0 : (int) (rows[part] * PERMILLE / total)));
        }
        return out;
    }

    /**
     * A Mainframe's Operation statistics for the Stats tab: each type over the last game hour, day and 7 days, the
     * day's peak and when, and the capacity used over the last 2 game hours.
     */
    static NetworkManagerPayload.Statistics collectStatistics(final ServerLevel level, final MainframeBlockEntity mf) {
        final long now = level.getGameTime();
        final NetworkStatistics statistics = mf.statistics();
        final int[] graph = statistics.graph(now);
        final byte[] samples = new byte[graph.length];
        for (int i = 0; i < graph.length; i++) {
            samples[i] = (byte) graph[i];
        }
        return new NetworkManagerPayload.Statistics(typeStats(statistics, now, NetworkStatistics.HOUR),
                typeStats(statistics, now, NetworkStatistics.DAY), typeStats(statistics, now, NetworkStatistics.WEEK),
                statistics.peakToday(now), statistics.peakTodayAt(now), samples, typeCounts(statistics, now));
    }

    /* How each type's Operations fell over the last hour, day and week. */
    private static List<NetworkManagerPayload.TypeCounts> typeCounts(final NetworkStatistics statistics,
                                                                      final long now) {
        final Map<Integer, int[]> hour = statistics.counts(now, NetworkStatistics.HOUR);
        final Map<Integer, int[]> day = statistics.counts(now, NetworkStatistics.DAY);
        final int[] none = new int[0];
        final List<NetworkManagerPayload.TypeCounts> out = new ArrayList<>();
        statistics.counts(now, NetworkStatistics.WEEK).forEach((type, week) -> out.add(
                new NetworkManagerPayload.TypeCounts(type.byteValue(), hour.getOrDefault(type, none),
                        day.getOrDefault(type, none), week)));
        return out;
    }

    /* Each type over the last {@code hours}. */
    private static List<NetworkManagerPayload.TypeStat> typeStats(final NetworkStatistics statistics, final long now,
                                                                  final int hours) {
        final List<NetworkManagerPayload.TypeStat> types = new ArrayList<>();
        for (final NetworkStatistics.Summary summary : statistics.summaries(now, hours)) {
            types.add(new NetworkManagerPayload.TypeStat((byte) summary.type(), summary.count(), summary.failed(),
                    summary.averageWait(), summary.averageRun(), summary.moved()));
        }
        return types;
    }

    private static void handleNetworkManager(final NetworkManagerPayload payload, final Player player) {
        NetworkManagerApp.accept(payload);
    }

    /**
     * The personal computers of the network {@code net}, by their nodes, each as the Network Manager lists it: what
     * it is called and how it is on the network. A portable's gallery sends its pictures to them.
     */
    public static Map<NodeUuid, NetworkNodeInfo> personalComputers(final ServerLevel level, final NetworkUuid net) {
        final UnitFormatter fmt = UnitFormatter.forCurrentLocale();
        final NodeLinks links = new NodeLinks(level, net);
        final Map<NodeUuid, NetworkNodeInfo> out = new LinkedHashMap<>();
        for (final NetworkSystem.PersonalComputerNode pc : NetworkSystem.get(level).personalComputersOf(net)) {
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos())) instanceof PersonalComputerBlockEntity) {
                out.put(pc.nodeUuid(), resolveComputerNode(level, NetworkNodeInfo.KIND_PC, pc.nodeUuid().asString(),
                        pc.pos(), fmt.compact(pc.capacity(), Unit.IT_PER_TICK), links));
            }
        }
        return out;
    }

    private static List<NetworkNodeInfo> collectNodes(final ServerLevel level, final MainframeBlockEntity mf) {
        final UnitFormatter fmt = UnitFormatter.forCurrentLocale();
        final List<NetworkNodeInfo> nodes = new ArrayList<>();
        final NetworkUuid net = mf.networkUuid();
        final NodeLinks links = net == null ? null : new NodeLinks(level, net);

        nodes.add(computerNodeInfo(NetworkNodeInfo.KIND_MAINFRAME, mf, mf.nodeUuid().asString(),
                fmt.compact(mf.capacity(), Unit.IT_PER_TICK), linkOf(level, links, mf.getBlockPos())));

        if (net != null) {
            final NetworkSystem system = NetworkSystem.get(level);
            for (final ServerNode server : system.serversOf(net)) {
                nodes.add(serverNodeInfo(level, system, server, fmt, links));
            }
            for (final ClusterNode node : system.clusterNodesOf(net)) {
                nodes.add(clusterNodeInfo(level, node));
            }
            final Map<NodeUuid, MainframeBlockEntity> lenders = new HashMap<>();
            NetworkLenders.on(net).forEach(lender -> lenders.put(lender.nodeUuid(), lender));
            for (final SubframeNode subframe : system.subframesOf(net)) {
                final MainframeBlockEntity lender = lenders.get(subframe.nodeUuid());
                final String lends = fmt.compact(subframe.contributedCapacity(), Unit.IT_PER_TICK);
                nodes.add(lender == null ? new NetworkNodeInfo(NetworkNodeInfo.KIND_SUBFRAME,
                        ShortId.of(subframe.nodeUuid().asString()), "", lends, true, 0, 0, 0L, 0L,
                        NetworkNodeInfo.SHARE_UNKNOWN, "", NodeLink.NONE)
                        : computerNodeInfo(NetworkNodeInfo.KIND_SUBFRAME, lender, subframe.nodeUuid().asString(), lends,
                        linkOf(level, links, lender.getBlockPos())));
            }
            for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(net)) {
                final int kind = kindOf(Loaded.blockEntity(level, BlockPos.of(pc.pos())));
                nodes.add(resolveComputerNode(level, kind, pc.nodeUuid().asString(),
                        pc.pos(), fmt.compact(pc.capacity(), Unit.IT_PER_TICK), links));
            }
            for (final NetworkSystem.CraftingComputerNode cc : system.craftingComputersOf(net)) {
                nodes.add(resolveComputerNode(level, NetworkNodeInfo.KIND_CRAFTING, cc.nodeUuid().asString(),
                        cc.pos(), fmt.compact(cc.capacity(), Unit.IT_PER_TICK), links));
            }
            for (final NetworkSystem.SupercomputerNode sc : system.supercomputersOf(net)) {
                /*
                 * A supercomputer is a whole cluster bridged by an HBW interface (its pos is that interface,
                 * not a single computer). It is on the network whenever its uplink is; it is online (able
                 * to take crafts) only with at least one rated node.
                 */
                final String scName = Loaded.blockEntity(level, BlockPos.of(sc.pos()))
                        instanceof HbwInterfaceBlockEntity hub
                        ? hub.customName() : "";
                nodes.add(new NetworkNodeInfo(NetworkNodeInfo.KIND_SUPERCOMPUTER,
                        ShortId.of(sc.nodeUuid().asString()), scName, sc.parallelCrafts() + " crafts",
                        sc.parallelCrafts() > 0, 0, 0, 0L, 0L, NetworkNodeInfo.SHARE_UNKNOWN, "", NodeLink.NONE));
            }
            // The access points on its cables, each a node of its own, online while it has its energy.
            for (final AccessPointBlockEntity point : AccessPoints.on(level, net)) {
                nodes.add(new NetworkNodeInfo(NetworkNodeInfo.KIND_ACCESS_POINT,
                        ShortId.of(point.nodeUuid().asString()), AccessPointBlockEntity.hostname(point.nodeUuid()),
                        point.standard().serializedName(), point.isOn(), 0, 0, 0L, 0L,
                        NetworkNodeInfo.SHARE_UNKNOWN, "", linkOf(level, links, point.getBlockPos())));
            }
            // The portables carried on it through its access points, each a node while it is there and on.
            for (final PortableLinks.Joined joined : PortableLinks.on(level, net)) {
                nodes.add(portableNode(joined, links));
            }
            lostNodes(level, links, nodes);
            // One that is off is on none of the network's lists, and is told of as down for as long as it stands.
            for (final SwitchedOff.Seen off : mf.switchedOff().all()) {
                if (nodes.stream().noneMatch(node -> node.id().equals(ShortId.of(off.node().asString())))) {
                    nodes.add(resolveComputerNode(level, off.kind(), off.node().asString(), off.pos(), "", links));
                }
            }
            markNameConflicts(level, net, nodes);
        }
        return nodes;
    }

    /* Marks the computers holding a hostname another computer of the network holds too: DNS's real conflict. */
    private static void markNameConflicts(final ServerLevel level, final NetworkUuid net,
                                          final List<NetworkNodeInfo> nodes) {
        final Set<String> duplicated = HostIndex.of(level, net).shared();
        if (duplicated.isEmpty()) {
            return;
        }
        final Set<String> clashing = new HashSet<>();
        // Servers in their cabinets are computers of their own, each its own node on the Map.
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            if (duplicated.contains(host.hostname())) {
                clashing.add(ShortId.of(host.node().asString()));
            }
        }
        nodes.replaceAll(node -> clashing.contains(node.id()) ? node.withNameConflict(true) : node);
    }

    /*
     * The machines joined to the network that lost their link, after the ones on it: a computer as itself, a block
     * holding servers as each server in it. They are on no list of the network's, so they come from the cables around
     * them.
     */
    private static void lostNodes(final ServerLevel level, final NodeLinks links, final List<NetworkNodeInfo> nodes) {
        for (final Map.Entry<BlockPos, NodeLink> lost : links.lost().entrySet()) {
            final BlockEntity entity = Loaded.blockEntity(level, lost.getKey());
            if (entity instanceof IServerHost host) {
                for (int slot = 0; slot < host.getServers().getSlots(); slot++) {
                    final ItemStack stack = host.getServers().getStackInSlot(slot);
                    if (!(stack.getItem() instanceof ServerItem)) {
                        continue;
                    }
                    final UUID node = ServerItem.nodeUuid(stack);
                    final String custom = ServerItem.customName(stack);
                    final String name = !custom.isEmpty() || node == null ? custom
                            : serverLabel(level, new NodeUuid(node));
                    nodes.add(new NetworkNodeInfo(NetworkNodeInfo.KIND_SERVER,
                            node == null ? "" : ShortId.of(node.toString()), name, "", false, 0, 0, 0L, 0L,
                            NetworkNodeInfo.SHARE_UNKNOWN, "", lost.getValue()));
                }
            } else if (entity instanceof AbstractComputerBlockEntity computer) {
                nodes.add(computerNodeInfo(kindOf(computer), computer, computer.nodeUuid().asString(), "",
                        lost.getValue()));
            }
        }
    }

    /*
     * What a computer that takes a PC's place on the network is listed as: a Cluster Management Computer and a WAN
     * Gateway Computer join as a PC does (same role in the topology), but the overview names each for what it is.
     */
    static int kindOf(@Nullable final BlockEntity entity) {
        // The network's own Mainframe is told apart before this is asked: another on it works as a Subframe.
        if (entity instanceof MainframeBlockEntity) {
            return NetworkNodeInfo.KIND_SUBFRAME;
        }
        if (entity instanceof ClusterManagementComputerBlockEntity) {
            return NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT;
        }
        if (entity instanceof WanGatewayBlockEntity) {
            return NetworkNodeInfo.KIND_WAN_GATEWAY;
        }
        return entity instanceof CraftingComputerBlockEntity ? NetworkNodeInfo.KIND_CRAFTING : NetworkNodeInfo.KIND_PC;
    }

    /*
     * A portable's row: its kind, its short id, no name of its own, the device it is as its detail, online, and its
     * link through the air at the speed of the older end.
     */
    private static NetworkNodeInfo portableNode(final PortableLinks.Joined joined, @Nullable final NodeLinks links) {
        final WirelessLink link = joined.link();
        final NodeLink told = links == null ? NodeLink.NONE : NodeLink.wireless(new NodeLink.Wifi(
                link.card().serializedName(), link.accessPoint().serializedName(),
                AccessPointBlockEntity.hostname(link.pointNode())));
        return new NetworkNodeInfo(kindOf(joined.model()), ShortId.of(joined.device().toString()), "",
                joined.model().serializedName(), true, 0, 0, 0L, 0L, NetworkNodeInfo.SHARE_UNKNOWN, "", told);
    }

    /** The kind of machine a portable of that model is on the network's lists. */
    static int kindOf(final PortableModel model) {
        return switch (model.kind()) {
            case PDA -> NetworkNodeInfo.KIND_PDA;
            case SMARTPHONE -> NetworkNodeInfo.KIND_SMARTPHONE;
            case TABLET -> NetworkNodeInfo.KIND_TABLET;
        };
    }

    /* The link of the machine at {@code pos}: the cables it is plugged into, and whether it holds a card. */
    static NodeLink linkOf(final ServerLevel level, @Nullable final NodeLinks links, final BlockPos pos) {
        if (links == null) {
            return NodeLink.NONE;
        }
        final BlockEntity at = Loaded.blockEntity(level, pos);
        if (at instanceof AbstractComputerBlockEntity computer) {
            // A computer on Wi-Fi is on the network through the air, whatever cable its access point is on.
            final WirelessLink wireless = computer.wirelessLink(level);
            if (wireless != null) {
                return NodeLink.wireless(new NodeLink.Wifi(wireless.card().serializedName(),
                        wireless.accessPoint().serializedName(), AccessPointBlockEntity.hostname(wireless.pointNode())));
            }
        }
        final Set<Long> cables = at instanceof AbstractComputerBlockEntity computer ? computer.networkCables(level)
                : at instanceof AccessPointBlockEntity point ? Set.copyOf(point.cables(level))
                : NetworkSystem.get(level).connectivity().bridgedBy(pos.asLong());
        return links.of(cables, links.optical(pos));
    }

    /** Builds an enriched node row from a resolved computer block entity (name, specs, OS, storage share). */
    private static NetworkNodeInfo computerNodeInfo(final int kind,
            final IOsHost c,
            final String uuid, final String detail, final NodeLink link) {
        final int share = DriveVolumes.publicPermille(c.systemDisk());
        /*
         * Total capacity is only summed for the Mainframe; a generic computer reports its free space, which is
         * the "available storage" the tooltip shows, with total left as 0 (unknown).
         */
        final long now = c instanceof BlockEntity at && at.getLevel() != null ? at.getLevel().getGameTime() : 0L;
        // A gateway with no name of its own goes by its machine id, as its BorderLink and the far network call it.
        final String name = c instanceof WanGatewayBlockEntity gateway ? gateway.displayName()
                : NetworkLookup.nameOf(c);
        return new NetworkNodeInfo(kind, ShortId.of(uuid), name, detail, c.isRunning(),
                c.maxCpuMhz(), c.totalVramMb(), c.systemDiskFreeMb(), 0L,
                share, osLabelOf(c.installedOsId()), link, c.upTicks(now));
    }

    /** Resolves the computer at {@code posLong}; falls back to a bare row if it is not loaded as a computer. */
    private static NetworkNodeInfo resolveComputerNode(final ServerLevel level, final int kind, final String uuid,
                                                       final long posLong, final String detail,
                                                       @Nullable final NodeLinks links) {
        final BlockPos pos = BlockPos.of(posLong);
        if (Loaded.blockEntity(level, pos) instanceof IOsHost c) {
            return computerNodeInfo(kind, c, uuid, detail, linkOf(level, links, pos));
        }
        return new NetworkNodeInfo(kind, ShortId.of(uuid), "", detail, false,
                0, 0, 0L, 0L, NetworkNodeInfo.SHARE_UNKNOWN, "", NodeLink.NONE);
    }

    /** A server lives in a rack or a Floor Server, so it carries a name and storage but no processor/OS of its own. */
    private static NetworkNodeInfo serverNodeInfo(final ServerLevel level, final NetworkSystem system,
                                                  final ServerNode server, final UnitFormatter fmt,
                                                  @Nullable final NodeLinks links) {
        final long total = server.storageItems();
        final Optional<NetworkSystem.ServerLocation> location = system.locationOf(server.nodeUuid());
        final ServerStore store = storeOf(level, system, server.nodeUuid());
        final long free = store == null ? 0L : store.free();
        final NodeLink link = location.map(loc -> linkOf(level, links, BlockPos.of(loc.rackPos())))
                .orElse(NodeLink.NONE);
        final long up = location.map(loc -> Loaded.blockEntity(level, BlockPos.of(loc.rackPos()))
                instanceof IServerHost host ? host.upTicks(loc.slot(), level.getGameTime()) : 0L)
                .orElse(0L);
        return new NetworkNodeInfo(NetworkNodeInfo.KIND_SERVER, ShortId.of(server.nodeUuid().asString()),
                serverLabel(level, server.nodeUuid()), String.format(Locale.ROOT, "%,d items", total), true,
                0, 0, free, total, NetworkNodeInfo.SHARE_UNKNOWN, "", link, up);
    }

    /*
     * A supercomputer's node: a computer with its processor, its system and its own disk, none of which is the
     * network's storage. Its link is its fabric's, which its supercomputer's row stands for, so its own tells none.
     */
    private static NetworkNodeInfo clusterNodeInfo(final ServerLevel level, final ClusterNode node) {
        final String uuid = node.nodeUuid().asString();
        final String name = serverLabel(level, node.nodeUuid());
        if (!(Loaded.blockEntity(level, BlockPos.of(node.rackPos())) instanceof IServerHost host)) {
            return new NetworkNodeInfo(NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE, ShortId.of(uuid), name, "", false,
                    0, 0, 0L, 0L, NetworkNodeInfo.SHARE_UNKNOWN, "", NodeLink.NONE);
        }
        final IOsHost unit = host.unitHost(node.slot());
        return new NetworkNodeInfo(NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE, ShortId.of(uuid), name, "",
                unit.isRunning(), unit.maxCpuMhz(), unit.totalVramMb(), unit.systemDiskFreeMb(), 0L,
                NetworkNodeInfo.SHARE_UNKNOWN, osLabelOf(unit.installedOsId()), NodeLink.NONE,
                host.upTicks(node.slot(), level.getGameTime()));
    }

    /**
     * Network-wide hardware totals for the Network Manager's Hardware tab, and its links: the optical ones up and
     * down, the Mainframe's own, and the slowest a node on the network is plugged into.
     */
    private static NetworkManagerPayload.Hardware collectHardware(final ServerLevel level,
                                                                  final MainframeBlockEntity mf,
                                                                  final List<NetworkNodeInfo> nodes) {
        long storage = mf.localStorageCapacity();
        final NetworkUuid net = mf.networkUuid();
        if (net != null) {
            final NetworkSystem system = NetworkSystem.get(level);
            for (final ServerNode server : system.serversOf(net)) {
                storage += server.storageItems();
            }
        }
        int opticalUp = 0;
        int opticalDown = 0;
        NetworkNodeInfo slowest = null;
        for (final NetworkNodeInfo node : nodes) {
            final NodeLink link = node.link();
            if (link.optical()) {
                if (link.up()) {
                    opticalUp++;
                } else {
                    opticalDown++;
                }
            }
            final DataLink cable = link.dataLink();
            if (link.up() && cable != null && (slowest == null
                    || cable.throughput() < slowest.link().dataLink().throughput())) {
                slowest = node;
            }
        }
        return new NetworkManagerPayload.Hardware(mf.orchestrationCapacity(), mf.pooledQueues(),
                mf.computerRamBuffer(), storage, opticalUp, opticalDown, nodes.getFirst().link().link(),
                slowest == null ? "" : slowest.link().link(), slowest == null ? "" : slowest.displayName());
    }

    private static void handleRequestStorageInsights(final RequestStorageInsightsPayload payload,
                                                     final ServerPlayer player, final ServerLevel level) {
        final var host = shown(level, payload.host());
        // A computer on no network is answered too, with nothing held: its window would go on reading for ever.
        PacketDistributor.sendToPlayer(player, host == null || host.networkUuid() == null
                ? new StorageInsightsPayload(payload.host(), 0L, 0, 0, List.of(), List.of(), List.of(), List.of())
                : storageInsights(level, payload.host(), host.networkUuid(), payload.everything()));
    }

    private static void handleStorageInsights(final StorageInsightsPayload payload, final Player player) {
        StorageInsightsApp.accept(payload);
    }

    /**
     * Builds the Storage Insights dashboard: totals, the biggest and smallest types, and per-server usage; every type
     * held rather than the biggest few when {@code everything}, as a search has to find what lies past them. For the
     * windows of the computer at {@code host}.
     */
    public static StorageInsightsPayload storageInsights(final ServerLevel level, final IHostAddress host,
                                                         final NetworkUuid net, final boolean everything) {
        final Map<StorageKey, Long> totals =
                NetworkStorage.of(level, net).query();
        long totalItems = 0;
        for (final long v : totals.values()) {
            totalItems += v;
        }
        final List<Map.Entry<StorageKey, Long>> sorted = new ArrayList<>(totals.entrySet());
        sorted.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        final int most = Math.min(sorted.size(), everything ? NetworkItemEntry.MAX_ENTRIES
                : StorageInsightsPayload.MAX_TOP);
        final List<NetworkItemEntry> top = new ArrayList<>(most);
        for (int i = 0; i < most; i++) {
            top.add(new NetworkItemEntry(sorted.get(i).getKey(), sorted.get(i).getValue()));
        }
        final List<NetworkItemEntry> low = new ArrayList<>();
        for (int i = sorted.size() - 1; i >= 0 && low.size() < StorageInsightsPayload.MAX_LOW; i--) {
            if (sorted.get(i).getValue() > 0) {
                low.add(new NetworkItemEntry(sorted.get(i).getKey(), sorted.get(i).getValue()));
            }
        }
        final NetworkSystem system = NetworkSystem.get(level);
        final List<NetworkItemEntry.StorageShare> servers = new ArrayList<>();
        final List<DiskHealth> health = new ArrayList<>();
        int serverCount = 0;
        for (final ServerNode server : system.serversOf(net)) {
            serverCount++;
            if (servers.size() >= StorageInsightsPayload.MAX_SERVERS) {
                continue;
            }
            final ServerStore store = storeOf(level, system, server.nodeUuid());
            final long used = store == null ? 0L : store.used();
            servers.add(new NetworkItemEntry.StorageShare(Text.literal(serverLabel(level, server.nodeUuid())), used));
            health.add(healthOf(level, system, server.nodeUuid()));
        }
        return new StorageInsightsPayload(host, totalItems, totals.size(), serverCount, top, low, servers, health);
    }

    /*
     * What corruption did to a server's drives together, for the Storage Insights: the share of what they store that
     * waits for the Defrag, the worst of their bad sectors, and whether any of them died.
     */
    private static DiskHealth healthOf(final ServerLevel level, final NetworkSystem system, final NodeUuid node) {
        final Optional<NetworkSystem.ServerLocation> where = system.locationOf(node);
        if (where.isEmpty() || !(Loaded.blockEntity(level, BlockPos.of(where.get().rackPos()))
                instanceof IServerHost host)) {
            return DiskHealth.SOUND;
        }
        long corrupted = 0L;
        long items = 0L;
        long used = 0L;
        int bad = 0;
        boolean dead = false;
        for (final ItemStack drive : host.claimedDriveStacks(where.get().slot())) {
            final DiskHealth one = DriveVolumes.health(drive);
            corrupted += one.corruptedWeight();
            items += one.corruptedItems();
            used += DriveVolumes.usedWeight(drive);
            bad = Math.max(bad, one.badSectors());
            dead |= one.dead();
        }
        return new DiskHealth(corrupted, items, Corruption.damage(corrupted, used), bad, dead);
    }
}
