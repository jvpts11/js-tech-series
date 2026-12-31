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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.block.ServerRouterBlock;
import dev.jstech.computers.block.ServerRouterFaces;
import dev.jstech.computers.datacenter.DatacenterSection;
import dev.jstech.computers.datacenter.LoadBalanceMode;
import dev.jstech.computers.datacenter.SectionDiagnostics;
import dev.jstech.computers.datacenter.SectionReading;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.blockentity.PartField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.jstechseries.network.ServerRouterElement;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.Set;

/**
 * BlockEntity backing the Server Router, the first network topology element.
 *
 * <p>Its screen reads a summary of the sections it found, declared as menu fields and exposed to the menu through
 * named accessors: the uplink face, the rack count and budget, whether it is over budget, and four values for each
 * of up to {@link #MAX_SECTIONS} sections.
 */
public class ServerRouterBlockEntity extends SyncedBlockEntity {

    private final ValueField<String> customName = fields().value("CustomName", Codec.STRING, "").save();
    private final Map<Direction, LoadBalanceMode> loadBalanceModes = new EnumMap<>(Direction.class);
    // Player-given section names by face, shown by the Cluster Manager instead of "Router · DC2".
    private final Map<Direction, String> sectionNames = new EnumMap<>(Direction.class);
    // Where the next spreading write on each face starts, so round-robin actually takes turns.
    private final Map<Direction, Integer> balanceCursors = new EnumMap<>(Direction.class);
    // What it watches of each section once a second, for the Cluster Manager's diagnostics; kept with the faces.
    private final SectionWatch watch = new SectionWatch();
    private final PartField faces = fields().part("Faces", new FacesPart()).save();
    /*
     * Whether its input is its front, as it is on every router placed since; on one saved before that it was its back,
     * where the backbone's cable still is, and the router turns round once so both stay where they were wired.
     */
    private boolean inputInFront = true;
    @Nullable
    private NetworkUuid registeredNetwork;
    @Nullable
    private Direction inputFace;
    private List<DatacenterSection> sections = List.of();
    private Set<Long> unmanagedRacks = Set.of();
    private boolean overCapacity;
    private int recomputeCooldown;

    // Values the config GUI shows, worked out on the server and mirrored to the client while the menu is open.
    private final DerivedInt inputFaceShown =
            fields().derived("InputFace", () -> inputFace == null ? -1 : inputFace.get3DDataValue()).toMenu();
    private final DerivedInt managedRacksShown = fields().derived("ManagedRacks", this::managedRackCount).toMenu();
    private final DerivedInt maxRacksShown = fields().derived("MaxRacks", this::maxRacks).toMenu();
    private final DerivedInt overCapacityShown = fields().derived("OverCapacity", () -> overCapacity).toMenu();
    private final DerivedInt sectionCountShown =
            fields().derived("SectionCount", () -> Math.min(sections.size(), MAX_SECTIONS)).toMenu();
    /** One row per section: face 3D value, racks, servers, mode id, filled in the constructor. */
    private final DerivedInt[][] sectionShown = new DerivedInt[MAX_SECTIONS][4];

    /** A block has six faces; one is the auto-detected input, leaving at most five output sections. */
    public static final int MAX_SECTIONS = 5;
    /** What stands between a router's name and its section's in the name a section has by itself. */
    public static final String SECTION_OF = " · ";

    private static final String INPUT_IN_FRONT = "InputInFront";
    private static final int RECOMPUTE_INTERVAL = 20;

