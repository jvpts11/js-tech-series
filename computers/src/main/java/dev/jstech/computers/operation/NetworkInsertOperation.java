/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.block.part.ExternalStorageBusPart;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.index.Allocation;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.operation.index.StorageAllocator;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.operation.ILatencyScheduler;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A multi-tick INSERT: writes an item into the network's servers over time, the inverse of a SELECT. It fills the fastest-tier servers first, up to each server's free space.
 */
@TextHolder
public final class NetworkInsertOperation extends AbstractTransferOperation {

    /** Wrote as much of it as would go, and the servers had no room for the rest. */
    private static final TextKey NO_ROOM = TextKey.of("jsc.operation.failure.no_room",
            "the network had no room left for the %s");

    private final String sourceLabel;
    private final NetworkIndex index;
    /* What one of the thing written weighs, as the index counts the room it takes. */
    private final long unitWeight;
    private final UUID operationId = UUID.randomUUID();
    /* Whether what it had not written yet went with a machine that went dark, leaving nothing to give back. */
    private boolean lost;
    /* What it had no room for here, kept on a federated network that lets it, while that is under way. */
    @Nullable
    private INetworkOperation overflow;
    private long sentFar;
    /* How much of what it sent far found no room there either, heard once that is over. */
    private long backFromFar;

    public NetworkInsertOperation(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                  final long demand, final String sourceLabel, final NetworkIndex index,
                                  @Nullable final ILatencyScheduler scheduler) {
        this(level, network, key, demand, sourceLabel, index, scheduler, null, null);
    }

    /**
     * The same, filling {@code preferred} first as far as it has room, the rest as any write goes: what goes back to
     * the server it came from lands there when it can.
     */
    public NetworkInsertOperation(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                  final long demand, final String sourceLabel, final NetworkIndex index,
                                  @Nullable final ILatencyScheduler scheduler, @Nullable final NodeUuid preferred) {
        this(level, network, key, demand, sourceLabel, index, scheduler, preferred, null);
    }

    /**
     * The same, handing what finds no room on any of the network's storage to {@code overflowTo}, a federated network
     * that keeps it, when one does; the write is over when that is.
     */
    public NetworkInsertOperation(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                  final long demand, final String sourceLabel, final NetworkIndex index,
                                  @Nullable final ILatencyScheduler scheduler, @Nullable final NodeUuid preferred,
                                  @Nullable final IOverflow overflowTo) {
        super(level, network, key, demand);
        this.sourceLabel = sourceLabel;
        this.index = index;
        this.unitWeight = Math.max(1L, key.weight(1L));

        /*
         * Choose where to write: the storage of the highest priority first, then the fastest-tier servers, up to each
         * one's free space. An external inventory whose bus will not take the item is no place for it.
         */
        final List<ItemLocation> free = index.roomFor(level, network, key, demand);
        final Map<NodeUuid, StorageTier> tiers = new HashMap<>();
        final Map<NodeUuid, Integer> ramLatencies = new HashMap<>();
        for (final ItemLocation room : free) {
            tiers.put(room.server(), room.tier());
            ramLatencies.put(room.server(), NetworkIndex.serverRamLatencyTicks(level, room.server()));
        }
        final Allocation plan = preferred == null ? StorageAllocator.allocateByPriority(free, demand)
                : preferring(free, demand, preferred);
        // Kept until it is written, so another INSERT meanwhile goes where there is room beside it.
        index.reserveRoom(operationId, plan.perServer(), unitWeight);
        plan.perServer().forEach((server, quantity) ->
                addSource(server, quantity, tiers.getOrDefault(server, StorageTier.HDD),
                        ramLatencies.getOrDefault(server, 0), scheduler));
        // What no storage of the network has room for goes to a federated network that keeps it, if one does.
        final long unplaced = demand - plan.allocated();
        if (unplaced > 0L && overflowTo != null) {
            overflow = overflowTo.keep(key, unplaced, left -> backFromFar = left);
            sentFar = overflow == null ? 0L : unplaced;
        }
        buildProgress();
        if (sourcesEmpty() && overflow == null) {
            finish(); // the network is full, nothing written
        }
    }

    @Override
    public void tick(final long throughputBudget) {
        if (settled()) {
            return;
        }
        // With nothing to write here it only waits on what it sent far; with its writes done, finish() waits so too.
        if (sourcesEmpty()) {
            finish();
            return;
        }
        runTransferTick(throughputBudget);
    }

    @Override
    public void cancel() {
        callBackFromFar();
        super.cancel();
    }

    @Override
    public void abandon() {
        callBackFromFar();
        super.abandon();
    }

