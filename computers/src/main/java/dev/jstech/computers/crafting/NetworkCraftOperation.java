/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.HeldItems;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.NetworkSelectOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.index.Allocation;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.core.jstechseries.operation.OperationBalance;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.persistence.SavedValue;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

/**
 * A multi-tick CRAFT: executes a {@link CraftPlanner.Plan} on a Crafting Computer.
 */
@TextHolder
public final class NetworkCraftOperation implements IPersistentOperation {

    public static final String KIND = "craft";

    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, operationId);
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        StorageKey.CODEC.encodeStart(ops, resultKey).result().ifPresent(t -> tag.put("Result", t));
        tag.putLong("Requested", requested);
        tag.putString("Label", requesterLabel);
        tag.putByte(PRIORITY_KEY, (byte) priority.id());
        tag.putBoolean(PAUSED_KEY, paused);
        if (embeddedPattern != null) {
            CraftingPattern.CODEC.encodeStart(ops, embeddedPattern).result().ifPresent(t -> tag.put("Embedded", t));
        }
        /*
         * Every machine step still running keeps going on its own after a reload; the re-planned craft waits for
         * them all so their output is in stock when the plan is made, instead of being made a second time.
         */
        final ListTag machineSteps = new ListTag();
        for (final MachineRun run : machineRuns) {
            if (!run.op.isDone()) {
                final CompoundTag row = new CompoundTag();
                row.putUUID("Id", run.op.operationId());
                machineSteps.add(row);
            }
        }
        if (!machineSteps.isEmpty()) {
            tag.put(MACHINE_STEPS_KEY, machineSteps);
        }
        /*
         * Everything this craft has drained from the network but not delivered yet: intermediates and
         * finished results alike. They are handed back to storage on resume, so nothing is lost or doubled.
         */
        final ListTag pool = new ListTag();
        for (final Map.Entry<StorageKey, Long> entry : this.pool.entrySet()) {
            if (entry.getValue() > 0) {
                StorageKey.CODEC.encodeStart(ops, entry.getKey()).result().ifPresent(keyTag -> {
                    final CompoundTag row = new CompoundTag();
                    row.put("Key", keyTag);
                    row.putLong("Amount", entry.getValue());
                    pool.add(row);
                });
            }
        }
        tag.put("Pool", pool);
        saveShare(tag, synthetic);
        return tag;
    }

    /**
     * The state of a craft waiting to resume after a restart ({@link ResumingCraft}), as {@link #restore} reads a
     * craft's: what is left of the order to plan again, with nothing gathered (it went back to storage as it was
     * restored), and the machine steps it still waits for.
     */
    static CompoundTag savedWaiting(final UUID id, final StorageKey result, final long remaining, final String label,
                                    @Nullable final CraftingPattern embedded, final OperationPriority priority,
                                    final boolean paused, final List<UUID> steps,
                                    final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, id);
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        StorageKey.CODEC.encodeStart(ops, result).result().ifPresent(t -> tag.put("Result", t));
        tag.putLong("Requested", remaining);
        tag.putString("Label", label);
        tag.putByte(PRIORITY_KEY, (byte) priority.id());
        tag.putBoolean(PAUSED_KEY, paused);
        if (embedded != null) {
            CraftingPattern.CODEC.encodeStart(ops, embedded).result().ifPresent(t -> tag.put("Embedded", t));
        }
        final ListTag machineSteps = new ListTag();
        for (final UUID step : steps) {
            final CompoundTag row = new CompoundTag();
            row.putUUID("Id", step);
            machineSteps.add(row);
        }
        if (!machineSteps.isEmpty()) {
            tag.put(MACHINE_STEPS_KEY, machineSteps);
        }
        tag.put("Pool", new ListTag());
        return tag;
    }

    /**
     * The outcome of {@link #restore}: the operation now running the remaining demand, or the {@link ResumingCraft}
     * that will plan it, or none because the request was already fully delivered from the items in flight
     * ({@code complete}) or could not be planned again ({@code complete} false, {@code operation} null).
     */
    public record Restored(@Nullable INetworkOperation operation, boolean complete) {
    }

    /**
     * Resumes a craft saved by {@link #saveState}: the items it held in flight go back into network storage, and
     * the remaining demand is planned again as a fresh craft (reservations and computer claims live in RAM and
     * are gone after a reload, so re-planning is the honest way to continue).
     */
    public static Restored restore(final CompoundTag tag, final MainframeBlockEntity mainframe,
                                   final ServerLevel level, final NetworkUuid network,
                                   final HolderLookup.Provider registries) {
        return restore(tag, mainframe, level, network, registries, List.of());
    }

    /** The ids of the machine steps a saved craft still had running, empty if none. */
    public static List<UUID> savedMachineSteps(final CompoundTag tag) {
        final List<UUID> ids = new ArrayList<>();
        final ListTag steps = tag.getList(MACHINE_STEPS_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < steps.size(); i++) {
            final CompoundTag row = steps.getCompound(i);
            if (row.hasUUID("Id")) {
                ids.add(row.getUUID("Id"));
            }
        }
        return ids;
    }

    /**
     * Like {@link #restore(CompoundTag, MainframeBlockEntity, ServerLevel, NetworkUuid, HolderLookup.Provider)},
     * but when the craft had machine steps in flight (restored and still running), the items it held go back to
     * storage now and the re-plan waits until every one of those steps settles, so their output counts as stock.
     * Such a craft is reported as the {@link ResumingCraft} that waits for them, which whoever waits on the craft
     * follows to the one it becomes ({@link PendingCraftOperation#following}).
     */
    public static Restored restore(final CompoundTag tag, final MainframeBlockEntity mainframe,
                                   final ServerLevel level, final NetworkUuid network,
                                   final HolderLookup.Provider registries,
                                   final List<NetworkProcessingOperation> machineSteps) {
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        final StorageKey result = tag.contains("Result")
                ? SavedValue.readOr(StorageKey.CODEC.parse(ops, tag.get("Result")),
                        JsComputers.LOGGER, "what a saved craft was making", null)
                : null;
        // What it had gathered goes back whether the craft goes on or not: this tag is the only place it is.
        final long delivered = SyntheticFlow.crafting(savedShare(tag),
                () -> handBack(tag.getList("Pool", Tag.TAG_COMPOUND), result, mainframe, level, network, ops));
        if (result == null) {
            return new Restored(null, false);
        }
        final long remaining = tag.getLong("Requested") - delivered;
        if (remaining <= 0) {
            return new Restored(null, true);
        }
        final CraftingPattern embedded = tag.contains("Embedded")
                ? SavedValue.readOr(CraftingPattern.CODEC.parse(ops, tag.get("Embedded")),
                        JsComputers.LOGGER, "the pattern a saved craft carried with it", null)
                : null;
        final String label = tag.getString("Label");
        final OperationPriority priority = savedPriority(tag);
        final List<NetworkProcessingOperation> running = new ArrayList<>();
        for (final NetworkProcessingOperation step : machineSteps) {
            if (step != null && !step.isDone()) {
                running.add(step);
            }
        }
        final boolean paused = tag.getBoolean(PAUSED_KEY);
        /*
         * A pipeline's bench stage is planned again at once, for its pipeline finds it by id as it is restored. Any
         * other craft waits to resume as one with steps running does: planned on the spot, before the network's
         * federated lines were up, an order that needed them found nothing to plan with and was lost without a word.
         */
        if (running.isEmpty() && embedded != null) {
            final NetworkCraftOperation craft = withPriority(
                    mainframe.submitNetworkCraft(result, remaining, true, label, embedded), priority);
            if (craft != null && paused) {
                craft.pause(true);
            }
            return new Restored(craft, false);
        }
        /*
         * It plans again once the last step it had running settles, if it had any, from what the network and its
         * federated ones then hold; meanwhile it stands in the list as an order waiting to resume, which can be paused
         * or cancelled, and is saved again.
         */
        final ResumingCraft resuming = new ResumingCraft(tag.hasUUID(ID_KEY) ? tag.getUUID(ID_KEY) : UUID.randomUUID(),
                mainframe, result, tag.getLong("Requested"), delivered, label, embedded, priority, running);
        if (paused) {
            resuming.pause(true);
        }
        mainframe.trackResuming(resuming);
        return new Restored(resuming, false);
    }

    /*
     * Puts what a saved craft had gathered, the rows of {@code pool}, back in the network's storage; how many of them
     * were {@code result}, already made.
     */
    private static long handBack(final ListTag pool, @Nullable final StorageKey result,
                                 final MainframeBlockEntity mainframe, final ServerLevel level,
                                 final NetworkUuid network, final RegistryOps<Tag> ops) {
        final NetworkStorage storage = NetworkStorage.of(level, network);
        long delivered = 0L;
        for (int i = 0; i < pool.size(); i++) {
            final CompoundTag row = pool.getCompound(i);
            final StorageKey key = SavedValue.readOr(StorageKey.CODEC.parse(ops, row.get("Key")),
                    JsComputers.LOGGER, "a thing a saved craft had gathered", null);
            final long amount = row.getLong("Amount");
            if (key != null && amount > 0) {
                final long stored = storage.insert(key, amount);
                // What storage cannot take now (full, or its chunks not loaded yet) is dropped, not lost.
                spill(level, mainframe.getBlockPos(), key, amount - stored);
                if (key.equals(result)) {
                    delivered += stored;
                }
            }
        }
        return delivered;
    }

    /** Keeps {@code share}, the synthetic share of a craft's ingredients, with the craft; nothing for one of none. */
    static void saveShare(final CompoundTag tag, final SyntheticFlow.CraftShare share) {
        if (share.synthetic() > 0L) {
            tag.putLongArray(SHARE_KEY,
                    new long[] {share.taken(), share.synthetic(), share.products(), share.credited()});
        }
    }

    /** The share {@link #saveShare} kept; an empty one for a save without it, which had no synthetic ingredient. */
    static SyntheticFlow.CraftShare savedShare(final CompoundTag tag) {
        final long[] kept = tag.getLongArray(SHARE_KEY);
        return kept.length == SHARE_PARTS ? new SyntheticFlow.CraftShare(kept[0], kept[1], kept[2], kept[3])
                : new SyntheticFlow.CraftShare();
    }

    /** Plans {@code remaining} of {@code result} again as a fresh craft, at {@code priority}; null if it cannot be. */
    @Nullable
    static NetworkCraftOperation replan(final MainframeBlockEntity mainframe, final StorageKey result,
                                        final long remaining, final String label,
                                        @Nullable final CraftingPattern embedded,
                                        final OperationPriority priority) {
        return withPriority(mainframe.submitNetworkCraft(result, remaining, true, label, embedded), priority);
    }

    /** The scheduling level a saved operation ran at; the default for saves that predate priorities. */
    static OperationPriority savedPriority(final CompoundTag tag) {
        return tag.contains(PRIORITY_KEY)
                ? OperationPriority.byId(tag.getByte(PRIORITY_KEY)) : OperationPriority.DEFAULT;
    }

    @Nullable
    private static NetworkCraftOperation withPriority(
            @Nullable final NetworkCraftOperation operation,
            final OperationPriority priority) {
        if (operation != null) {
            operation.setPriority(priority);
        }
        return operation;
    }

    static final String PRIORITY_KEY = "Priority";
    /* Whether a saved craft was paused, which it is again once restored. */
    static final String PAUSED_KEY = "Paused";
    /* The synthetic share of a saved craft's ingredients: how many it took, how many of them were, and its products. */
    private static final String SHARE_KEY = "Share";
    private static final int SHARE_PARTS = 4;

    private static final String MACHINE_STEPS_KEY = "MachineSteps";

    /** Made as many as the ingredients in the network stretched to, which was fewer than asked for. */
    private static final TextKey NOT_ENOUGH_INGREDIENTS = TextKey.of("jsc.operation.failure.not_enough_ingredients",
            "the ingredients for the %s ran out");
    /** A machine step's machine stopped taking what it was fed: the machine, the step's number of all, its recipe. */
    private static final TextKey STEP_STOPPED = TextKey.of("jsc.operation.failure.step_stopped",
            "%s stopped taking anything at step %s of %s, %s");
    /** A machine step no Crafting Interface held: the step's number of all, its recipe. */
    private static final TextKey STEP_UNHELD = TextKey.of("jsc.operation.failure.step_unheld",
            "no Crafting Interface held step %s of %s, %s");
    /** A machine step's machine had no power: the machine, the step's number of all, its recipe. */
    private static final TextKey STEP_UNPOWERED = TextKey.of("jsc.operation.failure.step_unpowered",
            "%s has no power, so it stopped at step %s of %s, %s");
    /** The network has no storage left to take the ingredients from: its servers went dark, or are gone. */
    private static final TextKey NO_STORAGE = TextKey.of("jsc.operation.failure.no_storage",
            "the network has no storage online for the %s: its servers are dark or gone");
    /** A craft restored after the world loaded that nothing on the network, or a federated one, makes any more. */
    static final TextKey CANNOT_RESUME = TextKey.of("jsc.operation.failure.cannot_resume",
            "the %s could not be planned again once the world loaded: nothing makes it now");

    private static final int STALL_LIMIT = 100;

    /** The design default of the WAITING timeout; the live value comes from the balance config. */
    public static final int DEFAULT_WAIT_TIMEOUT_TICKS =
            OperationBalance.DEFAULT_WAITING_TIMEOUT_TICKS;

    /* The ingredients' synthetic share, which the products carry (computers/docs/design/ai.md). */
    private final SyntheticFlow.CraftShare synthetic = new SyntheticFlow.CraftShare();
    private final ServerLevel level;
    private final NetworkUuid network;
    private final StorageKey resultKey;
    private final long requested;
    private final CraftPlanner.Plan plan;
    private final NetworkIndex index;
    private final UUID operationId;
    private final List<BlockPos> candidateComputers;
    private final List<BlockPos> supercomputers;
    private final String requesterLabel;
    /*
     * A pattern that travels with the request instead of living in a Recipe ROM: a multi-stage
     * pipeline's bench stage embeds its pattern, so any online computer may execute it.
     */
    @Nullable
    private final CraftingPattern embeddedPattern;

    private final Map<StorageKey, Long> pool = new HashMap<>();
    /* What a run of each of its bench recipes leaves in the grid, by the recipe itself, found as each first runs. */
    private final Map<CraftingPattern, Map<StorageKey, Long>> leaves = new IdentityHashMap<>();
    /*
     * The servers each ingredient's reservation was placed on, so the per-tick drain targets the same
     * servers and every release frees the matching reservation instead of silently missing.
     */
    private final Map<StorageKey, Set<NodeUuid>> lockedServers = new HashMap<>();
    private final long[] runsDone;

    /*
     * With a supercomputer, one request fans out across several CCs at once (one per granted slot); without
     * one, a single exclusively-claimed CC. The per-tick rate is the summed throughput of the live executors.
     */
    private final List<CraftingComputerBlockEntity> executors = new ArrayList<>();
    private HbwInterfaceBlockEntity orchestrator;
    /* How many of its slots the supercomputer granted. */
    private int slotsHeld;
    private boolean exclusiveClaim;
    private boolean locked;
    private boolean waiting = true;
    private int waitTicks;
    private boolean timedOut;
    /* What the request says when its ingredients are held: wait, its own time or the server's, or fail at once. */
    private final HeldItems.Policy heldPolicy = HeldItems.current();
    /* Refused at once, as NOWAIT asks, because another Operation held its ingredients. */
    private boolean refusedHeld;
    private int stalledTicks;
    /*
     * The bench work the computers have done towards runs not yet made: what a tick's rate leaves over is kept for
     * the next, so a computer slower than one run a tick makes one over as many ticks as it takes.
     */
    private double benchCredit;
    private long deliveredResult;
    private boolean done;
    private boolean cancelled;
    /* Paused by a player: nothing new starts and nothing times out, what it reserved stays reserved. */
    private boolean paused;
    private byte status = OperationRecord.STATUS_FAILED;
    private OperationFailure cause = OperationFailure.NONE;
    /* What it brings in from federated networks while it waits for its ingredients, or none. */
    @Nullable
    private FederatedSupply.Run supply;
    /* Why what it brought in failed, which it fails for; none while nothing did. */
    @Nullable
    private OperationFailure supplyFailure;
    /* Where what it makes goes rather than its network's storage: a federated network's order it was made for. */
    @Nullable
    private IDataSink resultTo;
    /*
     * The crafts it had its network make, into its pool, of raw things gone from stock since it was planned, and the
     * things it asked for, each once.
     */
    private final List<INetworkOperation> makingUp = new ArrayList<>();
    private final Set<StorageKey> madeUp = new HashSet<>();
    /*
     * The first machine step that settled short and the machine it ran on, empty when it had none: what the craft
     * says it failed on, rather than that its ingredients ran out.
     */
    private int shortStep = -1;
    private String shortMachine = "";
    private boolean shortUnpowered;
    private OperationPriority priority = OperationPriority.DEFAULT;
    private Runnable onSettle;
    /*
     * The Mainframe that runs this craft's machine steps as processing operations of their own; null only for
     * plans without machine steps.
     */
    @Nullable
    private final MainframeBlockEntity mainframe;
    /*
     * The machine steps this craft is running right now, one processing operation each. A downstream step
     * launches as soon as its inputs reach the pool (raws are locked; an upstream step delivers its output
     * there), so a chain pipelines instead of running one stage at a time; the count is bounded by the executing
     * computer's crafting-thread ceiling. This is the Operations system's concurrent design applied WITHIN one craft.
     */
    private final List<MachineRun> machineRuns = new ArrayList<>();
    /*
     * How many of each machine step's runs went to processing operations. A step goes out once, its runs shared
     * among the machines that can run it, an operation each, so two kilns of one recipe each fire half the stone;
     * a share that fell short because its machine broke or timed out is not retried.
     */
    private final long[] runsLaunched;
    /*
     * True while the claimed computer or cluster slots are let go during the machine steps (the machines, not
     * the computer, are working); the craft claims a computer again once every step clears and bench work remains.
     */
    private boolean executorsParked;
    /* Where the raw materials come from and how much may run at once, as the engine that planned this decided. */
    private final CraftRouting routing;
    /* The game time each step began and ended at, -1 until it does: what a plan shown afterwards reads as actual. */
    private final long[] stepStarted;
    private final long[] stepFinished;
    private final long submittedAt;
    private long startedAt = -1L;
    private long finishedAt = -1L;
    /* Who wants to know when this settles, beside the one who asked for it. */
    private final List<Consumer<NetworkCraftOperation>> observers = new ArrayList<>();

    /** One running share of a machine step: which plan step, how many of its runs, and the operation running them. */
    private static final class MachineRun {
        final int step;
        final long runs;
        final NetworkProcessingOperation op;

        MachineRun(final int step, final long runs, final NetworkProcessingOperation op) {
            this.step = step;
            this.runs = runs;
            this.op = op;
        }
    }

    public NetworkCraftOperation(final ServerLevel level, final NetworkUuid network,
                                 final StorageKey resultKey, final long requested,
                                 final CraftPlanner.Plan plan, final NetworkIndex index,
                                 final UUID operationId, final List<BlockPos> candidateComputers,
                                 final List<BlockPos> supercomputers, final String requesterLabel) {
        this(level, network, resultKey, requested, plan, index, operationId, candidateComputers,
                supercomputers, requesterLabel, null, null);
    }

    public NetworkCraftOperation(final ServerLevel level, final NetworkUuid network,
                                 final StorageKey resultKey, final long requested,
                                 final CraftPlanner.Plan plan, final NetworkIndex index,
                                 final UUID operationId, final List<BlockPos> candidateComputers,
                                 final List<BlockPos> supercomputers, final String requesterLabel,
                                 @Nullable final CraftingPattern embeddedPattern,
                                 @Nullable final MainframeBlockEntity mainframe) {
        this(level, network, resultKey, requested, plan, index, operationId, candidateComputers, supercomputers,
                requesterLabel, embeddedPattern, mainframe, CraftRouting.NONE);
    }

    public NetworkCraftOperation(final ServerLevel level, final NetworkUuid network,
                                 final StorageKey resultKey, final long requested,
                                 final CraftPlanner.Plan plan, final NetworkIndex index,
                                 final UUID operationId, final List<BlockPos> candidateComputers,
                                 final List<BlockPos> supercomputers, final String requesterLabel,
                                 @Nullable final CraftingPattern embeddedPattern,
                                 @Nullable final MainframeBlockEntity mainframe, final CraftRouting routing) {
        this.routing = routing;
        this.stepStarted = new long[plan.steps().size()];
        this.stepFinished = new long[plan.steps().size()];
        Arrays.fill(stepStarted, -1L);
        Arrays.fill(stepFinished, -1L);
        this.submittedAt = level.getGameTime();
        this.mainframe = mainframe;
        this.level = level;
        this.network = network;
        this.resultKey = resultKey;
        this.requested = requested;
        this.plan = plan;
        this.index = index;
        this.operationId = operationId;
        this.candidateComputers = List.copyOf(candidateComputers);
        this.supercomputers = List.copyOf(supercomputers);
        this.requesterLabel = requesterLabel;
        this.embeddedPattern = embeddedPattern;
        this.runsDone = new long[plan.steps().size()];
        this.runsLaunched = new long[plan.steps().size()];
        if (plan.steps().isEmpty()) {
            finish();
        }
    }

    @Override
    public void tick(final long throughputBudget) {
        // What it takes from the stores are its ingredients and what it puts in its products, with their share.
        SyntheticFlow.crafting(synthetic, () -> {
            tickCraft(throughputBudget);
            return null;
        });
    }

    private void tickCraft(final long throughputBudget) {
        if (done) {
            return;
        }
        followSupercomputer();
        // What it brings in from federated networks goes on; when some of it cannot come, the craft fails with it.
        if (supply != null) {
            supply.tick();
            supplyFailure = supply.failure();
            if (supplyFailure != null) {
                finish();
                return;
            }
        }
        /*
         * Collect the finished shares of machine steps: their output was delivered to the network, so count what each
         * made. A share that fell short (its machine broke or timed out) is not retried; it adds what it managed.
         */
        machineRuns.removeIf(run -> {
            if (!run.op.isDone()) {
                return false;
            }
            final CraftPlanner.Step step = plan.steps().get(run.step);
            final long made = step.runsMade(run.runs, run.op.produced(), run.op.requested());
            runsDone[run.step] = Math.min(step.runs(), runsDone[run.step] + made);
            // A step shared among machines ends when its last share does.
            if (machineRuns.stream().noneMatch(other -> other != run && other.step == run.step
                    && !other.op.isDone())) {
                stepFinished[run.step] = level.getGameTime();
            }
            if (made < run.runs && shortStep < 0) {
                shortStep = run.step;
                shortMachine = run.op.machineName();
                shortUnpowered = run.op.stoppedUnpowered();
            }
            return true;
        });

        if (paused) {
            /*
             * Paused: no step begins and no bench work is done, and nothing times out; what the machines already held
             * was finished and counted above. The computer is let go of while it waits, and claimed again on resume.
             */
            if (!waiting) {
                parkExecutors();
            }
            if (allRunsDone() && machineRuns.isEmpty()) {
                finish();
            }
            return;
        }

        if (waiting) {
            /*
             * Acquire in two stages, holding nothing while blocked so waiters cannot deadlock:
             * first the full ingredient reservation, then an idle computer that can execute. Distinct crafts are
             * gated by executor availability (a lone Crafting Computer serves one at a time; a Supercomputer
             * cluster unlocks parallel crafts), not by the Mainframe's operation queues, because crafting is a subnet.
             */
            /*
             * What is still coming from a federated network is not waited on another's account: it does not count.
             * Nor does a wait behind other crafts that are at work, for what they hold or the computer they run on:
             * it times out only after a whole wait in which no craft of the network moved, as when the crafts
             * holding what it needs wait on it in turn.
             */
            // What it brings in comes into its pool: it reserves the rest of what it needs once all of that is here.
            if (supply != null && !supply.over() || stillMakingUp()) {
                return;
            }
            waitTicks = othersAtWork() ? 0 : waitTicks + 1;
            if (waitTicks > heldPolicy.waitTicksOr(OperationBalance.waitingTimeoutTicks())) {
                timedOut = true;
                finish();
                return;
            }
            if (!locked && !tryLockIngredients()) {
                if (makeUpWhatIsGone()) {
                    return;
                }
                if (heldPolicy.mode() == HeldItems.Mode.NOWAIT && !storageGone()) {
                    refusedHeld = true;
                    finish();
                    return;
                }
                noteStorage(storageGone());
                return;
            }
            noteStorage(false);
            if (!tryClaimExecutors()) {
                return;
            }
            waiting = false;
            executorsParked = false;
            if (startedAt < 0) {
                startedAt = level.getGameTime();
            }
        }
        if (!executorsAlive()) {
            /*
             * The computer was broken or powered off mid-craft: settle with what was produced. Any machine step
             * already in flight is an operation of its own and runs on to deliver its output to the network, so
             * nothing it was making is lost; the craft simply stops launching new steps and doing bench work.
             */
            finish();
            return;
        }

        /*
         * Launch every machine step whose inputs are ready (raws are locked; an upstream step's output sits in
         * the pool), up to the executing computer's crafting-thread ceiling. Launching needs only a live computer
         * to exist, not the held claim, so a downstream step starts while an upstream step still runs and this
         * craft is parked: a chain pipelines and independent steps run at once, instead of one stage at a time.
         */
        boolean progressed = startReadyMachineSteps();

        if (allRunsDone() && machineRuns.isEmpty()) {
            finish();
            return;
        }

        if (!machineRuns.isEmpty()) {
            /*
             * The machines are doing the work. Bench work left is done beside them, the computer claimed again for it:
             * a machine step can wait on a bench step, as a lithography station on the tin nuggets of its next wafers,
             * and with machines always at work that bench step was never done. Between bench runs the computer and the
             * cluster slots are let go of, so other crafts can use them while this craft waits (it keeps a reference
             * to the computer for the liveness check above). Waiting on its machines, the craft holds no Mainframe
             * queue and is granted nothing, so this bench work goes at the computers' own rate, as the machine stages
             * get their feed outside the queues.
             */
            if (dearestBenchRun() > 0 && (!executorsParked || reclaimExecutors())) {
                benchWork(aliveRate());
            }
            parkExecutors();
            progressed = true;
        } else {
            if (executorsParked) {
                executorsParked = false;
                waiting = true;
                waitTicks = 0;
                return; // re-claim a computer before the bench work resumes
            }
            progressed |= benchWork(throughputBudget);
        }

        if (allRunsDone()) {
            if (machineRuns.isEmpty()) {
                finish();
            }
        } else if (!progressed && ++stalledTicks >= STALL_LIMIT) {
            finish();
        } else if (progressed) {
            stalledTicks = 0;
        }
    }

    /**
     * Starts processing operations for every machine step whose inputs are ready, up to this craft's stage ceiling.
     * A step is ready when the pool holds at least one run of each of its intermediate inputs (raws stay locked and
     * available); its runs are shared among the machines that can run it, an operation each, as many as the ceiling
     * leaves room for, so two kilns of one recipe each fire half the stone. Each operation feeds from and delivers
     * to this craft's isolated pool through {@link #poolIo()}, so a chain pipelines through the pool without ever
     * putting an intermediate into shared network storage (which would confuse another craft's planner) and
     * independent steps run at once. The ceiling is the executing computers' summed crafting-thread count, not the
     * Mainframe's operation queues: a craft orchestrates its own stages with its Crafting Computer's hardware,
     * independent of how many distinct operations the Mainframe runs at once.
     */
    private boolean startReadyMachineSteps() {
        if (mainframe == null) {
            return !machineRuns.isEmpty();
        }
        final int cap = routing.capped(Math.max(1, aliveThreads()));
        for (int i = 0; i < plan.steps().size() && machineRuns.size() < cap; i++) {
            final CraftPlanner.Step step = plan.steps().get(i);
            if (!step.isMachine() || runsLaunched[i] >= step.runs() || runsDone[i] >= step.runs()
                    || !machineInputsReady(step)) {
                continue;
            }
            final long runs = step.runs() - runsLaunched[i];
            final int machines = (int) Math.max(1L, Math.min(Math.min(runs, cap - machineRuns.size()),
                    CraftingDispatch.machinesFor(level, mainframe.craftingComputerPositions(), step.machine())));
            for (int share = 0; share < machines; share++) {
                final long shareRuns = runs / machines + (share < runs % machines ? 1 : 0);
                final NetworkProcessingOperation op = mainframe.submitNetworkProcessing(step.machine(),
                        step.demandFor(shareRuns), requesterLabel, poolIo(), step.target());
                if (op == null) {
                    break;
                }
                op.setPriority(priority); // a stage of this craft reports the craft's level
                final int index = i;
                op.awaits(() -> earlierStepAtWork(index) || otherShareAtWork(index, op));
                machineRuns.add(new MachineRun(i, shareRuns, op));
                runsLaunched[i] += shareRuns;
                if (stepStarted[i] < 0) {
                    stepStarted[i] = level.getGameTime();
                }
            }
        }
        return !machineRuns.isEmpty();
    }

    /*
     * Whether a machine step this craft runs before step {@code index} is still at work, so what that step waits for
     * may still be coming. The plan lists every step after the steps that make its inputs; the first step at work
     * waits on none before it, so it times out as any machine that stands still, and a chain of waiting steps ends.
     */
    private boolean earlierStepAtWork(final int index) {
        if (done) {
            return false;
        }
        for (final MachineRun run : machineRuns) {
            if (run.step < index && !run.op.isDone()) {
                return true;
            }
        }
        return false;
    }

    /*
     * Whether another share of step {@code index}, on another machine, is at work: the shares draw on the same pool,
     * the first fed in a tick taking what it is owed, so a share left with nothing meanwhile waits its turn. It is at
     * work by what its machine does, so two shares each waiting on the other are not, and time out.
     */
    private boolean otherShareAtWork(final int index, final NetworkProcessingOperation share) {
        if (done) {
            return false;
        }
        for (final MachineRun run : machineRuns) {
            if (run.step == index && run.op != share && run.op.atWork()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the pool already holds at least one run of each of {@code step}'s non-raw inputs. Raw inputs are
     * drawn from the servers this craft locked (by the pool ICraftIo) and are available while the reservation
     * holds; an intermediate must have been produced into the pool by an upstream step first.
     */
    private boolean machineInputsReady(final CraftPlanner.Step step) {
        for (final ProcessingPattern.ProcessingInput in : step.machine().inputs()) {
            if (lockedServers.containsKey(in.key())) {
                continue; // a raw served from the locked servers
            }
            if (pool.getOrDefault(in.key(), 0L) < in.amount()) {
                return false; // an intermediate not yet produced by an upstream step
            }
        }
        return true;
    }

    /*
     * Where what it brings in from federated networks comes: its pool, which its steps draw on first and which goes
     * back to its network's storage when it ends; once it has ended, that storage itself.
     */
    private IDataSink intoPool() {
        return (key, amount, simulate) -> {
            if (amount <= 0L) {
                return 0L;
            }
            if (done) {
                return simulate ? amount : NetworkStorage.of(level, network).insert(key, amount);
            }
            if (!simulate) {
                pool.merge(key, amount, Long::sum);
            }
            return amount;
        };
    }

    /**
     * This craft's isolated I/O for a machine step: inputs come from the pool (intermediates an upstream step
     * produced) or from the servers this craft locked (raws, extracted scoped to those servers and released as
     * they leave, race-free, the way the bench path already consumes); outputs go straight into the pool. So the
     * craft's intermediates never touch shared network storage while it runs, which keeps concurrent steps
     * pipelining without racing and keeps other crafts' planners from ever seeing a half-made intermediate.
     *
     * <p>Once the craft has settled, the step is on its own (a computer died, or the craft timed out): it then
     * reads from and writes to the network, so a machine already in motion still delivers its output to storage
     * instead of into a pool nothing hands back.
     */
    private ICraftIo poolIo() {
        return new ICraftIo() {
            @Override
            public long select(final StorageKey key, final long amount,
                               final IDataSink into) {
                if (done) {
                    return NetworkStorage.of(level, network).select(key, amount, into);
                }
                long moved = 0L;
                final long pooled = pool.getOrDefault(key, 0L);
                if (pooled > 0) {
                    final long want = Math.min(amount, pooled);
                    final long inserted = into.insert(key, want, false);
                    if (inserted > 0) {
                        pool.merge(key, -inserted, Long::sum);
                        moved += inserted;
                    }
                }
                if (moved < amount && lockedServers.containsKey(key)) {
                    final Map<NodeUuid, Long> byServer = NetworkStorage.of(level, network)
                            .selectBreakdown(key, amount - moved, into, lockedServers.get(key));
                    for (final Map.Entry<NodeUuid, Long> e : byServer.entrySet()) {
                        index.release(operationId, key, e.getKey(), e.getValue());
                        moved += e.getValue();
                    }
                }
                /*
                 * A lot fed again for a thing its machine gives by chance, which fell short: what the plan did not
                 * set aside for it is reserved now, of what no other job holds, and taken at once.
                 */
                if (moved < amount) {
                    final Allocation more = index.lock(operationId, key, amount - moved);
                    if (more.allocated() > 0) {
                        final Map<NodeUuid, Long> byServer = NetworkStorage.of(level, network)
                                .selectBreakdown(key, more.allocated(), into, more.perServer().keySet());
                        for (final Map.Entry<NodeUuid, Long> e : byServer.entrySet()) {
                            index.release(operationId, key, e.getKey(), e.getValue());
                            moved += e.getValue();
                        }
                    }
                }
                return moved;
            }

            @Override
            public long insert(final StorageKey key, final long amount) {
                if (done) {
                    return NetworkStorage.of(level, network).insert(key, amount);
                }
                pool.merge(key, amount, Long::sum);
                return amount;
            }
        };
    }

    private boolean allRunsDone() {
        for (int i = 0; i < plan.steps().size(); i++) {
            if (runsDone[i] < plan.steps().get(i).runs()) {
                return false;
            }
        }
        return true;
    }

    /** Whether the machine step at plan index {@code step} has a processing operation running right now. */
    private boolean isRunningStep(final int step) {
        for (final MachineRun run : machineRuns) {
            if (run.step == step) {
                return true;
            }
        }
        return false;
    }

    /**
     * One tick of bench work at the summed rate of the live computers (never above the Mainframe's grant), and whether
     * it went forward. Denser recipes take longer; faster computers contribute proportionally more of each tick's
     * work. What is left over is kept, up to the dearest run's cost, and saving up towards a run is progress.
     */
    private boolean benchWork(final double throughputBudget) {
        boolean progressed = false;
        final double rate = Math.min(throughputBudget, aliveRate());
        // Each computer at work holds the plan's steps in memory and keeps its cards' threads busy while it does.
        for (final CraftingComputerBlockEntity cc : executors) {
            if (cc != null && !cc.isRemoved()) {
                cc.noteCraftLoad(runsDone.length, level.getGameTime());
            }
        }
        final long dearest = dearestBenchRun();
        this.benchCredit = Math.min(this.benchCredit + rate, Math.max(rate, dearest));
        final long granted = (long) this.benchCredit;
        if (rate > 0.0 && granted < dearest) {
            progressed = true;
        }
        long budget = granted;
        final NetworkStorage storage = NetworkStorage.of(level, network);
        for (int i = 0; i < plan.steps().size() && budget > 0; i++) {
            final CraftPlanner.Step step = plan.steps().get(i);
            if (step.isMachine() || runsDone[i] >= step.runs()) {
                continue;
            }
            final long unitsPerRun = step.unitsPerRun();
            final long runsAffordable = Math.max(budget >= unitsPerRun ? budget / unitsPerRun : 0, 0);
            if (runsAffordable <= 0) {
                continue;
            }
            final long runsNow = Math.min(step.runs() - runsDone[i], runsAffordable);
            /*
             * A bench step consumes its machine-made intermediates straight from the pool (a machine step
             * delivered them there) plus its locked raw stock; its result goes back into the pool.
             */
            final long executable = consumeIngredients(storage, step.pattern(), runsNow);
            if (executable <= 0) {
                continue; // ingredients not deliverable yet (an upstream step must fill the pool first)
            }
            pool.merge(StorageKey.of(step.pattern().result()),
                    executable * step.pattern().result().getCount(), Long::sum);
            if (stepStarted[i] < 0) {
                stepStarted[i] = level.getGameTime();
            }
            runsDone[i] += executable;
            if (runsDone[i] >= step.runs()) {
                stepFinished[i] = level.getGameTime();
            }
            budget -= executable * unitsPerRun;
            progressed = true;
        }
        this.benchCredit -= granted - budget;
        // The computers at the bench work at it all they can, which heats them and draws their power.
        if (progressed && rate > 0.0) {
            for (final CraftingComputerBlockEntity executor : executors) {
                executor.reportLoad(1.0);
            }
        }
        return progressed;
    }

    /* Claims the computer again, let go of while the machine steps work, for bench work beside them; whether it did. */
    private boolean reclaimExecutors() {
        if (!tryClaimExecutors()) {
            return false;
        }
        executorsParked = false;
        return true;
    }

    /** Lets go of the exclusively claimed computer, or the cluster's craft slot, while the machine steps work. */
    private void parkExecutors() {
        if (executorsParked) {
            return;
        }
        if (exclusiveClaim) {
            for (final CraftingComputerBlockEntity cc : executors) {
                if (cc != null) {
                    cc.releaseCraft(operationId);
                }
            }
        } else if (orchestrator != null) {
            followSupercomputer();
            orchestrator.releaseCraftSlot(operationId);
            orchestrator = null;
        }
        executorsParked = true;
    }

    /*
     * The supercomputer it holds its slots on, as it stands now: once its chunk was unloaded and loaded again its
     * interface is another object, which counts nobody's slots, so it is told of these and is the one let go of at
     * the end. Out of reach meanwhile, nothing is told until it is back.
     */
    private void followSupercomputer() {
        if (orchestrator != null && orchestrator.isRemoved()
                && Loaded.blockEntity(level, orchestrator.getBlockPos()) instanceof HbwInterfaceBlockEntity back) {
            back.holdAgain(operationId, slotsHeld);
            orchestrator = back;
        }
    }

    /* Whether a craft it had made of what was gone from stock is still at it. */
    private boolean stillMakingUp() {
        for (final INetworkOperation making : makingUp) {
            if (!PendingCraftOperation.following(making).isDone()) {
                return true;
            }
        }
        return false;
    }

    /*
     * Short of a raw thing it planned to take from stock that its network no longer holds at all, other orders planned
     * at the same time having used it, it has the network make what it lacks, straight into its pool, once for each
     * thing. What nothing here makes, a tool a machine has on loan, and what another Operation only holds reserved it
     * waits for, as ever: they come back, or come from a federated network. Answers whether it now waits on what is
     * being made. Before, every order planned at once on the same stock waited on what was gone, none could start,
     * and all of them timed out together.
     */
    private boolean makeUpWhatIsGone() {
        if (mainframe == null) {
            return false;
        }
        boolean making = false;
        for (final Map.Entry<StorageKey, Long> entry : plan.rawConsumption().entrySet()) {
            final StorageKey key = entry.getKey();
            final long lacking = entry.getValue() - pool.getOrDefault(key, 0L) - index.grossAvailable(key, null);
            if (lacking <= 0L || lentToMachines(key) || !madeUp.add(key)) {
                continue;
            }
            final INetworkOperation craft = mainframe.networkOperations().craft(CraftRequest.of(key, lacking, true,
                    requesterLabel, null));
            if (craft != null) {
                craft.deliverResultTo(intoPool());
                makingUp.add(craft);
                making = true;
            }
        }
        return making;
    }

    /* Whether {@code key} is a tool one of its machine steps lends its machine, which comes back when the step ends. */
    private boolean lentToMachines(final StorageKey key) {
        for (final CraftPlanner.Step step : plan.steps()) {
            if (step.machine() == null) {
                continue;
            }
            for (final ProcessingPattern.ProcessingInput in : step.machine().inputs()) {
                if (in.kept() && in.key().equals(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryLockIngredients() {
        lockedServers.clear();
        /*
         * Asked of every ingredient before any is reserved: a hold the craft may spend is spent as it reserves, and one
         * that finds an ingredient held and waits would have let that hold go for others to take.
         */
        for (final Map.Entry<StorageKey, Long> entry : plan.rawConsumption().entrySet()) {
            final long need = entry.getValue() - pool.getOrDefault(entry.getKey(), 0L);
            if (need > 0L && index.lockable(operationId, entry.getKey(), null) < need) {
                return false;
            }
        }
        boolean covered = true;
        for (final Map.Entry<StorageKey, Long> entry : plan.rawConsumption().entrySet()) {
            // What came in from a federated network is in its pool already, its own: only the rest is reserved.
            final long need = entry.getValue() - pool.getOrDefault(entry.getKey(), 0L);
            if (need <= 0L) {
                continue;
            }
            final Set<NodeUuid> servers = new HashSet<>();
            final long held = lockRouted(entry.getKey(), need, servers);
            lockedServers.put(entry.getKey(), servers);
            if (held < need) {
                covered = false;
                break;
            }
        }
        if (!covered) {
            index.unlock(operationId);
            return false;
        }
        locked = true;
        return true;
    }

    /*
     * Reserves {@code demand} of {@code key} the way the routing says: from the preferred servers first, then from
     * the rest, and from the avoided ones only for what nothing else holds, so a hint never makes a craft fail that
     * could have run. Fills {@code servers} with where the reservation landed; answers how much it covers.
     */
    private long lockRouted(final StorageKey key, final long demand, final Set<NodeUuid> servers) {
        if (routing.prefer().isEmpty() && routing.avoid().isEmpty()) {
            final Allocation allocation = index.lock(operationId, key, demand);
            servers.addAll(allocation.perServer().keySet());
            return allocation.allocated();
        }
        final Set<NodeUuid> preferred = new HashSet<>();
        final Set<NodeUuid> others = new HashSet<>();
        final Set<NodeUuid> avoided = new HashSet<>();
        for (final ItemLocation location : index.locations(key)) {
            final NodeUuid server = location.server();
            (routing.avoid().contains(server) ? avoided : routing.prefer().contains(server) ? preferred : others)
                    .add(server);
        }
        long held = 0L;
        for (final Set<NodeUuid> tier : List.of(preferred, others, avoided)) {
            if (held >= demand || tier.isEmpty()) {
                continue;
            }
            final Allocation allocation = index.lock(operationId, key, demand - held, tier);
            servers.addAll(allocation.perServer().keySet());
            held += allocation.allocated();
        }
        return held;
    }

    private boolean tryClaimExecutors() {
        final CraftingPattern root = plan.steps().isEmpty()
                ? null : plan.steps().get(plan.steps().size() - 1).pattern();
        final var sc = findRunningSupercomputer();
        if (sc != null) {
            /*
             * Fan out: take every capable computer (fastest first) the supercomputer's free slots allow, one
             * slot per computer. The summed throughput crafts the request faster, weighted toward the faster
             * computers; requesting one slot per capable computer honors "use the maximum available computers".
             */
            final List<CraftingComputerBlockEntity> capable = capableComputers(root);
            if (capable.isEmpty()) {
                return false;
            }
            final int granted = sc.acquireCraftSlots(operationId, routing.capped(capable.size()));
            if (granted <= 0) {
                return false; // the parallel budget is spent, wait in line
            }
            /*
             * A re-claim can flip a craft that started exclusive (no cluster then) into fan-out: reset the
             * exclusive latch so a later machine-step park releases the cluster slot, not a no-op computer claim.
             */
            orchestrator = sc;
            slotsHeld = granted;
            exclusiveClaim = false;
            executors.clear();
            executors.addAll(capable.subList(0, Math.min(granted, capable.size())));
            return true;
        }
        // No supercomputer: a single computer, claimed exclusively.
        final CraftingComputerBlockEntity cc = findCapableComputer(root, true);
        if (cc != null) {
            exclusiveClaim = true;
            orchestrator = null;
            executors.clear();
            executors.add(cc);
            return true;
        }
        return false;
    }

    @Nullable
    private HbwInterfaceBlockEntity
            findRunningSupercomputer() {
        final List<HbwInterfaceBlockEntity> online =
                new ArrayList<>();
        for (final BlockPos pos : supercomputers) {
            if (Loaded.blockEntity(level, pos)
                    instanceof HbwInterfaceBlockEntity sc
                    && sc.clusterOnline()) {
                online.add(sc);
            }
        }
        return chooseLeastLoaded(online);
    }

    /**
     * The supercomputer a craft should ask for slots: the online one with the most room. Every
     * supercomputer runs its own queue, so a craft must never sit waiting on a full one while another
     * has free slots, since taking the first online one did exactly that, and a second supercomputer on the
     * network never received work. When none has room, the first is returned so the craft waits in
     * line there and its next re-claim lands wherever slots free up first.
     */
    @Nullable
    public static HbwInterfaceBlockEntity chooseLeastLoaded(
            final List<HbwInterfaceBlockEntity> online) {
        HbwInterfaceBlockEntity best = null;
        long bestFree = -1;
        for (final HbwInterfaceBlockEntity sc : online) {
            final long free = sc.parallelCrafts() - sc.craftSlotsInUse();
            if (free > bestFree) {
                best = sc;
                bestFree = free;
            }
        }
        return best;
    }

    /** Who asked for this craft, as shown in the queues that list it. */
    public String requesterLabel() {
        return requesterLabel;
    }

    /** Whether this craft may run on the supercomputer whose interface sits at {@code hub}. */
    public boolean usesSupercomputer(final BlockPos hub) {
        return supercomputers.contains(hub);
    }

    /**
     * The capable computers (online, holding the root pattern), sorted fastest-first by crafting throughput.
     * Smart selection picks from the front; the supercomputer fan-out takes as many as its free slots allow.
     */
    private List<CraftingComputerBlockEntity> capableComputers(
            @Nullable final CraftingPattern root) {
        final List<CraftingComputerBlockEntity> capable = new ArrayList<>();
        for (final BlockPos pos : candidateComputers) {
            /*
             * An embedded pattern travels with the request (a multi-stage's bench stage), so knowing
             * it does not require a Recipe ROM entry of its own.
             */
            if (Loaded.blockEntity(level, pos) instanceof CraftingComputerBlockEntity cc
                    && cc.canCraft()
                    && (root == null || cc.romContains(root) || root.equals(embeddedPattern))) {
                capable.add(cc);
            }
        }
        capable.sort((a, b) -> Double.compare(b.craftingRate(), a.craftingRate()));
        return capable;
    }

    @Nullable
    private CraftingComputerBlockEntity findCapableComputer(final CraftingPattern root,
                                                            final boolean claimExclusive) {
        for (final CraftingComputerBlockEntity cc : capableComputers(root)) {
            // For an exclusive claim, fall through to the next-fastest if the fastest is already busy.
            if (!claimExclusive || cc.tryClaimCraft(operationId)) {
                return cc;
            }
        }
        return null;
    }

    /**
     * Sum of the crafting rate of every live executor, fractions and all; faster computers contribute more of each
     * tick.
     */
    private double aliveRate() {
        double sum = 0.0;
        for (final CraftingComputerBlockEntity cc : executors) {
            if (cc != null && !cc.isRemoved() && cc.canCraft()) {
                sum += cc.craftingRate();
            }
        }
        return sum;
    }

    /** What the costliest bench run left to make costs, or nothing when no bench run is left. */
    private long dearestBenchRun() {
        long dearest = 0L;
        for (int i = 0; i < plan.steps().size(); i++) {
            final CraftPlanner.Step step = plan.steps().get(i);
            if (!step.isMachine() && runsDone[i] < step.runs()) {
                dearest = Math.max(dearest, step.unitsPerRun());
            }
        }
        return dearest;
    }

    /**
     * Sum of the crafting-thread ceilings of the live executors: how many of this craft's machine stages may run
     * at once. The executing computer orchestrates its own stages up to this hardware ceiling, independent of the
     * Mainframe's operation queues; a supercomputer fan-out sums the thread counts of the computers it granted.
     */
    private int aliveThreads() {
        int sum = 0;
        for (final CraftingComputerBlockEntity cc : executors) {
            if (cc != null && !cc.isRemoved() && cc.canCraft()) {
                sum += cc.craftingThreads();
            }
        }
        return sum;
    }

    private boolean executorsAlive() {
        for (final CraftingComputerBlockEntity cc : executors) {
            if (cc != null && !cc.isRemoved() && cc.canCraft()) {
                return true;
            }
        }
        return false;
    }

    /** How much of {@code key} sits on the servers this operation locked, which is what {@link #consumeIngredients} can extract. */
    private long lockedServersHold(final NetworkStorage storage, final StorageKey key) {
        final Set<NodeUuid> allowed = lockedServers.get(key);
        if (allowed == null || allowed.isEmpty()) {
            return 0L;
        }
        long held = 0L;
        for (final Map.Entry<NodeUuid, Long> entry : storage.breakdown(key).entrySet()) {
            if (allowed.contains(entry.getKey())) {
                held += entry.getValue();
            }
        }
        return held;
    }

    private long consumeIngredients(final NetworkStorage storage, final CraftingPattern pattern,
                                    final long runs) {
        long executable = runs;
        /*
         * First pass: how many runs can the pools + LOCKED network actually deliver? Only ingredients this
         * operation holds a lock on may come from the network; an UNLOCKED ingredient is an intermediate that
         * must come from the pool (its upstream step), so it is never pulled from the shared network under
         * another operation's reservation, and counting it here would let this craft bypass the lock system.
         */
        final Map<StorageKey, Long> used = pattern.ingredientTotals();
        // What a run leaves in the grid, the empty buckets or the tool it only uses, serves the next run or comes back.
        final Map<StorageKey, Long> left = leaves.computeIfAbsent(pattern, BenchRecipes::leaves);
        for (final Map.Entry<StorageKey, Long> entry : used.entrySet()) {
            final long pooled = pool.getOrDefault(entry.getKey(), 0L);
            /*
             * Count only the servers this operation locked (the same servers the extract below pulls from)
             * not the whole network. A concurrent machine step can drain unlocked (or another op's) servers, so
             * counting the whole network would let this craft credit runs whose input it cannot actually remove.
             */
            final long networkHas = lockedServersHold(storage, entry.getKey());
            executable = Math.min(executable, new GridUse(entry.getValue(), left.getOrDefault(entry.getKey(), 0L))
                    .covers(pooled + networkHas, runs));
        }
        if (executable <= 0) {
            return 0;
        }
        for (final Map.Entry<StorageKey, Long> entry : used.entrySet()) {
            final StorageKey key = entry.getKey();
            long need = new GridUse(entry.getValue(), left.getOrDefault(key, 0L)).need(executable);
            final long fromPool = Math.min(need, pool.getOrDefault(key, 0L));
            if (fromPool > 0) {
                pool.merge(key, -fromPool, Long::sum);
                need -= fromPool;
            }
            if (need > 0) {
                if (!lockedServers.containsKey(key)) {
                    /*
                     * Intermediate shortfall with no lock: stall rather than bypass the lock by pulling
                     * from the open network; the upstream step replenishes the pool on a later tick.
                     */
                    return 0;
                }
                /*
                 * Crafting consumes the items: extract from the SAME servers the lock holds (not just any
                 * server in discovery order) so each release frees its matching reservation as the items
                 * leave, instead of missing and leaving them reserved until the craft finishes.
                 */
                final Map<NodeUuid, Long> moved = storage.selectBreakdown(
                        key, need, (k, amount, simulate) -> amount, lockedServers.get(key));
                moved.forEach((server, amount) -> index.release(operationId, key, server, amount));
            }
        }
        for (final Map.Entry<StorageKey, Long> after : left.entrySet()) {
            pool.merge(after.getKey(), new GridUse(used.getOrDefault(after.getKey(), 0L), after.getValue())
                    .after(executable), Long::sum);
        }
        return executable;
    }

    private void finish() {
        if (done) {
            return;
        }
        done = true;
        waiting = false;
        // Over for any reason, what was still coming from a federated network is stopped and goes back.
        if (supply != null) {
            supply.cancel();
        }
        // So is what it had made of what was gone from stock; what is made of it already goes to storage.
        for (final INetworkOperation making : makingUp) {
            final INetworkOperation now = PendingCraftOperation.following(making);
            if (!now.isDone() && (mainframe == null || !mainframe.cancelOperation(now.operationId()))) {
                now.cancel();
            }
        }
        index.unlock(operationId);
        if (orchestrator != null) {
            followSupercomputer();
            orchestrator.releaseCraftSlot(operationId);
        }
        if (exclusiveClaim) {
            for (final CraftingComputerBlockEntity cc : executors) {
                if (cc != null) {
                    cc.releaseCraft(operationId);
                }
            }
        }

        /*
         * Deliver the result, then return every leftover intermediate. A machine step delivered its output into
         * this craft's pool (like a bench step), so both the result and any leftover intermediates sit in the
         * pool here and go back to the network from there, so nothing is ever wasted.
         */
        deliveredResult = Math.min(pool.getOrDefault(resultKey, 0L), requested);
        if (deliveredResult > 0) {
            pool.merge(resultKey, -deliveredResult, Long::sum);
            // Made for another network's order, it goes to that order; what it cannot take is stored here.
            final long handed = resultTo == null ? 0L : resultTo.insert(resultKey, deliveredResult, false);
            if (deliveredResult > handed) {
                writeBack(resultKey, deliveredResult - handed);
            }
        }
        for (final Map.Entry<StorageKey, Long> leftover : new LinkedHashMap<>(pool).entrySet()) {
            if (leftover.getValue() > 0) {
                writeBack(leftover.getKey(), leftover.getValue());
            }
        }
        pool.clear();

        // With the network's storage gone, nothing held what it waited for: it failed, and says that.
        noteStorage(false);
        final boolean noStorage = storageGone();
        status = deliveredResult >= requested ? OperationRecord.STATUS_COMPLETED
                : cancelled ? OperationRecord.STATUS_DISCARDED
                : timedOut && !noStorage ? OperationRecord.STATUS_RESOURCE_LOCKED
                : deliveredResult > 0 ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_FAILED;
        if (supplyFailure != null) {
            // What it needed from a federated network did not come, and says why.
            cause = supplyFailure;
        } else if (noStorage && status != OperationRecord.STATUS_COMPLETED && !cancelled) {
            cause = OperationFailure.of(NO_STORAGE, resultKey.displayName().getString());
        } else if (refusedHeld) {
            // Told not to wait, and another Operation held its ingredients.
            cause = OperationFailure.of(NetworkSelectOperation.HELD_NOW, resultKey.displayName().getString());
        } else if (timedOut) {
            // Waited as long as it was allowed to for ingredients another Operation was holding.
            cause = OperationFailure.of(NetworkSelectOperation.HELD_BY_ANOTHER, resultKey.displayName().getString());
        } else if ((status == OperationRecord.STATUS_PARTIAL || status == OperationRecord.STATUS_FAILED)
                && shortStep >= 0) {
            /*
             * A machine step fell short: the craft names it, its machine and why, as its window shows them. The window
             * lists what comes from federated networks before the steps, so the step is counted as it is listed.
             */
            final int fetched = supply == null ? 0 : Math.min(supply.rows().size(), OperationRecord.MAX_SUBS);
            final String number = String.valueOf(fetched + shortStep + 1);
            final String of = String.valueOf(fetched + plan.steps().size());
            final String recipe = plan.steps().get(shortStep).name();
            cause = shortMachine.isEmpty() ? OperationFailure.of(STEP_UNHELD, number, of, recipe)
                    : OperationFailure.of(shortUnpowered ? STEP_UNPOWERED : STEP_STOPPED, shortMachine, number, of,
                            recipe);
        } else if (status == OperationRecord.STATUS_PARTIAL || status == OperationRecord.STATUS_FAILED) {
            cause = OperationFailure.of(NOT_ENOUGH_INGREDIENTS, resultKey.displayName().getString());
        }
        finishedAt = level.getGameTime();
        if (onSettle != null) {
            onSettle.run();
        }
        for (final Consumer<NetworkCraftOperation> observer : List.copyOf(observers)) {
            observer.accept(this);
        }
    }

    /* Whether any other craft work of its network is moving now, which may yet free what it waits for. */
    private boolean othersAtWork() {
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        return mainframe != null && mainframe.craftingAtWork(this);
    }

    /* Whether the network has no storage online at all: no server, computer or external store the index reads. */
    private boolean storageGone() {
        return index.indexedServerCount() == 0;
    }

    /* Says while it waits that the network has no storage to take its ingredients from, or stops saying it. */
    private void noteStorage(final boolean gone) {
        if (gone) {
            cause = OperationFailure.of(NO_STORAGE, resultKey.displayName().getString());
        } else if (cause.key().equals(NO_STORAGE.key())) {
            cause = OperationFailure.NONE;
        }
    }

    @Override
    public boolean pause(final boolean pause) {
        if (done) {
            return false;
        }
        this.paused = pause;
        // Its machine steps are its own stages: they stop being fed with it, and go on with it.
        for (final MachineRun run : machineRuns) {
            run.op.pause(pause);
        }
        return true;
    }

    @Override
    public boolean paused() {
        return paused && !done;
    }

    /** Whether it is at work: past its wait for its ingredients and a computer, neither paused nor done. */
    public boolean atWork() {
        return !done && !waiting && !paused;
    }

    @Override
    public void cancel() {
        if (done) {
            return;
        }
        cancelled = true;
        /*
         * The machine steps in flight are this craft's own stages: stop them with it. Whatever the machines
         * already hold stays in the machines, in the world, where the player can collect it.
         */
        for (final MachineRun run : new ArrayList<>(machineRuns)) {
            run.op.cancel();
        }
        finish();
    }

    private void writeBack(final StorageKey key, final long amount) {
        final ItemStack prototype = key.stack(1);
        final NetworkStorage storage = NetworkStorage.of(level, network);
        if (prototype.isEmpty()) {
            // A fluid or chemical made by a machine step goes back as data; what does not fit is reported.
            spill(level, spillPoint(), key, amount - storage.insert(key, amount));
            return;
        }
        long remaining = amount;
        long overflow = 0;
        while (remaining > 0) {
            final int chunk = (int) Math.min(remaining, prototype.getMaxStackSize());
            final int accepted = storage.insert(prototype.copyWithCount(chunk));
            remaining -= chunk;
            overflow += chunk - accepted;
        }
        // Network storage filled mid-craft: surface the items in the world, never void them.
        spill(level, spillPoint(), key, overflow);
    }

    /* Where leftovers that the network cannot take surface: above the first executor, else above the Mainframe. */
    @Nullable
    private BlockPos spillPoint() {
        for (final CraftingComputerBlockEntity executor : executors) {
            if (executor != null) {
                return executor.getBlockPos();
            }
        }
        return mainframe == null ? null : mainframe.getBlockPos();
    }

    /*
     * Puts {@code amount} of {@code key} that network storage could not take into the world above {@code at}, as
     * stacks. A fluid or a chemical cannot be dropped, so its loss is logged rather than passing unseen.
     */
    static void spill(final ServerLevel level, @Nullable final BlockPos at, final StorageKey key,
                      final long amount) {
        if (amount <= 0) {
            return;
        }
        final ItemStack prototype = key.stack(1);
        if (prototype.isEmpty() || at == null) {
            JsComputers.LOGGER.warn("A craft lost {} of {} because network storage was full", amount, key.id());
            return;
        }
        long remaining = amount;
        while (remaining > 0) {
            final int chunk = (int) Math.min(remaining, prototype.getMaxStackSize());
            Containers.dropItemStack(level, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5,
                    prototype.copyWithCount(chunk));
            remaining -= chunk;
        }
    }

    @Override
    public Set<StorageKey> waitsOn() {
        // Waiting for its ingredients, it holds none of them: it waits on whoever holds what it takes from stock.
        return !done && waiting && !locked ? plan.rawConsumption().keySet() : Set.of();
    }

    @Override
    public boolean isWaiting() {
        /*
         * While its machine steps run, the craft is parked on those operations and holds no Mainframe queue of its
         * own: crafting is a subnet independent of the Mainframe's operation queues, so a parked craft frees the
         * queue for other operations while its machines (gated by the Crafting Computer's threads) do the work.
         * Its own liveRecord still reads PROCESSING (the waiting field, not this), so the log shows it under way.
         */
        return (waiting || !machineRuns.isEmpty()) && !done;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public void abandon() {
        finish();
    }

    /**
     * The machine running it went dark suddenly: its pool, the ingredients it took and what it made of them, is lost
     * with it. Its machine steps are Operations of their own and lose what they carry themselves.
     */
    @Override
    public Map<StorageKey, Long> lose() {
        if (done) {
            return Map.of();
        }
        final Map<StorageKey, Long> carried = new LinkedHashMap<>();
        pool.forEach((key, amount) -> {
            if (amount > 0L) {
                carried.put(key, amount);
            }
        });
        pool.clear();
        finish();
        return carried;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.CRAFT;
    }

    public byte craftStatus() {
        return status;
    }

    public long delivered() {
        return deliveredResult;
    }

    /** How many crafting computers this craft is fanned out across (set when it claims; persists after it settles). */
    public int executorCount() {
        return executors.size();
    }

    public NetworkCraftOperation onSettle(final Runnable callback) {
        this.onSettle = callback;
        if (done && callback != null) {
            callback.run();
        }
        return this;
    }

    /**
     * Tells {@code observer} when this settles, beside whoever asked for it: what an engine that wants to see how
     * its plan ran listens with. Told at once when it has settled already.
     */
    public void observe(final Consumer<NetworkCraftOperation> observer) {
        if (done) {
            observer.accept(this);
        } else {
            observers.add(observer);
        }
    }

    /** The plan this craft runs. */
    public CraftPlanner.Plan plan() {
        return plan;
    }

    /** Where the raw materials come from and how much may run at once. */
    public CraftRouting routing() {
        return routing;
    }

    /** The game time this craft was made at. */
    public long submittedAt() {
        return submittedAt;
    }

    /** The game time it got what it needed and began, or -1 while it waits. */
    public long startedAt() {
        return startedAt;
    }

    /** The game time it settled at, or -1 while it runs. */
    public long finishedAt() {
        return finishedAt;
    }

    /** The game time step {@code step} of the plan began at, or -1 when it has not. */
    public long stepStartedAt(final int step) {
        return step < 0 || step >= stepStarted.length ? -1L : stepStarted[step];
    }

    /** The game time step {@code step} of the plan was done at, or -1 when it is not. */
    public long stepFinishedAt(final int step) {
        return step < 0 || step >= stepFinished.length ? -1L : stepFinished[step];
    }

    /** How many runs of step {@code step} are done. */
    public long stepRunsDone(final int step) {
        return step < 0 || step >= runsDone.length ? 0L : runsDone[step];
    }

    @Override
    public String askedBy() {
        return requesterLabel;
    }

    @Override
    public OperationRecord toRecord() {
        /*
         * Keep the sub-operations (each plan step) in the settled record too, so the operations log shows what a
         * craft was made of (its machine and bench stages) instead of the stages appearing as separate entries.
         */
        return buildRecord(status, true);
    }

    @Override
    public OperationRecord liveRecord() {
        final byte liveStatus = done ? status
                : waiting ? OperationRecord.STATUS_WAITING : OperationRecord.STATUS_PROCESSING;
        return buildRecord(liveStatus, true).withHold(paused() ? OperationRecord.HOLD_PAUSED
                : OperationRecord.HOLD_NONE);
    }

    private OperationRecord buildRecord(final byte recordStatus, final boolean includeSubs) {
        final long produced = done ? deliveredResult : producedSoFar();
        final List<OperationRecord.MoveRow> moves = new ArrayList<>();
        if (produced > 0) {
            moves.add(new OperationRecord.MoveRow(executorLabel(), produced, requesterLabel));
        }
        final List<OperationRecord.SubRow> subs = includeSubs ? subRows() : List.of();
        return new OperationRecord(operationId, OperationRecord.TYPE_CRAFT, resultKey, requested, produced,
                recordStatus, priority, List.copyOf(moves), subs).withCause(done ? cause : liveCause());
    }

    /* Why it is held up while it runs: its own reason, else that of a machine step of it that is waiting on one. */
    private OperationFailure liveCause() {
        if (!cause.key().isEmpty()) {
            return cause;
        }
        for (final MachineRun run : machineRuns) {
            final OperationFailure step = run.op.toRecord().cause();
            if (!step.key().isEmpty()) {
                return step;
            }
        }
        return cause;
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = Objects.requireNonNull(priority, "priority");
        // The machine steps this craft is driving are its stages: they report the same level.
        for (final MachineRun run : machineRuns) {
            run.op.setPriority(priority);
        }
    }

    /**
     * Has it wait for its ingredients while {@code imports} come in from federated networks, through the network
     * {@code home}'s Mainframe runs, what this network lacks: straight into its own pool, where no other Operation can
     * take them, as other orders took them from its network's storage. It shows them as its first rows, reserves the
     * rest of what it needs once all of them are here, and fails when some of them cannot come.
     */
    public void supplyFrom(final MainframeBlockEntity home, final List<FederatedSupply.Import> imports) {
        this.supply = new FederatedSupply.Run(home, imports, intoPool());
    }

    @Override
    public boolean deliverResultTo(final IDataSink to) {
        if (done) {
            return false;
        }
        this.resultTo = to;
        return true;
    }

    /** Whether one of its machine steps made something: then the craft passed through a machine. */
    public boolean madeOnAMachine() {
        for (int i = 0; i < plan.steps().size(); i++) {
            if (plan.steps().get(i).isMachine() && runsDone[i] > 0) {
                return true;
            }
        }
        return false;
    }

    private long producedSoFar() {
        if (plan.steps().isEmpty()) {
            return 0;
        }
        final int last = plan.steps().size() - 1;
        return plan.steps().get(last).madeBy(runsDone[last]);
    }

    private List<OperationRecord.SubRow> subRows() {
        final List<OperationRecord.SubRow> subs = new ArrayList<>(Math.min(plan.steps().size(),
                OperationRecord.MAX_SUBS));
        // What it brings in from federated networks first: it is what the steps after it wait for.
        if (supply != null) {
            for (final OperationRecord.SubRow row : supply.rows()) {
                if (subs.size() < OperationRecord.MAX_SUBS) {
                    subs.add(row);
                }
            }
        }
        for (int i = 0; i < plan.steps().size() && subs.size() < OperationRecord.MAX_SUBS; i++) {
            final CraftPlanner.Step step = plan.steps().get(i);
            /*
             * A step is streaming when it is actually being worked now: a machine step with a running operation,
             * or a bench step that has started and is not currently yielding to the machine steps.
             */
            // A step that settled short failed; one not reached yet waits its turn.
            // A step running when its order was paused is paused with it.
            final byte state = runsDone[i] >= step.runs() ? OperationRecord.SubRow.SUB_COMPLETED
                    : i == shortStep ? OperationRecord.SubRow.SUB_FAILED
                    : isRunningStep(i) || (!step.isMachine() && !waiting && machineRuns.isEmpty() && runsDone[i] > 0)
                        ? paused() ? OperationRecord.SubRow.SUB_PAUSED : OperationRecord.SubRow.SUB_STREAMING
                    : OperationRecord.SubRow.SUB_PENDING;
            // Each step by its recipe's name, which tells apart two steps that make the same item.
            subs.add(new OperationRecord.SubRow(step.name(), step.runs(), runsDone[i], state,
                    OperationRecord.TYPE_CRAFT));
        }
        return subs;
    }

    private String executorLabel() {
        if (executors.isEmpty()) {
            return "CC";
        }
        final String name = executors.get(0).customName();
        final String base = name.isEmpty() ? "CC" : name;
        // Show the lead computer plus how many others share the craft, so the fan-out is visible in the log.
        return executors.size() > 1 ? base + " +" + (executors.size() - 1) : base;
    }

}
