/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.cluster;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.datacenter.LoadBalanceMode;
import dev.jstech.computers.datacenter.SectionAlert;
import dev.jstech.computers.datacenter.SectionDiagnostics;
import dev.jstech.computers.datacenter.SectionReading;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.ClusterManagerStatePayload;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static dev.jstech.computers.operation.payload.machine.MachineLabels.osLabel;
import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;

/**
 * Builds the state the Cluster Manager shows: the clusters, their racks and nodes, and what each node is doing.
 */
@TextHolder
public final class ClusterManagerStateBuilder {

    // The line under a cluster's name, in the list and in its detail.
    private static final TextKey SUPERCOMPUTER_LINE =
            TextKey.of("jsc.cluster.state.supercomputer_line", "%s nodes · %s/%s");
    private static final TextKey SECTION_LINE = TextKey.of("jsc.cluster.state.section_line", "%s · %s srv");
    private static final TextKey SUPERCOMPUTER_DETAIL = TextKey.of("jsc.cluster.state.supercomputer_detail",
            "HBW Interface at %s, %s, %s · %s · %s/%s crafts");
    private static final TextKey SECTION_DETAIL =
            TextKey.of("jsc.cluster.state.section_detail", "%s · %s @ %s, %s, %s");
    private static final TextKey ONE_RACK = TextKey.of("jsc.cluster.state.one_rack", "%s rack");
    private static final TextKey RACKS = TextKey.of("jsc.cluster.state.racks", "%s racks");
    private static final TextKey ONE_SERVER = TextKey.of("jsc.cluster.state.one_server", "%s server");
    private static final TextKey SERVERS = TextKey.of("jsc.cluster.state.servers", "%s servers");
    /* A craft in the queue: what it makes and how many. */
    private static final TextKey CRAFT = TextKey.of("jsc.cluster.state.craft", "%s x%s");
    private static final TextKey MAINFRAME = TextKey.of("jsc.cluster.state.mainframe", "Mainframe");

    // What an action came to, which the manager shows on its status line.
    static final TextKey SELECT_FIRST = TextKey.of("jsc.cluster.status.select_first", "select a cluster first");
    static final TextKey BAYS_ON = TextKey.of("jsc.cluster.status.bays_on", "%s bay(s) switched on");
    static final TextKey BAYS_OFF = TextKey.of("jsc.cluster.status.bays_off", "%s bay(s) switched off");
    static final TextKey NOT_A_NODE =
            TextKey.of("jsc.cluster.status.not_a_node", "that row is not a node this card reaches");
    static final TextKey JOB_CANCELLED =
            TextKey.of("jsc.cluster.status.job_cancelled", "job cancelled after the nodes being written");
    static final TextKey SECTION_CLEARED = TextKey.of("jsc.cluster.status.section_cleared", "section name cleared");
    static final TextKey SECTION_RENAMED = TextKey.of("jsc.cluster.status.section_renamed", "section renamed to %s");
    static final TextKey SUPERCOMPUTER_CLEARED =
            TextKey.of("jsc.cluster.status.supercomputer_cleared", "supercomputer name cleared");
    static final TextKey SUPERCOMPUTER_RENAMED =
            TextKey.of("jsc.cluster.status.supercomputer_renamed", "supercomputer renamed to %s");
    static final TextKey MOVING = TextKey.of("jsc.cluster.status.moving", "moving");
    static final TextKey NO_SERVERS = TextKey.of("jsc.cluster.status.no_servers", "no servers in that section");
    static final TextKey DEPOSITED = TextKey.of("jsc.cluster.status.deposited", "deposited %s");
    static final TextKey NO_ROOM = TextKey.of("jsc.cluster.status.no_room", "the section has no room");

    private ClusterManagerStateBuilder() {
    }