    @Override
    protected long moveFromSource(final NodeUuid server, final long planned) {
        final long written = write(server, planned);
        if (written > 0L) {
            index.wroteRoom(operationId, server, written * unitWeight);
        }
        return written;
    }

    private long write(final NodeUuid server, final long planned) {
        final ServerStore store = storeOf(server);
        if (store != null) {
            return store.insert(key, planned);
        }
        final ExternalStorageBusPart external = ExternalStores.find(level, server);
        return external == null ? 0L : external.give(key, planned);
    }

    /* The room on {@code preferred} first, as much of the demand as it takes, then the rest by priority. */
    private static Allocation preferring(final List<ItemLocation> free, final long demand, final NodeUuid preferred) {
        final Map<NodeUuid, Long> plan = new LinkedHashMap<>();
        final List<ItemLocation> others = new ArrayList<>(free.size());
        long left = demand;
        for (final ItemLocation room : free) {
            if (room.server().equals(preferred) && left > 0L) {
                final long take = Math.min(left, room.quantity());
                plan.merge(room.server(), take, Long::sum);
                left -= take;
            } else {
                others.add(room);
            }
        }
        final Allocation rest = StorageAllocator.allocateByPriority(others, left);
        rest.perServer().forEach((server, quantity) -> plan.merge(server, quantity, Long::sum));
        return new Allocation(plan, demand - left + rest.allocated());
    }

    /* What it put away: written here, and kept on the federated network once that is over. */
    private long stored() {
        final long far = overflow != null && overflow.isDone() ? Math.max(0L, sentFar - backFromFar) : 0L;
        return movedTotal + far;
    }

    /* Calls back what it sent far, which then comes back to it, before it settles early. */
    private void callBackFromFar() {
        if (overflow != null && !overflow.isDone()) {
            overflow.cancel();
        }
    }

    @Nullable
    private ServerStore storeOf(final NodeUuid server) {
        return NetworkSystem.get(level).locationOf(server)
                .map(loc -> Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host
                        ? host.getServerStorage(loc.slot()) : null)
                .orElse(null);
    }

    @Override
    protected void finish() {
        index.letRoomGo(operationId); // it writes nothing more here, whether what it sent far is over or not
        if (overflow != null && !overflow.isDone() && !lost) {
            return; // what it sent far is still on its way: it settles once that is over
        }
        final long stored = stored();
        if (stored >= demand) {
            markSettled(OperationRecord.STATUS_COMPLETED);
            return;
        }
        markSettled(stored > 0L ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_FAILED,
                OperationFailure.of(NO_ROOM, key.displayName().getString()));
    }

    public NetworkInsertOperation onSettle(final Runnable callback) {
        setOnSettle(callback);
        return this;
    }

    public long writtenTotal() {
        return movedTotal;
    }

    /**
     * What it was handed and did not put away, here or on a federated network, which goes back where it came from;
     * nothing once it was lost.
     */
    public long leftover() {
        return lost ? 0L : Math.max(0L, demand - stored());
    }

    /**
     * The machine went dark suddenly: what it had not written yet, taken from wherever it came, is lost with it, so
     * whoever waits on it finds nothing left over to give back.
     */
    @Override
    public Map<StorageKey, Long> lose() {
        if (settled()) {
            return Map.of();
        }
        final long carried = leftover();
        lost = true;
        finish();
        return carried > 0L ? Map.of(key, carried) : Map.of();
    }

    /* What it has not written yet; what it sent far is in the hands of the Operation that takes it there. */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> inHand() {
        final long far = overflow != null && !overflow.isDone() ? sentFar : 0L;
        final long left = settled() ? 0L : leftover() - far;
        return left > 0L ? Map.of(network, Map.of(key, left)) : Map.of();
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.INSERT;
    }

    @Override
    public String askedBy() {
        return sourceLabel;
    }

    @Override
    public OperationRecord toRecord() {
        return buildRecord(status(), false);
    }

    @Override
    public OperationRecord liveRecord() {
        return pausedAs(buildRecord(settled() ? status() : OperationRecord.STATUS_PROCESSING, true));
    }

    private OperationRecord buildRecord(final byte recordStatus, final boolean includeSubs) {
        final List<OperationRecord.MoveRow> moves = new ArrayList<>();
        movedPerServer.forEach((server, written) ->
                moves.add(new OperationRecord.MoveRow(sourceLabel, written, nodeLabel(server))));
        final List<OperationRecord.SubRow> subs = includeSubs ? subRows() : List.of();
        return new OperationRecord(operationId, OperationRecord.TYPE_INSERT, key, demand, movedTotal,
                recordStatus, priority(), List.copyOf(moves), subs).withCause(cause());
    }
}
