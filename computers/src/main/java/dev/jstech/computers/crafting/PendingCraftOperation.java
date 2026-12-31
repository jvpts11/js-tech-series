/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.quantum.QuantumAsk;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.BranchPlanner;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.core.jstechseries.operation.OperationDispatch;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.IOperationResult;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A craft request whose plan is still being worked out. Planning a recursive craft is CPU work over
 * immutable inputs (the patterns, the machines, a stock snapshot), so it runs on a virtual thread while the
 * request already shows in the task list as a pending craft. When the plan lands on the main thread the
 * real {@link NetworkCraftOperation} takes over (carrying the level and the settle callback this
 * placeholder collected meanwhile) and the placeholder steps aside without a log entry of its own. A
 * request nothing can make settles FAILED here, and one cancelled while planning settles DISCARDED.
 *
 * <p>A quantum computer asked of the search first may keep it here for some seconds, so it is saved with the world, as
 * the order it is, and planned again when the world is back ({@link ResumingCraft}).
 */
@TextHolder
public final class PendingCraftOperation implements IPersistentOperation {

    /** No pattern, and no chain of patterns, leads from what the network holds to what was asked for. */
    private static final TextKey NO_WAY_TO_MAKE_IT = TextKey.of("jsc.operation.failure.no_way_to_make_it",
            "nothing on the network knows how to make %s");

    /** The way to make it comes down to a raw thing the network lacks and nothing on it makes. */
    private static final TextKey SHORT_OF = TextKey.of("jsc.operation.failure.short_of",
            "short of %s %s, which nothing on the network makes");

    /** There is a way to make it, but the Mainframe that would carry the plan out went off meanwhile. */
    private static final TextKey MAINFRAME_STOPPED = TextKey.of("jsc.operation.failure.craft_mainframe_stopped",
            "the Mainframe went off before it could make the %s");

    private final MainframeBlockEntity mainframe;
    private final StorageKey key;
    private final long demand;
    private final boolean partial;
    private final String label;
    private final UUID operationId;
    private OperationPriority priority = OperationPriority.DEFAULT;
    @Nullable
    private Runnable onSettle;
    private boolean done;
    private boolean cancelled;
    private boolean abandoned;
    private boolean failed;
    /* Whether it was asked to pause while its plan was being made, which the craft it becomes starts as. */
    private boolean pauseAsked;
    private OperationFailure cause = OperationFailure.NONE;
    @Nullable
    private NetworkCraftOperation delivered;
    @Nullable
    private Consumer<NetworkCraftOperation> onDelivered;
    /* What it plans from, with what federated networks offer, when its own network leaves it short; or none. */
    @Nullable
    private FederatedSupply.Fallback fallback;
    /* What this network's supercomputer shares it out on, or none. */
    @Nullable
    private BranchPlanner sharing;
    /* Where the craft it becomes hands what it makes, when it is made for a federated network's order; or none. */
    @Nullable
    private IDataSink resultTo;

    public PendingCraftOperation(final MainframeBlockEntity mainframe, final StorageKey key, final long demand,
                                 final boolean partial, final String label) {
        this(mainframe, key, demand, partial, label, UUID.randomUUID());
    }

    /** The same, under the id {@code operationId}: that of the order it plans the rest of, after a restart. */
    public PendingCraftOperation(final MainframeBlockEntity mainframe, final StorageKey key, final long demand,
                                 final boolean partial, final String label, final UUID operationId) {
        this.operationId = operationId;
        this.mainframe = mainframe;
        this.key = key;
        this.demand = demand;
        this.partial = partial;
        this.label = label;
    }

    /**
     * Lets it draw, when its own network leaves it short, on what {@code fallback} captured of the networks this one
     * is federated with. Given before it starts; none, and it plans on its own network only.
     */
    public void fallBackOn(@Nullable final FederatedSupply.Fallback fallback) {
        this.fallback = fallback;
    }

    /**
     * Lets this network's supercomputer share it out among the networks {@code sharing} captured. Given before it
     * starts; none, and this network makes all of it.
     */
    public void shareOutBy(@Nullable final BranchPlanner sharing) {
        this.sharing = sharing;
    }

    /**
     * Plans on a virtual thread from the inputs captured on the main thread, then hands the plan back to the
     * main thread, where the real craft is submitted. Nothing here touches the world off the main thread.
     *
     * @param ask what a quantum computer answered of the search first, or null when none was asked
     */
    public void start(final OperationDispatch dispatch, final List<CraftingPattern> patterns,
                      final List<ProcessingPattern> machines, final Map<StorageKey, Long> stock,
                      @Nullable final QuantumAsk ask) {
        start(dispatch, () -> {
            final CraftPlanning.Planned planned = CraftPlanning.plan(key, demand, partial, patterns, machines, stock);
            // Why not, for the failure to say: the raw things the whole request comes down to and nothing makes.
            final CraftPlanning.Routed own = planned != null ? new CraftPlanning.Routed(planned, CraftRouting.NONE)
                    : CraftPlanning.Routed.none(CraftPlanning.lacking(key, demand, patterns, machines, stock));
            return ask == null ? own : ask.answer(own, demand, stock);
        }, null);
    }