    /** Everything the Cluster Manager shows, for one machine and one selected cluster. */
    public static ClusterManagerStatePayload buildClusterManagerState(
            final ClusterManagementComputerBlockEntity cmc,
            final ServerLevel level, final int selKind, final int selIndex, final Text status) {
        final var card = cmc.clusterCard();
        final var systemDisc = cmc.medium(MediaKind.OS_INSTALL);
        final var program = cmc.medium(MediaKind.PROGRAM_INSTALL);
        final var head = new ClusterManagerStatePayload.Head(card != null, card == null ? 0 : card.reach().id(),
                cmc.parallelLanes(), systemDisc == null ? "" : systemDisc.label(), program == null ? "" : program.label(),
                status.isEmpty() ? cmc.lastJobSummary() : status);
        final List<ClusterManagerStatePayload.WireCluster> clusters = new ArrayList<>();
        final var hubs = cmc.supercomputers();
        for (int i = 0; i < hubs.size() && clusters.size() < ClusterManagerStatePayload.MAX_CLUSTERS; i++) {
            final var hub = hubs.get(i);
            final int nodes = hub.clusterNodes().size();
            clusters.add(new ClusterManagerStatePayload.WireCluster(ClusterManagerStatePayload.KIND_SUPERCOMPUTER, i,
                    ClusterManagementComputerBlockEntity
                            .supercomputerName(hub, i),
                    hub.clusterOnline(), nodes, hub.craftSlotsInUse(), hub.parallelCrafts(), 0,
                    SUPERCOMPUTER_LINE.with(nodes, hub.craftSlotsInUse(), hub.parallelCrafts()),
                    cmc.reaches(RackChassis.RackType.SUPERCOMPUTER)));
        }
        final var sections = cmc.datacenterSections();
        for (int i = 0; i < sections.size() && clusters.size() < ClusterManagerStatePayload.MAX_CLUSTERS; i++) {
            final var ref = sections.get(i);
            long used = 0L;
            long total = 0L;
            for (final ServerStore store : sectionStores(level, ref.section().servers())) {
                used += store.usedWeight();
                total += store.capacityWeight();
            }
            final int mode = balanceModeId(level, ref.routerPos(), ref.face());
            final int seated = seatedServers(level, ref);
            clusters.add(new ClusterManagerStatePayload.WireCluster(ClusterManagerStatePayload.KIND_DATACENTER, i,
                    ref.label(), ref.section().serverCount() > 0, seated, used, total, mode,
                    SECTION_LINE.with(racks(ref.section().rackCount()), seated),
                    cmc.reaches(RackChassis.RackType.SERVER)));
        }
        // A section with AI Racks is an AI cluster too, its AI Servers its nodes (computers/docs/design/ai.md).
        for (int i = 0; i < sections.size() && clusters.size() < ClusterManagerStatePayload.MAX_CLUSTERS; i++) {
            final var ref = sections.get(i);
            if (!holdsAiRacks(level, ref)) {
                continue;
            }
            final int seated = seatedServers(level, ref);
            clusters.add(new ClusterManagerStatePayload.WireCluster(ClusterManagerStatePayload.KIND_AI, i,
                    ref.label(), ref.section().serverCount() > 0, seated, 0L, 0L, 0,
                    SECTION_LINE.with(racks(ref.section().rackCount()), seated),
                    cmc.reaches(RackChassis.RackType.AI) || cmc.reaches(RackChassis.RackType.SERVER)));
        }
        // The selected cluster in detail.
        ClusterManagerStatePayload.Detail detail = ClusterManagerStatePayload.Detail.none();
        final List<NetworkItemEntry> items = new ArrayList<>();
        final List<ClusterManagerStatePayload.WireDest> dests = new ArrayList<>();
        if (selKind == ClusterManagerStatePayload.KIND_SUPERCOMPUTER && selIndex >= 0 && selIndex < hubs.size()) {
            detail = supercomputerDetail(cmc, level, hubs.get(selIndex), selIndex);
        } else if ((selKind == ClusterManagerStatePayload.KIND_DATACENTER
                || selKind == ClusterManagerStatePayload.KIND_AI) && selIndex >= 0 && selIndex < sections.size()) {
            detail = sectionDetail(cmc, level, sections.get(selIndex), selIndex, items, dests);
        }
        return new ClusterManagerStatePayload(cmc.hostAddress(), head, clusters, detail, wireJob(cmc, hubs, sections),
                items, dests);
    }

    /** The storage of each of these servers whose block, a rack or a Floor Server, is loaded. */
    static List<ServerStore> sectionStores(final ServerLevel level, final List<NodeUuid> servers) {
        final NetworkSystem system = NetworkSystem.get(level);
        final List<ServerStore> stores = new ArrayList<>();
        for (final NodeUuid node : servers) {
            system.locationOf(node).ifPresent(loc -> {
                if (Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost holder) {
                    stores.add(holder.getServerStorage(loc.slot()));
                }
            });
        }
        return stores;
    }

