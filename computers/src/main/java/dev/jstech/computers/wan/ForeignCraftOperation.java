/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * An order made on another mod's network one of ours is joined to (computers/docs/AE2_AND_REFINED_STORAGE.md): an order
 * of something neither our network nor one it is federated with makes, which AE2, Refined Storage or Create's logistics
 * makes, its result brought into our network's storage as it comes. It waits on that network's own work, holding none
 * of our network's queues.
 */
public final class ForeignCraftOperation implements INetworkOperation {

    private final UUID operationId = UUID.randomUUID();
    private final IForeignSupply foreign;
    private final StorageKey key;
    private final long requested;
    private final IDataSink into;
    private OperationPriority priority = OperationPriority.DEFAULT;
    private OperationStatus status = OperationStatus.PENDING;
    private OperationFailure note = OperationFailure.NONE;
    private IForeignSupply.@Nullable Delivery delivery;
    private long brought;
    private boolean settled;

    /** What the Operation is, in the Operations tab and the log. */
    public static final String KIND = "foreign";

    ForeignCraftOperation(final IForeignSupply foreign, final StorageKey key, final long requested,
                          final IDataSink into) {
        this.foreign = Objects.requireNonNull(foreign, "foreign");
        this.key = Objects.requireNonNull(key, "key");
        this.requested = requested;
        this.into = Objects.requireNonNull(into, "into");
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return KIND;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (settled) {
            return;
        }
        if (delivery == null) {
            delivery = foreign.bring(key, requested, true, into);
            if (delivery == null) {
                give(OperationStatus.FAILED, OperationFailure.of(WanTexts.FAR_MAKES_NONE, foreign.name(),
                        key.displayName().getString()));
                return;
            }
            status = OperationStatus.PROCESSING;
            note = OperationFailure.of(WanTexts.CRAFTING_THERE, foreign.name());
        }
        final IForeignSupply.Delivery going = delivery;
        going.tick();
        brought = going.brought();
        if (brought >= requested) {
            give(OperationStatus.COMPLETED, OperationFailure.of(WanTexts.CRAFTED_THERE, foreign.name(),
                    String.valueOf(brought)));
        } else if (going.done()) {
            final OperationFailure why = going.failure() != null ? going.failure()
                    : OperationFailure.of(WanTexts.SOME_HERE, String.valueOf(brought), String.valueOf(requested));
            give(brought > 0L ? OperationStatus.COMPLETED_PARTIAL : OperationStatus.FAILED, why);
        }
    }

    @Override
    public boolean isDone() {
        return settled;
    }

    /* It waits on the other mod's network, which does the work: it holds none of this network's queues. */
    @Override
    public boolean isWaiting() {
        return !settled;
    }

    @Override
    public void abandon() {
        stop();
    }

    @Override
    public void cancel() {
        stop();
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = priority;
    }

    @Override
    public OperationRecord toRecord() {
        return new OperationRecord(operationId, OperationRecord.TYPE_CRAFT, key, requested, brought,
                (byte) status.id(), priority, List.of(), List.of(), 0L, 0L, note, KIND, foreign.name(), "");
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord();
    }

    /* Stops its job on the other network; what it already brought stays in this network's storage. */
    private void stop() {
        if (settled) {
            return;
        }
        if (delivery != null) {
            delivery.cancel();
        }
        give(OperationStatus.DISCARDED, OperationFailure.of(WanTexts.CANCELLED_BOTH, foreign.name()));
    }

    private void give(final OperationStatus ending, final OperationFailure why) {
        status = ending;
        note = why;
        settled = true;
    }
}
