/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;

/**
 * LOAD (computers/docs/design/ai.md): a machine's inference service puts a model's weights and its window into video
 * memory, the rest into system memory when it does not all fit, in the time reading the file at its disk's speed takes.
 * The model then stays resident, and is served, until it is unloaded.
 */
public final class LoadOperation implements IMachineWork {

    private final UUID operationId = UUID.randomUUID();
    private final ServerLevel level;
    private final NetworkUuid network;
    private final NodeUuid machine;
    private final String machineName;
    private final NeuralState.ModelEntry model;
    private final Offload offload;
    private final long totalTicks;
    private final StorageKey icon;
    private final String label;
    private OperationPriority priority = OperationPriority.DEFAULT;
    private long doneTicks;
    private boolean done;
    private byte status = OperationRecord.STATUS_PENDING;
    private OperationFailure cause = OperationFailure.NONE;

    /* How often it looks whether its machine is still on. */
    private static final int LOOK_EVERY = 20;

    public LoadOperation(final ServerLevel level, final NetworkUuid network, final NodeUuid machine,
                         final String machineName, final NeuralState.ModelEntry model, final Offload offload,
                         final long totalTicks, final StorageKey icon, final String label) {
        this.level = level;
        this.network = network;
        this.machine = machine;
        this.machineName = machineName;
        this.model = model;
        this.offload = offload;
        this.totalTicks = Math.max(1L, totalTicks);
        this.icon = icon;
        this.label = label;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.LOAD;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done) {
            return;
        }
        status = OperationRecord.STATUS_PROCESSING;
        if (doneTicks % LOOK_EVERY == 0 && NeuralMachines.at(level, network, machine)
                .filter(found -> found.machine().running()).isEmpty()) {
            settle(OperationRecord.STATUS_FAILED, OperationFailure.of(NeuralTexts.MACHINE_GONE, machineName));
            return;
        }
        if (++doneTicks >= totalTicks) {
            NeuralState.of(level.getServer()).load(machine,
                    new NeuralState.Loaded(network, model.via(), model.path(), model.model(), offload));
            settle(OperationRecord.STATUS_COMPLETED, OperationFailure.NONE);
        }
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public void abandon() {
        settle(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
    }

    @Override
    public void cancel() {
        settle(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = priority == null ? OperationPriority.DEFAULT : priority;
    }

    @Override
    public String askedBy() {
        return label;
    }

    @Override
    public OperationRecord toRecord() {
        final long permille = Math.min(1_000L, doneTicks * 1_000L / totalTicks);
        return new OperationRecord(operationId, OperationRecord.TYPE_LOAD, icon, 1_000L, permille, status, priority,
                List.of(new OperationRecord.MoveRow(model.path(), 1L, machineName)), List.of(), 0L, 0L, cause);
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord().withStatus(done ? status : OperationRecord.STATUS_PROCESSING);
    }

    private void settle(final byte how, final OperationFailure why) {
        if (done) {
            return;
        }
        status = how;
        cause = why;
        done = true;
    }
}
