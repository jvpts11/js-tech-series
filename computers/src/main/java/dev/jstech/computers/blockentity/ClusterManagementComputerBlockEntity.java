/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.CaseStyle;
import dev.jstech.computers.block.OpticalPort;
import dev.jstech.computers.datacenter.DatacenterSection;
import dev.jstech.computers.hardware.CaseParts;
import dev.jstech.computers.hardware.ClusterInterfaceCardSpec;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.TowerBoards;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsGating;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StoreSink;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerRouterElement;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Cluster Management Computer's machine: an ordinary computer (board, CPU, RAM, disks, a GPU to sit
 * at it) that, with a Cluster Interface Card, reaches every cluster on its network (each HBW Interface
 * is a supercomputer, each router section a datacenter) and drives their nodes as one machine: bulk
 * installs that run as timed jobs, bay power in bulk or one by one, the craft queues. Everything it does
 * goes through the same per-node hosts a player reaches rack by rack, with the same gates: a shortcut,
 * never a loophole. A cluster works without one.
 */
public class ClusterManagementComputerBlockEntity extends AbstractSmallComputerBlockEntity
        implements IComputerTerminalHost, IAssemblyComputer {

    // The same consumer/workstation slot layout as a Personal Computer.
    public static final int MOTHERBOARD_SLOT = 0;
    public static final int CPU_SLOT = 1;
    public static final int RAM_SLOTS_START = 2;
    public static final int RAM_SLOTS = 4;
    public static final int PCIE_SLOTS_START = 6;
    public static final int PCIE_SLOTS = 4;
    public static final int PSU_SLOT = 10;
    public static final int DISK_SLOTS_START = 11;
    public static final int DISK_SLOTS = 2;
    /** The 5.25-inch bays, as many as the most any era's case has; the case says how many it really has. */
    public static final int BAY_SLOTS_START = 13;
    public static final int BAY_SLOTS = 2;
    /*
     * A two-socket workstation board's second processor and the four modules beside it, after the bays, so a machine
     * saved before them keeps every part where it was.
     */
    public static final int SECOND_CPU_SLOT = 15;
    public static final int SECOND_RAM_SLOTS_START = 16;
    /*
     * A cooler over each processor's socket and the case's fan seats, as many as the case with the most has, after
     * all of those for the same reason.
     */
    public static final int COOLER_SLOTS_START = 20;
    public static final int FAN_SLOTS_START = 22;
    /* The bridge across linked graphics cards, after all of those for the same reason. */
    public static final int BRIDGE_SLOT = 28;
    public static final int HARDWARE_SLOTS = 29;
    public static final int STORAGE_SLOTS = 18;
    /**
     * What a Cluster Management Computer's case counts, whatever its era: a processor and its four modules, and a
     * second of each on a two-socket workstation board. The slots above are where they sit.
     */
    public static final CaseParts PARTS =
            new CaseParts(2, 2 * RAM_SLOTS, PCIE_SLOTS, DISK_SLOTS, BAY_SLOTS, STORAGE_SLOTS, RAM_SLOTS);

    /** How long writing a system to a node takes on a 2 GHz node; scaled by the node's own CPU. */
    private static final int INSTALL_TICKS_AT_2GHZ = 280;
    private static final int INSTALL_TICKS_MIN = 60;
    private static final int INSTALL_TICKS_MAX = 1200;

    public ClusterManagementComputerBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.CLUSTER_MANAGEMENT_COMPUTER_BE.get(), pos, state);
    }

    /**
     * What a Cluster Management Computer of {@code era} is: a workstation-class machine, Vintage on Baby-AT/AT and
     * the later eras on ATX or EATX. Its case's {@code style} decides how much it cools.
     */
    public static ComputerDef computer(final Era era, final CaseStyle style) {
        return new ComputerDef(era, TowerBoards.clusterManagementComputer(era), HostScope.CLUSTER_MANAGEMENT_COMPUTER,
                PARTS, style.cooling(era));
    }

    @Override
    public boolean isValidForSlot(final int slot, final ItemStack stack) {
        // One cluster card per machine: a second would add nothing, so the slot refuses it outright.
        if (isClusterCard(stack) && slot >= PCIE_SLOTS_START && slot < PCIE_SLOTS_START + PCIE_SLOTS) {
            for (int i = PCIE_SLOTS_START; i < PCIE_SLOTS_START + PCIE_SLOTS; i++) {
                if (i != slot && isClusterCard(getHardware().getStackInSlot(i))) {
                    return false;
                }
            }
        }
        return super.isValidForSlot(slot, stack);
    }

    @Override
    @Nullable
    public TextKey refusal(final int slot, final ItemStack stack) {
        final TextKey why = super.refusal(slot, stack);
        // The card itself fits; what keeps it out is the one already seated.
        return why == PartRefusals.CARD_BUS && isClusterCard(stack)
                && isValidPcieCard(stack) ? PartRefusals.ONE_CLUSTER_CARD : why;
    }

    /* Whether {@code stack} is a cluster interface card, of this mod's or of any mod that declares one. */
    private static boolean isClusterCard(final ItemStack stack) {
        return HardwareRegistry.card(stack) instanceof ClusterInterfaceCardSpec;
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final ClusterManagementComputerBlockEntity be) {
        if (level instanceof ServerLevel serverLevel) {
            be.tickNode(serverLevel);
            be.tickJob();
        }
    }

    @Override
    protected void registerNode(final NetworkSystem system, final NetworkUuid network) {
        // On the network it is a computer with local storage, addressed like a PC.
        system.registerPersonalComputer(new NetworkSystem.PersonalComputerNode(
                nodeUuid(), network, capacity(), worldPosition.asLong()));
    }

    @Override
    protected void unregisterNode(final NetworkSystem system, final NetworkUuid network) {
        system.unregisterPersonalComputer(network, nodeUuid());
    }

    /* An Optical Network Card put in or taken out, or an Exa board, opens or closes the machine's fibre port. */
    @Override
    protected void partsChanged(final List<ResourceLocation> before) {
        super.partsChanged(before);
        if (level != null && !level.isClientSide()) {
            OpticalPort.set(level, List.of(worldPosition), OpticalPort.OPTICAL, OpticalPort.opens(currentBuild()));
        }
    }

    // the card

    /** The installed Cluster Interface Card, or null. */
    @Nullable
    public ClusterInterfaceCardSpec clusterCard() {
        final ComputerBuild build = currentBuild();
        if (build == null) {
            return null;
        }
        for (final IExpansionCardSpec card : build.cardsOfKind(ExpansionCardKind.CLUSTER_INTERFACE)) {
            if (card instanceof ClusterInterfaceCardSpec spec) {
                return spec;
            }
        }
        return null;
    }

    /** Whether this machine can manage anything: running, with a card. */
    public boolean managerReady() {
        return isRunning() && clusterCard() != null;
    }

    /** Whether the card reaches cabinets of the given kind. */
    public boolean reaches(final RackChassis.RackType kind) {
        final ClusterInterfaceCardSpec card = clusterCard();
        return card != null && card.reach().covers(kind);
    }

    /**
     * How many nodes a bulk install writes at once: the card's lanes, cut by the bandwidth penalty of a card sitting
     * in an older or a narrower slot than it was made for (the same rule the GPUs follow), never below one.
     */
    public int parallelLanes() {
        final ClusterInterfaceCardSpec card = clusterCard();
        if (card == null) {
            return 0;
        }
        final ComputerBuild build = currentBuild();
        final double factor = build == null ? 1.0 : build.slotFactor(card);
        return Math.max(1, (int) Math.floor(card.parallelNodes() * factor));
    }

    // what the network reaches

    /** A cluster the machine can address: a supercomputer (its interface) or a datacenter section. */
    public record ClusterRef(RackChassis.RackType kind, BlockPos anchor, @Nullable Direction face) {
        public static final Direction NO_FACE = null;
    }

    /** A rack row holding a node or server. */
    public record NodeRef(BlockPos rack, int row) {
    }

    /** Every supercomputer interface on this machine's network, in registry order. */
    public List<HbwInterfaceBlockEntity> supercomputers() {
        final List<HbwInterfaceBlockEntity> hubs = new ArrayList<>();
        if (!(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return hubs;
        }
        for (final NetworkSystem.SupercomputerNode node : NetworkSystem.get(serverLevel).supercomputersOf(networkUuid())) {
            if (Loaded.blockEntity(serverLevel, BlockPos.of(node.pos())) instanceof HbwInterfaceBlockEntity hub) {
                hubs.add(hub);
            }
        }
        return hubs;
    }

    /**
     * The name a supercomputer goes by: the player's, or the number it was given when it first joined the network
     * (SC-1, SC-2 ...); its place in the list only for one that never joined one.
     */
    public static String supercomputerName(final HbwInterfaceBlockEntity hub, final int index) {
        final int number = hub.number() > 0 ? hub.number() : index + 1;
        return hub.customName().isEmpty()
                ? GameText.resolve(ClusterJobTexts.SUPERCOMPUTER_NAME.with(number)) : hub.customName();
    }

    /** A datacenter section the machine can address, with the label the router gives it. */
    public record SectionRef(BlockPos routerPos, Direction face, String label, DatacenterSection section) {
    }

    // The tick the routers' section caches were last forced up to date; see datacenterSections().
    private long routersRefreshedAt = Long.MIN_VALUE;

    /** Every datacenter section on this machine's network, router by router. */
    public List<SectionRef> datacenterSections() {
        final List<SectionRef> refs = new ArrayList<>();
        /*
         * A router rebuilds its sections on its own only about once a second. A manager acting on a
         * section must see the servers that registered this tick, not a second-old picture, so the
         * caches are forced up to date first, once per tick, however many times this is asked.
         */
        final long now = level == null ? 0L : level.getGameTime();
        final boolean refresh = now != routersRefreshedAt;
        routersRefreshedAt = now;
        for (final ServerRouterBlockEntity router : routers()) {
            if (refresh) {
                router.recomputeNow();
            }
            for (final DatacenterSection section : router.sections()) {
                refs.add(new SectionRef(router.getBlockPos(), section.face(), router.sectionLabel(section.face()),
                        section));
            }
        }
        return refs;
    }

    @Nullable
    public HbwInterfaceBlockEntity supercomputerAt(final BlockPos anchor) {
        return level != null && Loaded.blockEntity(level, anchor) instanceof HbwInterfaceBlockEntity hub ? hub : null;
    }

    @Nullable
    public SectionRef sectionAt(final BlockPos routerPos, @Nullable final Direction face) {
        for (final SectionRef ref : datacenterSections()) {
            if (ref.routerPos().equals(routerPos) && ref.face() == face) {
                return ref;
            }
        }
        return null;
    }

    /** The rack rows a cluster is made of, in cluster order. */
    public List<NodeRef> nodesOf(final ClusterRef ref) {
        final List<NodeRef> nodes = new ArrayList<>();
        if (!(level instanceof ServerLevel serverLevel)) {
            return nodes;
        }
        if (ref.kind() == RackChassis.RackType.SUPERCOMPUTER) {
            final HbwInterfaceBlockEntity hub = supercomputerAt(ref.anchor());
            if (hub != null) {
                for (final HbwInterfaceBlockEntity.NodeRef node : hub.clusterNodes()) {
                    nodes.add(new NodeRef(node.rack(), node.row()));
                }
            }
            return nodes;
        }
        final SectionRef section = sectionAt(ref.anchor(), ref.face());
        if (section != null) {
            /*
             * Every seated server in the section's cabinets, switched on or off: a bay the manager powered
             * off has left the network, and must still be listed so the manager can power it back on.
             */
            for (final long rackPos : section.section().rackPositions()) {
                if (Loaded.blockEntity(serverLevel, BlockPos.of(rackPos)) instanceof ServerRackBlockEntity rack) {
                    for (final int row : rack.computerSlots()) {
                        nodes.add(new NodeRef(rack.getBlockPos(), row));
                    }
                }
            }
        }
        return nodes;
    }

    /** Each node of a cluster as a host of its own, keyed by rack row. */
    public Map<NodeRef, IOsHost> hostsOf(final ClusterRef ref) {
        final Map<NodeRef, IOsHost> hosts = new LinkedHashMap<>();
        for (final NodeRef node : nodesOf(ref)) {
            if (level != null && Loaded.blockEntity(level, node.rack()) instanceof ServerRackBlockEntity rack) {
                hosts.put(node, rack.unitHost(node.row()));
            }
        }
        return hosts;
    }

    /* The Server Routers of this machine's network that are loaded. */
    private List<ServerRouterBlockEntity> routers() {
        final List<ServerRouterBlockEntity> routers = new ArrayList<>();
        if (!(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return routers;
        }
        for (final ServerRouterElement router : NetworkSystem.get(serverLevel).routersOf(networkUuid())) {
            if (Loaded.blockEntity(serverLevel, BlockPos.of(router.pos())) instanceof ServerRouterBlockEntity at) {
                routers.add(at);
            }
        }
        return routers;
    }

    /*
     * How many sections the assembly window shows, as the routers last worked them out: it asks every tick, and working
     * them out walks every cable of every branch, which each router does by itself once a second.
     */
    private int sectionCount() {
        int count = 0;
        for (final ServerRouterBlockEntity router : routers()) {
            count += router.sections().size();
        }
        return count;
    }

    @Nullable
    private ServerRackBlockEntity rackAt(final BlockPos pos) {
        return level != null && Loaded.blockEntity(level, pos) instanceof ServerRackBlockEntity rack ? rack : null;
    }

    // install media: the discs in the readers linked to this machine

    public record Medium(ResourceLocation id, String label) {
    }

    @Nullable
    public Medium medium(final MediaKind kind) {
        final IMediaDrive drive = level == null ? null : MachineMedia.of(this, level).installing(kind);
        return drive == null ? null : new Medium(drive.payload(), labelFor(kind, drive.payload()));
    }

    private static String labelFor(final MediaKind kind, final ResourceLocation id) {
        if (kind == MediaKind.OS_INSTALL) {
            final OsDef os = OsRegistry.getOs(id);
            return os != null ? os.displayName() : id.getPath();
        }
        final ProgramSpec program = OsRegistry.getProgram(id);
        return program != null ? program.displayName() : id.getPath();
    }

    // bulk power

    /** Switches every node's bay on or off; returns how many changed. */
    public int powerAll(final ClusterRef ref, final boolean on) {
        if (!reaches(ref.kind())) {
            return 0;
        }
        int changed = 0;
        for (final NodeRef node : nodesOf(ref)) {
            final ServerRackBlockEntity rack = rackAt(node.rack());
            if (rack != null && rack.bayPowerOn(node.row()) != on) {
                rack.toggleBayPower(node.row());
                changed++;
            }
        }
        return changed;
    }

    /** Flips one node's bay; the node must be one of the cluster's, a computer in a cabinet the card reaches. */
    public boolean toggleNode(final ClusterRef ref, final NodeRef node) {
        final ServerRackBlockEntity rack = rackAt(node.rack());
        if (rack == null || !reaches(rack.rackType()) || !rack.computerSlots().contains(node.row())
                || !nodesOf(ref).contains(node)) {
            return false;
        }
        rack.toggleBayPower(node.row());
        return true;
    }

    // the install job: timed, per node, cancellable

    public enum JobKind implements IStableId {
        SYSTEM(0),
        PROGRAM(1);

        private final int id;

        JobKind(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    /** One node being written right now. */
    public record Lane(NodeRef node, String name, int ticksTotal, int ticksLeft) {
        public int permille() {
            return ticksTotal <= 0 ? 1000 : (int) (1000L * (ticksTotal - ticksLeft) / ticksTotal);
        }
    }

    /** A bulk install in flight: what it writes, where, how far it got. Transient: a reload drops it. */
    public static final class InstallJob {
        final JobKind kind;
        final Medium medium;
        final ClusterRef cluster;
        final List<NodeRef> queue;
        final List<Lane> lanes = new ArrayList<>();
        final List<Text> skippedNames = new ArrayList<>();
        int done;
        int total;
        boolean cancelled;
        int ticks;

        InstallJob(final JobKind kind, final Medium medium, final ClusterRef cluster, final List<NodeRef> targets) {
            this.kind = kind;
            this.medium = medium;
            this.cluster = cluster;
            this.queue = new ArrayList<>(targets);
            this.total = targets.size();
        }

        public JobKind kind() {
            return kind;
        }

        public Medium medium() {
            return medium;
        }

        public ClusterRef cluster() {
            return cluster;
        }

        public int done() {
            return done;
        }

        public int skipped() {
            return skippedNames.size();
        }

        public int queued() {
            return queue.size();
        }

        public int total() {
            return total;
        }

        public List<Lane> lanes() {
            return List.copyOf(lanes);
        }

        public boolean cancelled() {
            return cancelled;
        }

        public int elapsedTicks() {
            return ticks;
        }

        boolean finished() {
            return queue.isEmpty() && lanes.isEmpty();
        }
    }

    @Nullable
    private InstallJob job;
    private Text lastJobSummary = Text.EMPTY;

    @Nullable
    public InstallJob job() {
        return job;
    }

    /** The one-line outcome of the last job, for the status bar and the shell. */
    public Text lastJobSummary() {
        return lastJobSummary;
    }

    /**
     * Starts a bulk install on a cluster from the medium in a linked reader. Returns a status line:
     * the job started, or why it did not.
     */
    public Text startJob(final ClusterRef ref, final JobKind kind) {
        return startJob(ref, kind, null);
    }

    /**
     * Starts a bulk install on the given rows of a cluster (every row when {@code only} is null).
     * Returns a status line: the job started, or why it did not.
     */
    public Text startJob(final ClusterRef ref, final JobKind kind, @Nullable final List<NodeRef> only) {
        if (!managerReady()) {
            return ClusterJobTexts.NO_CARD.text();
        }
        if (job != null) {
            return ClusterJobTexts.ALREADY_RUNNING.text();
        }
        if (!reaches(ref.kind())) {
            return ClusterJobTexts.OUT_OF_REACH.text();
        }
        final Medium medium = medium(kind == JobKind.SYSTEM ? MediaKind.OS_INSTALL : MediaKind.PROGRAM_INSTALL);
        if (medium == null) {
            return (kind == JobKind.SYSTEM ? ClusterJobTexts.NO_SYSTEM_DISC : ClusterJobTexts.NO_PROGRAM_DISC).text();
        }
        if (kind == JobKind.SYSTEM) {
            final OsDef os = OsRegistry.getOs(medium.id());
            if (os == null || os.installMode() != InstallMode.GUIDED) {
                return ClusterJobTexts.INSTALLS_BY_HAND.text();
            }
        } else {
            final ProgramSpec program = OsRegistry.getProgram(medium.id());
            if (program == null || program.preinstalled()) {
                return ClusterJobTexts.NOTHING_TO_INSTALL.text();
            }
        }
        // Rows named one by one come from the player's screen, so only those that are the cluster's own are taken.
        final List<NodeRef> members = nodesOf(ref);
        final List<NodeRef> targets = only == null ? members : only.stream().filter(members::contains).toList();
        if (targets.isEmpty()) {
            return ClusterJobTexts.NO_NODES.text();
        }
        job = new InstallJob(kind, medium, ref, targets);
        setChanged();
        return ClusterJobTexts.INSTALLING.with(medium.label(), nodes(targets.size()));
    }

    /* A count of nodes, said as one or as many. */
    private static Text nodes(final int count) {
        return (count == 1 ? ClusterJobTexts.ONE_NODE : ClusterJobTexts.NODES).with(count);
    }

    /** Stops the job after the nodes being written right now; nothing queued is touched. */
    public boolean cancelJob() {
        if (job == null) {
            return false;
        }
        job.cancelled = true;
        job.queue.clear();
        return true;
    }

    private void tickJob() {
        if (job == null) {
            return;
        }
        final InstallJob j = job;
        j.ticks++;
        if (!managerReady()) {
            /*
             * This machine writes every install: switched off, or without its card, the ones it was at break off with
             * it and nothing queued is started. It is asked for again once the machine is back, as its window is.
             */
            j.cancelled = true;
            j.queue.clear();
            j.lanes.clear();
        }
        // Fill the lanes the card allows, skipping nodes the install cannot apply to.
        while (j.lanes.size() < parallelLanes() && !j.queue.isEmpty()) {
            final NodeRef node = j.queue.remove(0);
            final ServerRackBlockEntity rack = rackAt(node.rack());
            // A job read back from a save names its rows as they were; a row the cabinet no longer seats is skipped.
            if (rack == null || !rack.computerSlots().contains(node.row())) {
                j.skippedNames.add(ClusterJobTexts.MISSING_RACK.text());
                continue;
            }
            final IOsHost host = rack.unitHost(node.row());
            final String name = nodeName(rack, node.row());
            final TextKey skip = skipReason(j, host, rack, node.row());
            if (skip != null) {
                j.skippedNames.add(ClusterJobTexts.SKIPPED.with(name, skip));
                continue;
            }
            j.lanes.add(new Lane(node, name, installTicks(host), installTicks(host)));
        }
        // Advance every lane; a finished lane writes the install and restarts the node.
        for (int i = 0; i < j.lanes.size(); i++) {
            final Lane lane = j.lanes.get(i);
            final int left = lane.ticksLeft() - 1;
            if (left > 0) {
                j.lanes.set(i, new Lane(lane.node(), lane.name(), lane.ticksTotal(), left));
                continue;
            }
            j.lanes.remove(i--);
            final ServerRackBlockEntity rack = rackAt(lane.node().rack());
            if (rack != null && apply(j, rack.unitHost(lane.node().row()))) {
                j.done++;
            } else {
                j.skippedNames.add(ClusterJobTexts.SKIPPED.with(lane.name(), ClusterJobTexts.CHANGED));
            }
        }
        if (j.finished()) {
            final Text summary = (j.cancelled ? ClusterJobTexts.CANCELLED_ON : ClusterJobTexts.DONE_ON)
                    .with(j.medium.label(), nodes(j.done));
            lastJobSummary = j.skipped() > 0 ? ClusterJobTexts.WITH_SKIPPED.with(summary, j.skipped()) : summary;
            job = null;
        }
        // Nothing to mark: an install job and its summary are transient and never saved.
    }

    /** Why a node is left out of a job, or null when it takes the install. */
    @Nullable
    private static TextKey skipReason(final InstallJob j, final IOsHost host, final ServerRackBlockEntity rack,
                                      final int row) {
        if (!rack.bayPowerOn(row)) {
            return ClusterJobTexts.BAY_OFF;
        }
        if (j.kind == JobKind.SYSTEM) {
            final OsDef system = OsRegistry.getOs(j.medium.id());
            if (system != null && !host.runsSystem(system)) {
                return ClusterJobTexts.OTHER_PROCESSOR;
            }
            // "To all" means bring every node to this system: one already running it is left alone.
            return j.medium.id().equals(host.installedOsId()) ? ClusterJobTexts.ALREADY_INSTALLED : null;
        }
        final ProgramSpec program = OsRegistry.getProgram(j.medium.id());
        if (program == null) {
            return ClusterJobTexts.UNKNOWN_PROGRAM;
        }
        if (host.installedOsId() == null || host.console() == null) {
            return ClusterJobTexts.NO_SYSTEM;
        }
        if (host.console().isInstalled(program.id().toString())) {
            return ClusterJobTexts.ALREADY_INSTALLED;
        }
        if (!OsRegistry.canInstallProgram(host.installedOsId(), program.id(), host.maxCpuMhz(),
                host.totalVramMb(), host.systemDiskFreeMb())) {
            return ClusterJobTexts.REQUIREMENTS;
        }
        final Era era = host.displayEra();
        if (program.minEra() != HardwareEra.VINTAGE && (era == null || !OsGating.canInstall(program.minEra(), era))) {
            return ClusterJobTexts.TOO_OLD;
        }
        return null;
    }

    private static boolean apply(final InstallJob j, final IOsHost host) {
        if (j.kind == JobKind.SYSTEM) {
            if (!host.installOs(j.medium.id())) {
                return false;
            }
            /*
             * The files are on the disk; the node restarts into them, the same rule a single machine's
             * installer enforces: a system is only running once it has booted.
             */
            host.setNeedsPost(true);
            return true;
        }
        final ProgramSpec program = OsRegistry.getProgram(j.medium.id());
        if (program == null || host.console() == null || !host.console().install(program.id().toString())) {
            return false;
        }
        host.setChanged();
        return true;
    }

    /** Writing time on a node: fourteen seconds on a 2 GHz machine, longer on slower ones, bounded. */
    public static int installTicks(final IOsHost host) {
        final int mhz = Math.max(200, host.maxCpuMhz());
        return Math.max(INSTALL_TICKS_MIN, Math.min(INSTALL_TICKS_MAX, (int) (INSTALL_TICKS_AT_2GHZ * 2000L / mhz)));
    }

    /**
     * The name a node shows: the hostname set in its system, which the network and the list of every machine know it
     * by; else the name it was given, as its desktop and the KVM show it; or its kind.
     */
    public static String nodeName(final ServerRackBlockEntity rack, final int row) {
        final ItemStack stack = rack.getServers().getStackInSlot(row);
        final String hostname = rack.chosenHostnameAt(row);
        final String custom = hostname.isEmpty() ? rack.unitName(row) : hostname;
        if (!custom.isEmpty()) {
            return custom;
        }
        final RackChassis chassis = ServerItem.chassisOf(stack);
        return GameText.resolve(chassis != null && chassis.isSupercomputerNode()
                ? ClusterJobTexts.NODE_KIND : ClusterJobTexts.SERVER_KIND);
    }

    // local storage, like a PC: what is on the installed disks

    @Override
    public LocalStore localStore() {
        return new LocalStore(storeDisks(), this::setChanged);
    }

    private long netStorageItems() {
        final ComputerBuild build = currentBuild();
        return build == null ? 0L : Math.max(0L, build.totalStorageItems() - reservedByOs());
    }

    @Override
    public int usableStorageSlots() {
        final long capacity = netStorageItems();
        return capacity <= 0 ? 0 : (int) Math.min(computer().parts().storage(), (capacity + 63) / 64);
    }

    @Override
    public long localStorageUsed() {
        return localStore().used();
    }

    @Override
    public long localStorageCapacity() {
        return netStorageItems();
    }

    @Override
    public IDataSink localStorage() {
        return new StoreSink(localStore());
    }

    // IComputerTerminalHost: the monitor's read-only view

    @Override
    public boolean computerRunning() {
        return isRunning();
    }

    @Override
    public boolean computerBuildValid() {
        return buildValid();
    }

    @Override
    public int networkLinkState() {
        return networkUuid() != null ? 1 : 0;
    }

    @Override
    public long orchestrationCapacity() {
        return capacity();
    }

    @Override
    public int computerQueues() {
        return 1;
    }

    @Override
    public boolean isMainframeHost() {
        return false;
    }

    @Override
    public long computerRamBuffer() {
        return ramBuffer();
    }

    @Override
    public int networkServerCount() {
        if (!(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return 0;
        }
        return NetworkSystem.get(serverLevel).serversOf(networkUuid()).size();
    }

    /* Values the assembly menu shows: worked out on the server, received by the client while the menu is open. */
    private final DerivedInt assemblyRunning = fields().derived("AssemblyRunning", this::isRunning).toMenu();
    private final DerivedInt assemblyBuildValid = fields().derived("AssemblyBuildValid", this::buildValid).toMenu();
    private final DerivedInt assemblyCapacity = fields().derived("AssemblyCapacity",
            () -> (int) Math.min(Integer.MAX_VALUE, capacity())).toMenu();
    private final DerivedInt assemblyRamBuffer = fields().derived("AssemblyRamBuffer",
            () -> (int) Math.min(Integer.MAX_VALUE, ramBuffer())).toMenu();
    private final DerivedInt assemblyAutoStart = fields().derived("AssemblyAutoStart", this::isAutoStart).toMenu();
    private final DerivedInt assemblyOnNetwork = fields().derived("AssemblyOnNetwork",
            () -> networkUuid() != null).toMenu();
    private final DerivedInt assemblyHasCard = fields().derived("AssemblyHasCard",
            () -> clusterCard() != null).toMenu();
    private final DerivedInt assemblySupercomputers = fields().derived("AssemblySupercomputers",
            () -> supercomputers().size()).toMenu();
    private final DerivedInt assemblyDatacenters = fields().derived("AssemblyDatacenters",
            this::sectionCount).toMenu();
    private final DerivedInt assemblyLanes = fields().derived("AssemblyLanes", this::parallelLanes).toMenu();
    private final DerivedInt assemblyManagerInstalled = fields().derived("AssemblyManagerInstalled",
            () -> console() != null && console().isInstalled(Programs.CLUSTER_MANAGER.toString())).toMenu();

    @Override
    public boolean assemblyRunning() {
        return assemblyRunning.isSet();
    }

    @Override
    public boolean assemblyBuildValid() {
        return assemblyBuildValid.isSet();
    }

    @Override
    public long assemblyCapacity() {
        return assemblyCapacity.getAsInt();
    }

    @Override
    public long assemblyRamBuffer() {
        return assemblyRamBuffer.getAsInt();
    }

    @Override
    public boolean assemblyAutoStart() {
        return assemblyAutoStart.isSet();
    }

    @Override
    public boolean assemblyOnNetwork() {
        return assemblyOnNetwork.isSet();
    }

    public boolean assemblyHasCard() {
        return assemblyHasCard.isSet();
    }

    public int assemblySupercomputers() {
        return assemblySupercomputers.getAsInt();
    }

    public int assemblyDatacenters() {
        return assemblyDatacenters.getAsInt();
    }

    public int assemblyLanes() {
        return assemblyLanes.getAsInt();
    }

    public boolean assemblyManagerInstalled() {
        return assemblyManagerInstalled.isSet();
    }
}
