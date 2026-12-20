/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.hardware.PhiCoprocessorSpec;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.CableType;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The HBW Interface: the uplink of a Supercomputer cluster.
 */
public class HbwInterfaceBlockEntity extends SyncedBlockEntity {

    public static final int SLOT_NO_NODE = 0;
    public static final int SLOT_EMPTY = 1;
    public static final int SLOT_UNDER_RATED = 2;
    public static final int SLOT_OFFLINE = 3;
    public static final int SLOT_OK_BASE = 4;

    /** Upper bound on cable blocks the fabric survey visits; nodes past it are not discovered. */
    private static final int MAX_SURVEY_STEPS = 256;

    /**
     * One surveyed cluster slot: the rack the node sits in, its row, and what it contributes.
     */
    public record ClusterSlot(BlockPos node, int row, int code, long crafts) {
    }

    /** A node found on the fabric: the cabinet it is mounted in and the unit row it occupies. */
    public record NodeRef(BlockPos rack, int row) {
    }

    /* A place the survey reached, and the high-compute cable it reached it along: none at the interface itself. */
    private record Reach(BlockPos pos, @Nullable CableType fabric) {
    }

    /*
     * Every node on the fabric, in slot order, including those past the six rated slots. The rated
     * slots decide crafting; this full list is what a console needs to install and control them all.
     */
    private List<NodeRef> nodes = List.of();

    /** All nodes seated on this fabric, rack by rack, top unit first; the first six are the rated slots. */
    public List<NodeRef> clusterNodes() {
        return nodes;
    }

    /** The cluster's identity on the network, made the first time it is asked for and kept from then on. */
    private final ValueField<NodeUuid> nodeUuid = fields().nullable("NodeUuid", NODE_UUID).save();
    private NetworkUuid networkUuid;
    private NetworkUuid registeredNetwork;
    // The player's name for the cluster; empty means the manager numbers it (SC-1, SC-2 ...).
    private final ValueField<String> customName = fields().value("CustomName", Codec.STRING, "").save();
    /*
     * The number it goes by while unnamed, given the first time it joins a network and kept: one past the highest of
     * the network's other supercomputers, so a machine added or taken away never renumbers the rest.
     */
    private final IntField number = fields().integer("Number", 0).save();

    /** A node id saved the way a plain UUID is, as four ints. */
    private static final Codec<NodeUuid> NODE_UUID = UUIDUtil.CODEC.xmap(NodeUuid::new, NodeUuid::value);

    private List<ClusterSlot> slots = List.of();
    private int unslottedNodes;
    private long parallelCrafts;
    /*
     * How many nodes Slurry's jobs hold, taken from the end of the list: the rated slots among them give no crafts
     * while a job holds them. Told by the queue each second; not saved, the queue tells it again.
     */
    private int jobNodes;

    // operationId -> number of parallel slots it holds; one craft can hold several so it can fan out across CCs.
    private final Map<UUID, Integer> activeCraftSlots = new LinkedHashMap<>();