    /**
     * Plans with {@code planning} on a virtual thread instead of the core's own planner, and runs what it chose the
     * way it says: what an engine with a planner of its own does. {@code planning} must only read what was captured
     * on the main thread. {@code delivered} hears of the craft the plan became, if it became one.
     */
    public void start(final OperationDispatch dispatch, final Supplier<CraftPlanning.Routed> planning,
                      @Nullable final Consumer<NetworkCraftOperation> delivered) {
        this.onDelivered = delivered;
        final FederatedSupply.Fallback federated = this.fallback;
        dispatch.submit(context -> {
            CraftPlanning.Routed routed;
            try {
                routed = planning.get();
                /*
                 * Short on its own network, or able to make only part of the order there: what it lacks may come from
                 * the networks it is federated with, for the whole order. Only when they cannot either does a partial
                 * order make what its own network can: it made that much and never asked them.
                 */
                final boolean whole = routed.planned() != null && routed.planned().target() >= demand;
                final FederatedSupply.Supplied supplied = whole || federated == null ? null
                        : federated.plan(key, demand);
                if (supplied != null) {
                    routed = CraftPlanning.Routed.supplied(supplied);
                }
            } catch (final RuntimeException planningFailed) {
                /*
                 * A plan that could not be made is a craft with no way to make it. Thrown out of here it was only
                 * marked on the dispatcher's side, and this craft stayed waiting in the Mainframe's list for ever.
                 */
                JsComputers.LOGGER.warn("Planning a craft of {} failed", key.displayName().getString(), planningFailed);
                routed = new CraftPlanning.Routed(null, CraftRouting.NONE);
            }
            final CraftPlanning.Routed made = routed;
            final BranchPlanner.Shared shared = shared(made);
            context.onMainThread(() -> deliver(made, shared));
            return IOperationResult.success();
        }, priority);
    }

    /*
     * How the order is shared out among federated networks by this one's supercomputer, when it can make all of it
     * itself and that has it done sooner; null when it makes it alone. Off the main thread.
     */
    @Nullable
    private BranchPlanner.Shared shared(final CraftPlanning.Routed routed) {
        final CraftPlanning.Planned planned = routed.planned();
        if (sharing == null || planned == null || planned.target() < demand || !routed.imports().isEmpty()) {
            return null;
        }
        try {
            return sharing.split(key, demand, planned.plan());
        } catch (final RuntimeException planningFailed) {
            // Not shared out, the order is still made: here, as planned.
            JsComputers.LOGGER.warn("Sharing out a craft of {} failed", key.displayName().getString(), planningFailed);
            return null;
        }
    }

    private void deliver(final CraftPlanning.Routed routed, @Nullable final BranchPlanner.Shared split) {
        if (isDone()) {
            // Cancelled, abandoned or left with its Mainframe while the plan was being made: the plan is dropped.
            return;
        }
        final CraftPlanning.Planned planned = routed.planned();
        final CraftRouting routing = routed.routing();
        if (planned == null) {
            failed = true;
            final Map<StorageKey, Long> lacking = routed.lacking();
            if (lacking.isEmpty()) {
                cause = OperationFailure.of(NO_WAY_TO_MAKE_IT, key.displayName().getString());
            } else {
                final Map.Entry<StorageKey, Long> first = lacking.entrySet().iterator().next();
                cause = OperationFailure.of(SHORT_OF, Long.toString(first.getValue()),
                        first.getKey().displayName().getString());
            }
            settle();
            return;
        }
        /*
         * One made for another order, a federated network's or this one's own, is never shared out again: two networks
         * that craft for each other would hand the same work back and forth.
         */
        final BranchPlanner.Shared shared = resultTo == null ? split : null;
        /*
         * The craft goes on under this request's id: to whoever asked it is one Operation, and an id kept to pause,
         * stop or wait for it must still name it once the plan is made.
         */
        final NetworkCraftOperation craft = mainframe.submitPlannedCraftAs(operationId, key, demand,
                shared == null ? planned.plan() : shared.planned().plan(), label, routing);
        if (craft == null) {
            failed = true;
            cause = OperationFailure.of(MAINFRAME_STOPPED, key.displayName().getString());
            settle();
            return;
        }
        craft.setPriority(priority);
        if (pauseAsked) {
            // Paused while its plan was made, it starts paused: nothing is reserved or fed until it is let go on.
            craft.pause(true);
        }
        if (!routed.imports().isEmpty()) {
            // It waits for its ingredients while what it lacks comes in from the federated networks.
            craft.supplyFrom(mainframe, routed.imports());
        } else if (shared != null) {
            craft.shareOut(mainframe, shared.branches());
        }
        if (resultTo != null) {
            craft.deliverResultTo(resultTo);
        }
        if (onSettle != null) {
            craft.onSettle(onSettle);
        }
        delivered = craft;
        if (onDelivered != null) {
            onDelivered.accept(craft);
        }
        settle();
    }