    private static ClusterManagerStatePayload.Detail supercomputerDetail(
            final ClusterManagementComputerBlockEntity cmc, final ServerLevel level, final HbwInterfaceBlockEntity hub,
            final int selIndex) {
        final List<ClusterManagerStatePayload.WireNode> nodes = new ArrayList<>();
        final Map<BlockPos, Integer> rackIndex = new LinkedHashMap<>();
        final var slots = hub.clusterSlots();
        int i = 0;
        for (final var node : hub.clusterNodes()) {
            if (Loaded.blockEntity(level, node.rack()) instanceof ServerRackBlockEntity rack
                    && nodes.size() < ClusterManagerStatePayload.MAX_NODES) {
                final int rIdx = rackIndex.computeIfAbsent(node.rack(), r -> rackIndex.size() + 1);
                final ItemStack server = rack.getServers().getStackInSlot(node.row());
                final var host = rack.unitHost(node.row());
                final var phi = HbwInterfaceBlockEntity.installedPhi(server);
                final int slotIndex = i < slots.size() ? i : -1;
                // A slot whose node a job holds counts for no craft while it does, and says so: its budget dropped.
                final int code = slotIndex < 0 ? HbwInterfaceBlockEntity.SLOT_EMPTY
                        : slots.get(slotIndex).code() >= HbwInterfaceBlockEntity.SLOT_OK_BASE
                        && slots.get(slotIndex).crafts() == 0L ? HbwInterfaceBlockEntity.SLOT_IN_JOB
                        : slots.get(slotIndex).code();
                nodes.add(new ClusterManagerStatePayload.WireNode(node.rack().asLong(), rIdx, node.row(),
                        ClusterManagementComputerBlockEntity.nodeName(rack, node.row()),
                        osLabel(host), programsLabel(host),
                        phi == null ? -1 : HbwInterfaceBlockEntity.modelIndex(phi),
                        rack.bayPowerOn(node.row()), slotIndex, code, 0L, 0L,
                        nodeState(cmc, rack, node.row(), server, host, slotIndex, code)));
            }
            i++;
        }
        final List<ClusterManagerStatePayload.WireCraft> queue = new ArrayList<>();
        final NetworkUuid net = hub.networkUuid();
        final MainframeBlockEntity mainframe = net == null ? null : resolveMainframe(level, net);
        if (mainframe != null) {
            final Map<UUID, Integer> held = hub.heldSlots();
            final List<ClusterManagerStatePayload.WireCraft> waiting = new ArrayList<>();
            for (final var operation : mainframe.liveOperations()) {
                if (!(operation instanceof NetworkCraftOperation craft)
                        || craft.isDone()) {
                    continue;
                }
                final OperationRecord record = craft.liveRecord();
                final Text label = CRAFT.with(GameText.of(record.key().displayName()), record.requested());
                final int held0 = held.getOrDefault(craft.operationId(), 0);
                if (held0 > 0) {
                    queue.add(new ClusterManagerStatePayload.WireCraft(label, craft.requesterLabel(), held0, false));
                } else if (record.status() == OperationRecord.STATUS_WAITING
                        && craft.usesSupercomputer(hub.getBlockPos())) {
                    waiting.add(new ClusterManagerStatePayload.WireCraft(label, craft.requesterLabel(), 0, true));
                }
            }
            queue.addAll(waiting);
        }
        final BlockPos hp = hub.getBlockPos();
        return new ClusterManagerStatePayload.Detail(ClusterManagerStatePayload.KIND_SUPERCOMPUTER, selIndex,
                ClusterManagementComputerBlockEntity
                        .supercomputerName(hub, selIndex),
                SUPERCOMPUTER_DETAIL.with(hp.getX(), hp.getY(), hp.getZ(), racks(rackIndex.size()),
                        hub.craftSlotsInUse(), hub.parallelCrafts()),
                hub.clusterOnline(), 0, nodes,
                queue.size() > ClusterManagerStatePayload.MAX_QUEUE
                        ? queue.subList(0, ClusterManagerStatePayload.MAX_QUEUE) : queue,
                ClusterManagerStatePayload.WireDiagnostics.NONE);
    }

    /*
     * How many servers sit in the section's cabinets, switched on or off: what its list shows. The servers on the
     * network are fewer while some have no system or a bay is off, and say only whether the section is online.
     */
    private static int seatedServers(final ServerLevel level,
                                     final ClusterManagementComputerBlockEntity.SectionRef ref) {
        int seated = 0;
        for (final long rackLong : ref.section().rackPositions()) {
            if (Loaded.blockEntity(level, BlockPos.of(rackLong)) instanceof ServerRackBlockEntity rack) {
                seated += rack.computerSlots().size();
            }
        }
        return seated;
    }

