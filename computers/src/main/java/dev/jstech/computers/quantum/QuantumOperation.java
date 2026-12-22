/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.QuantumDevices;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An Operation a quantum computer of the network answers (computers/docs/design/quantum.md). The Mainframe dispatches
 * it to one that is ready and whose processor is big enough; it waits its turn there, and holds while that computer is
 * warm. The work is the processor's, so it holds none of the Mainframe's queues.
 */
@TextHolder
public abstract class QuantumOperation implements IMachineWork, IQuantumWork {

    private final UUID operationId = UUID.randomUUID();
    private final ServerLevel level;
    private final NetworkUuid network;
    private final QuantumProblem problem;
    private final StorageKey subject;
    private final String label;
    private final byte type;
    /* How long it is held before it is given up, in ticks. */
    private final int patience;
    @Nullable
    private QuantumComputerBlockEntity computer;
    private String computerName = "";
    private OperationPriority priority = OperationPriority.DEFAULT;
    private byte status = OperationRecord.STATUS_PENDING;
    private OperationFailure cause = OperationFailure.NONE;
    private int held;
    private boolean done;

    /** No quantum computer of the network can take it any more. */
    public static final TextKey NO_COMPUTER = TextKey.of("jsc.operation.failure.no_quantum_computer",
            "no quantum computer on the network was ready for it");
    /** The one it was handed to warmed, or was calibrated over, and did not come back in time. */
    public static final TextKey WENT_WARM = TextKey.of("jsc.operation.failure.quantum_went_warm",
            "%s was not cold and calibrated again in time");
    /** The patience of one that is held for as long as it takes. */
    protected static final int FOR_EVER = Integer.MAX_VALUE;

    /**
     * @param type     the kind of Operation its records are of
     * @param subject  what the problem is about, or null when it is about no item: the computer itself stands for it
     * @param label    who asked for it
     * @param patience how long it is held before it is given up, in ticks
     */
    protected QuantumOperation(final byte type, final ServerLevel level, final NetworkUuid network,
                               final QuantumProblem problem, final @Nullable StorageKey subject, final String label,
                               final int patience) {
        this.type = type;
        this.level = level;
        this.network = network;
        this.problem = problem;
        this.subject = subject != null ? subject : StorageKey.of(new ItemStack(QuantumDevices.COMPUTER.get()));
        this.label = label;
        this.patience = patience;
    }

    @Override
    public final UUID operationId() {
        return operationId;
    }

    @Override
    public final QuantumProblem problem() {
        return problem;
    }

    /** The name of the computer it was handed to last, or empty before it was. */
    public final String computerName() {
        return computerName;
    }

    @Override
    public final void solved(final QuantumComputerBlockEntity by) {
        settle(OperationRecord.STATUS_COMPLETED, OperationFailure.NONE);
    }

    @Override
    public final void tick(final long throughputBudget) {
        if (done) {
            return;
        }
        if (!wanted()) {
            settle(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
            return;
        }
        if (computer != null && (computer.isRemoved() || !network.equals(computer.network())
                || !computer.holds(this))) {
            // It left the network, was taken away, or changed its processor: another one may take it.
            computer.takeBack(this);
            computer = null;
        }
        if (computer == null) {
            computer = QuantumNetwork.of(level).takerOf(network, problem);
            if (computer != null) {
                computer.hand(this);
            }
        }
        if (computer != null) {
            computerName = computer.hostname();
        }
        final boolean moving = computer != null && computer.ready();
        status = moving ? OperationRecord.STATUS_PROCESSING : OperationRecord.STATUS_WAITING;
        held = moving ? 0 : Math.min(held + 1, FOR_EVER - 1);
        if (held > patience) {
            settle(OperationRecord.STATUS_FAILED, computer == null ? OperationFailure.of(NO_COMPUTER)
                    : OperationFailure.of(WENT_WARM, computerName));
        }
    }

    @Override
    public final boolean isDone() {
        return done;
    }

    @Override
    public final boolean isWaiting() {
        return !done && status == OperationRecord.STATUS_WAITING;
    }

    @Override
    public final void abandon() {
        settle(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
    }

    @Override
    public final void cancel() {
        settle(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
    }

    @Override
    public final OperationPriority priority() {
        return priority;
    }

    @Override
    public final void setPriority(final OperationPriority priority) {
        this.priority = priority == null ? OperationPriority.DEFAULT : priority;
    }

    @Override
    public final String askedBy() {
        return label;
    }

    /** How far on its processor is with it, from 0 to 1. */
    public final double progress() {
        return status == OperationRecord.STATUS_COMPLETED ? 1.0 : computer == null ? 0.0 : computer.progress(this);
    }

    @Override
    public final OperationRecord toRecord() {
        return new OperationRecord(operationId, type, subject, problem.choices(),
                Math.round(problem.choices() * progress()), status, priority,
                List.of(new OperationRecord.MoveRow(about(), problem.qubits(), computerName)), List.of(), 0L, 0L,
                cause);
    }

    @Override
    public final OperationRecord liveRecord() {
        return toRecord();
    }

    /** The level it runs in. */
    protected final ServerLevel level() {
        return level;
    }

    /** What the log says its problem is. */
    protected String about() {
        return problem.kind().word();
    }

    /** Whether whoever asked still waits for the answer; no longer, and it is let go of. */
    protected boolean wanted() {
        return true;
    }

    /** Hears, once, whether it was answered, as it settles. */
    protected abstract void settled(boolean answered);

    private void settle(final byte as, final OperationFailure why) {
        if (done) {
            return;
        }
        done = true;
        status = as;
        cause = why;
        if (computer != null) {
            computer.takeBack(this);
        }
        settled(as == OperationRecord.STATUS_COMPLETED);
    }
}