    private void settle() {
        if (done) {
            return;
        }
        done = true;
        if (delivered == null) {
            // Over without a craft, it spends no hold kept for it; the craft it became goes on spending under its id.
            mainframe.networkIndex().handLocks().forget(operationId);
        }
        // The real craft fires the callback when it settles; without one, this request is over now.
        if (delivered == null && onSettle != null) {
            onSettle.run();
        }
    }

    @Override
    public boolean deliverResultTo(final IDataSink to) {
        if (delivered != null) {
            return delivered.deliverResultTo(to);
        }
        if (done) {
            return false;
        }
        this.resultTo = to;
        return true;
    }

    /** Fires when the request settles, or when the craft it turned into does. */
    public PendingCraftOperation onSettle(final Runnable callback) {
        if (delivered != null) {
            delivered.onSettle(callback);
        } else if (done) {
            callback.run();
        } else {
            this.onSettle = callback;
        }
        return this;
    }

    /** The craft this request became once its plan landed, or null while planning or after a failure. */
    @Nullable
    public NetworkCraftOperation delivered() {
        return delivered;
    }

    /**
     * What stands for {@code operation} now: the craft a craft still being planned became once its plan landed, or one
     * restored with the world became once it was planned again, else {@code operation} itself. The stand-in is done the
     * moment it hands over, so whoever waits on a craft follows it here, or reads it done having made nothing and asks
     * for it again.
     */
    public static INetworkOperation following(final INetworkOperation operation) {
        final INetworkOperation planned = operation instanceof ResumingCraft resuming && resuming.became() != null
                ? resuming.became() : operation;
        return planned instanceof PendingCraftOperation pending && pending.delivered() != null
                ? pending.delivered() : planned;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.CRAFT;
    }

    @Override
    public void tick(final long throughputBudget) {
        // Nothing to do: the plan arrives through the dispatcher's main-thread hand-off.
    }

    /**
     * Settled, or gone from here with its Mainframe's chunk, which saved it: it is planned again where that Mainframe
     * is loaded, and no plan or answer still on its way starts it here a second time.
     */
    @Override
    public boolean isDone() {
        return done || mainframe.isRemoved() && !isEphemeral();
    }

    @Override
    public boolean isWaiting() {
        return !isDone(); // holds no queue slot while planning
    }

    /** One made for another Operation, straight into its hands, is not saved: that one asks for it again. */
    @Override
    public boolean isEphemeral() {
        return resultTo != null;
    }

    /** Saved as the craft it would become, nothing gathered yet, which is planned again when the world is back. */
    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        return NetworkCraftOperation.savedWaiting(operationId, key, demand, label, null, priority, pauseAsked,
                List.of(), registries);
    }

    /** Paused while its plan is made, the craft it becomes starts paused; let go on, it starts as any other. */
    @Override
    public boolean pause(final boolean pause) {
        if (delivered != null) {
            return delivered.pause(pause);
        }
        if (done) {
            return false;
        }
        this.pauseAsked = pause;
        return true;
    }

    @Override
    public boolean paused() {
        return pauseAsked && !isDone();
    }

    @Override
    public boolean silent() {
        return delivered != null; // the craft it became carries the log entry
    }

    @Override
    public void abandon() {
        if (!done) {
            // Marked before settling, so the callback it fires reads a request that was dropped, not a pending one.
            abandoned = true;
        }
        settle();
    }

    @Override
    public void cancel() {
        if (done) {
            return;
        }
        cancelled = true;
        settle();
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = Objects.requireNonNull(priority, "priority");
        if (delivered != null) {
            delivered.setPriority(priority);
        }
    }

    @Override
    public String askedBy() {
        return label;
    }

    @Override
    public OperationRecord toRecord() {
        // Gone with its Mainframe it is over for whoever still holds it, and never one that ended still pending.
        final boolean left = isDone() && !done;
        final byte status = cancelled || abandoned || left ? OperationRecord.STATUS_DISCARDED
                : failed ? OperationRecord.STATUS_FAILED
                : delivered != null ? OperationRecord.STATUS_COMPLETED
                : OperationRecord.STATUS_PENDING;
        final OperationRecord record = new OperationRecord(operationId, OperationRecord.TYPE_CRAFT, key, demand, 0L,
                status, priority, List.of(), List.of()).withCause(cause);
        return paused() ? record.withHold(OperationRecord.HOLD_PAUSED) : record;
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord();
    }
}