    /* Whether any of the section's racks is an AI Rack, which makes the section an AI cluster too. */
    private static boolean holdsAiRacks(final ServerLevel level,
                                        final ClusterManagementComputerBlockEntity.SectionRef ref) {
        for (final long rackLong : ref.section().rackPositions()) {
            if (Loaded.blockEntity(level, BlockPos.of(rackLong)) instanceof ServerRackBlockEntity rack
                    && rack.rackType() == RackChassis.RackType.AI) {
                return true;
            }
        }
        return false;
    }

    /* Fills {@code items} with the section's inventory and {@code dests} with where a move-out can go. */
    private static ClusterManagerStatePayload.Detail sectionDetail(
            final ClusterManagementComputerBlockEntity cmc, final ServerLevel level,
            final ClusterManagementComputerBlockEntity.SectionRef ref, final int selIndex,
            final List<NetworkItemEntry> items, final List<ClusterManagerStatePayload.WireDest> dests) {
        final List<ClusterManagerStatePayload.WireNode> nodes = new ArrayList<>();
        final Map<BlockPos, Integer> rackIndex = new LinkedHashMap<>();
        /*
         * Every seated server in the section's cabinets, switched on or off: a bay the manager powered
         * off has left the network, and must still be listed so the manager can power it back on.
         */
        for (final long rackLong : ref.section().rackPositions()) {
            final BlockPos rackPos = BlockPos.of(rackLong);
            if (!(Loaded.blockEntity(level, rackPos) instanceof ServerRackBlockEntity rack)) {
                continue;
            }
            final int rIdx = rackIndex.computeIfAbsent(rackPos, r -> rackIndex.size() + 1);
            for (final int row : rack.computerSlots()) {
                if (nodes.size() >= ClusterManagerStatePayload.MAX_NODES) {
                    break;
                }
                final var host = rack.unitHost(row);
                final ServerStore store = rack.getServerStorage(row);
                nodes.add(new ClusterManagerStatePayload.WireNode(rackPos.asLong(), rIdx, row,
                        ClusterManagementComputerBlockEntity.nodeName(rack, row),
                        osLabel(host), programsLabel(host), -1, rack.bayPowerOn(row), -1, 0,
                        store == null ? 0L : store.usedWeight(), store == null ? 0L : store.capacityWeight(),
                        nodeState(cmc, rack, row, rack.getServers().getStackInSlot(row), host, -1, -1)));
            }
        }
        final BlockPos rp = ref.routerPos();
        final ClusterManagerStatePayload.Detail detail = new ClusterManagerStatePayload.Detail(
                ClusterManagerStatePayload.KIND_DATACENTER, selIndex, ref.label(),
                SECTION_DETAIL.with(racks(ref.section().rackCount()), servers(seatedServers(level, ref)),
                        rp.getX(), rp.getY(), rp.getZ()),
                ref.section().serverCount() > 0, balanceModeId(level, ref.routerPos(), ref.face()), nodes, List.of(),
                diagnostics(level, ref.routerPos(), ref.face()));
        final Map<StorageKey, Long> totals = NetworkStorage
                .ofServers(level, ref.section().servers()).query();
        totals.entrySet().stream().limit(ClusterManagerStatePayload.MAX_ITEMS)
                .forEach(e -> items.add(new NetworkItemEntry(e.getKey(), e.getValue())));
        final NetworkUuid net = cmc.networkUuid();
        if (net != null) {
            destinations(level, net, dests);
        }
        return detail;
    }

