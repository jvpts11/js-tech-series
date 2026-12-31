/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.block.MainframeBlock;
import dev.jstech.computers.block.MainframeStructure;
import dev.jstech.computers.block.OpticalPort;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.contraption.ContraptionWatch;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftPlanning;
import dev.jstech.computers.crafting.CraftRouting;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.ICraftIo;
import dev.jstech.computers.crafting.MultiStagePattern;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.NetworkMultiStageOperation;
import dev.jstech.computers.crafting.NetworkProcessingOperation;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ResumingCraft;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.database.IndexMemory;
import dev.jstech.computers.database.IndexWeight;
import dev.jstech.computers.database.TableHolds;
import dev.jstech.computers.engine.EngineRole;
import dev.jstech.computers.engine.INetworkEngine;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.NetworkOperationsService;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.gui.layout.MainframeLayout;
import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.QueueSpeeds;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.operation.DeadlockWatch;
import dev.jstech.computers.operation.FullNetworkRows;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.ManualLocking;
import dev.jstech.computers.neural.InferOperation;
import dev.jstech.computers.neural.LoadOperation;
import dev.jstech.computers.neural.TrainOperation;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.MemberOperation;
import dev.jstech.computers.operation.OperationStatements;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.NetworkPulse;
import dev.jstech.computers.operation.NetworkSelectOperation;
import dev.jstech.computers.operation.NetworkStatistics;
import dev.jstech.computers.operation.NetworkStatisticsNbt;
import dev.jstech.computers.operation.NetworkUpdateOperation;
import dev.jstech.computers.operation.SwitchedOff;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkPulsePayloads;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.install.OsInstallRunner;
import dev.jstech.computers.os.defrag.DefragRunner;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.teracoin.LightkeepRunner;
import dev.jstech.computers.teracoin.MinerRunner;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.machine.BroughtWork;
import dev.jstech.computers.machine.IqlService;
import dev.jstech.computers.machine.LockWarming;
import dev.jstech.computers.machine.NetworkListening;
import dev.jstech.computers.machine.ScrubRun;
import dev.jstech.computers.portable.PortableAlerts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IqlCatalog;
import dev.jstech.computers.program.iql.IqlWait;
import dev.jstech.computers.mainframe.MainframeModuleChain;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.quantum.CrackOperation;
import dev.jstech.computers.quantum.OptimizeOperation;
import dev.jstech.computers.quantum.QuantumAsk;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.FederatedOverflow;
import dev.jstech.computers.wan.RefusedOverflow;
import dev.jstech.computers.wan.ForeignCraftOperation;
import dev.jstech.computers.trace.TracePoints;
import dev.jstech.computers.workshop.UpdateRequest;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.LongField;
import dev.jstech.core.jstechseries.network.FailoverRole;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.SubframeNode;
import dev.jstech.core.jstechseries.operation.OperationBalance;
import dev.jstech.core.jstechseries.operation.OperationDispatch;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationRequest;
import dev.jstech.core.jstechseries.operation.IOperationTask;
import dev.jstech.core.jstechseries.operation.SelfTestOperationTask;
import dev.jstech.core.audio.LoopRequest;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.persistence.IdentityLedger;
import dev.jstech.core.time.GameCalendar;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.util.Sizes;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * The Mainframe BlockEntity: the binding that turns installed hardware item stacks into a
 * {@link ComputerBuild} and exposes the powered state, capacity and parallel-queue count. Unlike the
 * passive computers it shares a base with, the Mainframe OWNS and orchestrates a data network rather
 * than reading one from a cable.
 */
public class MainframeBlockEntity extends AbstractModularCabinetBlockEntity implements InTransit.ICarrier {

    /** The press of the power button on the Mainframe's cabinet. */
    private static final String PRESS = "animation.mainframe.press_power";

    /** A Vintage cabinet's tape reels are heard turning while it runs, as they are seen turning. */
    @Override
    public List<LoopRequest> machineLoops() {
        return cabinetEra() == HardwareEra.VINTAGE && visualRunning()
                ? List.of(LoopRequest.of(ComputingSounds.MAINFRAME_TAPE)) : List.of();
    }

    /** The whole footprint of its cabinet, 3 x 2 x 2 for a Mainframe. */
    @Override
    protected List<BlockPos> cabinetBlocks(final Direction facing) {
        return getBlockState().getBlock() instanceof MainframeBlock block
                ? block.cabinetPositions(worldPosition, facing)
                : MainframeStructure.allPositions(worldPosition, facing);
    }

    /**
     * Whether it was made to lend: a Subframe, whose engine never contests a network, runs one only while its Mainframe
     * is gone, and gives it back (computers/docs/design/computers.md). A Mainframe set to lend by its role is not.
     */
    public boolean madeToLend() {
        return false;
    }

    @Override
    public boolean madeByImb() {
        return getBlockState().getBlock() instanceof MainframeBlock block && block.madeByImb();
    }

    /** What it carries beside its hardware slots, let fall as its cabinet breaks. */
    public void spillExtras(final ServerLevel server, final BlockPos at) {
    }

    /** Somebody sat down at its assembly window. */
    public void windowOpened() {
    }

    /** Somebody left its assembly window. */
    public void windowClosed() {
    }

    @Override
    protected String pressClip() {
        return PRESS;
    }

    /** Which network this Mainframe owns, who else is claiming it, and whose turn it is to run it. */
    private final MainframeNetworking networking = new MainframeNetworking(this);
    private final RefusedOverflow refusedOverflow = new RefusedOverflow();
    /* How the network and its machines did over the last hour, a sample a second. */
    private final NetworkPulse pulse = new NetworkPulse();
    /** Its eye on the network's contraptions, whose rules it has done. */
    private final ContraptionWatch contraptions = new ContraptionWatch();
    private final SwitchedOff switchedOff = new SwitchedOff();
    /* The share of its Operations' queues it gave out its last tick, which its Subframes work at beside it. */
    private double queuesWorked;
    @Nullable
    private NetworkUuid nativeNetworkUuid;

    @Nullable
    private OperationDispatch dispatch;
    /* While some work runs under capturingStarted, the ids of the Operations it starts; null otherwise. */
    @Nullable
    private List<UUID> capturing;
    /* What @last names for each one who asks this network. */
    private final LastStarted lastStarted = new LastStarted();
    private int dispatchQueues;
    /** The holds this Mainframe was saved or turned off with, waiting for the catalog to be read to be taken again. */
    @Nullable
    private List<HandLocks.HandLock> heldOnLoad;

    private final NetworkIndex networkIndex =
            new NetworkIndex();
    /* The index weighed against the frames' memory, measured each second. */
    private IndexMemory.State indexMemory = IndexMemory.State.EMPTY;
    /** What the network is carrying out, whose turn it is, and what became of each: all of it lives here. */
    private final MainframeScheduler scheduler = new MainframeScheduler(this);
    /** What the network knows how to make, and the making of it. */
    private final MainframeCrafts crafts = new MainframeCrafts(this);
    // Operations that were in flight when the world was saved, waiting for the first booted tick to resume.
    @Nullable
    private ListTag pendingOperations;
    /** The game time the pending list was written at, so the resume can tell how long it sat unresumed. */
    private long pendingSavedAt;
    private int resumeCountdown;
    // Ticks to let the storage index and the switch surveys settle after a boot before resuming operations.
    private static final int RESUME_DELAY_TICKS = 20;
    /* Where the network it lays down is among what it holds with an identity, after the machine itself. */
    private static final int NETWORK_PLACE = 1;
    // Set when the block is being destroyed, so setRemoved can tell a break (discard) from a chunk unload (keep).
    private boolean broken;

    /** The software installed on this Mainframe: its engines, the Automation Engine and the Mirror. */
    private final MainframeServices services = new MainframeServices(this);
    /** The door the network's work comes in by, handing it to the engine running here. */
    private final NetworkOperationsService networkOperations = new NetworkOperationsService(this);
    /* A Hyperdome's standby partition: when it takes over after a fall, and how often it has, kept with the cabinet. */
    private final LongField partitionFailoverAt = fields().longInteger("PartitionFailoverAt", 0L).save();
    private final IntField partitionFailovers = fields().integer("PartitionFailovers", 0).save();

    /**
     * How many settled Operations it keeps, newest first, for the windows and the network's tables after a restart,
     * the oldest let go first.
     */
    public static final int OPERATION_LOG_MAX = 256;
    private static final int FAILOVER_PROMOTE_DELAY = 60;
    /* How long a Hyperdome's standby partition takes to come up in the fallen one's place, in ticks. */
    private static final long PARTITION_FAILOVER_TICKS = 100L;
    /* How often the databases' tables of items are checked to still hold theirs in the index, in ticks. */
    private static final long TABLE_HOLD_TICKS = 20L;
    /* How often what the network is owed from before the world last closed is offered to its storage. */
    private static final long OWED_EVERY = 20L;
    private static final long BYTES_PER_MB = 1024L * 1024L;
    private final Deque<OperationRecord>
            operationLog = new ArrayDeque<>();

    public MainframeBlockEntity(final BlockPos pos, final BlockState state) {
        this(ComputingModule.MAINFRAME_BE.get(), pos, state);
    }

