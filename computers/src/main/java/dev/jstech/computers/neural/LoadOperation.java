/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * LOAD (computers/docs/design/ai.md): a machine's inference service puts a model's weights and its window into video
 * memory, the rest into system memory when it does not all fit, in the time reading the file takes at the pace of the
 * drive it is on. The model then stays resident, and is served, until it is unloaded. Saved with its Mainframe, it
 * goes on after a reload from what it had read.
 */
public final class LoadOperation implements IMachineWork, IPersistentOperation {

    private final UUID operationId;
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
    /* How long it still waits for its machine, which may come back some time after its Mainframe does. */
    private long patience;
    private boolean done;
    private byte status = OperationRecord.STATUS_PENDING;
    private OperationFailure cause = OperationFailure.NONE;

    public static final String KIND = "load";

    /* How often it looks whether its machine is still on. */
    private static final int LOOK_EVERY = 20;
    /* How long one restored waits for its machine to be loaded and up again: two minutes, a boot and a walk there. */
    private static final long WAITS_AFTER_RELOAD = 2_400L;
    private static final long BYTES_PER_MB = 1L << 20;
    private static final long TICKS_A_SECOND = 20L;

    public LoadOperation(final ServerLevel level, final NetworkUuid network, final NodeUuid machine,
                         final String machineName, final NeuralState.ModelEntry model, final Offload offload,
                         final long totalTicks, final StorageKey icon, final String label) {
        this(UUID.randomUUID(), level, network, machine, machineName, model, offload, totalTicks, icon, label);
    }

    private LoadOperation(final UUID operationId, final ServerLevel level, final NetworkUuid network,
                          final NodeUuid machine, final String machineName, final NeuralState.ModelEntry model,
                          final Offload offload, final long totalTicks, final StorageKey icon, final String label) {
        this.operationId = operationId;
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

    /** A LOAD saved by {@link #saveState}, or null when what was saved no longer reads. */
    @Nullable
    public static LoadOperation restore(final CompoundTag tag, final ServerLevel level, final NetworkUuid network) {
        final ModelFile model = ModelFile.read(tag.getString("Model"));
        if (model == null || !tag.hasUUID("Machine") || !tag.hasUUID("ModelVia")) {
            return null;
        }
        final LoadOperation load = new LoadOperation(
                tag.hasUUID(ID_KEY) ? tag.getUUID(ID_KEY) : UUID.randomUUID(), level, network,
                new NodeUuid(tag.getUUID("Machine")), tag.getString("MachineName"),
                new NeuralState.ModelEntry(new NodeUuid(tag.getUUID("ModelVia")), tag.getString("ModelPath"), model),
                new Offload(Math.max(0L, tag.getLong("Vram")), Math.max(0L, tag.getLong("Memory"))),
                tag.getLong("Total"), ModelIcons.keyOf(model), tag.getString("Label"));
        load.doneTicks = Math.max(0L, Math.min(load.totalTicks - 1L, tag.getLong("Done")));
        load.priority = OperationPriority.byId(tag.getByte("Priority"));
        load.patience = WAITS_AFTER_RELOAD;
        return load;
    }

    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, operationId);
        tag.putUUID("Machine", machine.value());
        tag.putString("MachineName", machineName);
        tag.putUUID("ModelVia", model.via().value());
        tag.putString("ModelPath", model.path());
        tag.putString("Model", model.model().write());
        tag.putLong("Vram", offload.vramBytes());
        tag.putLong("Memory", offload.memoryBytes());
        tag.putLong("Total", totalTicks);
        tag.putLong("Done", doneTicks);
        tag.putString("Label", label);
        tag.putByte("Priority", (byte) priority.id());
        return tag;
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
        final boolean last = doneTicks + 1L >= totalTicks;
        if (last || patience > 0L || doneTicks % LOOK_EVERY == 0L) {
            // Looked for once a second at most while it waits: finding a machine walks its network.
            if (patience > 0L && patience % LOOK_EVERY != 0L) {
                patience--;
                return;
            }
            final Optional<NeuralMachines.Found> there = NeuralMachines.at(level, network, machine)
                    .filter(found -> found.machine().running());
            if (there.isEmpty()) {
                if (patience > 0L) {
                    patience--;
                    return;
                }
                settle(OperationRecord.STATUS_FAILED, OperationFailure.of(NeuralTexts.MACHINE_GONE, machineName));
                return;
            }
            patience = 0L;
            if (last) {
                doneTicks = totalTicks;
                putOn(there.get());
                return;
            }
        }
        doneTicks++;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public boolean isWaiting() {
        return patience > 0L && !done;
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

    /* The log's row is of the model, by its own name whatever its icon, counted in the megabytes of it read. */
    @Override
    public OperationRecord toRecord() {
        final long megabytes = Math.max(1L, model.model().bytes() / BYTES_PER_MB);
        final long read = BigInteger.valueOf(megabytes).multiply(BigInteger.valueOf(doneTicks))
                .divide(BigInteger.valueOf(totalTicks)).longValue();
        return new OperationRecord(operationId, OperationRecord.TYPE_LOAD, icon, megabytes, read, status, priority,
                List.of(new OperationRecord.MoveRow(model.path(), megabytes, machineName)), List.of(), 0L, 0L, cause,
                "", "", model.model().name()).withQuery(AiStatements.load(model.model().name(), machineName));
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord().withStatus(done ? status : patience > 0L ? OperationRecord.STATUS_WAITING
                : OperationRecord.STATUS_PROCESSING);
    }

    /** The model it loads, with the window it loads it with. */
    public NeuralState.ModelEntry model() {
        return model;
    }

    /** The machine it loads it on. */
    public NodeUuid machine() {
        return machine;
    }

    /** The name of the machine it loads it on. */
    public String machineName() {
        return machineName;
    }

    /** How much of the model is read, in whole percent. */
    public int percent() {
        return (int) Math.min(100L, doneTicks * 100L / totalTicks);
    }

    /** Where what it takes was promised to go. */
    public Offload offload() {
        return offload;
    }

    /** How much of {@code bytes} of it is read, the whole of it coming in at one pace. */
    public long read(final long bytes) {
        return BigInteger.valueOf(bytes).multiply(BigInteger.valueOf(doneTicks))
                .divide(BigInteger.valueOf(totalTicks)).longValue();
    }

    /** How fast its drive reads it, in megabytes a second. */
    public long mbPerSecond() {
        return Math.max(1L, model.model().bytes() / BYTES_PER_MB * TICKS_A_SECOND / totalTicks);
    }

    /** How long the rest of the model takes to read, in ticks. */
    public long ticksLeft() {
        return totalTicks - doneTicks;
    }

    /*
     * The model goes where there is room for it now. Another LOAD may have taken, since this one was asked for, the
     * memory it was promised, and a machine never holds more than it has.
     */
    private void putOn(final NeuralMachines.Found there) {
        final NeuralState state = NeuralState.of(level.getServer());
        final Offload free = NeuralMachines.freeFor(state, level, network, there, model.model().id());
        final Offload placed = Offload.place(offload.bytes(), free.vramBytes(), free.memoryBytes());
        if (placed == null) {
            settle(OperationRecord.STATUS_FAILED, OperationFailure.of(NeuralTexts.DOES_NOT_FIT,
                    model.model().name(), NeuralWork.bytesText(offload.bytes()), machineName));
            return;
        }
        state.load(machine, new NeuralState.Loaded(network, model.via(), model.path(), model.model(), placed));
        CardAccount.settle(state, level, network, there);
        settle(OperationRecord.STATUS_COMPLETED, OperationFailure.NONE);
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