    /* The network's computers with local storage, which a move-out out of a section can go to. */
    private static void destinations(final ServerLevel level, final NetworkUuid net,
                                     final List<ClusterManagerStatePayload.WireDest> dests) {
        final NetworkSystem system = NetworkSystem.get(level);
        // Each with its full name and address, which the destination picker shows under its name.
        final Map<NodeUuid, NetworkHosts.Host> byNode = HostIndex.of(level, net).byNode();
        // The Mainframe keeps its place at the end of the list however many computers come before it.
        final ClusterManagerStatePayload.WireDest mainframe = mainframeDest(level, net, byNode);
        final int most = ClusterManagerStatePayload.MAX_DESTS - (mainframe == null ? 0 : 1);
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(net)) {
            final BlockEntity be = Loaded.blockEntity(level, BlockPos.of(pc.pos()));
            if (be instanceof IComputerTerminalHost pcHost && pcHost.localStorageCapacity() > 0L
                    && dests.size() < most) {
                final String name = be instanceof IOsHost os && !os.customName().isEmpty()
                        ? os.customName() : "PC-" + pc.nodeUuid().asString().substring(0, 4);
                dests.add(dest(level, net, pc.pos(), Text.literal(name), byNode.get(pc.nodeUuid())));
            }
        }
        if (mainframe != null) {
            dests.add(mainframe);
        }
    }

    /* The Mainframe as a destination, when it has local storage to move things to; null otherwise. */
    @Nullable
    private static ClusterManagerStatePayload.WireDest mainframeDest(final ServerLevel level, final NetworkUuid net,
                                                                    final Map<NodeUuid, NetworkHosts.Host> byNode) {
        final Optional<Long> at = NetworkSystem.get(level).mainframePositionOf(net);
        final BlockEntity block = at.map(pos -> Loaded.blockEntity(level, BlockPos.of(pos))).orElse(null);
        if (!(block instanceof AbstractComputerBlockEntity mf) || !(mf instanceof IComputerTerminalHost host)
                || host.localStorageCapacity() <= 0L) {
            return null;
        }
        return dest(level, net, at.get(), MAINFRAME.text(), mf.nodeUuid() == null ? null : byNode.get(mf.nodeUuid()));
    }

    /* A destination by its name, with the full name and address of the computer the network knows it as. */
    private static ClusterManagerStatePayload.WireDest dest(final ServerLevel level, final NetworkUuid net,
                                                            final long pos, final Text name,
                                                            @Nullable final NetworkHosts.Host host) {
        return host == null ? new ClusterManagerStatePayload.WireDest(pos, name, "", "")
                : new ClusterManagerStatePayload.WireDest(pos, name, host.fqdn(level, net),
                        host.address(level, net).ipv4().toString());
    }

    /* The job in flight, or the idle one carrying the last summary. */
    private static ClusterManagerStatePayload.WireJob wireJob(
            final ClusterManagementComputerBlockEntity cmc, final List<HbwInterfaceBlockEntity> hubs,
            final List<ClusterManagementComputerBlockEntity.SectionRef> sections) {
        final var running = cmc.job();
        if (running == null) {
            return ClusterManagerStatePayload.WireJob.none(cmc.lastJobSummary());
        }
        final List<ClusterManagerStatePayload.WireLane> lanes = new ArrayList<>();
        for (final var lane : running.lanes()) {
            if (lanes.size() < ClusterManagerStatePayload.MAX_LANES) {
                lanes.add(new ClusterManagerStatePayload.WireLane(lane.name(), lane.permille()));
            }
        }
        final var ref = running.cluster();
        int clusterIndex = -1;
        final int clusterKind = ref.kind() == RackChassis.RackType.SUPERCOMPUTER
                ? ClusterManagerStatePayload.KIND_SUPERCOMPUTER : ClusterManagerStatePayload.KIND_DATACENTER;
        if (clusterKind == ClusterManagerStatePayload.KIND_SUPERCOMPUTER) {
            for (int i = 0; i < hubs.size() && clusterIndex < 0; i++) {
                if (hubs.get(i).getBlockPos().equals(ref.anchor())) {
                    clusterIndex = i;
                }
            }
        } else {
            for (int i = 0; i < sections.size() && clusterIndex < 0; i++) {
                if (sections.get(i).routerPos().equals(ref.anchor()) && sections.get(i).face() == ref.face()) {
                    clusterIndex = i;
                }
            }
        }
        return new ClusterManagerStatePayload.WireJob(true, running.kind().id(), running.medium().label(),
                clusterKind, clusterIndex, running.done(), running.skipped(), running.queued(), running.total(),
                running.elapsedTicks(), running.cancelled(), lanes, cmc.lastJobSummary());
    }

    /*
     * What the section's router has watched of it: the last minute, the last hour, the alerts standing and for how
     * long, and how long ago its latency last went over twice its base; nothing before the router has read it.
     */
    private static ClusterManagerStatePayload.WireDiagnostics diagnostics(final ServerLevel level,
                                                                         final BlockPos routerPos,
                                                                         final Direction face) {
        if (!(Loaded.blockEntity(level, routerPos) instanceof ServerRouterBlockEntity router)) {
            return ClusterManagerStatePayload.WireDiagnostics.NONE;
        }
        final SectionDiagnostics diag = router.diagnostics(face);
        final SectionReading reading = router.reading(face);
        if (diag == null || reading == null) {
            return ClusterManagerStatePayload.WireDiagnostics.NONE;
        }
        final long now = level.getGameTime();
        final List<ClusterManagerStatePayload.WireAlert> alerts = new ArrayList<>();
        for (final SectionAlert alert : reading.alerts()) {
            final long since = diag.since(alert.key());
            alerts.add(new ClusterManagerStatePayload.WireAlert(alert.level().id(), alert.what(),
                    since == SectionDiagnostics.NONE ? 0L : now - since));
        }
        final long ended = diag.lastOverEnded();
        return new ClusterManagerStatePayload.WireDiagnostics(diag.latencyTenths(), reading.baseTenths(),
                diag.throughput(), reading.maxThroughput(), diag.hourLatency(), diag.hourThroughput(), alerts,
                ended == SectionDiagnostics.NONE ? -1L : now - ended, diag.lastOverTicks());
    }

    /* How the section's router spreads what is stored, as the id the wire carries. */
    private static int balanceModeId(final ServerLevel level, final BlockPos routerPos, final Direction face) {
        return Loaded.blockEntity(level, routerPos) instanceof ServerRouterBlockEntity router
                ? router.loadBalanceMode(face).id()
                : LoadBalanceMode.ROUND_ROBIN.id();
    }

    /**
     * What one machine in a cluster is doing, in the order it matters to the player: a machine that is not
     * assembled cannot be powered, one with no power cannot be written to, and a supercomputer node without
     * a working coprocessor holds a slot without contributing to a single craft. Without this the manager
     * showed the disk and the system but never whether the machine was actually up.
     */
    private static int nodeState(
            final ClusterManagementComputerBlockEntity cmc,
            final ServerRackBlockEntity rack, final int row, final ItemStack server,
            final IOsHost host, final int slotIndex, final int code) {
        if (ServerItem.build(server) == null) {
            return ClusterManagerStatePayload.STATE_INCOMPLETE;
        }
        if (!rack.bayPowerOn(row)) {
            return ClusterManagerStatePayload.STATE_BAY_OFF;
        }
        final var job = cmc.job();
        if (job != null) {
            for (final var lane : job.lanes()) {
                if (lane.node().row() == row && lane.node().rack().equals(rack.getBlockPos())) {
                    return ClusterManagerStatePayload.STATE_INSTALLING;
                }
            }
        }
        if (code >= 0) {   // a supercomputer node: its cluster slot decides whether it counts for anything
            if (slotIndex < 0) {
                return ClusterManagerStatePayload.STATE_UNSLOTTED;
            }
            if (code == HbwInterfaceBlockEntity.SLOT_EMPTY) {
                return ClusterManagerStatePayload.STATE_NO_COPROCESSOR;
            }
            if (code == HbwInterfaceBlockEntity.SLOT_UNDER_RATED) {
                return ClusterManagerStatePayload.STATE_UNDER_RATED;
            }
        }
        return host.installedOsId() == null ? ClusterManagerStatePayload.STATE_NO_SYSTEM
                : ClusterManagerStatePayload.STATE_ONLINE;
    }

    /* A count of racks, said as one or as many. */
    private static Text racks(final int count) {
        return (count == 1 ? ONE_RACK : RACKS).with(count);
    }

    /* A count of servers, said as one or as many. */
    private static Text servers(final int count) {
        return (count == 1 ? ONE_SERVER : SERVERS).with(count);
    }

    private static String programsLabel(final IOsHost host) {
        if (host.console() == null) {
            return "";
        }
        final StringBuilder out = new StringBuilder();
        for (final String id : host.console().installed()) {
            final ResourceLocation rl = ResourceLocation.tryParse(id);
            final ProgramSpec spec = rl == null ? null : OsRegistry.getProgram(rl);
            if (spec == null || spec.preinstalled()) {
                continue;
            }
            final String name = spec.displayName();
            // The list stops at the name that would not fit beside the mark saying more were left out.
            if (out.length() + ", ".length() + name.length() + ", ...".length()
                    > ClusterManagerStatePayload.WireNode.MAX_PROGRAMS) {
                out.append(out.length() > 0 ? ", ..." : "...");
                break;
            }
            if (out.length() > 0) {
                out.append(", ");
            }
            out.append(name);
        }
        return out.toString();
    }
}