    public ServerRouterBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.SERVER_ROUTER_BE.get(), pos, state);
        for (int i = 0; i < MAX_SECTIONS; i++) {
            final int section = i;
            sectionShown[i][0] = fields().derived("Section" + i + "Face", () -> sectionFace(section)).toMenu();
            sectionShown[i][1] = fields().derived("Section" + i + "Racks",
                    () -> sectionRow(section, DatacenterSection::rackCount)).toMenu();
            sectionShown[i][2] = fields().derived("Section" + i + "Servers",
                    () -> sectionRow(section, DatacenterSection::serverCount)).toMenu();
            sectionShown[i][3] = fields().derived("Section" + i + "Mode",
                    () -> sectionRow(section, row -> loadBalanceMode(row.face()).id())).toMenu();
        }
        fields().part(INPUT_IN_FRONT, IFieldPart.of(
                (tag, registries) -> tag.putBoolean(INPUT_IN_FRONT, inputInFront),
                (tag, registries) -> inputInFront = tag.getBoolean(INPUT_IN_FRONT))).save();
        // A router broken or replaced leaves its network's topology at once, not when its chunk unloads.
        fields().whenBroken((level, at) -> onBroken(level));
    }

    public static void serverTick(final Level level, final BlockPos pos,
                                  final BlockState state, final ServerRouterBlockEntity be) {
        if (level instanceof ServerLevel serverLevel) {
            if (!be.inputInFront) {
                be.turnRound(serverLevel);
            }
            be.tick(serverLevel);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            DataWires.placeRouter(serverLevel, worldPosition);
        }
    }

    public void recomputeNow() {
        if (level instanceof ServerLevel serverLevel && registeredNetwork != null) {
            recomputeSections(serverLevel, NetworkSystem.get(serverLevel), registeredNetwork);
            recomputeCooldown = RECOMPUTE_INTERVAL;
        }
    }

    public void onBroken(final ServerLevel level) {
        if (registeredNetwork != null) {
            NetworkSystem.get(level).unregisterRouter(registeredNetwork, worldPosition.asLong());
            registeredNetwork = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        /*
         * Also unregister on chunk unload, not just on destruction, so the router never lingers in the
         * still-loaded per-level network. onBroken is idempotent.
         */
        if (level instanceof ServerLevel serverLevel) {
            onBroken(serverLevel);
        }
    }

    // Accessors for the config GUI and the Datacenter Station

    /** The uplink face the config GUI shows, as last shown to the open menu. */
    @Nullable
    public Direction inputFaceShown() {
        final int v = inputFaceShown.getAsInt();
        return v < 0 ? null : Direction.from3DDataValue(v);
    }

    /** The managed-rack count the config GUI shows, as last shown to the open menu. */
    public int managedRacksShown() {
        return managedRacksShown.getAsInt();
    }

    /** The rack budget the config GUI shows, as last shown to the open menu. */
    public int maxRacksShown() {
        return maxRacksShown.getAsInt();
    }

    /** Whether the config GUI shows the router over its rack budget, as last shown to the open menu. */
    public boolean overCapacityShown() {
        return overCapacityShown.isSet();
    }

    /** How many section rows the config GUI shows, as last shown to the open menu. */
    public int sectionCountShown() {
        return sectionCountShown.getAsInt();
    }

    /** The face of section row {@code i} the config GUI shows, or null past the last section. */
    @Nullable
    public Direction sectionFaceShown(final int i) {
        if (i < 0 || i >= MAX_SECTIONS) {
            return null;
        }
        final int v = sectionValueShown(i, 0);
        return v < 0 ? null : Direction.from3DDataValue(v);
    }

    /** The rack count of section row {@code i} the config GUI shows, or 0 past the last section. */
    public int sectionRacksShown(final int i) {
        return sectionValueShown(i, 1);
    }

    /** The server count of section row {@code i} the config GUI shows, or 0 past the last section. */
    public int sectionServersShown(final int i) {
        return sectionValueShown(i, 2);
    }

    /** The load-balance mode of section row {@code i} the config GUI shows, or {@code ROUND_ROBIN} past it. */
    public LoadBalanceMode sectionModeShown(final int i) {
        return LoadBalanceMode.byId(sectionValueShown(i, 3));
    }

    /* The value at {@code field} of section row {@code section}'s menu tuple, or 0 for a row out of range. */
    private int sectionValueShown(final int section, final int field) {
        return section >= 0 && section < MAX_SECTIONS ? sectionShown[section][field].getAsInt() : 0;
    }

    public String customName() {
        return customName.get();
    }

    public void setCustomName(@Nullable final String name) {
        customName.set(name == null ? "" : name);
    }

    /**
     * Which server a spreading write on {@code face} should start from, advancing the rotation by one.
     * Kept per face and written with the router, so successive writes really do take turns.
     */
    public int nextBalanceStart(final Direction face) {
        final int start = balanceCursors.getOrDefault(face, 0);
        balanceCursors.put(face, start == Integer.MAX_VALUE ? 0 : start + 1);
        faces.changed();
        return start;
    }

    /** The player's name for the section on {@code face}, or empty when it goes by the router and face. */
    public String sectionName(final Direction face) {
        return sectionNames.getOrDefault(face, "");
    }

    /**
     * What the section on {@code face} is called: the player's name for it, or the router's and the number the face's
     * tag reads, DC1 to DC5, so the section is found on the block by its name.
     */
    public String sectionLabel(final Direction face) {
        final String custom = sectionName(face);
        if (!custom.isEmpty()) {
            return custom;
        }
        final BlockState state = getBlockState();
        final int number = state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? ServerRouterFaces.numberOf(state.getValue(HorizontalDirectionalBlock.FACING), face) : 0;
        final String router = customName().isEmpty() ? GameText.resolve(ClusterJobTexts.ROUTER_NAME) : customName();
        return router + SECTION_OF + "DC" + number;
    }

    /** What the section on {@code face} has been doing, for its diagnostics; null for a face that never had one. */
    @Nullable
    public SectionDiagnostics diagnostics(final Direction face) {
        return watch.diagnostics(face);
    }

    /** The last reading of the section on {@code face}: its base, its most and its alerts; null before its first. */
    @Nullable
    public SectionReading reading(final Direction face) {
        return watch.reading(face);
    }

    /* A reading changed what the sections' diagnostics keep, which is saved with the faces. */
    void diagnosticsChanged() {
        faces.changed();
    }

    public void setSectionName(final Direction face, @Nullable final String name) {
        if (name == null || name.isEmpty()) {
            sectionNames.remove(face);
        } else {
            sectionNames.put(face, name);
        }
        faces.changed();
    }

    public List<DatacenterSection> sections() {
        return sections;
    }

    @Nullable
    public Direction inputFace() {
        return inputFace;
    }

    /** The racks it reaches past its budget, which are in none of its sections. */
    public Set<Long> unmanagedRacks() {
        return unmanagedRacks;
    }

    public boolean isOverCapacity() {
        return overCapacity;
    }

    public int maxRacks() {
        return ServerRouterElement.maxRacksFor(era());
    }

    /** The era of the router this is, which sets its rack budget; a router read before its block is the Standard. */
    public Era era() {
        return getBlockState().getBlock() instanceof ServerRouterBlock router ? router.era() : HardwareEra.STANDARD;
    }

    /** How many racks its sections hold together, never more than its budget. */
    public int managedRackCount() {
        int count = 0;
        for (final DatacenterSection section : sections) {
            count += section.rackCount();
        }
        return count;
    }

    public LoadBalanceMode loadBalanceMode(final Direction face) {
        return loadBalanceModes.getOrDefault(face, LoadBalanceMode.ROUND_ROBIN);
    }

    public void cycleLoadBalanceMode(final Direction face) {
        loadBalanceModes.put(face, loadBalanceMode(face).next());
        faces.changed();
    }

    /* Its names, modes and cursors are kept by the side of the world each face looks to, so they stay as they were. */
    private void turnRound(final ServerLevel level) {
        inputInFront = true;
        setChanged();
        final BlockState state = getBlockState();
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            level.setBlockAndUpdate(worldPosition, state.setValue(HorizontalDirectionalBlock.FACING,
                    state.getValue(HorizontalDirectionalBlock.FACING).getOpposite()));
        }
    }

    private void tick(final ServerLevel level) {
        final NetworkSystem system = NetworkSystem.get(level);
        final ConnectivityIndex index = system.connectivity();
        final long encodedPos = worldPosition.asLong();
        // Re-register after a chunk reload, mirroring the cable's self-healing index discipline.
        DataWires.placeRouter(level, worldPosition);

        final OptionalLong here = DataWires.routerNumber(level, worldPosition);
        final NetworkUuid network = here.isEmpty() ? null : index.networkOf(here.getAsLong()).orElse(null);
        if (network == null) {
            // Off-network (no UUID yet, or the network collapsed): drop registration and any topology.
            if (registeredNetwork != null) {
                system.unregisterRouter(registeredNetwork, encodedPos);
                registeredNetwork = null;
            }
            sections = List.of();
            unmanagedRacks = Set.of();
            inputFace = null;
            overCapacity = false;
            return;
        }
        if (registeredNetwork != null && !registeredNetwork.equals(network)) {
            system.unregisterRouter(registeredNetwork, encodedPos);
        }
        system.registerRouter(new ServerRouterElement(network, encodedPos, era()));
        registeredNetwork = network;

        if (--recomputeCooldown <= 0) {
            recomputeCooldown = RECOMPUTE_INTERVAL;
            recomputeSections(level, system, network);
        }
        watch.tick(level, network, this);
    }

    private void recomputeSections(final ServerLevel level, final NetworkSystem system, final NetworkUuid network) {
        final ConnectivityIndex index = system.connectivity();
        final OptionalLong here = DataWires.routerNumber(level, worldPosition);
        final Set<Long> blocked = here.isEmpty() ? Set.of() : Set.of(here.getAsLong());
        final List<DatacenterSection> found = new ArrayList<>();
        final Set<Set<Long>> seenRackSets = new HashSet<>();
        /*
         * The input face, turned toward the player who placed the router, is where the network comes in; the five
         * others are its datacenter sections, DC1 to DC5, walked in that order so the sections keep their numbers.
         */
        final Direction facing = getBlockState().getBlock() instanceof ServerRouterBlock
                ? getBlockState().getValue(HorizontalDirectionalBlock.FACING) : null;
        final Direction uplink = facing == null ? null : ServerRouterFaces.input(facing);
        final List<Direction> faces = facing == null ? List.of(Direction.values()) : ServerRouterFaces.sections(facing);
        /*
         * The router's budget of racks is one across every section, spent in the sections' order. A rack past it is
         * unmanaged: in no section, so nothing is installed, spread or switched there through the router.
         */
        final Set<Long> unmanaged = new LinkedHashSet<>();
        int budget = maxRacks();

        for (final Direction face : faces) {
            if (face == uplink) {
                continue; // the input face is never a datacenter section
            }
            final List<Long> wires = DataWires.numbersReaching(level, worldPosition, face,
                    wire -> DataWires.linkOf(wire) != null);
            if (wires.isEmpty()) {
                continue; // no cable on this face
            }
            final Set<Long> branchCables = new LinkedHashSet<>();
            for (final long wire : wires) {
                branchCables.addAll(index.reachableFrom(wire, blocked));
            }
            if (branchCables.isEmpty()) {
                continue;
            }
            final BranchScan scan = scanBranch(level, branchCables);
            if (scan.hasMainframe) {
                continue; // a section branch must not loop back to the Mainframe (miswired), ignore
            }
            if (scan.rackOrigins.isEmpty()) {
                continue; // an empty branch carries no datacenter
            }
            if (!seenRackSets.add(scan.rackOrigins)) {
                continue; // a looped topology surfaced the same racks on two faces, count once
            }

            final Set<Long> managed = nearest(scan.rackOrigins, budget);
            budget -= managed.size();
            for (final long rack : scan.rackOrigins) {
                if (!managed.contains(rack)) {
                    unmanaged.add(rack);
                }
            }
            final List<NodeUuid> servers = new ArrayList<>();
            long storage = 0L;
            for (final ServerNode server : system.serversOf(network)) {
                final var location = system.locationOf(server.nodeUuid());
                if (location.isPresent() && managed.contains(location.get().rackPos())) {
                    servers.add(server.nodeUuid());
                    storage += server.storageItems();
                }
            }
            found.add(new DatacenterSection(face, managed, servers, storage));
        }

        if (!unmanaged.isEmpty() && !unmanaged.equals(this.unmanagedRacks)) {
            JsComputers.LOGGER.warn(
                    "Server Router at {} manages the {} racks its era allows; {} more rack(s) are left unmanaged.",
                    worldPosition, maxRacks(), unmanaged.size());
        }
        if (this.sections.isEmpty() && !found.isEmpty()) {
            JscEvents.awardOperator(this, JscEvents.DATACENTER_FORMED);
        }
        this.sections = List.copyOf(found);
        this.unmanagedRacks = Set.copyOf(unmanaged);
        this.inputFace = uplink;
        this.overCapacity = !unmanaged.isEmpty();
        for (final DatacenterSection section : found) {
            loadBalanceModes.putIfAbsent(section.face(), LoadBalanceMode.ROUND_ROBIN);
        }
    }

    /*
     * The racks of {@code racks} a budget of {@code most} covers, in the order given: all of them, or the nearest to
     * the router, which are the same ones at every look whatever order the cables are walked in.
     */
    private Set<Long> nearest(final Set<Long> racks, final int most) {
        if (racks.size() <= most) {
            return racks;
        }
        final List<Long> byDistance = new ArrayList<>(racks);
        byDistance.sort(Comparator.<Long>comparingDouble(rack -> BlockPos.of(rack).distSqr(worldPosition))
                .thenComparing(Comparator.naturalOrder()));
        final Set<Long> covered = new LinkedHashSet<>(racks);
        covered.retainAll(new HashSet<>(byDistance.subList(0, most)));
        return covered;
    }

    private BranchScan scanBranch(final ServerLevel level, final Set<Long> branchCables) {
        final Set<Long> racks = new LinkedHashSet<>();
        boolean hasMainframe = false;
        for (final BlockPos cable : Cables.blocksOf(level, branchCables)) {
            for (final Direction direction : Direction.values()) {
                final BlockEntity neighbor = Loaded.blockEntity(level, cable.relative(direction));
                /*
                 * A datacenter is made of Server Racks. A Supercomputer Rack lives on the compute fabric
                 * behind its HBW Interface and is never a section member, even if the branch walk
                 * happens to reach it through that fabric.
                 */
                if (neighbor instanceof ServerRackBlockEntity rack) {
                    if (rack.rackType() != RackChassis.RackType.SUPERCOMPUTER) {
                        racks.add(rack.getBlockPos().asLong());
                    }
                } else if (neighbor instanceof ServerRackPartBlockEntity part && part.originPos() != null) {
                    if (Loaded.blockEntity(level, part.originPos()) instanceof ServerRackBlockEntity origin
                            && origin.rackType()
                                    != RackChassis.RackType.SUPERCOMPUTER) {
                        racks.add(part.originPos().asLong());
                    }
                } else if (neighbor instanceof MainframeBlockEntity || neighbor instanceof MainframePartBlockEntity) {
                    hasMainframe = true;
                }
            }
        }
        return new BranchScan(racks, hasMainframe);
    }

    /* The face of the section in row {@code index} of the summary, or -1 past the last section. */
    private int sectionFace(final int index) {
        return index < Math.min(sections.size(), MAX_SECTIONS) ? sections.get(index).face().get3DDataValue() : -1;
    }

    /* A value of the section in row {@code index} of the summary, or 0 past the last section. */
    private int sectionRow(final int index, final ISectionValue value) {
        return index < Math.min(sections.size(), MAX_SECTIONS) ? value.of(sections.get(index)) : 0;
    }

    /**
     * Result of walking one router branch: the racks it contains and whether it reaches the Mainframe.
     */
    private record BranchScan(Set<Long> rackOrigins, boolean hasMainframe) {
    }

    /** One of the values a summary row shows of its section. */
    @FunctionalInterface
    private interface ISectionValue {
        int of(DatacenterSection section);
    }

    /** What the router keeps for each face: the section's name, its balancing mode and its turn. */
    private final class FacesPart implements IFieldPart {

        @Override
        public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
            final CompoundTag names = new CompoundTag();
            sectionNames.forEach((face, name) -> names.putString(face.getName(), name));
            if (!names.isEmpty()) {
                tag.put("SectionNames", names);
            }
            final CompoundTag cursors = new CompoundTag();
            balanceCursors.forEach((face, cursor) -> cursors.putInt(face.getName(), cursor));
            if (!cursors.isEmpty()) {
                tag.put("BalanceCursors", cursors);
            }
            final CompoundTag modes = new CompoundTag();
            for (final Map.Entry<Direction, LoadBalanceMode> entry : loadBalanceModes.entrySet()) {
                modes.putByte(entry.getKey().getName(), (byte) entry.getValue().id());
            }
            if (!modes.isEmpty()) {
                tag.put("LoadBalance", modes);
            }
            watch.save(tag);
        }

        @Override
        public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
            sectionNames.clear();
            final CompoundTag names = tag.getCompound("SectionNames");
            balanceCursors.clear();
            final CompoundTag cursors = tag.getCompound("BalanceCursors");
            loadBalanceModes.clear();
            final CompoundTag modes = tag.getCompound("LoadBalance");
            for (final Direction direction : Direction.values()) {
                final String key = direction.getName();
                if (names.contains(key)) {
                    sectionNames.put(direction, names.getString(key));
                }
                if (cursors.contains(key)) {
                    balanceCursors.put(direction, cursors.getInt(key));
                }
                if (modes.contains(key)) {
                    loadBalanceModes.put(direction, LoadBalanceMode.byId(modes.getByte(key)));
                }
            }
            watch.load(tag);
        }
    }
}
