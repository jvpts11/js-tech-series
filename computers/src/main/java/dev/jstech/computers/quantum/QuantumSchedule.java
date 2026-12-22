/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The order a Mainframe's waiting Operations run in, as a quantum computer of its network chose it
 * (computers/docs/design/quantum.md): among those of one priority, the ones with the least left to do first, so the
 * whole line has the shortest wait. A Mainframe without one runs them in the order they came. The priorities stay the
 * player's, and an Operation that has waited long still rises as it always does.
 */
public final class QuantumSchedule {

    private final MainframeBlockEntity mainframe;
    /* The place each Operation was given in the last order; those that came since run after them, as they came. */
    private final Map<INetworkOperation, Integer> places = new IdentityHashMap<>();
    @Nullable
    private OptimizeOperation asked;

    /** How often a line is looked at to be ordered again, in ticks. */
    public static final int EVERY = 100;
    private static final int LAST = Integer.MAX_VALUE;

    public QuantumSchedule(final MainframeBlockEntity mainframe) {
        this.mainframe = mainframe;
    }

    /** The place {@code operation} was given; the last for one the order does not know. */
    public int placeOf(final INetworkOperation operation) {
        return places.getOrDefault(operation, LAST);
    }

    /** Whether there is an order to follow. */
    public boolean ordered() {
        return !places.isEmpty();
    }

    /**
     * Has {@code ready}, the Operations ready for the Mainframe's {@code slots} queues, ordered, when more of them wait
     * than it has queues for, there is not one being chosen already, and a quantum computer takes the problem.
     */
    public void consider(final List<INetworkOperation> ready, final int slots, final long now) {
        places.keySet().removeIf(INetworkOperation::isDone);
        if (now % EVERY != 0L || asked != null && !asked.isDone() || ready.size() <= slots
                || !(mainframe.getLevel() instanceof ServerLevel level)) {
            return;
        }
        final QuantumProblem problem = new QuantumProblem(QuantumProblem.Kind.SCHEDULE, ready.size());
        if (!problem.worthIt() || QuantumNetwork.of(level).takerOf(mainframe.networkUuid(), problem) == null) {
            return;
        }
        final List<INetworkOperation> line = List.copyOf(ready);
        asked = mainframe.submitNeural((lvl, network) -> new OptimizeOperation(lvl, network, problem, null,
                mainframe.hostname(), () -> true, answered -> {
                    if (answered) {
                        order(line);
                    }
                }));
    }

    private void order(final List<INetworkOperation> line) {
        final List<INetworkOperation> left = new ArrayList<>();
        final Map<INetworkOperation, Long> toDo = new IdentityHashMap<>();
        for (final INetworkOperation operation : line) {
            if (!operation.isDone()) {
                left.add(operation);
                final OperationRecord record = operation.liveRecord();
                toDo.put(operation, Math.max(0L, record.requested() - record.moved()));
            }
        }
        left.sort(Comparator.comparingLong(toDo::get));
        places.clear();
        for (final INetworkOperation operation : left) {
            places.put(operation, places.size());
        }
    }
}
