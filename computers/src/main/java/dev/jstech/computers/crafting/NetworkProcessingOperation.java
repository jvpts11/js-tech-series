/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.part.CraftingInterfacePart;
import dev.jstech.computers.block.part.CraftingRouterPart;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.crafting.InterfaceNames;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.storage.ExternalDataPort;
import dev.jstech.computers.storage.IDataPort;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.WatchedDataPort;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.persistence.SavedValue;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.Sizes;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * One job of a {@link ProcessingPattern}: the Mainframe's dispatcher gives it a Crafting Interface that holds the
 * pattern, and the job feeds that interface's machine one lot of inputs at a time from the network (or the craft it is
 * a step of), against the machine or through the routers of the interface's own cable, then waits while the machine
 * works. What comes out is credited to it by the Receiving Buses tied to the interface, never more than it fed for;
 * it counts the REAL yield (a probabilistic output's chance only guided the plan). It completes when it has the amount
 * asked for; if nothing moves on its interface for the pattern's timeout it settles partial, or failed when nothing
 * came out at all. What it is still owed when it settles stays with the interface for a while, so a late output goes
 * where this job's outputs go and never to the next job.
 */
@TextHolder
public final class NetworkProcessingOperation implements IPersistentOperation {

    /* The ingredients' synthetic share, which the machine's products carry (computers/docs/design/ai.md). */
    private SyntheticFlow.CraftShare synthetic = new SyntheticFlow.CraftShare();
    private final ServerLevel level;
    private final NetworkUuid network;
    private final ProcessingPattern pattern;
    private final long requested;
    private final List<BlockPos> candidateComputers;
    private final UUID operationId;
    private final String requesterLabel;
    @Nullable
    private final StorageKey resultKey;
    /*
     * A machine step run inside a craft (given a pool ICraftIo) is "nested": it is one stage of the parent craft, so
     * it is not logged as an operation of its own; the parent's log entry carries it as a sub-operation.
     */
    private final boolean nested;
    /*
     * Where inputs are drawn from and outputs returned to: the network by default; a craft's isolated pool for a
     * machine step run inside a recursive craft, so concurrent steps pipeline without racing on network stock.
     */
    private ICraftIo io;
    /*
     * Whether {@code io} is a pool this step keeps for itself, restored without its craft: a pipeline's step makes into
     * the pipeline's own pool, which the pipeline saves, and saved here as well it would come back twice.
     */
    private boolean ownPool;
    /* The interface the dispatcher gave this job, kept over a reload so the job goes on where it was. */
    @Nullable
    private UUID interfaceId;
    /*
     * Where that interface was when the job was given it, kept over a reload with its id: a crafting line copied with
     * its data carries the ids of the first, and only the place tells whose machine holds what this job fed.
     */
    @Nullable
    private CraftingFloor.Site home;
    /* Where that interface is and the network it is on, as the dispatcher read them this tick. */
    @Nullable
    private CraftingFloor floor;
    @Nullable
    private CraftingFloor.Site site;
    @Nullable
    private BlockPos executor;
    private long seq;
    private long produced;
    private long lotsFed;
    /** Per pattern input: how much has reached the machine so far, against {@code lotsFed} lots' worth. */
    private long[] delivered;
    /** Per pattern output: how much has been credited back. */
    private long[] credited;
    private boolean done;
    private boolean waiting = true;
    private boolean blocked;
    private boolean placed;
    private int idleTicks;
    /* How long nothing came back from the machine it fed while its interface was paused, switched off or gone. */
    private int restTicks;
    private int settleTicks;
    private int feedCooldown;
    /* The work its Crafting Computers have done for it and it has not used yet, in the units of CraftingWork. */
    private double work;
    /* What one item of its recipe weighs as work, worked out when first asked for; none yet at 0. */
    private long weight;
    /* The lots its machine is to be fed in all, as reckoned at the last feed. */
    private long lotsWanted;
    /* The computers that work for it beside the one that drives its machine: its craft's, on a supercomputer. */
    private Supplier<List<CraftingComputerBlockEntity>> helpers = List::of;
    /* Paused with the order it is a step of: it feeds its machine nothing new, and never times out. */
    private boolean paused;
    private byte status = OperationRecord.STATUS_FAILED;
    private OperationFailure cause = OperationFailure.NONE;
    private OperationPriority priority = OperationPriority.DEFAULT;
    @Nullable
    private Runnable onSettle;
    /* Whether what this step still owes its machine may yet be made by an earlier step of its craft; see awaits(). */
    private BooleanSupplier stillComing = () -> false;
    /* The tick its machine was last fed, which tells the steps sharing its craft's pool that it is at work. */
    private long fedAt = Long.MIN_VALUE;
    /* Where its result goes rather than {@code io}, for a federated network's order, and the io that sends it there. */
    @Nullable
    private IDataSink resultTo;
    @Nullable
    private ICraftIo handingOn;

    public static final String KIND = "processing";

    /** The machine stopped taking what it was being fed, so the run was given up on where it stood. */
    private static final TextKey MACHINE_STOPPED = TextKey.of("jsc.operation.failure.machine_stopped",
            "the machine making the %s stopped taking anything");
    /** The machine stopped for a fault of its own, which its lamp shows: no energy, a blown fuse, overheating. */
    private static final TextKey MACHINE_FAULT = TextKey.of("jsc.operation.failure.machine_fault",
            "the machine making the %s stopped: %s");
    /** The machine takes energy and holds none: any mod's machine that shows its energy, such as Mekanism's. */
    private static final TextKey MACHINE_NO_POWER = TextKey.of("jsc.operation.failure.machine_no_power",
            "the machine making the %s has no power");
    /** The machine had room for an input that never came: the network or the craft had no more of it. */
    private static final TextKey MACHINE_STARVED = TextKey.of("jsc.operation.failure.machine_starved",
            "the machine making the %s got no more %s");
    /** No Crafting Interface on the network holds the recipe, so there was no machine to run it on. */
    private static final TextKey NO_INTERFACE = TextKey.of("jsc.operation.failure.no_interface",
            "no Crafting Interface holds the recipe for the %s");
    /** The Crafting Interfaces that hold the recipe feed no machine: none stands against one, nor reaches one. */
    private static final TextKey FEEDS_NO_MACHINE = TextKey.of("jsc.operation.failure.feeds_no_machine",
            "the Crafting Interface holding the recipe for the %s feeds no machine");
    private static final int FEED_INTERVAL = 4;
    /** How long a machine that has run dry of a gas or a fluid sits still before it is given another lot of it. */
    private static final int STARVED_TICKS = 2 * FEED_INTERVAL;
    /** The most lots that go in on one feed, as far as the machine takes them. */
    private static final int MOST_LOTS = 64;
    /** How many lots' work it saves up at most ahead of feeding them, so it leaves the rest to other jobs. */
    private static final int LOTS_AHEAD = 4;
    /** The longest a job that lent its machine a tool waits, done, for the machine to stop and give the tool back. */
    private static final int SETTLE_TICKS = 40;

    public NetworkProcessingOperation(final ServerLevel level, final NetworkUuid network,
                                      final ProcessingPattern pattern, final long requested,
                                      final List<BlockPos> candidateComputers, final UUID operationId,
                                      final String requesterLabel) {
        this(level, network, pattern, requested, candidateComputers, operationId, requesterLabel, null);
    }

    public NetworkProcessingOperation(final ServerLevel level, final NetworkUuid network,
                                      final ProcessingPattern pattern, final long requested,
                                      final List<BlockPos> candidateComputers, final UUID operationId,
                                      final String requesterLabel, @Nullable final ICraftIo io) {
        this(level, network, pattern, requested, candidateComputers, operationId, requesterLabel, io, null);
    }

    /**
     * A job asked for {@code requested} of its pattern's output {@code counted}, one it may give only by chance; of
     * its primary output where that is null, or names none of the pattern's outputs.
     */
    public NetworkProcessingOperation(final ServerLevel level, final NetworkUuid network,
                                      final ProcessingPattern pattern, final long requested,
                                      final List<BlockPos> candidateComputers, final UUID operationId,
                                      final String requesterLabel, @Nullable final ICraftIo io,
                                      @Nullable final StorageKey counted) {
        this.level = level;
        this.network = network;
        this.pattern = pattern;
        this.requested = requested;
        this.candidateComputers = List.copyOf(candidateComputers);
        this.operationId = operationId;
        this.requesterLabel = requesterLabel;
        this.io = io != null ? io : ICraftIo.network(level, network);
        this.nested = io != null;
        final ProcessingPattern.ProcessingOutput primary = pattern.primaryOutput();
        this.resultKey = counted != null && outputOf(pattern, counted) != null ? counted
                : primary == null ? null : primary.key();
        this.delivered = new long[pattern.inputs().size()];
        this.credited = new long[pattern.outputs().size()];
        if (this.resultKey == null || pattern.inputs().isEmpty() || requested <= 0) {
            finish(); // malformed pattern: settle immediately as FAILED
        }
    }

    @Override
    public void tick(final long throughputBudget) {
        // What goes out to the machine are its ingredients and what comes back its products, with their share.
        SyntheticFlow.crafting(synthetic, () -> {
            tickProcessing();
            return null;
        });
    }

    private void tickProcessing() {
        if (done) {
            return;
        }
        if (produced >= requested) {
            // Its machine still says it works for a tick or two after the step it was credited ends: a job that lent
            // it a tool waits for it to stop, so the tool can be taken back.
            if (settleTicks < SETTLE_TICKS && lentATool() && machineWorking()) {
                settleTicks++;
                return;
            }
            status = OperationRecord.STATUS_COMPLETED;
            finish();
            return;
        }
        if (paused) {
            // What its machine already holds is still made and credited; nothing new goes in, and nothing times out.
            idleTicks = 0;
            return;
        }
        final CraftingInterfacePart part = site == null ? null : site.part(level, CraftingInterfacePart.class);
        if (part == null || floor == null || blocked) {
            /*
             * No interface for it now: every one that holds the recipe is busy, paused or full, and it waits without
             * a timeout; when none holds the recipe at all, it times out like a machine that never answers.
             */
            waiting = true;
            if (blocked && fedAny() && (part == null || floor == null || !machineWorking())) {
                restTicks++;
            }
            if (!placed && part == null && ++idleTicks > pattern.timeoutTicks()) {
                cause = OperationFailure.of(NO_INTERFACE, resultName());
                status = produced > 0 ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_FAILED;
                finish();
            }
            return;
        }
        waiting = false;
        final long now = level.getGameTime();
        boolean progressed = false;
        final boolean worked = earnWork(now);
        /*
         * Feed when the cooldown elapses, as many lots as the machine takes and the request needs: lots still inside
         * the machine are expected to yield their share, so nothing beyond what the request needs leaves the network.
         * A lot whose chance-based output fell short is simply fed again, once the machine is through with those it
         * holds. A lot is only ever committed whole: what the
         * machine could not take at once stays owed and is topped up as it consumes. What leaves the network for the
         * machine is bounded by the work its Crafting Computer has done for it.
         */
        if (--feedCooldown <= 0) {
            feedCooldown = FEED_INTERVAL;
            final IDataPort[] ports = inputPorts(part, now);
            if (ports != null) {
                final long earned = (long) (work * StorageKey.MB_EQ_PER_ITEM / weight());
                long budgetLeft = earned;
                // Worked out once a feed: counted again after each lot, a chance would always be worth one more.
                final long mostLots = lotsToFeed(ports);
                lotsWanted = mostLots;
                for (int lot = 0; lot < MOST_LOTS && budgetLeft > 0L; lot++) {
                    if (fullyDelivered()) {
                        if (lotsFed >= mostLots) {
                            final long owed = deliverOwed(ports, budgetLeft);
                            budgetLeft -= owed;
                            progressed |= owed > 0L;
                            break;
                        }
                        lotsFed++;
                    }
                    final long movedWeight = deliverOwed(ports, budgetLeft);
                    if (movedWeight <= 0) {
                        break; // the machine is full, the network is drained, or the budget is spent
                    }
                    budgetLeft -= movedWeight;
                    progressed = true;
                    if (!fullyDelivered()) {
                        break; // the machine could not take the whole lot yet; finish it before the next one
                    }
                }
                work = Math.max(0.0, work - (earned - budgetLeft) * (double) weight() / StorageKey.MB_EQ_PER_ITEM);
            }
        }
        /*
         * The machine is shared by every job on the interface: while any of them is fed or credited the machine is
         * moving, and a job queued behind another's inputs is not timed out for waiting its turn. A machine that says
         * it is working is moving too, however long one step of its recipe takes. Nor is a step of a craft that has
         * not fed its machine everything yet while an earlier step is still making the rest, or one still saving up
         * the work of its Crafting Computer for the next item it hands the machine.
         */
        if (progressed) {
            fedAt = now;
            final BlockPos machine = floor.machineFed(site);
            if (machine != null) {
                MachineTimes.fed(level.getServer(), machine, now);
            }
        }
        if (progressed || worked && work < weight() || part.workedAt() >= now - 1 || machineWorking()
                || !fullyDelivered() && stillComing.getAsBoolean()) {
            idleTicks = 0;
        } else if (++idleTicks > pattern.timeoutTicks()) {
            status = produced > 0 ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_FAILED;
            cause = stopCause(part, now);
            finish();
        }
    }

    /** The recipe this job runs. */
    public ProcessingPattern pattern() {
        return pattern;
    }

    /** The interface the dispatcher gave this job, or null while it has none. */
    @Nullable
    public UUID interfaceId() {
        return interfaceId;
    }

    /** Where that interface is, as read this tick, or null. */
    @Nullable
    public CraftingFloor.Site site() {
        return site;
    }

    /** Where the interface it was given stood when it was given it, or null before it was given any. */
    @Nullable
    public CraftingFloor.Site home() {
        return home;
    }

    /**
     * The machine it is fed through its interface, as every window names it (a formed machine by its own name), or
     * empty while it has no interface: what a craft says when this, one of its steps, falls short.
     */
    public String machineName() {
        final CraftingInterfacePart part = site == null ? null : site.part(level, CraftingInterfacePart.class);
        return part == null || floor == null ? "" : InterfaceNames.of(level, floor).title(part, site).english();
    }

    /** Whether it was given up on because its machine had no power: what a craft says of the step it fed. */
    public boolean stoppedUnpowered() {
        return MACHINE_NO_POWER.key().equals(cause.key());
    }

    /** The order this job was first fed in, against the other jobs and what settled ones are still owed. */
    public long seq() {
        return seq;
    }

    /**
     * The dispatcher gives the job the interface at {@code at} on {@code where}, driven by the Crafting Computer at
     * {@code by}; a job is numbered in the order it was first given one, which is the order it is credited in.
     */
    public void place(final CraftingFloor where, final CraftingFloor.Site at, final UUID id,
                      @Nullable final BlockPos by, final long order) {
        if (interfaceId == null || seq == 0L) {
            seq = order;
        } else if (!interfaceId.equals(id)) {
            startOver();
        }
        floor = where;
        site = at;
        home = at;
        interfaceId = id;
        executor = by;
        restTicks = 0;
        blocked = false;
        placed = true;
        if (cause.key().equals(FEEDS_NO_MACHINE.key())) {
            cause = OperationFailure.NONE;
        }
    }

    /**
     * The dispatcher found no interface this job may use now. {@code anyHolds} is whether some interface holds its
     * recipe (busy, paused or full), in which case it waits without a timeout; {@code feedsNothing}, whether the only
     * ones that hold it feed no machine, which the job says while it waits, as it would wait for good otherwise.
     */
    public void unplace(final boolean anyHolds, final boolean feedsNothing) {
        site = null;
        floor = null;
        executor = null;
        placed = anyHolds;
        blocked = anyHolds;
        if (feedsNothing) {
            cause = OperationFailure.of(FEEDS_NO_MACHINE, resultName());
        } else if (cause.key().equals(FEEDS_NO_MACHINE.key())) {
            cause = OperationFailure.NONE;
        }
    }

    /**
     * The dispatcher leaves the job with the interface it was fed through, at {@code at} on {@code where}, which feeds
     * it nothing more for now: it was paused, its computer is off or its recipe was taken out. What the machine makes
     * of what it holds is still credited to the job. Both are null while the interface is out of sight.
     */
    public void rest(@Nullable final CraftingFloor where, @Nullable final CraftingFloor.Site at) {
        unplace(true, false);
        floor = where;
        site = at;
    }

    /**
     * Whether the machine it was fed to still has some of it to give back, so that another interface must not take
     * the job up: until everything it was fed for came back, or the machine stood still, its interface resting, for
     * as long as the recipe lets one.
     */
    public boolean awaitsItsMachine() {
        if (done || interfaceId == null || restTicks > pattern.timeoutTicks()) {
            return false;
        }
        for (int i = 0; i < credited.length; i++) {
            if (cap(i) > credited[i]) {
                return true;
            }
        }
        return false;
    }

    /** The Crafting Computer driving this job's interface, whose card sets its feed rate; null without one. */
    @Nullable
    public BlockPos executorComputer() {
        return executor;
    }

    /** How much of output {@code index} this job may be credited: what it fed for. */
    public long cap(final int index) {
        return lotsFed * pattern.outputs().get(index).amount();
    }

    /** How much of output {@code index} has come back to it. */
    public long credited(final int index) {
        return credited[index];
    }

    /** {@code amount} of output {@code index} came back to this job and went to {@link #io()}. */
    public void credit(final int index, final long amount) {
        credited[index] += amount;
        restTicks = 0;
        final ProcessingPattern.ProcessingOutput output = pattern.outputs().get(index);
        if (output.key().equals(resultKey)) {
            produced += amount;
        }
        final BlockPos machine = floor == null || site == null ? null : floor.machineFed(site);
        if (machine != null && output.equals(pattern.primaryOutput())) {
            MachineTimes.back(level.getServer(), network, pattern, machine,
                    amount / (double) Math.max(1L, output.amount()), level.getGameTime());
            if (credited[index] >= cap(index)) {
                MachineTimes.idle(level.getServer(), machine);
            }
        }
    }

    /** Where this job's inputs come from and its outputs go: the network, or the craft it is a step of. */
    public ICraftIo io() {
        return resultTo == null ? io : handingOn;
    }

    @Override
    public boolean deliverResultTo(final IDataSink to) {
        if (done || resultKey == null) {
            return false;
        }
        this.resultTo = to;
        final ICraftIo stored = io;
        // Its result goes where it was made for; what that cannot take, and all else it makes, goes where it did.
        this.handingOn = new ICraftIo() {
            @Override
            public long select(final StorageKey key, final long amount, final IDataSink into) {
                return stored.select(key, amount, into);
            }

            @Override
            public long insert(final StorageKey key, final long amount) {
                final long handed = key.equals(resultKey) ? to.insert(key, amount, false) : 0L;
                return handed + (amount > handed ? stored.insert(key, amount - handed) : 0L);
            }
        };
        return true;
    }

    /** Whether it has fed its machine anything. */
    public boolean fedAny() {
        return lotsFed > 0;
    }

    /** How many lots it has fed its machine. */
    public long lotsFed() {
        return lotsFed;
    }

    /** Whether the recipe consumes {@code key}: an input seen at the machine's output is not an output. */
    public boolean consumes(final StorageKey key) {
        for (final ProcessingPattern.ProcessingInput in : pattern.inputs()) {
            if (in.key().equals(key)) {
                return true;
            }
        }
        return false;
    }

    /** Puts this step under the craft or pipeline it is part of again, after a reload. */
    public void adoptIo(final ICraftIo parent) {
        if (io instanceof HeldIo held) {
            held.flush();
        }
        io = Objects.requireNonNull(parent, "parent");
        ownPool = false;
    }

    public NetworkProcessingOperation onSettle(final Runnable callback) {
        this.onSettle = callback;
        if (done && callback != null) {
            callback.run();
        }
        return this;
    }

    /**
     * Tells this step of a craft when what it still owes its machine may yet come: while {@code coming} says so, an
     * earlier step is still making it, and the machine standing with nothing to be fed is waiting for that, not
     * stopped, so the step is not timed out for it. A craft's last step starts with its first inputs and can wait for
     * the rest far longer than its machine is allowed to stand still.
     */
    public void awaits(final BooleanSupplier coming) {
        this.stillComing = Objects.requireNonNull(coming, "coming");
    }

    /**
     * Has the computers {@code helpers} gives, read every tick, work for it beside the one that drives its machine:
     * those a supercomputer put at the craft it is a step of.
     */
    void helpedBy(final Supplier<List<CraftingComputerBlockEntity>> helpers) {
        this.helpers = Objects.requireNonNull(helpers, "helpers");
    }

    /** Whether it has items still to hand its machine that no computer has done the work of yet. */
    boolean wantsWork() {
        return !done && !paused && !waiting && work < workAhead();
    }

    /**
     * Whether its machine is at work on it now, by what it does rather than by what it waits for: working a step of
     * the recipe, or fed within the last couple of feeds. Two steps each waiting on the other are not at work.
     */
    public boolean atWork() {
        if (done || waiting || floor == null || site == null) {
            return false;
        }
        return fedAt >= level.getGameTime() - 2L * FEED_INTERVAL || machineWorking();
    }

    public long produced() {
        return produced;
    }

    /** What the job asked for, of the recipe's primary output. */
    public long requested() {
        return requested;
    }

    @Override
    public boolean isEphemeral() {
        return false;
    }

    /**
     * Whether this is a craft's internal machine stage (fed from the craft's pool), not a standalone operation. Nested
     * steps are not written to the operations log on their own; the parent craft records them as its sub-operations.
     */
    public boolean isNested() {
        return nested;
    }

    @Override
    public boolean pause(final boolean pause) {
        if (done) {
            return false;
        }
        this.paused = pause;
        return true;
    }

    @Override
    public boolean paused() {
        return paused && !done;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.PROCESSING;
    }

    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, operationId);
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        ProcessingPattern.CODEC.encodeStart(ops, pattern).result().ifPresent(t -> tag.put("Pattern", t));
        if (resultKey != null) {
            StorageKey.CODEC.encodeStart(ops, resultKey).result().ifPresent(t -> tag.put("Counted", t));
        }
        tag.putLong("Requested", requested);
        tag.putLong("Produced", produced);
        tag.putLong("LotsFed", lotsFed);
        tag.putLongArray("Delivered", delivered);
        tag.putLongArray("Credited", credited);
        tag.putInt("IdleTicks", idleTicks);
        tag.putString("Label", requesterLabel);
        tag.putByte(NetworkCraftOperation.PRIORITY_KEY, (byte) priority.id());
        tag.putLong("Seq", seq);
        tag.putBoolean("Nested", nested);
        tag.putBoolean("Paused", paused);
        if (interfaceId != null) {
            tag.putUUID("Interface", interfaceId);
        }
        if (home != null) {
            tag.putLong("InterfacePos", home.cable().asLong());
            tag.putInt("InterfaceFace", home.face().get3DDataValue());
        }
        // What a step already restored once holds apart: it was taken out of its machine and is nowhere else.
        if (ownPool && io instanceof HeldIo held) {
            tag.put("Held", held.save(registries));
        }
        NetworkCraftOperation.saveShare(tag, synthetic);
        return tag;
    }

    /**
     * Rebuilds a processing operation saved by {@link #saveState}. It goes back to the interface it had, so what it
     * fed that machine is credited to it as it comes out; the yield counted so far carries over. A step that was part
     * of a craft keeps what it makes apart, in a pool of its own, until the craft takes it again or it settles.
     * Returns null when the saved pattern cannot be read.
     */
    @Nullable
    public static NetworkProcessingOperation restore(final CompoundTag tag, final ServerLevel level,
                                                     final NetworkUuid network, final List<BlockPos> candidateComputers,
                                                     final HolderLookup.Provider registries) {
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        final ProcessingPattern pattern = tag.contains("Pattern")
                ? SavedValue.readOr(ProcessingPattern.CODEC.parse(ops, tag.get("Pattern")),
                        JsComputers.LOGGER, "the recipe a saved machine run was working through", null)
                : null;
        final ListTag held = tag.getList("Held", Tag.TAG_COMPOUND);
        if (pattern == null) {
            // The run cannot go on, but what it held is still the network's.
            final BlockPos at = candidateComputers.isEmpty() ? null : candidateComputers.getFirst();
            SyntheticFlow.crafting(NetworkCraftOperation.savedShare(tag), () -> {
                HeldIo.handBack(level, network, held, registries, at);
                return null;
            });
            return null;
        }
        // What it counted, the output by chance a craft ran it for; its primary one when the save names none.
        final StorageKey counted = tag.contains("Counted")
                ? StorageKey.CODEC.parse(ops, tag.get("Counted")).result().orElse(null) : null;
        final NetworkProcessingOperation op = new NetworkProcessingOperation(level, network, pattern,
                tag.getLong("Requested"), candidateComputers,
                tag.hasUUID(ID_KEY) ? tag.getUUID(ID_KEY) : UUID.randomUUID(), tag.getString("Label"),
                tag.getBoolean("Nested") ? new HeldIo(level, network) : null, counted);
        op.produced = tag.getLong("Produced");
        op.lotsFed = tag.getLong("LotsFed");
        final long[] savedDelivered = tag.getLongArray("Delivered");
        if (savedDelivered.length == op.delivered.length) {
            op.delivered = savedDelivered;
        }
        final long[] savedCredited = tag.getLongArray("Credited");
        if (savedCredited.length == op.credited.length) {
            op.credited = savedCredited;
        }
        op.idleTicks = tag.getInt("IdleTicks");
        op.priority = NetworkCraftOperation.savedPriority(tag);
        op.seq = tag.getLong("Seq");
        op.paused = tag.getBoolean("Paused");
        op.interfaceId = tag.hasUUID("Interface") ? tag.getUUID("Interface") : null;
        op.home = tag.contains("InterfacePos") ? new CraftingFloor.Site(BlockPos.of(tag.getLong("InterfacePos")),
                Direction.from3DDataValue(tag.getInt("InterfaceFace"))) : null;
        op.synthetic = NetworkCraftOperation.savedShare(tag);
        if (op.io instanceof HeldIo pool) {
            op.ownPool = true;
            pool.load(held, registries);
            if (op.done) {
                pool.flush();
            }
        }
        return op;
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = Objects.requireNonNull(priority, "priority");
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public boolean isWaiting() {
        return waiting && !done;
    }

    @Override
    public void abandon() {
        finish();
    }

    /**
     * The machine running it went dark suddenly: what a step of a craft held between its stages is lost with it. What
     * is in the machine in the world stays there, as an abandoned step leaves it.
     */
    @Override
    public Map<StorageKey, Long> lose() {
        if (done) {
            return Map.of();
        }
        final Map<StorageKey, Long> carried = io instanceof HeldIo held ? held.drop() : Map.of();
        abandon();
        return carried;
    }

    @Override
    public void cancel() {
        if (done) {
            return;
        }
        // A run that already made everything it was asked for keeps its COMPLETED; anything short is DISCARDED.
        if (status != OperationRecord.STATUS_COMPLETED) {
            status = OperationRecord.STATUS_DISCARDED;
        }
        finish();
    }

    @Override
    public String askedBy() {
        return requesterLabel;
    }

    @Override
    public OperationRecord toRecord() {
        return buildRecord(status);
    }

    @Override
    public OperationRecord liveRecord() {
        final byte live = done ? status
                : waiting ? OperationRecord.STATUS_WAITING : OperationRecord.STATUS_PROCESSING;
        return buildRecord(live).withHold(paused() ? OperationRecord.HOLD_PAUSED : OperationRecord.HOLD_NONE);
    }

    /*
     * Whether the machine this job feeds is working a recipe now, by its own status: the machine the interface faces,
     * or the one a formed structure's port belongs to. A machine of another mod says nothing, and only what moves
     * counts for it.
     */
    private boolean machineWorking() {
        return CraftingDispatch.machineAt(level, floor.reach(site).machine())
                .map(machine -> machine.status() == MachineStatus.WORKING).orElse(false);
    }

    /*
     * Why the machine stood still so long it was given up on: a fault its lamp shows; else no power, which any mod's
     * machine shows by its energy; else an input it had room for that never came; else an input still owed that the
     * network has none of, whatever room the machine shows for it (a Mekanism machine offers no room for a gas on a
     * side it does not take it from, so a chamber left without its oxygen read as one that took nothing); else it took
     * nothing at all.
     */
    private OperationFailure stopCause(final CraftingInterfacePart part, final long now) {
        final Optional<MachineStatus> fault = machineFault();
        if (fault.isPresent()) {
            return OperationFailure.of(MACHINE_FAULT, resultName(), fault.get().text().english());
        }
        // Before the inputs: a machine with no power has room for every one of them and takes none.
        if (machineUnpowered()) {
            return OperationFailure.of(MACHINE_NO_POWER, resultName());
        }
        final IDataPort[] ports = inputPorts(part, now);
        final List<ProcessingPattern.ProcessingInput> inputs = pattern.inputs();
        for (int i = 0; ports != null && i < inputs.size(); i++) {
            final ProcessingPattern.ProcessingInput in = inputs.get(i);
            if (!in.kept() && delivered[i] < owedLots(in) * in.amount() && ports[i].insert(in.key(), 1L, true) > 0) {
                return OperationFailure.of(MACHINE_STARVED, resultName(), in.key().displayName().getString());
            }
        }
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        for (int i = 0; mainframe != null && i < inputs.size(); i++) {
            final ProcessingPattern.ProcessingInput in = inputs.get(i);
            if (!in.kept() && delivered[i] < owedLots(in) * in.amount()
                    && mainframe.networkIndex().available(in.key()) <= 0L) {
                return OperationFailure.of(MACHINE_STARVED, resultName(), in.key().displayName().getString());
            }
        }
        return OperationFailure.of(MACHINE_STOPPED, resultName());
    }

    /* The lots an input is owed for, as it is fed: an item lot by lot, a liquid or gas for every lot the job needs. */
    private long owedLots(final ProcessingPattern.ProcessingInput in) {
        return in.key().isItem() ? lotsFed : Math.max(lotsFed, lotsNeeded());
    }

    /*
     * Whether the machine this job feeds takes energy and holds none, read through the energy capability any mod's
     * machine offers: from the side the interface faces it on, else from no side in particular.
     */
    private boolean machineUnpowered() {
        if (floor == null || site == null) {
            return false;
        }
        final BlockPos at = floor.reach(site).machine();
        if (at == null || !Loaded.at(level, at)) {
            return false;
        }
        IEnergyStorage energy = level.getCapability(Capabilities.EnergyStorage.BLOCK, at, site.face().getOpposite());
        if (energy == null) {
            energy = level.getCapability(Capabilities.EnergyStorage.BLOCK, at, null);
        }
        return energy != null && energy.getMaxEnergyStored() > 0 && energy.getEnergyStored() <= 0;
    }

    /* The fault the machine this job feeds shows on its lamp (no energy, a blown fuse), if any. */
    private Optional<MachineStatus> machineFault() {
        if (floor == null || site == null) {
            return Optional.empty();
        }
        return CraftingDispatch.machineAt(level, floor.reach(site).machine()).map(MachineBlockEntity::status)
                .filter(found -> found.lamp() == MachineStatus.Lamp.FAULT);
    }

    /* Whether its recipe lends its machine a tool, a kept input the machine never uses up. */
    private boolean lentATool() {
        if (floor == null || site == null || !(CraftingDispatch.machineAt(level, floor.reach(site).machine())
                .orElse(null) instanceof ProcessingMachineBlockEntity machine)) {
            return false;
        }
        for (final ProcessingPattern.ProcessingInput in : pattern.inputs()) {
            if (in.kept() && in.key().isItem() && machine.usesAsTool(in.key().prototype())) {
                return true;
            }
        }
        return false;
    }

    /*
     * Takes back out of its machine what a job that ends leaves there. Its tools first, a mask or a mould the machine
     * never uses up: the job lent them, so one machine serves every recipe, the next job bringing its own. And a job
     * that gave up ({@code leftovers}) takes back what it fed and no recipe used, so the next job finds the machine as
     * it would have found it, and an exact recipe is never stuck behind a lot left half fed. Not while the machine
     * works a step, whose inputs are that step's; not while another job runs on the same interface, which on a machine
     * of the series is a job of the same recipe, needing the same tools; and an input that lasts many runs and is used
     * up, a dopant dust, stays for the runs it still has.
     */
    private void takeBack(final boolean leftovers) {
        if (floor == null || site == null || interfaceId == null || machineWorking()
                || !(CraftingDispatch.machineAt(level, floor.reach(site).machine()).orElse(null)
                        instanceof ProcessingMachineBlockEntity machine)) {
            return;
        }
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        // A copied interface goes by the same id: a job known to be at another place is not on this one.
        if (mainframe != null && mainframe.craftJobsOn(interfaceId).stream().anyMatch(other -> other != this
                && (other.site() == null || other.site().equals(site)))) {
            return;
        }
        final List<ProcessingPattern.ProcessingInput> inputs = pattern.inputs();
        for (int i = 0; i < inputs.size(); i++) {
            final ProcessingPattern.ProcessingInput in = inputs.get(i);
            if (in.kept()) {
                // A tool may have come with an earlier job of the same recipe: whichever job ends last takes it.
                if (in.key().isItem() && machine.usesAsTool(in.key().prototype())) {
                    MachineLeftovers.takeBack(machine, in.key(), in.amount(), io);
                }
            } else if (leftovers && delivered[i] > 0) {
                delivered[i] -= MachineLeftovers.takeBack(machine, in.key(), delivered[i], io);
            }
        }
    }

    /*
     * The ports each input goes in through: the machine's face the interface sits against, or the face of the router
     * that carries it. Null when an input has no way in now (a router was taken off), and nothing is fed this tick.
     */
    @Nullable
    private IDataPort[] inputPorts(final CraftingInterfacePart part, final long now) {
        final CraftingFloor.Reach reach = floor.reach(site);
        if (reach.machine() == null) {
            return null;
        }
        final IDataPort[] ports = new IDataPort[pattern.inputs().size()];
        if (reach.mode() == CraftingFloor.Mode.DIRECT) {
            final IDataPort face = new WatchedDataPort(
                    ExternalDataPort.at(level, reach.machine(), site.face().getOpposite()), () -> part.worked(now));
            Arrays.fill(ports, face);
            return ports;
        }
        final CraftingInterfacePart.HeldPattern held = part.holding(pattern);
        if (held == null) {
            return null;
        }
        for (int i = 0; i < ports.length; i++) {
            final InterfaceRoutes.Route route = InterfaceRoutes.routeFor(level, held, pattern.inputs().get(i).key(),
                    reach);
            if (route.router() == null) {
                return null;
            }
            final CraftingFloor.Site router = route.router();
            final CraftingRouterPart routerPart = router.part(level, CraftingRouterPart.class);
            ports[i] = new WatchedDataPort(ExternalDataPort.at(level, router.faced(), router.face().getOpposite()),
                    () -> {
                        part.worked(now);
                        if (routerPart != null) {
                            routerPart.worked(now);
                        }
                    });
        }
        return ports;
    }

    /**
     * Whether every input of the lots committed so far has reached the machine in full. An input kept in the machine
     * is not counted lot by lot: it is topped up apart, and a lot never waits for it.
     */
    private boolean fullyDelivered() {
        final List<ProcessingPattern.ProcessingInput> inputs = pattern.inputs();
        for (int i = 0; i < inputs.size(); i++) {
            if (!inputs.get(i).kept() && delivered[i] < lotsFed * inputs.get(i).amount()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Moves what the machine is owed into it, within {@code budgetWeight} (mB-equivalent) for this tick, and returns
     * the weight moved. Items are owed lot by lot. Fluids and chemicals are continuous: the machine is kept topped up
     * with as much as the whole request still needs, so a tank never starves a machine that could run faster than one
     * lot every few ticks, since the pattern's amount only sets the ratio.
     *
     * <p>That amount is what a lot is expected to use, not a ceiling: a machine burns a gas or a fluid at a rate that
     * only averages it, so the whole request's worth can run out before the last lot is done. A machine that has run
     * dry of one and made no progress for a couple of feed cycles while the request is still short gets another lot's
     * worth of it, so it never stalls on its last lot.
     *
     * <p>An input kept in the machine, one that lasts several runs, is owed whatever the machine holds less than its
     * amount, whatever was fed before: the machine is read, not counted, so a dust put in by hand or used by another
     * job is seen as it is.
     */
    private long deliverOwed(final IDataPort[] ports, final long budgetWeight) {
        final List<ProcessingPattern.ProcessingInput> inputs = pattern.inputs();
        long movedWeight = 0L;
        for (int i = 0; i < inputs.size() && movedWeight < budgetWeight; i++) {
            final ProcessingPattern.ProcessingInput in = inputs.get(i);
            long owed = in.kept() ? in.amount() - ports[i].count(in.key()) : owedLots(in) * in.amount() - delivered[i];
            if (owed <= 0 && !in.kept() && !in.key().isItem() && produced < requested
                    && idleTicks >= STARVED_TICKS && ports[i].count(in.key()) <= 0) {
                owed = in.amount();
            }
            if (owed <= 0) {
                continue;
            }
            final long unitWeight = Math.max(1L, in.key().weight(1));
            final long affordable = Math.min(owed, (budgetWeight - movedWeight) / unitWeight);
            if (affordable <= 0) {
                break;
            }
            final long sent = io.select(in.key(), affordable, ports[i]);
            delivered[i] += sent;
            movedWeight += sent * unitWeight;
        }
        return movedWeight;
    }

    /*
     * Has the Crafting Computer that drives its machine, and the others at its craft on a supercomputer, work for it
     * this tick while it has items still to hand its machine: whether any did. The work it does not use is kept, as
     * much as it can hand over between two feeds.
     */
    private boolean earnWork(final long now) {
        final double ahead = workAhead();
        if (work >= ahead) {
            return false;
        }
        double earned = 0.0;
        boolean driven = false;
        for (final CraftingComputerBlockEntity helper : helpers.get()) {
            driven |= helper.getBlockPos().equals(executor);
            earned += workOf(helper, now);
        }
        if (!driven && executor != null
                && Loaded.blockEntity(level, executor) instanceof CraftingComputerBlockEntity driver) {
            earned += workOf(driver, now);
        }
        work = Math.min(work + earned, Math.max(ahead, earned * FEED_INTERVAL));
        return earned > 0.0;
    }

    /* What {@code computer} does for it this tick: working for a machine heats it and draws, as a bench's work does. */
    private double workOf(final CraftingComputerBlockEntity computer, final long now) {
        final double earned = computer.workFor(operationId, now);
        if (earned > 0.0) {
            computer.reportLoad(1.0);
        }
        return earned;
    }

    /* The work of the next lots it is to hand its machine, a few at most; none once it has handed them all. */
    private double workAhead() {
        long lots = Math.max(lotsNeeded(), lotsWanted) - lotsFed + (fullyDelivered() ? 0L : 1L);
        if (lots <= 0L && idleTicks >= STARVED_TICKS) {
            // Everything is handed over and the machine stands still: it may want its tool, or more of a gas or fluid.
            lots = 1L;
        }
        return Math.max(0L, Math.min(lots, LOTS_AHEAD)) * (double) CraftingWork.itemsPerRun(pattern) * weight();
    }

    /* What one item of its recipe weighs as work. */
    private long weight() {
        if (weight == 0L) {
            weight = CraftingWork.weightOf(pattern);
        }
        return weight;
    }

    /**
     * How many lots the request justifies. A guaranteed primary output needs exactly {@code ceil(requested / amount)}
     * lots, no more, so nothing is wasted. A probabilistic primary output cannot be counted ahead of time, so while the
     * request is still short, one more lot than has been fed is always allowed (a lot that rolled low is simply
     * replaced) and the request-complete check in {@link #tick} stops the job the moment real production catches up.
     */
    private long lotsNeeded() {
        // The output the job counts: its primary one, or the one by chance a craft runs it for.
        final ProcessingPattern.ProcessingOutput counted = outputOf(pattern, resultKey);
        final long perLot = Math.max(1L, counted.amount());
        if (!counted.probabilistic()) {
            return Sizes.ceilDiv(requested, perLot);
        }
        return produced >= requested ? lotsFed : lotsFed + 1;
    }

    /*
     * How many lots may have been fed by the end of this feed. Of an output that comes by chance, as many as the
     * request still needs were every one of them to give it, beside those the machine is through with: the lots
     * standing in it untouched may give it yet, so a request of one item never fills the machine.
     */
    private long lotsToFeed(final IDataPort[] ports) {
        final ProcessingPattern.ProcessingOutput counted = outputOf(pattern, resultKey);
        if (!counted.probabilistic()) {
            return lotsNeeded();
        }
        final long wanted = Sizes.ceilDiv(Math.max(0L, requested - produced), Math.max(1L, counted.amount()));
        return lotsFed + Math.max(0L, wanted - lotsStanding(ports));
    }

    /* How many whole lots stand in the machine waiting to be worked, as far as it shows its inputs. */
    private long lotsStanding(final IDataPort[] ports) {
        final List<ProcessingPattern.ProcessingInput> inputs = pattern.inputs();
        long standing = Long.MAX_VALUE;
        for (int i = 0; i < inputs.size(); i++) {
            final ProcessingPattern.ProcessingInput in = inputs.get(i);
            if (!in.kept()) {
                standing = Math.min(standing, ports[i].count(in.key()) / Math.max(1L, in.amount()));
            }
        }
        return standing == Long.MAX_VALUE ? 0L : standing;
    }

    /*
     * How many of the lots it fed really went into the machine and stayed there: what was taken back out of it, or
     * never reached it, makes nothing.
     */
    private long lotsKept() {
        final List<ProcessingPattern.ProcessingInput> inputs = pattern.inputs();
        long kept = lotsFed;
        for (int i = 0; i < inputs.size(); i++) {
            if (!inputs.get(i).kept()) {
                kept = Math.min(kept, delivered[i] / Math.max(1L, inputs.get(i).amount()));
            }
        }
        return kept;
    }

    /*
     * Another interface takes the job up: the lots its first machine never answered are fed again there, and only
     * those that gave something count as fed.
     */
    private void startOver() {
        long answered = 0L;
        for (int i = 0; i < credited.length; i++) {
            answered = Math.max(answered, Sizes.ceilDiv(credited[i], Math.max(1L, pattern.outputs().get(i).amount())));
        }
        lotsFed = Math.min(lotsFed, answered);
        for (int i = 0; i < delivered.length; i++) {
            delivered[i] = Math.min(delivered[i], lotsFed * pattern.inputs().get(i).amount());
        }
    }

    /* The output of {@code pattern} that gives {@code key}, the first; null for none. */
    @Nullable
    private static ProcessingPattern.ProcessingOutput outputOf(final ProcessingPattern pattern,
                                                              @Nullable final StorageKey key) {
        for (final ProcessingPattern.ProcessingOutput out : pattern.outputs()) {
            if (out.key().equals(key)) {
                return out;
            }
        }
        return null;
    }

    private String resultName() {
        return resultKey == null ? "" : resultKey.displayName().getString();
    }

    /*
     * Settles the job: the interface writes down how it ended and keeps what it is still owed, and a step restored
     * from a save hands what it held to the network.
     */
    private void finish() {
        if (done) {
            return;
        }
        done = true;
        waiting = false;
        if (fedAny()) {
            takeBack(status != OperationRecord.STATUS_COMPLETED);
        }
        final CraftingInterfacePart part = site == null ? null : site.part(level, CraftingInterfacePart.class);
        if (part != null) {
            final byte kind = switch (status) {
                case OperationRecord.STATUS_COMPLETED -> CraftingLog.COMPLETED;
                case OperationRecord.STATUS_PARTIAL -> CraftingLog.PARTIAL;
                default -> CraftingLog.FAILED;
            };
            if (status != OperationRecord.STATUS_DISCARDED || produced > 0) {
                part.log().add(new CraftingLog.Entry(level.getGameTime(), resultKey == null ? "" : resultKey.id(),
                        produced, requested, kind, ""), level.getDayTime());
            }
            final int window = Math.min(pattern.timeoutTicks(), CraftingInterfacePart.QUIET_TICKS);
            // Only of the lots that stayed in the machine: the next job's products must not pay for the others.
            final long lotsKept = lotsKept();
            for (int i = 0; i < credited.length; i++) {
                final long remaining = lotsKept * pattern.outputs().get(i).amount() - credited[i];
                if (remaining > 0) {
                    part.owed().add(new CraftingInterfacePart.Owed(pattern.outputs().get(i).key(), remaining, window,
                            seq, pattern.identity(), io instanceof HeldIo ? null : io));
                }
            }
        }
        if (io instanceof HeldIo held) {
            held.flush();
        }
        if (onSettle != null) {
            onSettle.run();
        }
    }

    private OperationRecord buildRecord(final byte recordStatus) {
        final StorageKey key = resultKey != null ? resultKey
                : (pattern.inputs().isEmpty() ? null : pattern.inputs().get(0).key());
        return new OperationRecord(operationId, OperationRecord.TYPE_CRAFT, key, requested, produced,
                recordStatus, priority, List.of(), List.of()).withCause(cause);
    }
}