    protected MainframeBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
        // What only a Mainframe keeps: its network, its Operations and their log, its holds and its services.
        fields().part("Mainframe", IFieldPart.of(this::saveMainframe, this::loadMainframe)).save();
    }

    /**
     * What a Mainframe of {@code era} is: the MTX board of its own era, which every shipped era makes; a board of a
     * different era is neither installable nor counted in the build. Its cabinet cools as much as many towers, with a
     * cooler over each socket and no fan seats.
     */
    public static ComputerDef computer(final Era era) {
        return new ComputerDef(era, Set.of(FormFactor.MTX), HostScope.MAINFRAME, PARTS, CaseCooling.MAINFRAME);
    }

    /**
     * What Quince's Mainframe of {@code era} is (computers/docs/design/quince.md): a Mainframe that takes Quince's
     * logic board for it, {@code board}, and no other.
     */
    public static ComputerDef quince(final Era era, final FormFactor board) {
        return new ComputerDef(era, Set.of(board), HostScope.MAINFRAME, PARTS, CaseCooling.MAINFRAME);
    }

    /**
     * What a maker's own Mainframe of {@code era} is, Sun's Starflare and Pakard's Hyperdomes: a Mainframe that takes
     * the boards of its line, {@code board}, from its era on, as the real cabinets took their later cells, and no other
     * maker's (computers/docs/design/computers.md).
     */
    public static ComputerDef house(final Era era, final FormFactor board) {
        return new ComputerDef(era, Set.of(board), HostScope.MAINFRAME, PARTS, CaseCooling.MAINFRAME, true);
    }

    /**
     * What a Subframe of {@code era} is: the software of a Mainframe on a server's boards, of its own era, so up to two
     * processors in place of a Mainframe's four (computers/docs/design/computers.md).
     */
    public static ComputerDef subframe(final Era era) {
        return new ComputerDef(era, Set.of(FormFactor.EEB, FormFactor.EATX), HostScope.MAINFRAME, PARTS,
                CaseCooling.MAINFRAME);
    }

    public int parallelQueues() {
        return buildValid() ? currentBuild().parallelQueues() : 0;
    }

    /**
     * How fast each of this Mainframe's own queues runs, in items per tick: its processor's first, then one for each
     * graphics card, which no card runs faster than it can. Empty while the build does not stand.
     */
    public long[] queueSpeeds() {
        return buildValid() ? QueueSpeeds.of(currentBuild()) : new long[0];
    }

    /**
     * Every queue the scheduler grants, fastest first: this Mainframe's own, and those its Subframes lend, which run at
     * the pooled rate, never above {@code effective}.
     */
    public long[] pooledQueueSpeeds(final long effective) {
        final long[] own = queueSpeeds();
        final int lent = pooledQueues() - own.length;
        final long[] all = new long[own.length + Math.max(0, lent)];
        for (int i = 0; i < own.length; i++) {
            all[i] = Math.min(effective, own[i]);
        }
        for (int i = own.length; i < all.length; i++) {
            all[i] = effective;
        }
        Arrays.sort(all);
        for (int i = 0, j = all.length - 1; i < j; i++, j--) {
            final long swap = all[i];
            all[i] = all[j];
            all[j] = swap;
        }
        return all;
    }

    /**
     * Every queue the scheduler grants, fastest first, as {@link #pooledQueueSpeeds} orders them, each with what runs
     * it and the Operation on it now: its processor, each of its graphics cards, and those its Subframes lend.
     */
    public List<Lane> lanes() {
        final long effective = Math.min(pooledCapacity(), ramBuffer());
        final long[] own = queueSpeeds();
        final List<String> cards = new ArrayList<>();
        String processor = "";
        for (final ItemStack part : hardwareStacks()) {
            final String item = BuiltInRegistries.ITEM.getKey(part.getItem()).toString();
            if (HardwareRegistry.gpu(part) != null) {
                cards.add(item);
            } else if (processor.isEmpty() && HardwareRegistry.cpu(part) != null) {
                processor = item;
            }
        }
        final List<Lane> lanes = new ArrayList<>();
        for (int i = 0; i < own.length; i++) {
            lanes.add(new Lane(i, i == 0 ? processor : i <= cards.size() ? cards.get(i - 1) : "",
                    Math.min(effective, own[i]), null));
        }
        for (int i = own.length; i < pooledQueues(); i++) {
            lanes.add(new Lane(Lane.LENT, "", effective, null));
        }
        lanes.sort(Comparator.comparingLong(Lane::speed).reversed());
        final List<UUID> running = scheduler.onQueues();
        for (int i = 0; i < Math.min(running.size(), lanes.size()); i++) {
            lanes.set(i, lanes.get(i).running(running.get(i)));
        }
        return lanes;
    }

    /**
     * One queue of the network's.
     *
     * @param number    0 for the processor's, the card's number for a graphics card's, {@link #LENT} for a Subframe's
     * @param item      the item that runs it, by its id; empty for a Subframe's
     * @param speed     how fast it runs, in items a tick
     * @param operation the Operation on it, or null for a free one
     */
    public record Lane(int number, String item, long speed, @Nullable UUID operation) {

        /** A queue one of the network's Subframes lends. */
        public static final int LENT = -1;

        Lane running(final UUID on) {
            return new Lane(this.number, this.item, this.speed, on);
        }
    }

    /** The speed of one of its own queues for its screen, 0 for a queue it does not have. */
    private int queueSpeed(final int queue) {
        final long[] speeds = queueSpeeds();
        return queue < speeds.length ? (int) Math.min(Integer.MAX_VALUE, speeds[queue]) : 0;
    }

    // Network connection

    public static void serverTick(final Level level, final BlockPos pos,
                                  final BlockState state, final MainframeBlockEntity be) {
        if (level instanceof ServerLevel serverLevel) {
            be.settleIdentities(serverLevel);
            be.listModem(serverLevel);
            be.tickModules(serverLevel);
            be.drawEnergy(serverLevel);
            be.tickTerminal(serverLevel);
            /*
             * Before tick(), which returns early on a powered-down machine: a cabinet that was just
             * switched off still has to put its lamps out on the client, and a cabinet coming up has a
             * self-test to carry along, which the base tick does for every other kind of computer.
             */
            be.tickBootPhases(serverLevel);
            be.tickPartitionFailover(serverLevel);
            be.tickSounds(serverLevel);
            // Its desktop asks for its video memory as any computer's does, and tickNode is never run for it.
            be.publishVideoMemory(serverLevel);
            OsInstallRunner.tick(be, serverLevel, be.hostAddress());
            be.tick(serverLevel);
        }
    }

    /**
     * A Hyperdome that went down: its cabinet is split in two partitions, the Mainframe and its standby, and the
     * standby takes the work over by itself, a little after, as one box's failover; one whose second partition has no
     * processor or no memory stays down, as any other Mainframe.
     */
    @Override
    public boolean crash(final CrashCause cause, final CrashPages.Moment moment) {
        final boolean down = super.crash(cause, moment);
        if (down && standbySet() && level != null) {
            partitionFailoverAt.set(level.getGameTime() + PARTITION_FAILOVER_TICKS);
            partitionFailovers.set(partitionFailovers.get() + 1);
        }
        return down;
    }

    /** Whether this is a Pakard Hyperdome, whose cabinet holds the Mainframe and its standby in two partitions. */
    public boolean partitioned() {
        final MainframeStyle style = MainframeModuleChain.styleOf(getBlockState());
        return style == MainframeStyle.HYPERDOME || style == MainframeStyle.HYPERDOME_2;
    }

    /** Whether this is a Hyperdome whose second partition has a processor and memory to stand by with. */
    public boolean standbySet() {
        return partitioned() && MainframeLayout.standsBy(MainframeLayout.geometry(),
                seat -> !getHardware().getStackInSlot(CPU_SLOTS_START + seat).isEmpty(),
                seat -> !getHardware().getStackInSlot(RAM_SLOTS_START + seat).isEmpty());
    }

    /** How many times the standby partition has taken over since the cabinet was placed. */
    public int partitionFailovers() {
        return partitionFailovers.get();
    }

    /* The standby partition takes over once its moment comes, unless somebody brought the Mainframe back first. */
    private void tickPartitionFailover(final ServerLevel level) {
        if (partitionFailoverAt.get() > 0L && level.getGameTime() >= partitionFailoverAt.get()) {
            partitionFailoverAt.set(0L);
            if (crashPage() != null) {
                restart();
            }
        }
    }

    private void tick(final ServerLevel level) {
        nativeNetworkUuid(); // the mainframe owns a network identity from placement on
        final InTransit transit = InTransit.of(level.getServer());
        transit.carries(this);
        /*
         * The Mainframe runs its own tick rather than the base's node tick, so the programs a player
         * wrote are ticked here as well, and told to stop when the cabinet is switched off.
         */
        tickSigma();
        if (!isRunning()) {
            networking.leave(level);
            closeDispatch();
            return;
        }
        // Whatever the machine is setting up copies on while it is up, network or no network.
        SetupRunner.tick(this, level, hostAddress());
        DefragRunner.tick(this, level);
        MinerRunner.tick(this, level, worldPosition, false);
        LightkeepRunner.tick(this, level, worldPosition);
        // What other mods' programs do on it, as on every computer.
        BroughtWork.tick(this);
        // Without its network driver the cabinet has no use of its card: it is off its network, as one switched off.
        if (lacks(SystemTree.Role.NETWORK)) {
            networking.leave(level);
            closeDispatch();
            return;
        }
        networking.update(level);
        if (networking.conflicted()) {
            // A contested network collapses: discard every in-flight Operation (its progress is
            closeDispatch();
            return;
        }
        if (networking.standingBy()) {
            /*
             * A Passive standby holds no dispatcher and runs no Operations until it is promoted; the
             * Active member owns the network. closeDispatch settles anything left from a demotion.
             */
            closeDispatch();
            // A Subframe lends its processors to its Mainframe's queues, and works as hard as they do.
            if (networking.role() == EngineRole.SUBFRAME) {
                reportLoad(orchestratorQueuesWorked(level));
            }
            return;
        }
        if (!hasOs()) {
            /*
             * Network orchestration requires a booted OS. Without one the Mainframe holds its network
             * UUID and topology but skips the dispatcher, index, Operation processing, and the IQL job
             * agent. Any submitted Operations remain PENDING until an OS is installed; on the tick when
             * the OS becomes present the dispatcher picks them up automatically (self-healing).
             *
             * A system that goes away while the network runs is the software that was carrying the work
             * going away, which is a power cut to that work: what was in flight is settled and let go of,
             * items conserved and every hold released, as switching off does. Left alone it stood frozen
             * with its holds on the storage for as long as the Mainframe went without a system.
             */
            closeDispatch();
            return;
        }
        runDispatch();
        // Reconcile the in-RAM storage catalog with the network's servers: a changes-only ANALYZE
        networkIndex.analyzeIncremental(level, networkUuid());
        splitUnder(level, networkIndex.drainLeft());
        // What was on its way when the world last closed goes into storage as soon as there is some to put it in.
        final NetworkUuid owedTo = networkUuid();
        if (owedTo != null && level.getGameTime() % OWED_EVERY == 0L) {
            final long back = transit.putBack(level, owedTo);
            if (back > 0L) {
                NetworkEvents.record(level, owedTo, EventLevel.INFO, nodeUuid(), hostname(),
                        NetworkEvents.PUT_BACK.with(back));
            }
        }
        /*
         * The holds a player put on the storage last: taken again now that the catalog has been read, since
         * a hold lasts until somebody lets it go and closing a world is not somebody letting it go.
         */
        if (heldOnLoad != null) {
            networkIndex.handLocks().restore(heldOnLoad);
            heldOnLoad = null;
            TableHolds.keep(this);
            // A hold kept in memory warms its copy again, the power having emptied it.
            LockWarming.again(this);
        }
        // A hold given a time lets go by itself once it runs out.
        if (level.getGameTime() % ManualLocking.LOOK_EVERY == 0L) {
            ManualLocking.runOut(this, level);
        }
        // The databases' tables of items hold theirs again whenever the index lost some, a server back or a load.
        if (level.getGameTime() % TABLE_HOLD_TICKS == 0L) {
            TableHolds.keep(this);
            indexMemory = IndexMemory.measure(this, level);
            // An engine whose Subframes are full peers reads the parts they hold with no hop to the Mainframe.
            final INetworkEngine engine = activeEngine() == null ? null : NetworkEngines.get(activeEngine());
            networkIndex.splitAmong(indexMemory.weights(), engine != null && engine.subframesArePeers(this)
                    ? new int[indexMemory.hops().length] : indexMemory.hops());
        }
        restorePendingOperations(level);
        scheduler.tick();
        pulse.worked(queuesWorked);
        if (level.getGameTime() % NetworkPulse.EVERY == 0L) {
            NetworkPulsePayloads.sample(level, this);
            if (networkUuid() != null) {
                contraptions.tick(level, networkUuid());
            }
        }
        // The IQL Engine's job agent fires scheduled/conditional jobs (no-op unless the Engine runs).
        services.tick(level);
    }

    public NetworkIndex networkIndex() {
        return networkIndex;
    }

    /*
     * Network OWNERSHIP: the Mainframe orchestrates its own network instead of reading one from a
     * single cable, so the base's passive registerNode/unregisterNode/tickNode path is unused here.
     */

    @Override
    protected void registerNode(final NetworkSystem system, final NetworkUuid network) {
        /*
         * No-op: the Mainframe owns and orchestrates its network through updateNetwork/orchestrate
         * rather than registering as a passive member; the base's tickNode is never invoked for it.
         */
    }

    @Override
    protected void unregisterNode(final NetworkSystem system, final NetworkUuid network) {
        // No-op: ownership teardown runs through unregister(NetworkSystem)/onBroken(), not this hook.
    }

    public boolean submitOperation(final IOperationTask task, final OperationPriority priority) {
        if (dispatch == null || !isRunning()) {
            return false;
        }
        dispatch.submit(task, priority);
        return true;
    }

    /** What a Mainframe being broken leaves behind, which the networking side decides. */
    public void onBroken() {
        broken = true;
        releaseModules();
        if (level instanceof ServerLevel serverLevel) {
            networking.onBroken(serverLevel);
        }
    }

    /** The memory its Memory Expansion Modules add to its index, in items of 4 MB. */
    public long indexMemoryItems() {
        return modules().memoryItems();
    }

    /** Its network's index weighed against its frames' memory, as last measured. */
    @Override
    public IndexMemory.State indexMemory() {
        return indexMemory;
    }

    /** The engine holds the network's index in its memory, as much of it as fits; the rest lies on disk. */
    @Override
    public int serviceLoadMb(final ProgramSpec service) {
        final ResourceLocation engine = activeEngine();
        if (engine != null && engine.equals(service.id())) {
            // Only what lies in its own memory weighs on it: a Memory Expansion Module's and a Subframe's are theirs.
            final long own = Math.min(indexMemory.inMemoryBytes(), IndexWeight.frameBytes(ramBuffer(), 0L));
            return (int) Math.min(Integer.MAX_VALUE, own / BYTES_PER_MB);
        }
        return super.serviceLoadMb(service);
    }

    /** The base class's record of which network this computer is attached to and registered on. */
    NetworkAttachment networkAttachment() {
        return attachment();
    }

    /** Every cable around the cabinet, since the Mainframe is wired in by all of them at once. */
    @Override
    public Set<Long> networkCables(final ServerLevel level) {
        return networking.adjacentCables(level);
    }

    /* An Optical Network Card put in or taken out, or an Exa board, opens or closes the cabinet's fibre port. */
    @Override
    protected void partsChanged(final List<ResourceLocation> before) {
        super.partsChanged(before);
        if (level != null && !level.isClientSide() && getBlockState().getBlock() instanceof MainframeBlock block) {
            block.setOptical(level, worldPosition, OpticalPort.opens(currentBuild()));
        }
    }

    // Operation dispatch (the virtual-thread runtime)

    private void runDispatch() {
        final int queues = Math.max(1, pooledQueues());
        if (dispatch == null) {
            dispatch = newDispatch(queues);
            dispatchQueues = queues;
        } else if (dispatchQueues != queues) {
            /*
             * The GPU count changed (a hot-swap): resize the dispatcher's lanes in place. Rebuilding it would run
             * closeDispatch, which abandons every in-flight Operation, so pulling a GPU mid-craft would discard
             * the craft and leave its machines stranded. Resizing keeps the active Operations running untouched.
             */
            dispatch.setParallelQueues(queues);
            dispatchQueues = queues;
        }
        dispatch.tick();
    }

    /** Its Operations' queues gave out {@code share} of themselves this tick: it works that hard, its Subframes too. */
    void queuesWorked(final double share) {
        queuesWorked = share;
        reportLoad(share);
    }

    /* How hard the queues of the Mainframe it lends itself to worked their last tick; none while that one is away. */
    private double orchestratorQueuesWorked(final ServerLevel level) {
        final NetworkUuid lent = networking.lentOn();
        if (lent == null) {
            return 0.0;
        }
        final Optional<Long> at = NetworkSystem.get(level).mainframePositionOf(lent);
        return at.isPresent() && Loaded.blockEntity(level, BlockPos.of(at.get())) instanceof MainframeBlockEntity
                orchestrator && orchestrator != this ? orchestrator.queuesWorked : 0.0;
    }

    /**
     * The virtual-thread dispatcher, created on demand. A timed Operation submitted between ticks (from
     * a terminal, the CLI or a bus) parks each disk's read latency on it; the per-tick reconciliation in
     * {@link #runDispatch()} still owns recreating it when the parallel-queue count changes.
     */
    private OperationDispatch ensureDispatch() {
        if (dispatch == null) {
            final int queues = Math.max(1, pooledQueues());
            dispatch = newDispatch(queues);
            dispatchQueues = queues;
        }
        return dispatch;
    }

    /* A dispatcher whose failing main-thread steps go to the mod's log. */
    private static OperationDispatch newDispatch(final int queues) {
        return new OperationDispatch(queues,
                error -> JsComputers.LOGGER.error("An Operation's main-thread step failed", error));
    }

    private void closeDispatch() {
        // Running no Operations, its queues give out nothing, and its Subframes rest with them.
        queuesWorked = 0.0;
        closeDispatch(false);
    }

    /**
     * Tears the dispatcher down. With {@code keepPersistent}, the resumable Operations are dropped WITHOUT
     * being abandoned or logged: this is the chunk-unload path, where the block entity was just written to
     * disk with those Operations inside it, and abandoning them here would move items after the save (a
     * craft returning its pool), items the resumed Operation would move again on reload.
     *
     * <p>A Mainframe that went dark suddenly, by a power loss or a failing supply, loses what its Operations were
     * carrying rather than handing it back, when the server's settings say so, and its network's log says what.
     */
    private void closeDispatch(final boolean keepPersistent) {
        if (dispatch != null) {
            /*
             * Fold the dying dispatcher's tally into the persisted lifetime total so the
             * completed count carries across power cycles and chunk unloads.
             */
            scheduler.completedTotal(scheduler.completedTotal() + dispatch.completedCount());
            dispatch.close();
            dispatch = null;
            dispatchQueues = 0;
            /*
             * Settle every in-flight multi-tick Operation first, so a holder polling isDone() (an
             * INSERT returning leftover, a SELECT freeing its lock) recovers; then record each as
             * DISCARDED so a conflict or power-off leaves a trace in the log instead of vanishing.
             */
            // A conflict costs what was in flight as a power loss does, when the settings say a conflict costs.
            final boolean conflict = networking.conflicted() && ComputersServerConfig.conflictCosts();
            final boolean lose = !keepPersistent
                    && (conflict || stoppedSuddenly() && ComputersServerConfig.loseOnPowerLoss());
            final Map<StorageKey, Long> lost = new HashMap<>();
            for (final var operation : scheduler.live()) {
                if (keepPersistent && (resumes(operation) || operation.isDone())) {
                    continue; // saved with the block entity, to resume on reload, or settled as the world closed
                }
                if (lose) {
                    operation.lose().forEach((key, amount) -> lost.merge(key, amount, Long::sum));
                } else if (keepPersistent) {
                    owe(operation.handOver());
                } else {
                    operation.abandon();
                    // What found no room to go back to at once is kept until there is some.
                    owe(operation.inHand());
                }
                if (operation.silent()) {
                    continue; // its record travels with the Operation it turned into
                }
                recordOperation(scheduler.discarded(operation));
                scheduler.postDiscarded(operation);
            }
            if (level instanceof ServerLevel server) {
                logItemsLost(server, lost, conflict ? NetworkEvents.ITEMS_LOST_CONFLICT : NetworkEvents.ITEMS_LOST);
            }
            scheduler.clear();
            /*
             * The index lives in RAM: powering off clears the catalog, rebuilt on the next start. The holds taken by
             * hand are kept apart and taken again then, since a hold lasts until somebody lets it go or its time runs
             * out, and a Mainframe turned off is neither.
             */
            if (heldOnLoad == null) {
                final List<HandLocks.HandLock> held = lasting(networkIndex.handLocks().all());
                heldOnLoad = held.isEmpty() ? null : held;
            }
            // The hot copies a LOCK IN MEMORY kept go with the memory; their items are on their disks still.
            if (networkIndex.handLocks().copies().any() && level instanceof ServerLevel serverLevel) {
                NetworkEvents.record(serverLevel, networkUuid(), EventLevel.WARN, nodeUuid(), hostname(),
                        LockWarming.COPIES_EMPTIED.text());
            }
            networkIndex.clear();
        }
    }

    /* The world keeps those items for the networks they belong to, which are given them back as there is room. */
    private void owe(final Map<NetworkUuid, Map<StorageKey, Long>> items) {
        if (!items.isEmpty() && level instanceof ServerLevel server) {
            InTransit.of(server.getServer()).owe(items);
        }
    }

    /*
     * The network split under the Operations moving items through the nodes that left it (a cable pulled between the
     * Mainframe and a server, a router gone): what they were carrying is lost when the settings say so, and the log
     * says what. Otherwise they are left to stall and give everything back, as they always did.
     */
    private void splitUnder(final ServerLevel level, final Set<NodeUuid> left) {
        if (left.isEmpty() || !ComputersServerConfig.loseOnNetworkSplit()) {
            return;
        }
        final Map<StorageKey, Long> lost = new HashMap<>();
        for (final var operation : scheduler.live()) {
            if (left.stream().anyMatch(operation::reaches)) {
                operation.lose().forEach((key, amount) -> lost.merge(key, amount, Long::sum));
            }
        }
        logItemsLost(level, lost, NetworkEvents.ITEMS_LOST_SPLIT);
    }

    /** Writes into the network's log what {@code lost} went down with a line that fell between it and another. */
    public void lostInSplit(final ServerLevel level, final Map<StorageKey, Long> lost) {
        logItemsLost(level, lost, NetworkEvents.ITEMS_LOST_SPLIT);
    }

    public int submitSelfTest(final int count, final int workUnits) {
        if (dispatch == null || !isRunning()) {
            return 0;
        }
        final SelfTestOperationTask task = new SelfTestOperationTask(workUnits);
        for (int i = 0; i < count; i++) {
            dispatch.submit(task, OperationPriority.MEDIUM);
        }
        return count;
    }

    public int pendingOps() {
        return scheduler.queuedCount(Math.max(1, pooledQueues()))
                + (dispatch == null ? 0 : dispatch.pendingCount());
    }

    public int runningOps() {
        return scheduler.runningCount(Math.max(1, pooledQueues()))
                + (dispatch == null ? 0 : dispatch.runningCount());
    }

    public long completedOps() {
        return scheduler.completedTotal() + (dispatch == null ? 0L : dispatch.completedCount());
    }

    public void recordOperation(final byte type, final ItemStack icon, final long requested,
                                final long moved, final byte status,
                                final List<OperationRecord.MoveRow>
                                        moves) {
        recordOperation(new OperationRecord(
                type, StorageKey.of(icon),
                requested, moved, status, List.copyOf(moves)));
    }

    /** How the network and its machines did over the last game hour, a sample a second. */
    public NetworkPulse pulse() {
        return pulse;
    }

    /** How the network's contraptions are, and what their rules have done. */
    public ContraptionWatch contraptions() {
        return contraptions;
    }

    /** The machines that were on the network and have been switched off since. */
    public SwitchedOff switchedOff() {
        return switchedOff;
    }

    /** What other networks turned down of this one's overflow, which they are not offered again for a while. */
    public RefusedOverflow refusedOverflow() {
        return refusedOverflow;
    }

    public void recordOperation(final OperationRecord settled) {
        // What a full network turns away again and again is one row, which says how many times.
        final OperationRecord once = FullNetworkRows.joined(operationLog, settled);
        // Written down with the tick and the time of day, for the log's period filter and its clock.
        final OperationRecord record = level == null ? once
                : once.withSettled(level.getGameTime(), level.getDayTime());
        operationLog.addFirst(record);
        while (operationLog.size() > OPERATION_LOG_MAX) {
            dropOldestRecord();
        }
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            TracePoints.operationSettled(serverLevel, networkUuid(), record);
            PortableAlerts.settled(serverLevel, networkUuid(), record);
            NetworkListening.settled(serverLevel, networkUuid(), record);
        }
    }

    /**
     * Writes down that an Operation between two other networks passed through this one, which only handed it on: one
     * row for each pair of networks, kind, item and outcome, counting all that passed since it was first written, in
     * place of a row for each. A network in the middle of a busy line kept a row a transfer, and what its own players
     * had asked for a moment before was pushed out of its log.
     */
    public void recordRelayed(final OperationRecord passing) {
        for (final Iterator<OperationRecord> rows = operationLog.iterator(); rows.hasNext();) {
            final OperationRecord before = rows.next();
            if (before.type() == passing.type() && before.status() == passing.status()
                    && before.kind().equals(passing.kind()) && before.cause().equals(passing.cause())
                    && before.key().equals(passing.key())) {
                rows.remove();
                recordOperation(new OperationRecord(before.id(), passing.type(), passing.key(),
                        Sizes.plus(before.requested(), passing.requested()),
                        Sizes.plus(before.moved(), passing.moved()), passing.status(), passing.priority(),
                        List.of(), List.of(), 0L, 0L, passing.cause(), passing.kind(), passing.machine(),
                        passing.asked()));
                return;
            }
        }
        recordOperation(passing);
    }

    // Multi-tick network Operations (decomposed into SubOperations)

    @Nullable
    public NetworkSelectOperation submitNetworkSelect(
            final StorageKey key, final long demand,
            final IDataSink destination, final String destinationLabel) {
        return submitPull(key, demand, destination, destinationLabel,
                OperationRecord.TYPE_SELECT, null);
    }

    @Nullable
    public NetworkSelectOperation submitNetworkSelect(
            final Item item, final long demand,
            final IDataSink destination, final String destinationLabel) {
        return submitNetworkSelect(StorageKey.of(item),
                demand, destination, destinationLabel);
    }

    @Nullable
    public NetworkSelectOperation submitNetworkSelect(
            final StorageKey key, final long demand,
            final IDataSink destination, final String destinationLabel,
            final Set<NodeUuid> sources) {
        return submitPull(key, demand, destination, destinationLabel,
                OperationRecord.TYPE_SELECT, sources);
    }

    @Nullable
    public NetworkSelectOperation submitNetworkSelect(
            final Item item, final long demand,
            final IDataSink destination, final String destinationLabel,
            final Set<NodeUuid> sources) {
        return submitNetworkSelect(StorageKey.of(item),
                demand, destination, destinationLabel, sources);
    }

    @Nullable
    public NetworkSelectOperation submitNetworkMove(
            final StorageKey key, final long demand,
            final IDataSink destination, final String destinationLabel,
            final Set<NodeUuid> sources) {
        return submitPull(key, demand, destination, destinationLabel,
                OperationRecord.TYPE_MOVE, sources);
    }

    @Nullable
    public NetworkSelectOperation submitNetworkDelete(
            final StorageKey key, final long demand,
            final IDataSink destination, final String destinationLabel) {
        return submitPull(key, demand, destination, destinationLabel,
                OperationRecord.TYPE_DELETE, null);
    }

    /**
     * A DROP of {@code demand} of {@code key}: read out of storage as a DELETE is, into {@code destroying}, which
     * makes an end of it, and written in the log as the DROP it is.
     */
    @Nullable
    public NetworkSelectOperation submitNetworkDrop(final StorageKey key, final long demand,
                                                    final IDataSink destroying, final String label) {
        return submitPull(key, demand, destroying, label, OperationRecord.TYPE_DROP, null);
    }

    @Nullable
    public NetworkSelectOperation submitNetworkDelete(
            final Item item, final long demand,
            final IDataSink destination, final String destinationLabel) {
        return submitNetworkDelete(StorageKey.of(item),
                demand, destination, destinationLabel);
    }

    @Nullable
    private NetworkSelectOperation submitPull(
            final StorageKey key, final long demand,
            final IDataSink destination, final String destinationLabel,
            final byte recordType,
            final Set<NodeUuid> sources) {
        /*
         * A SELECT/MOVE/DELETE also needs the dispatcher; without an OS the Operation would never tick and would
         * just pile up in activeOperations. Refuse it so callers no-op cleanly instead of accumulating dead work.
         */
        if (!isRunning() || !hasOs() || !(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return null;
        }
        final var operation = new NetworkSelectOperation(
                serverLevel, networkUuid(), key, demand, destination, destinationLabel, recordType,
                UUID.randomUUID(), networkIndex, ensureDispatch(), sources);
        track(operation);
        return operation;
    }

    @Nullable
    public NetworkInsertOperation submitNetworkInsert(
            final StorageKey key, final long demand,
            final String sourceLabel) {
        return submitNetworkInsert(key, demand, sourceLabel, true);
    }

    /**
     * The same; with {@code overflow}, what no storage of the network has room for is kept on a federated network that
     * lets it. Without, it stays here or not at all: what another network sends, or gives back, is never passed on.
     */
    @Nullable
    public NetworkInsertOperation submitNetworkInsert(final StorageKey key, final long demand,
                                                      final String sourceLabel, final boolean overflow) {
        /*
         * Without a booted OS the dispatcher never ticks (see tick()), so an Operation submitted here would
         * sit forever in activeOperations holding items the caller already took out of the world. Refuse it so
         * callers hit their op == null branch and return the items to the player instead of losing them.
         */
        if (!isRunning() || !hasOs() || !(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return null;
        }
        final var operation = new NetworkInsertOperation(serverLevel, networkUuid(), key, demand, sourceLabel,
                networkIndex, ensureDispatch(), null, overflow ? FederatedOverflow.of(this) : null);
        track(operation);
        return operation;
    }

    @Nullable
    public NetworkInsertOperation submitNetworkInsert(
            final Item item, final long demand, final String sourceLabel) {
        return submitNetworkInsert(StorageKey.of(item),
                demand, sourceLabel);
    }

    /**
     * Starts an UPDATE: the item goes to the card of the computer {@code request} names, which works on it, and back.
     * Refused, like every timed Operation, without a booted system to run it.
     */
    @Nullable
    public NetworkUpdateOperation submitNetworkUpdate(final UpdateRequest request) {
        if (!isRunning() || !hasOs() || !(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return null;
        }
        final var operation = new NetworkUpdateOperation(serverLevel, networkUuid(), request, networkIndex,
                ensureDispatch());
        track(operation);
        return operation;
    }

    /**
     * Takes on an Operation the machines of the network do, not the Mainframe, that {@code make} builds for its level
     * and network: the AI's (computers/docs/design/ai.md), a SAMPLE, a TRAIN, an INFER, a LOAD, and a quantum
     * computer's OPTIMIZE and CRACK (computers/docs/design/quantum.md). Refused, as every timed Operation, while the
     * Mainframe is not running; {@code make} gives null to refuse too.
     */
    @Nullable
    public <T extends INetworkOperation> T submitNeural(final BiFunction<ServerLevel, NetworkUuid, T> make) {
        if (!isRunning() || !hasOs() || !(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return null;
        }
        final T operation = make.apply(serverLevel, networkUuid());
        if (operation != null) {
            track(operation);
        }
        return operation;
    }

    /**
     * Takes on a request of another mod's kind for the machine of this network standing at {@code machinePos}: it
     * waits for a queue at {@code priority}, then goes to the machine. Refused, like every timed Operation, without
     * a booted system to run it.
     *
     * @param machineName the name the machine answers to on the network, for the log
     * @param asked       what was asked of it, as the network's language writes it, for the log
     */
    @Nullable
    public MemberOperation submitMemberRun(final OperationRequest<?> request, final long machinePos,
                                           final String machineName, final String asked,
                                           final OperationPriority priority) {
        if (!isRunning() || !hasOs() || !(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return null;
        }
        final MemberOperation operation = new MemberOperation(this, serverLevel, networkUuid(), request, machinePos,
                machineName, asked);
        operation.setPriority(priority);
        track(operation);
        return operation;
    }

    /**
     * Takes on an Operation that crosses a WAN link to a network this one is federated with: it runs here, at the
     * asking end, and the far network runs its own half. Refused, with nothing started, when this Mainframe cannot
     * run Operations.
     */
    @Nullable
    public FederatedOperation submitFederated(final FederatedOperation operation, final OperationPriority priority) {
        if (!isRunning() || !hasOs() || networkUuid() == null) {
            return null;
        }
        operation.setPriority(priority);
        track(operation);
        return operation;
    }

    /**
     * Takes on an order made on another mod's network this one is joined to, waiting here while that network makes
     * it. Refused, with nothing started, when this Mainframe cannot run Operations.
     */
    @Nullable
    public ForeignCraftOperation submitForeign(final ForeignCraftOperation operation,
                                               final OperationPriority priority) {
        if (!isRunning() || !hasOs() || networkUuid() == null) {
            return null;
        }
        operation.setPriority(priority);
        track(operation);
        return operation;
    }

    // CRAFT: recursive autocrafting over the network's Crafting Computers

    public List<BlockPos> craftingComputerPositions() {
        return crafts.craftingComputers();
    }

    public List<BlockPos> supercomputerPositions() {
        return crafts.supercomputers();
    }

    /**
     * The network's parallel craft-slot capacity from its online supercomputers, as {@code [used, total]}.
     * The Tasks view uses it to show how many crafts can run at once and how many are currently running.
     */
    public int[] supercomputerCraftSlots() {
        return crafts.craftSlots();
    }

    public List<CraftingPattern> networkPatterns() {
        return crafts.patterns();
    }

    /** The plain machine (processing) patterns on the network, for the recursive craft planner. */
    public List<ProcessingPattern> networkProcessingPatterns() {
        return crafts.processingPatterns();
    }

    /** Every machine recipe (processing / multi-stage) the network's running Crafting Computers hold. */
    public List<NetworkRecipe> networkMachineRecipes() {
        return crafts.machineRecipes();
    }

    @Nullable
    public NetworkCraftOperation submitNetworkCraft(
            final StorageKey key, final long demand,
            final boolean partial, final String requesterLabel) {
        return crafts.craft(key, demand, partial, requesterLabel, null);
    }

    /**
     * Same as {@link #submitNetworkCraft(StorageKey, long, boolean, String)}, but plans with one extra
     * pattern alongside the bench patterns in the network's card ROMs. A multi-stage
     * pipeline's bench stage carries its own embedded pattern, so it must craft even when that pattern was
     * never loaded into any card's ROM on the network.
     */
    @Nullable
    public NetworkCraftOperation submitNetworkCraft(
            final StorageKey key, final long demand,
            final boolean partial, final String requesterLabel,
            @Nullable final CraftingPattern extraPattern) {
        return crafts.craft(key, demand, partial, requesterLabel, extraPattern);
    }

    /**
     * Runs an already-made plan as a craft. The record keeps the ORIGINAL request: a scaled-down partial
     * run settles as COMPLETED_PARTIAL showing produced vs requested, exactly what the player asked to see.
     */
    @Nullable
    public NetworkCraftOperation submitPlannedCraft(
            final StorageKey key, final long demand,
            final CraftPlanner.Plan plan, final String requesterLabel,
            @Nullable final CraftingPattern extraPattern) {
        return crafts.plannedCraft(key, demand, plan, requesterLabel, extraPattern);
    }

    /** The same, carried out the way {@code routing} says: where the raw materials come from, how much at once. */
    @Nullable
    public NetworkCraftOperation submitPlannedCraft(
            final StorageKey key, final long demand,
            final CraftPlanner.Plan plan, final String requesterLabel,
            @Nullable final CraftingPattern extraPattern, final CraftRouting routing) {
        return crafts.plannedCraft(key, demand, plan, requesterLabel, extraPattern, routing);
    }

    /**
     * The same, run under the id {@code asked}, the one the order was given when it was asked for: whoever kept that
     * id to pause, stop or wait for the order finds the craft by it, from the request to the end.
     */
    @Nullable
    public NetworkCraftOperation submitPlannedCraftAs(
            final UUID asked, final StorageKey key, final long demand,
            final CraftPlanner.Plan plan, final String requesterLabel, final CraftRouting routing) {
        return crafts.plannedCraft(asked, key, demand, plan, requesterLabel, null, routing);
    }

    /**
     * A craft an engine plans with a planner of its own: what {@code capture} gives runs on a virtual thread (it may
     * only read what {@code capture} read on this one) while the request shows as pending, and the craft it becomes
     * runs the way the plan's routing says. With an {@code ask}, a quantum computer answers that first and the
     * planning starts then. {@code delivered} hears of that craft. Null where nothing makes it or no craft can run.
     */
    @Nullable
    public PendingCraftOperation submitEnginePlannedCraft(
            final StorageKey key, final long demand, final boolean partial, final String label,
            @Nullable final QuantumAsk ask, final Supplier<Supplier<CraftPlanning.Routed>> capture,
            @Nullable final Consumer<NetworkCraftOperation> delivered) {
        return crafts.planAsyncWith(key, demand, partial, label, ask, capture, delivered);
    }

    /** The network's bench patterns with every cell that accepts a tag settled against {@code stock}. */
    public List<CraftingPattern> resolvedNetworkPatterns(final Map<StorageKey, Long> stock) {
        return crafts.resolvedPatterns(stock);
    }

    /**
     * Whether anything on the network produces {@code key}: a bench pattern in a card's ROM, or a machine
     * recipe in a Crafting Interface. The cheap answer a prompt needs at once, before the plan itself is made.
     */
    public boolean anythingMakes(final StorageKey key) {
        return crafts.anythingMakes(key);
    }

    /**
     * Runs a machine recipe: feeds a {@link ProcessingPattern}'s inputs into the machine of a Crafting Interface that
     * holds it and takes its outputs back into the network through the Receiving Buses, until {@code demand} of the
     * primary output is produced or the pattern times out.
     */
    public NetworkProcessingOperation submitNetworkProcessing(
            final ProcessingPattern pattern, final long demand,
            final String requesterLabel) {
        return crafts.machineRun(pattern, demand, requesterLabel, null, null);
    }

    /**
     * As above, but the step draws its inputs from and returns its outputs to {@code io} instead of the network.
     * A recursive craft passes its own pool here so its machine steps pipeline through the pool (concurrent,
     * race-free) rather than through the shared network.
     */
    public NetworkProcessingOperation submitNetworkProcessing(
            final ProcessingPattern pattern, final long demand,
            final String requesterLabel,
            @Nullable final ICraftIo io) {
        return crafts.machineRun(pattern, demand, requesterLabel, io, null);
    }

    /**
     * As above, the step counting {@code demand} of {@code counted}, an output its pattern gives only by chance: a
     * craft that runs a crusher for the gallium it gives one run in four feeds it until the gallium is there.
     */
    public NetworkProcessingOperation submitNetworkProcessing(
            final ProcessingPattern pattern, final long demand,
            final String requesterLabel,
            @Nullable final ICraftIo io, @Nullable final StorageKey counted) {
        return crafts.machineRun(pattern, demand, requesterLabel, io, counted);
    }

    /** Runs a multi-stage recipe: an ordered pipeline of bench/processing stages, one at a time. */
    public NetworkMultiStageOperation submitNetworkMultiStage(
            final MultiStagePattern pattern, final long demand,
            final String requesterLabel) {
        return crafts.pipeline(pattern, demand, requesterLabel);
    }

    /** The network's bench patterns with {@code preferred} first (when it is one of them, or given at all). */
    public List<CraftingPattern> patternsPreferring(
            @Nullable final CraftingPattern preferred) {
        return crafts.patternsPreferring(preferred);
    }

    /**
     * Every recipe on the network that makes {@code key}, in a stable order: the machine recipes first
     * (processing and multi-stage, in the order the Crafting Interfaces hold them), then each bench pattern with
     * that result. A craft dialog lists these so the player can pick one, and the index into this list is what a
     * craft request names; the list only changes when an interface or a card's ROM does.
     */
    public List<NetworkRecipe> recipesFor(
            final StorageKey key) {
        return crafts.recipesFor(key);
    }

    /**
     * The single craft entry point every OS surface (the terminal, the Network Interactor, and the CLI/IQL)
     * routes a request through, so all three behave the same. If a machine recipe on the network produces
     * {@code key} directly, that recipe runs (a processing run, or a multi-stage pipeline); otherwise a recursive
     * bench-and-machine craft is planned. When a machine recipe's own inputs are not all in stock, the whole tree
     * runs as one craft with the machine as a step; a tree that does not close fails saying what raw thing it is
     * short of, or with {@code partial} makes what it can. {@code onSettle}, if given, fires when
     * the resulting operation settles. Returns the operation, or null if nothing on the network makes {@code key}.
     */
    @Nullable
    public INetworkOperation submitCraftRequest(
            final StorageKey key, final long demand,
            final boolean partial, final String label, @Nullable final Runnable onSettle) {
        return submitCraftRequest(key, demand, partial, label, onSettle, true);
    }

    /**
     * As above, run through one particular recipe: {@code recipe} indexes {@link #recipesFor}. A processing
     * recipe runs the machine (or the whole tree when an input is short, with that machine making the result), a
     * multi-stage one runs its pipeline, and a bench one is planned recursively making the result only that way. An
     * index out of
     * range runs the machine's own choice, the way the five-argument form does.
     */
    @Nullable
    public INetworkOperation submitCraftRequest(
            final StorageKey key, final long demand,
            final boolean partial, final String label, @Nullable final Runnable onSettle,
            final int recipe) {
        return crafts.request(key, demand, partial, label, onSettle, recipe);
    }

    /**
     * As above, but {@code preferMultiStage} chooses which recipe wins when an item can be made BOTH by a
     * multi-stage pipeline and by composing the individual step patterns: true runs the multi-stage recipe; false
     * skips it and lets the recursive planner build the tree from the flat patterns. Only affects results that
     * have a multi-stage recipe; everything else routes the same way regardless.
     */
    @Nullable
    public INetworkOperation submitCraftRequest(
            final StorageKey key, final long demand,
            final boolean partial, final String label, @Nullable final Runnable onSettle,
            final boolean preferMultiStage) {
        return crafts.request(key, demand, partial, label, onSettle, preferMultiStage);
    }

    /**
     * Rebuilds the storage catalog from every disk on the network: the disks are read on this tick, the
     * catalog is built on a virtual thread and swapped in whole on a later tick, when {@code onDone} runs.
     * Reads keep the old catalog meanwhile. A Mainframe that is not running rebuilds on the spot instead.
     */
    public void reindexAsync(@Nullable final Runnable onDone) {
        if (!(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        if (!isRunning()) {
            networkIndex.rebuild(serverLevel, networkUuid());
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        networkIndex.rebuildAsync(serverLevel, networkUuid(), ensureDispatch(), onDone);
    }

    /** Whether the network has a multi-stage recipe whose end result is {@code key} (so a caller can offer the
     *  player the choice between the pipeline and the flat, recursively-planned path). */
    public boolean hasMultiStageRecipe(final StorageKey key) {
        return crafts.hasMultiStageRecipe(key);
    }

    /*
     * Manual LOCK / UNLOCK: player-issued holds on a network item type that make concurrent
     * Operations WAIT, the explicit handle on storage concurrency.
     */

    public long lockType(final StorageKey key,
                         final long demand,
                         @Nullable final Set<NodeUuid> sources) {
        return ManualLocking.lock(this, HandLocks.Request.unnamed(key, demand, sources), hostname()).held();
    }

    public long unlockType(final StorageKey key) {
        long released = 0L;
        for (final HandLocks.Released one : ManualLocking.unlockItem(this, key, hostname())) {
            released += one.lock().amount();
        }
        return released;
    }

    public Map<StorageKey, Long> lockedTypes() {
        return networkIndex.manualLockView();
    }

    /** The world's clock, which is what the statistics measure an hour and a day against. */
    long gameTime() {
        return level == null ? 0L : level.getGameTime();
    }

    /**
     * Takes an Operation on: the scheduler holds it, ticks it and writes it down when it settles. A craft comes in
     * here, and is counted among what a statement started as every other Operation is.
     */
    void takeOn(final INetworkOperation operation) {
        track(operation);
    }

    /** The virtual-thread runtime, made if this is the first thing that needs it. */
    OperationDispatch dispatch() {
        return ensureDispatch();
    }

    /**
     * Rebuilds the Operations that were in flight when the world was saved, once the boot has settled (the
     * storage index is analyzed and the Crafting Computers have surveyed their crafting networks). Stage
     * operations are restored first so a multi-stage pipeline can find the stage it was waiting on by id.
     */
    private void restorePendingOperations(final ServerLevel level) {
        if (pendingOperations == null || networkUuid() == null) {
            return;
        }
        if (++resumeCountdown < RESUME_DELAY_TICKS) {
            return;
        }
        final ListTag saved = pendingOperations;
        pendingOperations = null;
        final long savedAt = pendingSavedAt;
        pendingSavedAt = 0L;
        /*
         * Operations that sat unresumed past the expiry have lost whoever wanted them: they are restored just far
         * enough to hand back what they held (a craft's pool goes back to storage), then discarded and logged.
         */
        final long expiry = OperationBalance.orphanedOperationsExpiryTicks();
        final boolean expired = expiry > 0L && savedAt > 0L && level.getGameTime() - savedAt >= expiry;
        final int liveBefore = scheduler.liveCount();
        final HolderLookup.Provider registries = level.registryAccess();
        final Restored restored = new Restored(new HashMap<>(), new HashSet<>(), new ArrayList<>(), new ArrayList<>());
        /*
         * Each is taken on again in the name of whoever asked for it, since the save kept that with it, so what it
         * earns when it settles is still theirs.
         */
        for (int i = 0; i < saved.size(); i++) {
            final CompoundTag tag = saved.getCompound(i);
            Acting.as(MainframeScheduler.askerIn(tag), () -> restoreFrom(tag,
                    () -> restoreSaved(tag, level, registries, expired, restored)));
        }
        for (final CompoundTag tag : restored.craftsOnMachines()) {
            final List<NetworkProcessingOperation> steps =
                    new ArrayList<>();
            for (final UUID stepId : NetworkCraftOperation
                    .savedMachineSteps(tag)) {
                if (restored.byId().get(stepId)
                        instanceof NetworkProcessingOperation proc) {
                    steps.add(proc);
                }
            }
            Acting.as(MainframeScheduler.askerIn(tag), () -> restoreFrom(tag, () -> restored.enter(savedIdOf(tag),
                    NetworkCraftOperation.restore(tag, this, level, networkUuid(), registries, steps))));
        }
        for (final var pipeline : restored.pipelines()) {
            final UUID stageId = pipeline.pendingStageId();
            if (stageId != null && restored.completedStages().contains(stageId)) {
                pipeline.skipCompletedStage();
            } else {
                pipeline.adoptStage(stageId == null ? null : restored.byId().get(stageId));
            }
        }
        if (expired) {
            for (int i = liveBefore; i < scheduler.liveCount(); i++) {
                scheduler.liveAt(i).cancel(); // the next operations tick logs each one as DISCARDED
            }
        }
        setChanged();
    }

    /**
     * What restoring the saved Operations has found so far: each by the id it was saved under, the stages that had
     * already finished, the pipelines to reconnect to their stages, and the crafts that had machine steps in flight.
     * Those crafts re-plan only once every Operation is back, so the steps they were running can be found by id and
     * their output counted before the remaining demand is planned.
     */
    private record Restored(Map<UUID, INetworkOperation> byId, Set<UUID> completedStages,
                            List<NetworkMultiStageOperation> pipelines, List<CompoundTag> craftsOnMachines) {

        /*
         * Enters a craft taken on again under the id it was saved by, running or waiting to be planned again, so the
         * pipeline whose stage it is finds it: not found, the pipeline would start the same stage a second time.
         */
        void enter(final UUID savedId, final NetworkCraftOperation.Restored craft) {
            if (craft.operation() != null) {
                byId.put(savedId, craft.operation());
            } else if (craft.complete()) {
                completedStages.add(savedId);
            }
        }
    }

    private static UUID savedIdOf(final CompoundTag tag) {
        return tag.hasUUID(IPersistentOperation.ID_KEY) ? tag.getUUID(IPersistentOperation.ID_KEY)
                : UUID.randomUUID();
    }

    /* Runs {@code restoring} as the statement the saved Operation {@code tag} came from, so its log keeps it. */
    private static void restoreFrom(final CompoundTag tag, final Runnable restoring) {
        final String statement = MainframeScheduler.statementIn(tag);
        if (statement == null) {
            restoring.run();
            return;
        }
        OperationStatements.running(statement, () -> {
            restoring.run();
            return null;
        });
    }

    /** Restores one saved Operation into what {@code restored} gathers. */
    private void restoreSaved(final CompoundTag tag, final ServerLevel level, final HolderLookup.Provider registries,
                              final boolean expired, final Restored restored) {
        final UUID savedId = savedIdOf(tag);
        switch (tag.getString(IPersistentOperation.KIND_KEY)) {
            case NetworkProcessingOperation.KIND -> {
                final var op = NetworkProcessingOperation
                        .restore(tag, level, networkUuid(), craftingComputerPositions(), registries);
                if (op != null) {
                    track(op);
                    restored.byId().put(savedId, op);
                }
            }
            case NetworkCraftOperation.KIND -> {
                /*
                 * An expired craft is not re-planned after its machine steps: it hands its pool back now and is
                 * discarded with the rest, so it takes the plain restore path below.
                 */
                if (!expired && !NetworkCraftOperation.savedMachineSteps(tag).isEmpty()) {
                    restored.craftsOnMachines().add(tag);
                    return;
                }
                // submitNetworkCraft already registers the re-planned craft in activeOperations.
                restored.enter(savedId, NetworkCraftOperation.restore(tag, this, level, networkUuid(), registries));
            }
            case NetworkMultiStageOperation.KIND -> {
                final var op = NetworkMultiStageOperation.restore(tag, this, registries);
                if (op != null) {
                    track(op);
                    restored.pipelines().add(op);
                    restored.byId().put(savedId, op);
                }
            }
            // A training picks up where it was saved: its machine goes on from the work it had done.
            case TrainOperation.KIND -> {
                final var op = expired ? null : TrainOperation.restore(tag, level, networkUuid());
                if (op != null) {
                    track(op);
                    restored.byId().put(savedId, op);
                }
            }
            // An INFER goes on from what it had made, and a LOAD from what it had read.
            case InferOperation.KIND -> {
                final InferOperation op = expired ? null
                        : InferOperation.restore(tag, level, networkUuid(), registries);
                if (op != null) {
                    track(op);
                    restored.byId().put(savedId, op);
                }
            }
            case LoadOperation.KIND -> {
                final LoadOperation op = expired ? null : LoadOperation.restore(tag, level, networkUuid());
                if (op != null) {
                    track(op);
                    restored.byId().put(savedId, op);
                }
            }
            // A SCRUB goes on from where each server's disks had been read to.
            case ScrubRun.KIND -> {
                if (!expired) {
                    final ScrubRun op = ScrubRun.restore(tag, this, level);
                    track(op);
                    restored.byId().put(savedId, op);
                }
            }
            // So does the search for a wallet's key, on whichever quantum computer takes it next.
            case CrackOperation.KIND -> {
                final CrackOperation op = expired ? null : CrackOperation.restore(tag, level, networkUuid());
                if (op != null) {
                    track(op);
                    restored.byId().put(savedId, op);
                }
            }
            default -> { }
        }
    }

    /** Who asked for the Operation with that id, when it is in flight and somebody did. */
    public Optional<UUID> operationRequestedBy(final UUID operationId) {
        return scheduler.askedBy(operationId);
    }

    /**
     * Stops an in-flight Operation on request: it hands back what it held and is logged as DISCARDED on the
     * next tick. Returns false when no Operation with that id is in flight any more.
     */
    public boolean cancelOperation(final UUID id) {
        final var operation = findOperation(id);
        if (operation == null || operation.isDone()) {
            return false;
        }
        operation.cancel();
        setChanged();
        return true;
    }

    /**
     * Pauses an in-flight Operation, or lets it go on, on request ({@link INetworkOperation#pause}). Returns false when
     * no Operation with that id is in flight any more, or it is one that cannot be paused.
     */
    public boolean pauseOperation(final UUID id, final boolean pause) {
        final var operation = findOperation(id);
        if (operation == null || operation.isDone() || !operation.pause(pause)) {
            return false;
        }
        setChanged();
        return true;
    }

    /** Tells the network's event log that {@code gave} gave way to {@code to} in a deadlock (a WARN). */
    void logDeadlock(final INetworkOperation gave, final INetworkOperation to) {
        if (level instanceof ServerLevel serverLevel) {
            NetworkEvents.record(serverLevel, networkUuid(), EventLevel.WARN, nodeUuid(), hostname(),
                    DeadlockWatch.GAVE_WAY.with(ShortId.of(gave.operationId().toString()),
                            ShortId.of(to.operationId().toString())));
        }
    }

    /** The rolling statistics of this Mainframe's Operations, over the last game hour, day and 7 days. */
    public NetworkStatistics statistics() {
        return scheduler.statistics();
    }

    /** Runs {@code work} on the next operations tick, after the storage index has caught up with this one. */
    public void runNextTick(final Runnable work) {
        scheduler.runNextTick(work);
    }

    /** Takes on a craft restored while its machine steps ran, which stands in the list until it plans again. */
    public void trackResuming(final ResumingCraft craft) {
        track(craft);
    }

    /** Whether craft work of this network other than {@code besides} is moving now: it may free what that waits for. */
    public boolean craftingAtWork(final INetworkOperation besides) {
        return scheduler.craftingAtWork(besides);
    }

    /**
     * Plans again the craft {@code id}, restored after the world loaded, the way an order is planned: off the tick,
     * with what the federated networks give it, and under the same id; null when nothing makes it.
     */
    @Nullable
    public INetworkOperation resumeCraft(final UUID id, final StorageKey key, final long demand, final String label,
                                         final OperationPriority priority) {
        final INetworkOperation pending = crafts.planAgain(id, key, demand, label);
        if (pending != null) {
            pending.setPriority(priority);
        }
        return pending;
    }

    /** Takes an Operation on: the scheduler holds it, ticks it and writes it down when it settles. */
    private void track(final INetworkOperation operation) {
        scheduler.track(operation);
        /*
         * A search a planner has a quantum computer do is the planner's own, on the way to the craft somebody asked
         * for: taken for what their statement started, it was what @last named and what a WAIT waited for, and its
         * answer made a composed Operation read a craft that had failed as one that went through.
         */
        final boolean planners = operation instanceof OptimizeOperation;
        if (capturing != null && !planners) {
            capturing.add(operation.operationId());
        }
        // One of a bus or of the network's own upkeep is nobody's: only what somebody or some statement asked for.
        final String actor = IqlEngine.actorNow();
        if (!planners && (!actor.isEmpty() || OperationStatements.current() != null)) {
            lastStarted.started(actor, operation.operationId());
        }
        if (level instanceof ServerLevel serverLevel) {
            TracePoints.operationCreated(serverLevel, networkUuid(), operation);
        }
    }

    /**
     * The id of the last Operation {@code actor} started on this network, as {@link IqlEngine#actorNow} names who
     * asks, which is what {@code @last} names in their statements; null when they started none since it was loaded.
     */
    @Nullable
    public UUID lastStartedBy(final String actor) {
        return lastStarted.of(actor);
    }

    /**
     * Runs {@code work} and gives back what it answered, with the ids of the Operations this Mainframe took on while
     * it ran: what a studio needs to say which Operations a statement started, and to stop them.
     */
    public <T> Started<T> capturingStarted(final Supplier<T> work) {
        final List<UUID> outer = capturing;
        final List<UUID> started = new ArrayList<>();
        capturing = started;
        try {
            return new Started<>(work.get(), List.copyOf(started));
        } finally {
            capturing = outer;
            if (outer != null) {
                outer.addAll(started);
            }
        }
    }

    /** What some work answered, and the Operations it started. */
    public record Started<T>(T answer, List<UUID> operations) {
    }

    /** The operations in flight right now, for views that need the live objects rather than the log. */
    public List<INetworkOperation> liveOperations() {
        return scheduler.live();
    }

    /** The processing jobs running on the Crafting Interface with {@code id} now, oldest first. */
    public List<NetworkProcessingOperation> craftJobsOn(final UUID id) {
        final List<NetworkProcessingOperation> out = new ArrayList<>();
        for (final INetworkOperation operation : scheduler.live()) {
            if (operation instanceof NetworkProcessingOperation job && !job.isDone()
                    && id.equals(job.interfaceId())) {
                out.add(job);
            }
        }
        return out;
    }

    public List<OperationRecord> recentOperations() {
        return List.copyOf(operationLog);
    }

    /** Every Operation in flight, one an order: a craft's machine steps are in its record, not beside it. */
    public List<OperationRecord> activeOperationRecords() {
        return scheduler.liveRecords();
    }

    /** Every Operation in flight, a craft's machine steps among them, each share of one on its own machine. */
    public List<OperationRecord> inFlightRecords() {
        return scheduler.inFlightRecords();
    }

    /** The in-flight Operation with this id, or null when it has settled or never existed. */
    @Nullable
    public INetworkOperation findOperation(final UUID id) {
        return scheduler.find(id);
    }

    /**
     * Changes the scheduling level of an in-flight Operation; the next tick re-grants the queue slots with the
     * new level. Returns false when no Operation with that id is in flight any more.
     */
    public boolean setOperationPriority(final UUID id, final OperationPriority priority) {
        return scheduler.setPriority(id, priority);
    }

    public boolean hasActiveOperations() {
        return scheduler.hasActive();
    }

    /*
     * The network it lays down is a thing apart from the machine, which can change hands: the Subframe that took a
     * fallen orchestrator's network over has it, and that one, back, takes another and stays the machine it was.
     */
    @Override
    public Map<Integer, IIdentified> identified() {
        final Map<Integer, IIdentified> out = super.identified();
        out.put(NETWORK_PLACE, new IIdentified() {

            @Override
            public List<Identity> identities() {
                return nativeNetworkUuid == null ? List.of()
                        : List.of(new Identity(MachineIdentities.NETWORK, nativeNetworkUuid.value()));
            }

            /*
             * A Mainframe copied with its base lays down a network of its own: with the other's id the two bases,
             * joined by no cable, read as one network, and breaking either took the name, the addresses and the
             * domains of both.
             */
            @Override
            public void becomeItsOwn() {
                if (level instanceof ServerLevel server) {
                    networking.leave(server);
                }
                nativeNetworkUuid = NetworkUuid.random();
                setChanged();
            }
        });
        return out;
    }

    /* The cables copied with it carry the other's network too, which it lets go of once it is up. */
    @Override
    protected void becomeItsOwn() {
        if (level instanceof ServerLevel server) {
            networking.leave(server);
        }
        networking.copied();
        super.becomeItsOwn();
    }

    /** {@code network}, which it runs and nobody else holds any more, is the one it lays down from now on. */
    void takeAsItsOwn(final ServerLevel server, final NetworkUuid network) {
        nativeNetworkUuid = network;
        IdentityLedger.get(server.getServer()).hold(new Identity(MachineIdentities.NETWORK, network.value()),
                new IdentityLedger.Holder(GlobalPos.of(server.dimension(), worldPosition.immutable()),
                        NETWORK_PLACE));
        identitiesChanged();
        setChanged();
    }

    /** {@code network} is another Mainframe's from now on: it lays down one of its own when it runs one again. */
    void giveUp(final NetworkUuid network) {
        if (network.equals(nativeNetworkUuid)) {
            nativeNetworkUuid = NetworkUuid.random();
            identitiesChanged();
            setChanged();
        }
    }

    public NetworkUuid nativeNetworkUuid() {
        if (nativeNetworkUuid == null) {
            nativeNetworkUuid = NetworkUuid.random();
            // Written down as held here at once: switched off a moment later, its network is still known to be its own.
            identitiesChanged();
            setChanged();
        }
        return nativeNetworkUuid;
    }

    public boolean hasNetworkConflict() {
        return networking.conflicted();
    }

    public boolean failoverEnabled() {
        return networking.failoverEnabled();
    }

    /** Whether this Mainframe is up as the owner of a network: its engine orchestrating, not on standby in failover. */
    public boolean ownsANetwork() {
        return isRunning() && !failoverEnabled() && engineRole() == EngineRole.ORCHESTRATOR;
    }

    /** The Mainframes standing by in failover on this one's network, running, the farthest west first. */
    public List<MainframeBlockEntity> standbys() {
        return getLevel() instanceof ServerLevel level ? networking.standbys(level) : List.of();
    }

    /**
     * This owner and {@code standby}, one of its {@link #standbys()}, change places at once: the standby owns the
     * network from its next tick, this one stands by for it (computers/docs/design/databases.md).
     */
    public void switchWith(final MainframeBlockEntity standby) {
        networking.switchWith(standby.networking);
    }

    public FailoverRole failoverRole() {
        return networking.failoverRole();
    }

    /**
     * Switches this Mainframe between owning a network and standing by for whoever owns it.
     *
     * <p>Becoming a standby gives up the network it had: a machine that is about to back somebody else's
     * cannot go on holding one of its own, or the two would be a conflict the moment they were wired up. The
     * network it only lends to, as a Subframe, is its orchestrator's and stays. A Subframe made to lend has no such
     * switch: it takes over by itself.
     */
    public void toggleFailover() {
        if (madeToLend()) {
            return;
        }
        networking.toggleFailover();
        if (networking.failoverEnabled() && level instanceof ServerLevel serverLevel) {
            networking.giveUpOwnedNetwork(serverLevel);
        }
    }

    /** Whether the network is its own to run, rather than one it lends to as a Subframe or stands by for. */
    public boolean runsItsNetwork() {
        return !networking.standingBy();
    }

    /** The part this Mainframe's network engine plays: the network's orchestrator, or a Subframe lending to it. */
    public EngineRole engineRole() {
        return networking.role();
    }

    /**
     * Gives this Mainframe's network engine the part it is to play; false when it plays it already. A Subframe lets go
     * of what it ran as an orchestrator; an orchestrator on a network that already has one is a network conflict. One
     * made to lend keeps the part it has: nobody gives it another by hand.
     */
    public boolean setEngineRole(final EngineRole role) {
        return !madeToLend() && networking.setRole(role);
    }

    /** Which network it owns and how, for the other Mainframes along its cables. */
    MainframeNetworking networking() {
        return networking;
    }

    /** Who takes this orchestrator's network over should it fall, or null for nobody or off a world. */
    @Nullable
    public MainframeBlockEntity successor() {
        return level instanceof ServerLevel serverLevel ? networking.successor(serverLevel) : null;
    }

    /** The Mainframe orchestrating this one's network: itself when it does, the one it lends to, or null for none. */
    @Nullable
    public MainframeBlockEntity orchestrator() {
        if (!(level instanceof ServerLevel serverLevel) || networkUuid() == null) {
            return null;
        }
        final NetworkSystem system = NetworkSystem.get(serverLevel);
        if (system.mainframeOf(networkUuid()).isEmpty()) {
            return null;
        }
        return system.mainframePositionOf(networkUuid())
                .map(pos -> Loaded.blockEntity(serverLevel, BlockPos.of(pos)) instanceof MainframeBlockEntity found
                        ? found : null)
                .orElse(null);
    }

    // IComputerTerminalHost: read-only monitoring for the Monitor terminal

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
        return linkState();
    }

    /** Whether this Mainframe is on a network, on none, or on one somebody else is claiming too. */
    private int linkState() {
        if (networking.conflicted()) {
            return NET_STATE_CONFLICT;
        }
        return networkUuid() != null ? NET_STATE_LINKED : NET_STATE_NONE;
    }

    @Override
    public long orchestrationCapacity() {
        return pooledCapacity();
    }

    @Override
    public int computerQueues() {
        return pooledQueues();
    }

    /**
     * The orchestration capacity the scheduler runs at: this Mainframe's own plus the share every active
     * Subframe on the network that takes its work lends it. Read from the network registry each tick, so a
     * Subframe powering on or off, or changing its engine, changes the rate at once.
     */
    public long pooledCapacity() {
        long total = capacity();
        for (final SubframeNode subframe : networkSubframes()) {
            if (takesWork(subframe)) {
                total += subframe.contributedCapacity();
            }
        }
        return total;
    }

    /** The parallel queues the scheduler grants: this Mainframe's (CPU + GPUs) plus the GPUs of the Subframes. */
    public int pooledQueues() {
        int total = parallelQueues();
        for (final SubframeNode subframe : networkSubframes()) {
            if (takesWork(subframe)) {
                total += subframe.contributedQueues();
            }
        }
        return total;
    }

    /**
     * Whether a Subframe of the network takes this Mainframe's work: it must run the engine this Mainframe chose,
     * and one that runs another takes none until the two are the same again. One that names no engine of its own
     * works with whatever runs here.
     */
    public boolean takesWork(final SubframeNode subframe) {
        final ResourceLocation engine = activeEngine();
        return subframe.runsWith(engine == null ? "" : engine.toString());
    }

    /** The Subframes registered on this Mainframe's network, whatever they run. */
    public List<SubframeNode> networkSubframes() {
        if (networkUuid() != null && level instanceof ServerLevel serverLevel) {
            return NetworkSystem.get(serverLevel).subframesOf(networkUuid());
        }
        return List.of();
    }

    public Map<StorageKey, Long> localSnapshot() {
        return localStore().view();
    }

    @Override
    public int pendingOperations() {
        return pendingOps();
    }

    /** Whether Operations saved with the world are still waiting for the boot to settle before they resume. */
    public boolean resumesOperations() {
        return pendingOperations != null;
    }

    @Override
    public int runningOperations() {
        return runningOps();
    }

    @Override
    public int completedOperations() {
        return (int) Math.min(Integer.MAX_VALUE, completedOps());
    }

    @Override
    public int networkPcCount() {
        if (networkUuid() != null && level instanceof ServerLevel serverLevel) {
            return NetworkSystem.get(serverLevel).personalComputersOf(networkUuid()).size();
        }
        return 0;
    }

    @Override
    public int networkSubframeCount() {
        if (networkUuid() != null && level instanceof ServerLevel serverLevel) {
            return NetworkSystem.get(serverLevel).subframesOf(networkUuid()).size();
        }
        return 0;
    }

    @Override
    public boolean isMainframeHost() {
        return true;
    }

    @Override
    public int indexedTypes() {
        return networkIndex.catalogSize();
    }

    @Override
    public int indexedServers() {
        return networkIndex.indexedServerCount();
    }

    @Override
    public int activeLocks() {
        return networkIndex.activeLockCount();
    }

    @Override
    public int indexHealthState() {
        return networkIndex.health().state().id();
    }

    @Override
    public int indexHealthTypeCount() {
        return networkIndex.health().affectedTypes().size();
    }

    @Override
    public long networkStorageUsed() {
        return networkIndex.usedWeight()
                / StorageKey.MB_EQ_PER_ITEM;
    }

    @Override
    public long networkStorageTotal() {
        if (networkUuid() == null || !(level instanceof ServerLevel serverLevel)) {
            return 0L;
        }
        // Counted in items as the racks registered them: what a megabyte holds differs by era, an item does not.
        return NetworkSystem.get(serverLevel).totalStorageItemsOf(networkUuid());
    }

    public static final int NET_STATE_NONE = 0;
    public static final int NET_STATE_LINKED = 1;
    public static final int NET_STATE_CONFLICT = 2;

    /* The Mainframe's own values on its assembly menu, beside the ones every cabinet shows. */
    private final DerivedInt assemblyParallelQueues = fields().derived("AssemblyParallelQueues",
            this::parallelQueues).toMenu();
    private final DerivedInt assemblyRamBuffer = fields().derived("AssemblyRamBuffer",
            () -> (int) Math.min(Integer.MAX_VALUE, ramBuffer())).toMenu();
    private final DerivedInt assemblyNetworkState = fields().derived("AssemblyNetworkState",
            this::linkState).toMenu();
    private final DerivedInt assemblyPendingOps = fields().derived("AssemblyPendingOps", this::pendingOps).toMenu();
    private final DerivedInt assemblyRunningOps = fields().derived("AssemblyRunningOps", this::runningOps).toMenu();
    private final DerivedInt assemblyCompletedOps = fields().derived("AssemblyCompletedOps",
            () -> (int) Math.min(Integer.MAX_VALUE, completedOps())).toMenu();
    private final DerivedInt assemblyFailoverEnabled = fields().derived("AssemblyFailoverEnabled",
            () -> networking.failoverEnabled()).toMenu();
    private final DerivedInt assemblyFailoverRole = fields().derived("AssemblyFailoverRole",
            () -> networking.failoverRole().id()).toMenu();
    /* The speed of each of its own queues, the processor's first, for the screen to show. */
    private final DerivedInt[] assemblyQueueSpeeds = queueSpeedFields();

    public int assemblyParallelQueues() {
        return assemblyParallelQueues.getAsInt();
    }

    public long assemblyRamBuffer() {
        return assemblyRamBuffer.getAsInt();
    }

    /** The speed of one of its own queues as the screen reads it: 0 is the processor's, then a card's each. */
    public int assemblyQueueSpeed(final int queue) {
        return queue >= 0 && queue < assemblyQueueSpeeds.length ? assemblyQueueSpeeds[queue].getAsInt() : 0;
    }

    /* One field for the processor's queue and one for each graphics card a Mainframe can seat. */
    private DerivedInt[] queueSpeedFields() {
        final DerivedInt[] out = new DerivedInt[1 + GPU_SLOTS];
        for (int i = 0; i < out.length; i++) {
            final int queue = i;
            out[i] = fields().derived("AssemblyQueueSpeed" + i, () -> queueSpeed(queue)).toMenu();
        }
        return out;
    }

    public int assemblyNetworkState() {
        return assemblyNetworkState.getAsInt();
    }

    public int assemblyPendingOps() {
        return assemblyPendingOps.getAsInt();
    }

    public int assemblyRunningOps() {
        return assemblyRunningOps.getAsInt();
    }

    public long assemblyCompletedOps() {
        return assemblyCompletedOps.getAsInt();
    }

    public boolean assemblyFailoverEnabled() {
        return assemblyFailoverEnabled.isSet();
    }

    public FailoverRole assemblyFailoverRole() {
        return FailoverRole.byId(assemblyFailoverRole.getAsInt());
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        /*
         * Covers both destruction and chunk-unload: stop the virtual-thread executor
         * and drop the registry snapshot, so neither leaks for a mainframe that is gone.
         * This override is authoritative; the base setRemoved's passive onBroken/unregisterNode
         * path is a no-op for the Mainframe (its node hooks are no-ops), so there is no double teardown.
         * A chunk unload keeps the resumable Operations (they are in the saved NBT); a break discards them.
         */
        closeDispatch(!broken);
        if (level instanceof ServerLevel serverLevel) {
            InTransit.of(serverLevel.getServer()).carriesNoMore(this);
            networking.unregisterFrom(NetworkSystem.get(serverLevel));
        }
    }

    /** What its Operations have in hand and do not save themselves, by the network each lot goes back to. */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> inHand() {
        final Map<NetworkUuid, Map<StorageKey, Long>> all = new HashMap<>();
        for (final INetworkOperation operation : scheduler.live()) {
            if (!resumes(operation)) {
                operation.inHand().forEach((network, items) -> items.forEach((key, amount) ->
                        all.computeIfAbsent(network, any -> new HashMap<>()).merge(key, amount, Long::sum)));
            }
        }
        return all;
    }

    /** The world closes: what its Operations carry is handed over, and the ones saved with it are left as they are. */
    @Override
    public void settle(final InTransit to) {
        for (final INetworkOperation operation : scheduler.live()) {
            if (resumes(operation) || operation.isDone()) {
                continue;
            }
            to.owe(operation.handOver());
            if (!operation.silent()) {
                recordOperation(scheduler.discarded(operation));
            }
        }
    }

    /* Whether that Operation is saved with this Mainframe and goes on after a reload. */
    private static boolean resumes(final INetworkOperation operation) {
        return operation instanceof IPersistentOperation persistent && !operation.isDone()
                && !persistent.isEphemeral();
    }

    /*
     * Hardware (under the "Inventory" key), ManualOn, AutoStart, NodeUuid, LinkedMonitors and
     * Console are parts of every computer; only the Mainframe-only state is restored here.
     */
    private void loadMainframe(final CompoundTag tag, final HolderLookup.Provider registries) {
        networking.load(tag);
        // Kept until the catalog has been read, since a hold can only be taken against what is there.
        heldOnLoad = null;
        if (tag.contains("ManualLocks")) {
            // A world saved before the holds of an Operation were told apart kept them, with nobody left to let go.
            final List<HandLocks.HandLock> held =
                    lasting(HandLocks.load(tag.getList("ManualLocks", Tag.TAG_COMPOUND), registries));
            if (!held.isEmpty()) {
                heldOnLoad = held;
            }
        }
        if (tag.contains("NetworkUuid")) {
            nativeNetworkUuid = NetworkUuid.fromString(tag.getString("NetworkUuid"));
        }
        scheduler.completedTotal(tag.getLong("CompletedTotal"));
        NetworkStatisticsNbt.load(scheduler.statistics(), tag.getCompound("NetworkStatistics"));
        operationLog.clear();
        final ListTag ops = tag.getList("OperationLog", Tag.TAG_COMPOUND);
        for (int i = 0; i < ops.size() && i < OPERATION_LOG_MAX; i++) {
            operationLog.addLast(OperationRecord
                    .fromNbt(ops.getCompound(i), registries));
        }
        if (tag.contains("ActiveOperations", Tag.TAG_LIST)) {
            pendingOperations = tag.getList("ActiveOperations", Tag.TAG_COMPOUND).copy();
            pendingSavedAt = tag.getLong("ActiveOperationsSavedAt");
            resumeCountdown = 0;
        }
        services.load(tag);
    }

    private void saveMainframe(final CompoundTag tag, final HolderLookup.Provider registries) {
        networking.save(tag);
        if (nativeNetworkUuid != null) {
            tag.putString("NetworkUuid", nativeNetworkUuid.asString());
        }
        /*
         * Save the full lifetime total (persisted base plus the live dispatcher's tally);
         * the live dispatcher itself is transient, so the snapshot reloads as the new base.
         */
        tag.putLong("CompletedTotal", completedOps());
        tag.put("NetworkStatistics", NetworkStatisticsNbt.save(scheduler.statistics()));
        if (!operationLog.isEmpty()) {
            final ListTag ops = new ListTag();
            for (final OperationRecord rec : operationLog) {
                ops.add(rec.toNbt(registries));
            }
            tag.put("OperationLog", ops);
        }
        // Operations in flight resume after a reload: save their state (plus any not yet resumed).
        final ListTag inFlight = new ListTag();
        for (final var operation : scheduler.live()) {
            if (resumes(operation) && operation instanceof IPersistentOperation persistent) {
                /*
                 * A craft's machine steps are saved with what they hold apart, and go on after a reload; the craft
                 * is saved with their ids and plans the rest once they settle (a restored one waiting for them is
                 * saved as that craft again).
                 */
                final CompoundTag state = persistent.saveState(registries);
                scheduler.stampAsker(operation, state);
                inFlight.add(state);
            }
        }
        if (pendingOperations != null) {
            inFlight.addAll(pendingOperations);
        }
        if (!inFlight.isEmpty()) {
            tag.put("ActiveOperations", inFlight);
            /*
             * When the saved Operations resume, the time they spent unresumed decides whether they are still
             * wanted: a list that never got to resume since it was loaded keeps its original stamp.
             */
            tag.putLong("ActiveOperationsSavedAt", pendingOperations != null && pendingSavedAt > 0L
                    ? pendingSavedAt : level != null ? level.getGameTime() : 0L);
        }
        /*
         * What a player put a hold on. The reservation itself points at where the things were, and a reload
         * reads the network afresh, so what is kept is what was held and of what; it is taken again once the
         * catalog is back.
         */
        // Those still waiting to be taken again, when the Mainframe is saved off or before its catalog is read.
        final List<HandLocks.HandLock> held =
                lasting(heldOnLoad != null ? heldOnLoad : networkIndex.handLocks().all());
        if (!held.isEmpty()) {
            tag.put("ManualLocks", HandLocks.save(held, registries));
        }
        services.save(tag);
    }

    /*
     * The holds that outlast this run of the Mainframe: those a player or a job took. One an Operation took for itself
     * goes with the Operation, which is not kept: saved, nothing would ever let its items go.
     */
    private static List<HandLocks.HandLock> lasting(final List<HandLocks.HandLock> holds) {
        final List<HandLocks.HandLock> out = new ArrayList<>(holds);
        out.removeIf(hold -> IqlService.heldByAnOperation(hold.name()));
        return out;
    }

    // IQL Engine (the saved-object service installed on the Mainframe)

    /**
     * The services of a network are the ones a player starts and stops by hand, so this machine answers for its
     * own: one that is installed but stopped is not running, and holds nothing while it is not.
     */
    @Override
    public boolean serviceRunning(final ProgramSpec service) {
        final IMainframeService own = service(service.id());
        return own != null ? own.active() : super.serviceRunning(service);
    }

    /** The engines are what a Mainframe comes with, there with no package of them written down. */
    @Override
    public boolean cameWith(final ProgramSpec program) {
        return services.installedEngines().containsKey(program.id());
    }

    /** The service that program installs on a Mainframe, or {@code null} when it is not one. */
    @Nullable
    public IMainframeService service(final ResourceLocation programId) {
        return services.service(programId);
    }

    public IqlCatalog iqlCatalog() {
        return services.catalog();
    }

    /**
     * Leaves what a procedure, a trigger or a job has still to run after a WAIT, to go on when its time comes; false
     * when too many wait already.
     */
    public boolean waitBody(final IqlWait.Paused paused) {
        return services.wait(paused);
    }

    /** How many procedures, triggers and jobs wait on this Mainframe to go on. */
    public int waitingBodies() {
        return services.waitingCount();
    }

    /** Whether the rest of a body run for {@code actor} is left at a WAIT. */
    public boolean waitsFor(final String actor) {
        return services.waitsFor(actor);
    }

    /**
     * The network's door: everything that asks the network to do work comes in through it, and never to the submit
     * methods here, which are the Operations core that the door's engine hands its plans to.
     */
    public NetworkOperationsService networkOperations() {
        return networkOperations;
    }

    /** The engines installed on this Mainframe, by the package that installs each, with each one's version. */
    public Map<ResourceLocation, String> installedEngines() {
        return services.installedEngines();
    }

    /** The engine chosen to plan the network's work, started or not; {@code null} when the network has none. */
    @Nullable
    public ResourceLocation activeEngine() {
        return services.activeEngine();
    }

    /** Whether the chosen engine is started. */
    public boolean engineRunning() {
        return services.engineRunning();
    }

    /** The engine planning the network's work now, or {@code null}: none chosen, it is stopped, or this is off. */
    @Nullable
    public INetworkEngine runningEngine() {
        return services.runningEngine();
    }

    /** Installs an engine in the version of this Mainframe's age; false when that cannot be or it is there. */
    public boolean installEngine(final ResourceLocation program) {
        return services.installEngine(program);
    }

    /** Takes an engine off; taking the active one leaves the network without. */
    public boolean uninstallEngine(final ResourceLocation program) {
        return services.uninstallEngine(program);
    }

    /** Makes an installed engine the one that plans the network's work, started. */
    public boolean activateEngine(final ResourceLocation program) {
        return services.activateEngine(program);
    }

    /** Starts or stops the chosen engine; false when there is none or nothing changes. */
    public boolean setEngineRunning(final boolean running) {
        return services.setEngineRunning(running);
    }

    /**
     * Begins replacing the network's engine with an installed one; false when that cannot be. The network has no
     * engine until the new one is up, which takes longer the more kinds of item the network holds.
     */
    public boolean replaceEngine(final ResourceLocation target) {
        if (level == null) {
            return false;
        }
        return services.replaceEngine(target, level.getGameTime(), liveOperations().size(), indexedTypes());
    }

    /** The replacement of the engine under way, or {@code null} when there is none. */
    @Nullable
    public EngineReplacement engineReplacement() {
        return services.replacement();
    }

    /** How long the running engine has been up, in ticks; none when no engine runs. */
    public long engineUpTicks() {
        return level == null ? 0L : services.engineUpTicks(level.getGameTime());
    }

    /** Counts one request the network's engine planned today. */
    public void notePlanned() {
        if (level != null) {
            services.notePlanned(GameCalendar.day(level.getDayTime()));
        }
    }

    /** How many requests the network's engine planned today, in game days. */
    public int plansToday() {
        return level == null ? 0 : services.plansToday(GameCalendar.day(level.getDayTime()));
    }

    public boolean isAutomationEngineInstalled() {
        return services.automationEngineInstalled();
    }

    /** Active when installed and the Mainframe is powered; enables the job agent like the IQL Engine does. */
    public boolean isAutomationEngineActive() {
        return services.automationEngineActive();
    }

    /** Installs the Automation Engine on the Mainframe; returns false if it was already installed. */
    public boolean installAutomationEngine() {
        return services.installAutomationEngine();
    }

    /** Removes the Automation Engine service; returns false if it was not installed. */
    public boolean uninstallAutomationEngine() {
        return services.uninstallAutomationEngine();
    }

    @Override
    protected void onSystemErased() {
        super.onSystemErased();
        // The services were software on the formatted disk: a wiped Mainframe serves nothing any more.
        services.eraseInstalls();
    }

    public void markIqlCatalogChanged() {
        setChanged();
    }

    /**
     * What the engine installed by {@code program} keeps on this Mainframe of its own (its statistics, its settings,
     * what it planned), as a tag it reads and writes; saved with the Mainframe. Tell {@link #markEngineDataChanged}
     * after a write.
     */
    public CompoundTag engineData(final ResourceLocation program) {
        return services.engineData(program);
    }

    /** Saves what an engine wrote into its {@link #engineData}. */
    public void markEngineDataChanged() {
        setChanged();
    }

    public boolean isJobPaused(final String jobName) {
        return services.jobPaused(jobName);
    }

    /** Deletes a job along with its pause and trigger state; false when no such job was saved. */
    public boolean deleteJob(final String jobName) {
        return services.deleteJob(jobName);
    }

    /** Pauses a job (a resumable "End"): the agent stops firing it until it is restarted. */
    public void pauseJob(final String jobName) {
        services.pauseJob(jobName);
    }

    /** Restarts a job: resumes it if paused and re-arms its trigger so it reschedules from now. */
    public void restartJob(final String jobName) {
        services.restartJob(jobName);
    }

    /**
     * Tells the jobs that the team owning the network reached {@code step} along {@code axis}, by the ids the progress
     * saves them by: the ones waiting on it fire at the job agent's next look.
     */
    public void stepReached(final String axis, final String step) {
        services.stepReached(axis, step);
    }

    /*
     * Lets go of one record of the full log: the oldest a bus ran on its own, so a craft or a move a player asked for
     * stays in view however busy the buses are; with none of those, the oldest of all.
     */
    private void dropOldestRecord() {
        final Iterator<OperationRecord> oldestFirst = operationLog.descendingIterator();
        while (oldestFirst.hasNext()) {
            if (MoveLabels.fromBus(oldestFirst.next().by())) {
                oldestFirst.remove();
                return;
            }
        }
        operationLog.removeLast();
    }
}
