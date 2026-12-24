/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A multi-tick network Operation the Mainframe advances over time: a SELECT, INSERT or DELETE that has been decomposed into SubOperations and streams its items respecting storage latency and the Mainframe's orchestration budget.
 */
public interface INetworkOperation {

    /** The identity views and commands address this Operation by while it is in flight. */
    UUID operationId();

    /** The registered Operation type this is an instance of, such as {@code jsc:select}. */
    String typeId();

    /**
     * True when this Operation must leave no log entry, statistics or lifecycle event of its own when it
     * settles: a placeholder that turned into another Operation, which carries the record instead.
     */
    default boolean silent() {
        return false;
    }

    void tick(long throughputBudget);

    boolean isDone();

    default boolean isWaiting() {
        return false;
    }

    /**
     * Has what it makes handed to {@code to} as it is made, rather than put in its network's storage, where any other
     * Operation could take it: what a craft made for a federated network's order is that order's. Answers whether it
     * will; an Operation that makes nothing, or makes it no way it can hand on, answers false and stores it as ever.
     */
    default boolean deliverResultTo(final IDataSink to) {
        return false;
    }

    /**
     * Settles the Operation early because the engine can no longer run it (a power-off, a lost network):
     * whatever it held goes back, and it reports how far it got.
     */
    void abandon();

    /**
     * Settles the Operation early because somebody chose to stop it (a task manager, the command prompt):
     * the same clean-up as {@link #abandon()}, but the record reads DISCARDED so the log tells the two apart.
     */
    void cancel();

    /**
     * Pauses the Operation, or lets it go on from where it stopped: paused, nothing new starts (no step begins and
     * no machine is fed), what its machines already hold is finished and counted, what it reserved stays reserved,
     * and it never times out. Returns whether it can be paused; most Operations, which settle in a moment, cannot.
     */
    default boolean pause(final boolean paused) {
        return false;
    }

    /** Whether it is paused ({@link #pause}). */
    default boolean paused() {
        return false;
    }

    /**
     * Settles the Operation early because the machine running it went dark suddenly: what it was carrying (in the
     * memory buffer, on its way to a disk or to an inventory) is lost rather than handed back, and the rest is let go
     * of as {@link #abandon()} lets it go. What stays where it was, in storage or in a machine in the world, stays.
     *
     * @return what was lost, by kind; nothing for an Operation that carries nothing, or has settled already
     */
    default Map<StorageKey, Long> lose() {
        abandon();
        return Map.of();
    }

    /**
     * What it has in hand now, out of the place it came from and not yet where it goes, and saves nowhere itself: by
     * the network whose storage it goes back to if the Operation is never heard of again. The world's save writes it
     * down, so a world closed in the middle of it comes back with nothing missing.
     */
    default Map<NetworkUuid, Map<StorageKey, Long>> inHand() {
        return Map.of();
    }

    /**
     * Settles the Operation because its machine leaves the world, unloaded or with the world itself: what it has in
     * hand is answered for the caller to keep, and nobody is given any of it back, since whoever it came from may have
     * been saved already. One with nothing in hand is let go of as {@link #abandon()} lets it go.
     */
    default Map<NetworkUuid, Map<StorageKey, Long>> handOver() {
        final Map<NetworkUuid, Map<StorageKey, Long>> hand = inHand();
        if (hand.isEmpty()) {
            abandon();
        } else {
            lose();
        }
        return hand;
    }

    /**
     * Whether the Operation, still running, is moving items through the storage node {@code node}: when that node
     * leaves the network, the network has split under it.
     */
    default boolean reaches(final NodeUuid node) {
        return false;
    }

    /** The level the Mainframe schedules this Operation at; {@link OperationPriority#DEFAULT} unless changed. */
    OperationPriority priority();

    /** Changes the scheduling level; takes effect on the next tick, so a queued Operation can be bumped. */
    void setPriority(OperationPriority priority);

    OperationRecord toRecord();

    /** Who asked for it, the name the asker gave (a terminal's machine, a job), or empty where none did. */
    default String askedBy() {
        return "";
    }

    OperationRecord liveRecord();

    /** What it waits for because other Operations hold it; nothing for one that waits for nothing held. */
    default Set<StorageKey> waitsOn() {
        return Set.of();
    }

    /** The holds of the index's lock table that are its own, beside the one under its own id. */
    default List<UUID> ownHolds() {
        return List.of();
    }

    /**
     * Gives up as the one a deadlock with the Operation {@code with} names to give way: lets go of what it holds and
     * ends RESOURCE_LOCKED; whether it could, for one that holds while it waits.
     */
    default boolean deadlocked(final String with) {
        return false;
    }
}
