/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.index.Allocation;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.trace.TracePoints;
import dev.jstech.core.jstechseries.operation.ILatencyScheduler;
import dev.jstech.core.jstechseries.operation.OperationBalance;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * A multi-tick SELECT: pulls an item out of the network's servers into a destination over time. It reserves the items first and, if another Operation already holds them LOCKed, waits (holding nothing) until they free up.
 */
@TextHolder
public final class NetworkSelectOperation extends AbstractTransferOperation {

    /** The design default of the WAITING timeout; the live value comes from the balance config. */
    public static final int DEFAULT_WAIT_TIMEOUT_TICKS =
            OperationBalance.DEFAULT_WAITING_TIMEOUT_TICKS;

    /** Waited as long as it was allowed to for something another Operation was holding; a craft says it too. */
    public static final TextKey HELD_BY_ANOTHER = TextKey.of("jsc.operation.failure.held_by_another",
            "another Operation was holding the %s it needed");

    /** Took everything of it the network had, which was less than was asked for. */
    private static final TextKey NOT_ENOUGH_STORED = TextKey.of("jsc.operation.failure.not_enough_stored",
            "the network was not holding enough %s");
    /* Moved as much of it as went in where it was going, which was full before all of it was there. */
    private static final TextKey NO_ROOM_THERE = TextKey.of("jsc.operation.failure.no_room_there",
            "there was no room left for the %s where it was going");
    /** NOWAIT: what it needed was held, and it was told not to wait. */
    public static final TextKey HELD_NOW = TextKey.of("jsc.operation.failure.held_now",
            "another Operation was holding the %s it needed, and it was told not to wait");
    /* SKIP LOCKED: what was free was taken, the rest left to whoever held it. */
    private static final TextKey TOOK_THE_FREE = TextKey.of("jsc.operation.failure.took_the_free",
            "took the %s %s that were free; other Operations held the rest");

    private final IDataSink destination;
    private final String destinationLabel;
    private final byte recordType;
    private final UUID operationId;
    private final NetworkIndex index;
    @Nullable
    private final ILatencyScheduler scheduler;
    private final Set<NodeUuid> sourceFilter;
    private final int waitTimeoutTicks;
    /* What the request said to do when what it needs is held: wait, fail at once, or take what is free. */
    private final HeldItems.Mode heldMode;

    @Nullable
    private NetworkStorage tickStorage;
    private boolean waiting;
    private int waitTicks;
    private boolean timedOut;
    /* Refused at once, as NOWAIT asks, because what it needs is held; or partial because SKIP LOCKED left the rest. */
    private boolean refusedHeld;
    private boolean skippedHeld;
    /* Whether the last it tried to move found no room where it was going. */
    private boolean noRoomThere;
    @Nullable
    private BooleanSupplier abortWhen;
    /* Where the items go when that is not whoever asked; empty when the asker is where they go. */
    private String deliveredTo = "";

    public NetworkSelectOperation(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                  final long demand, final IDataSink destination,
                                  final String destinationLabel, final byte recordType,
                                  final UUID operationId, final NetworkIndex index,
                                  @Nullable final ILatencyScheduler scheduler,
                                  final Set<NodeUuid> sourceFilter) {
        this(level, network, key, demand, destination, destinationLabel, recordType, operationId, index,
                scheduler, sourceFilter, OperationBalance.waitingTimeoutTicks());
    }

    public NetworkSelectOperation(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                  final long demand, final IDataSink destination,
                                  final String destinationLabel, final byte recordType,
                                  final UUID operationId, final NetworkIndex index,
                                  @Nullable final ILatencyScheduler scheduler,
                                  final Set<NodeUuid> sourceFilter, final int waitTimeoutTicks) {
        super(level, network, key, asked(demand, operationId, key, index, sourceFilter));
        this.destination = destination;
        this.destinationLabel = destinationLabel;
        this.recordType = recordType;
        this.operationId = operationId;
        this.index = index;
        this.scheduler = scheduler;
        this.sourceFilter = sourceFilter;
        final HeldItems.Policy held = HeldItems.current();
        this.heldMode = held.mode();
        this.waitTimeoutTicks = (int) Math.min(Integer.MAX_VALUE, held.waitTicksOr(waitTimeoutTicks));

        /*
         * Capture disk tiers and RAM latencies BEFORE locking, because after the lock the net-of-locks
         * location view no longer shows the full picture of what we reserved.
         */
        final Map<NodeUuid, StorageTier> tiers = captureTiers();
        final Map<NodeUuid, Integer> ramLatencies = captureRamLatencies();
        /*
         * Whether what it needs is there but others hold (part of) it, asked before anything is reserved: a hold the
         * request may spend is spent as it reserves, and must not be when the request then waits or is refused.
         */
        final long lockable = index.lockable(operationId, key, sourceFilter);
        final boolean heldNow = lockable < this.demand && index.grossAvailable(key, sourceFilter) >= this.demand;
        if (heldNow && heldMode != HeldItems.Mode.WAIT
                && (heldMode != HeldItems.Mode.SKIP_LOCKED || lockable <= 0L)) {
            // NOWAIT, or SKIP LOCKED with nothing free at all: refused at once rather than waiting.
            refusedHeld = true;
            finish();
            return;
        }
        if (heldNow && heldMode == HeldItems.Mode.WAIT) {
            // Hold nothing and wait for them to free up, a hold it may spend left as it is until then.
            index.handLocks().keepSpending(operationId);
            waiting = true;
            return;
        }
        // SKIP LOCKED: what is free now is taken, and the rest, which others hold, is left to them.
        skippedHeld = heldNow;
        /*
         * Reserve the items and split the reservation into one SubOperation per server. A non-null
         * sourceFilter restricts the pull to the picked servers (the terminal's source picker).
         */
        final Allocation plan = index.lock(operationId, key, this.demand, sourceFilter);
        buildSources(plan, tiers, ramLatencies);
        traceLock(plan);
        if (sourcesEmpty()) {
            finish(); // nothing to serve, settles immediately as FAILED
        }
    }

