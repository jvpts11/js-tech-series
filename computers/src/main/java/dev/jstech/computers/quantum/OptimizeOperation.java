/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * OPTIMIZE (computers/docs/design/quantum.md): a planner's big search, answered by a quantum computer of the network
 * rather than by the planner itself. A planner does not wait for one for ever: held too long, or its computer gone, it
 * settles unanswered, and whoever asked goes on with the plan it can make alone.
 */
public final class OptimizeOperation extends QuantumOperation {

    private final BooleanSupplier wanted;
    private final Consumer<Boolean> answered;

    /** How long it is held before whoever asked goes on without it, in ticks. */
    public static final int PATIENCE = 400;

    /**
     * @param subject  what the problem is about: the item of the craft it plans, or none for the Mainframe's own
     * @param label    who asked for it
     * @param wanted   whether whoever asked still waits for the answer; no longer, and it is let go of
     * @param answered hears whether it was answered as it settles
     */
    public OptimizeOperation(final ServerLevel level, final NetworkUuid network, final QuantumProblem problem,
                             final @Nullable StorageKey subject, final String label, final BooleanSupplier wanted,
                             final Consumer<Boolean> answered) {
        super(OperationRecord.TYPE_OPTIMIZE, level, network, problem, subject, label, PATIENCE);
        this.wanted = wanted;
        this.answered = answered;
    }

    @Override
    public String typeId() {
        return ComputingOperations.OPTIMIZE;
    }

    @Override
    protected boolean wanted() {
        return wanted.getAsBoolean();
    }

    @Override
    protected void settled(final boolean wasAnswered) {
        answered.accept(wasAnswered);
    }
}