    public HbwInterfaceBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.HBW_INTERFACE_BE.get(), pos, state);
    }

    public static void serverTick(final Level level, final BlockPos pos,
                                  final BlockState state, final HbwInterfaceBlockEntity be) {
        if (level instanceof ServerLevel serverLevel) {
            be.tickCluster(serverLevel);
        }
    }

    private void tickCluster(final ServerLevel serverLevel) {
        final boolean wasOnline = clusterOnline();
        survey(serverLevel);
        loadJobNodes(serverLevel);
        final NetworkSystem system = NetworkSystem.get(serverLevel);
        /*
         * The interface is on the network whenever its uplink cable is, crafts or no crafts: a cluster with
         * no rated node still shows up in the Cluster Manager, where the player can see what it lacks.
         * Crafting itself still waits for clusterOnline().
         */
        final long cable = adjacentHbwCable(serverLevel);
        final NetworkUuid resolved = cable == Long.MIN_VALUE ? null
                : system.connectivity().networkOf(cable).orElse(null);
        if (registeredNetwork != null && !registeredNetwork.equals(resolved)) {
            system.unregisterSupercomputer(registeredNetwork, nodeUuid());
            registeredNetwork = null;
        }
        networkUuid = resolved;
        if (resolved != null && number.get() == 0) {
            number.set(nextNumber(serverLevel, system, resolved));
        }
        if (resolved != null) {
            system.registerSupercomputer(new NetworkSystem.SupercomputerNode(
                    nodeUuid(), resolved, parallelCrafts, worldPosition.asLong()));
            registeredNetwork = resolved;
        }
        if (!wasOnline && clusterOnline()) {
            JscEvents.awardOperator(this, JscEvents.SUPERCOMPUTER_ONLINE);
        }
    }

    private void survey(final ServerLevel serverLevel) {
        final List<NodeRef> discovered = new ArrayList<>();
        final Set<BlockPos> seenOrigins = new HashSet<>();
        final Set<BlockPos> visited = new HashSet<>();
        final ArrayDeque<Reach> queue = new ArrayDeque<>();
        final FacePorts own = getBlockState().getBlock() instanceof IFaceConnector connector ? connector.ports() : null;
        queue.add(new Reach(worldPosition, null));
        visited.add(worldPosition);
        int steps = 0;
        while (!queue.isEmpty() && steps++ < MAX_SURVEY_STEPS) {
            final Reach current = queue.poll();
            for (final Direction direction : Direction.values()) {
                final BlockPos neighbor = current.pos().relative(direction);
                /*
                 * The fabric is a run of one high-compute cable, of an era the interface takes; a run of another era
                 * beside it is a run of its own. A cabinet is a leaf on it, not a conduit.
                 */
                final CableType fabric = fabricAt(serverLevel, neighbor);
                if (fabric != null && (current.fabric() == null ? takes(own, fabric) : fabric == current.fabric())) {
                    if (visited.add(neighbor)) {
                        queue.add(new Reach(neighbor, fabric));
                    }
                    continue;
                }
                /*
                 * A Supercomputer Rack on the fabric, of the cable's era or a later one: every node mounted in it, in
                 * rack order, is a candidate slot. Cabinets are taken in discovery order, so slot numbering is stable
                 * for a given build and does not shuffle between surveys.
                 */
                final ServerRackBlockEntity rack = cabinetAt(serverLevel, neighbor);
                if (rack != null && rack.rackType() == RackChassis.RackType.SUPERCOMPUTER
                        && (current.fabric() == null || takes(portsOf(rack), current.fabric()))
                        && seenOrigins.add(rack.getBlockPos())) {
                    /*
                     * The cabinet's link light: this survey already walks the whole fabric every tick, so
                     * the cabinet is told here rather than walking it again itself.
                     */
                    rack.noteFabricUplink(serverLevel.getGameTime(), networkUuid != null);
                    for (final int row : rack.computerSlots()) {
                        final RackChassis chassis = ServerItem.chassisOf(rack.getServers().getStackInSlot(row));
                        if (chassis != null && chassis.isSupercomputerNode()) {
                            discovered.add(new NodeRef(rack.getBlockPos(), row));
                        }
                    }
                }
            }
        }
        final List<ClusterSlot> surveyed = new ArrayList<>(PhiCoprocessorSpec.SLOT_COUNT);
        long budget = 0;
        for (int i = 0; i < Math.min(discovered.size(), PhiCoprocessorSpec.SLOT_COUNT); i++) {
            final NodeRef node = discovered.get(i);
            int code = SLOT_EMPTY;
            long crafts = 0;
            if (Loaded.blockEntity(serverLevel, node.rack()) instanceof ServerRackBlockEntity rack) {
                final ItemStack server = rack.getServers().getStackInSlot(node.row());
                final PhiCoprocessorSpec phi = installedPhi(server);
                if (phi == null) {
                    code = SLOT_EMPTY;
                } else if (!phi.fitsSlot(i)) {
                    code = SLOT_UNDER_RATED;
                } else if (!rack.bayPowerOn(node.row()) || ServerItem.build(server) == null) {
                    code = SLOT_OFFLINE; // a node is a real computer: assembled + its bay switched on, or inert
                } else {
                    code = SLOT_OK_BASE + modelIndex(phi);
                    // A node a job holds works for the job, not for the crafts.
                    crafts = i >= discovered.size() - jobNodes ? 0 : PhiCoprocessorSpec.craftsForSlot(i);
                    budget += crafts;
                }
            }
            surveyed.add(new ClusterSlot(node.rack(), node.row(), code, crafts));
        }
        this.slots = List.copyOf(surveyed);
        this.nodes = List.copyOf(discovered);
        this.unslottedNodes = Math.max(0, discovered.size() - PhiCoprocessorSpec.SLOT_COUNT);
        this.parallelCrafts = budget;
    }

    /*
     * The nodes Slurry's jobs hold, the last ones as the crafts leave them, work flat out this tick, so their
     * cabinets heat as a supercomputer at work does and need its liquid cooling (computers/docs/design/temperature.md).
     */
    private void loadJobNodes(final ServerLevel serverLevel) {
        for (int i = Math.max(0, nodes.size() - jobNodes); i < nodes.size(); i++) {
            final NodeRef node = nodes.get(i);
            if (Loaded.blockEntity(serverLevel, node.rack()) instanceof ServerRackBlockEntity rack) {
                rack.reportLoad(node.row(), 1.0);
            }
        }
    }

    /* The high-compute cable in the cable block at {@code pos}, of whatever era, or null when it holds none. */
    @Nullable
    private static CableType fabricAt(final ServerLevel level, final BlockPos pos) {
        final CableBlockEntity cable = Cables.at(level, pos);
        if (cable == null) {
            return null;
        }
        for (final Wire wire : cable.wires()) {
            final DataLink link = DataLines.linkOf(wire.type().line());
            if (link != null && link.line() == DataLine.HPC) {
                return wire.type();
            }
        }
        return null;
    }

    /*
     * Whether a port of {@code ports}, on any face, takes {@code cable}: the era rule alone, since the cabinets have
     * always been found on the fabric whichever way they face.
     */
    private static boolean takes(@Nullable final FacePorts ports, final CableType cable) {
        if (ports == null) {
            return false;
        }
        for (final FacePorts.Port port : ports.ports()) {
            if (port.takes(cable.line())) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static FacePorts portsOf(final ServerRackBlockEntity rack) {
        return rack.getBlockState().getBlock() instanceof IFaceConnector connector ? connector.ports() : null;
    }

    /** The rack a block belongs to (the origin itself or any part of the cabinet), or null. */
    @Nullable
    private static ServerRackBlockEntity cabinetAt(final ServerLevel level, final BlockPos pos) {
        final BlockEntity be = Loaded.blockEntity(level, pos);
        if (be instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        if (be instanceof ServerRackPartBlockEntity part && part.originPos() != null
                && Loaded.blockEntity(level, part.originPos()) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        return null;
    }

    /**
     * The sheet of the crafting co-processor seated in a node's expansion slot, or null. A node's hardware is a
     * data component whose container is only as long as what was written to it, so the slot range is
     * checked against the container's real size rather than indexed blindly.
     */
    @Nullable
    public static PhiCoprocessorSpec installedPhi(final ItemStack server) {
        final ItemContainerContents parts = ServerItem.hardware(server);
        final int end = Math.min(parts.getSlots(), ServerHardwareHandler.GPU_START + ServerHardwareHandler.GPU);
        for (int slot = ServerHardwareHandler.GPU_START; slot < end; slot++) {
            if (HardwareRegistry.card(parts.getStackInSlot(slot)) instanceof PhiCoprocessorSpec phi) {
                return phi;
            }
        }
        return null;
    }

    public static int modelIndex(final PhiCoprocessorSpec spec) {
        return switch (spec.maxSlot()) {
            case 2 -> 0;
            case 3 -> 1;
            case 4 -> 2;
            default -> 3;
        };
    }

    /* The backbone wire the interface reads its network off, by the number its grid knows it by. */
    private long adjacentHbwCable(final ServerLevel serverLevel) {
        for (final Direction direction : Direction.values()) {
            final List<Long> wires = DataWires.numbersReaching(serverLevel, worldPosition, direction,
                    DataWires.of(DataLine.BACKBONE));
            if (!wires.isEmpty()) {
                return wires.getFirst();
            }
        }
        return Long.MIN_VALUE;
    }

    public NodeUuid nodeUuid() {
        final NodeUuid known = nodeUuid.get();
        if (known != null) {
            return known;
        }
        final NodeUuid made = new NodeUuid(UUID.randomUUID());
        nodeUuid.set(made);
        return made;
    }

    @Nullable
    public NetworkUuid networkUuid() {
        return networkUuid;
    }

    public boolean clusterOnline() {
        return networkUuid != null && parallelCrafts > 0;
    }

    public long parallelCrafts() {
        return parallelCrafts;
    }

    public List<ClusterSlot> clusterSlots() {
        return slots;
    }

    public int unslottedNodes() {
        return unslottedNodes;
    }

    public int craftSlotsInUse() {
        int sum = 0;
        for (final int held : activeCraftSlots.values()) {
            sum += held;
        }
        return sum;
    }

    /**
     * Grants up to {@code wanted} parallel craft slots to {@code operationId}, capped by the cluster's free
     * capacity, and returns how many were granted (0 when the cluster is offline or has no free slots). One
     * operation may hold several slots so a single large craft can fan out across that many crafting computers
     * at once.
     */
    public int acquireCraftSlots(final UUID operationId, final int wanted) {
        if (!clusterOnline() || wanted <= 0) {
            return 0;
        }
        final int free = (int) Math.max(0L, parallelCrafts - craftSlotsInUse());
        final int grant = Math.min(wanted, free);
        if (grant > 0) {
            activeCraftSlots.merge(operationId, grant, Integer::sum);
        }
        return grant;
    }

    public boolean tryAcquireCraftSlot(final UUID operationId) {
        return activeCraftSlots.containsKey(operationId) || acquireCraftSlots(operationId, 1) > 0;
    }

    /** The crafts holding slots here right now, by operation id, for the console's queue view. */
    public Map<UUID, Integer> heldSlots() {
        return Map.copyOf(activeCraftSlots);
    }

    public void releaseCraftSlot(final UUID operationId) {
        activeCraftSlots.remove(operationId);
    }

    public void onBroken(final ServerLevel serverLevel) {
        if (registeredNetwork != null) {
            NetworkSystem.get(serverLevel).unregisterSupercomputer(registeredNetwork, nodeUuid());
            registeredNetwork = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        /*
         * Unregister the cluster on chunk unload too, not just on destruction (the block's onRemove),
         * so the Supercomputer never lingers in the still-loaded per-level network. onBroken is idempotent.
         */
        if (level instanceof ServerLevel serverLevel) {
            onBroken(serverLevel);
        }
    }

    public String customName() {
        return customName.get();
    }

    /** How many nodes, from the end of the list, Slurry's running jobs hold; told by the queue. */
    public void setJobNodes(final int held) {
        jobNodes = Math.max(0, held);
    }

    public int jobNodes() {
        return jobNodes;
    }

    /** The number it goes by while unnamed (SC-1, SC-2 ...), or 0 before it ever joined a network. */
    public int number() {
        return number.get();
    }

    /* One past the highest number of the other supercomputers on {@code network} that are loaded. */
    private int nextNumber(final ServerLevel serverLevel, final NetworkSystem system, final NetworkUuid network) {
        int highest = 0;
        for (final NetworkSystem.SupercomputerNode other : system.supercomputersOf(network)) {
            if (other.pos() != worldPosition.asLong() && Loaded.blockEntity(serverLevel,
                    BlockPos.of(other.pos())) instanceof HbwInterfaceBlockEntity hub) {
                highest = Math.max(highest, hub.number());
            }
        }
        return highest + 1;
    }

    public void setCustomName(@Nullable final String name) {
        customName.set(name == null ? "" : name);
    }
}