    /*
     * How much a request for {@code demand} asks for: as many as it says, or, for one with no end that takes all there
     * is, what it can have as it is made, so it is done once it moved all of that; with every one of them held by
     * others, all of those, which it waits for as any request does. One of nothing still asks for one, and fails for
     * want of it.
     */
    private static long asked(final long demand, final UUID operationId, final StorageKey key,
                              final NetworkIndex index, @Nullable final Set<NodeUuid> sourceFilter) {
        if (demand < Long.MAX_VALUE) {
            return demand;
        }
        final long now = index.lockable(operationId, key, sourceFilter);
        return Math.max(1L, now > 0L ? now : index.grossAvailable(key, sourceFilter));
    }

    /* Tells a trace what the SELECT now holds, once it holds anything. */
    private void traceLock(final Allocation plan) {
        if (plan.allocated() > 0L) {
            TracePoints.lockAcquired(level, network, operationId, key, plan.allocated(), plan.perServer().size());
        }
    }

    private Map<NodeUuid, StorageTier> captureTiers() {
        final Map<NodeUuid, StorageTier> tiers = new HashMap<>();
        for (final ItemLocation location : index.locations(key)) {
            tiers.put(location.server(), location.tier());
        }
        return tiers;
    }

    private Map<NodeUuid, Integer> captureRamLatencies() {
        final Map<NodeUuid, Integer> ramLatencies = new HashMap<>();
        for (final ItemLocation location : index.locations(key)) {
            ramLatencies.put(location.server(),
                    NetworkIndex.serverRamLatencyTicks(level, location.server()));
        }
        return ramLatencies;
    }

    private void buildSources(final Allocation plan, final Map<NodeUuid, StorageTier> tiers,
                              final Map<NodeUuid, Integer> ramLatencies) {
        plan.perServer().forEach((server, quantity) ->
                addSource(server, quantity, tiers.getOrDefault(server, StorageTier.HDD),
                        ramLatencies.getOrDefault(server, 0), scheduler));
        buildProgress();
    }

    @Override
    public void tick(final long throughputBudget) {
        if (settled()) {
            return;
        }
        /*
         * Stop before moving anything more once the destination is dead, since a player who logged out
         * or a closed terminal can no longer receive items.
         */
        if (abortWhen != null && abortWhen.getAsBoolean()) {
            finish();
            return;
        }
        if (paused()) {
            return; // paused while waiting, it does not run down its wait either
        }
        if (waiting) {
            retryLock();
            return;
        }
        runTransferTick(throughputBudget);
    }

    @Override
    protected void onTickStart() {
        // Build the live network view once per tick; every source pulls from the same snapshot.
        tickStorage = NetworkStorage.of(level, network);
    }

    @Override
    protected long moveFromSource(final NodeUuid server, final long planned) {
        final long moved = tickStorage.pullFrom(server, key, planned, destination);
        if (moved > 0L) {
            /*
             * The moved items have left the server, so drop them from the lock: this keeps the
             * catalog from reading as over-locked to other concurrent Operations.
             */
            index.release(operationId, key, server, moved);
        }
        // Nothing moved though it is reserved there: where it is going may be full, which is why it stops if it does.
        noRoomThere = moved <= 0L && destination.insert(key, 1L, true) <= 0L;
        return moved;
    }

    private void retryLock() {
        if (++waitTicks >= waitTimeoutTicks) {
            timedOut = true;
            finish();
            return;
        }
        final long gross = index.grossAvailable(key, sourceFilter);
        if (gross >= demand && index.lockable(operationId, key, sourceFilter) < demand) {
            // Still held by another Operation: nothing to take yet, so skip the captures and the lock.
            return;
        }
        final Map<NodeUuid, StorageTier> tiers = captureTiers();
        final Map<NodeUuid, Integer> ramLatencies = captureRamLatencies();
        final Allocation plan = index.lock(operationId, key, demand, sourceFilter);
        if (plan.covers(demand) || gross < demand) {
            /*
             * Fully covered, or the contended items have left the network entirely, so full
             * coverage is no longer possible and the pull proceeds with what physically remains.
             */
            waiting = false;
            buildSources(plan, tiers, ramLatencies);
            traceLock(plan);
            if (sourcesEmpty()) {
                finish();
            }
        } else {
            index.unlock(operationId); // hold nothing while waiting (no deadlock between waiters)
        }
    }

    @Override
    protected boolean fillsServers() {
        return false;
    }

    @Override
    protected void finish() {
        if (settled()) {
            return;
        }
        waiting = false;
        index.unlock(operationId);
        index.handLocks().forget(operationId);
        if (timedOut) {
            markSettled(OperationRecord.STATUS_RESOURCE_LOCKED,
                    OperationFailure.of(HELD_BY_ANOTHER, key.displayName().getString()));
        } else if (refusedHeld) {
            markSettled(OperationRecord.STATUS_FAILED, OperationFailure.of(HELD_NOW, key.displayName().getString()));
        } else if (skippedHeld && movedTotal > 0L && movedTotal < demand) {
            markSettled(OperationRecord.STATUS_PARTIAL, OperationFailure.of(TOOK_THE_FREE,
                    String.valueOf(movedTotal), key.displayName().getString()));
        } else if (movedTotal >= demand) {
            markSettled(OperationRecord.STATUS_COMPLETED);
        } else {
            markSettled(movedTotal > 0L ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_FAILED,
                    OperationFailure.of(noRoomThere ? NO_ROOM_THERE : NOT_ENOUGH_STORED,
                            key.displayName().getString()));
        }
    }

    @Override
    public boolean isWaiting() {
        return waiting && !settled();
    }

    @Override
    public Set<StorageKey> waitsOn() {
        return isWaiting() ? Set.of(key) : Set.of();
    }

    /**
     * The machine went dark suddenly: what its destination was holding back until the end, on its way to a player, is
     * lost with it. What reached the destination tick by tick, a disk or an inventory, is there already.
     */
    @Override
    public Map<StorageKey, Long> lose() {
        if (settled()) {
            return Map.of();
        }
        final long carried = destination.dropHeld();
        finish();
        return carried > 0L ? Map.of(key, carried) : Map.of();
    }

    /* What its destination holds back until the end, on its way to a player. */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> inHand() {
        final long held = settled() ? 0L : destination.heldBack();
        return held > 0L ? Map.of(network, Map.of(key, held)) : Map.of();
    }

    public NetworkSelectOperation onSettle(final Runnable callback) {
        setOnSettle(callback);
        return this;
    }

    public NetworkSelectOperation abortWhen(final BooleanSupplier predicate) {
        this.abortWhen = predicate;
        return this;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return switch (recordType) {
            case OperationRecord.TYPE_MOVE -> ComputingOperations.MOVE;
            case OperationRecord.TYPE_DELETE -> ComputingOperations.DELETE;
            case OperationRecord.TYPE_DROP -> ComputingOperations.DROP;
            default -> ComputingOperations.SELECT;
        };
    }

    @Override
    public String askedBy() {
        return destinationLabel;
    }

    /**
     * Names where the items go when that is not whoever asked: the bus a DELETE sends them out through. The rows of
     * the Operation then say that place, while it is still counted as asked by the label it was made with.
     */
    public NetworkSelectOperation deliveringTo(final String place) {
        deliveredTo = place == null ? "" : place.strip();
        return this;
    }

    @Override
    public OperationRecord toRecord() {
        return buildRecord(status(), false);
    }

    @Override
    public OperationRecord liveRecord() {
        final byte liveStatus = settled() ? status()
                : waiting ? OperationRecord.STATUS_WAITING : OperationRecord.STATUS_PROCESSING;
        return pausedAs(buildRecord(liveStatus, true));
    }

    private OperationRecord buildRecord(final byte recordStatus, final boolean includeSubs) {
        final List<OperationRecord.MoveRow> moves = new ArrayList<>();
        final String to = deliveredTo.isEmpty() ? destinationLabel : deliveredTo;
        movedPerServer.forEach((server, moved) -> moves.add(new OperationRecord.MoveRow(nodeLabel(server), moved, to)));
        final List<OperationRecord.SubRow> subs = includeSubs ? subRows() : List.of();
        return new OperationRecord(operationId, recordType, key, demand, movedTotal,
                recordStatus, priority(), List.copyOf(moves), subs).withCause(cause());
    }
}
