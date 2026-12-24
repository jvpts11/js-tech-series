/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.engine.nextgre.NextgreEngine;
import dev.jstech.computers.machine.ItemNames;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.program.iql.IqlAiStatement;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Runs the AI's IQL statements (computers/docs/design/ai.md) through the AI's one door, {@link NeuralWork}: the same
 * work the Neural Manager and Σ# ask for, answered the same way. A path with no host in it is on the disks of the
 * machine that ran the statement, or the Mainframe's for a job.
 */
public final class IqlAiRunner {

    private IqlAiRunner() {
    }

    /** Runs {@code statement} on {@code mainframe}'s network, for the machine {@code asking} (null for a job). */
    public static NeuralWork.Outcome run(final MainframeBlockEntity mainframe, final IqlAiStatement statement,
                                         @Nullable final NodeUuid asking, final String label) {
        final NodeUuid via = asking != null ? asking : mainframe.nodeUuid();
        final String by = label.isEmpty() ? MoveLabels.IQL : label;
        final NeuralWork.Outcome done = switch (statement.verb()) {
            case SAMPLE -> sample(mainframe, statement, via, by);
            case TRAIN -> NeuralWork.train(mainframe, statement.model(), statement.path(), via, statement.machine(),
                    statement.checkpointTicks(), by);
            case INFER -> {
                final StorageKey key = keyOf(mainframe, statement.item());
                yield key == null ? NeuralWork.Outcome.refused(NeuralTexts.NOT_ON_LIST.with(statement.item()))
                        : NeuralWork.infer(mainframe, key, statement.quantity(),
                                statement.model().isEmpty() ? null : statement.model(), statement.into(), by);
            }
            case LOAD -> NeuralWork.load(mainframe, statement.model(), statement.machine(), statement.quantity(), by);
            case UNLOAD -> NeuralWork.unload(mainframe, statement.model(), statement.machine());
        };
        if (done.operation() != null) {
            done.operation().setPriority(statement.priority());
        }
        return done;
    }

    private static NeuralWork.Outcome sample(final MainframeBlockEntity mainframe, final IqlAiStatement statement,
                                             final NodeUuid via, final String by) {
        if (statement.source() == IqlAiStatement.Source.PLANS) {
            final long timed = mainframe.runningEngine() instanceof NextgreEngine nextgre
                    ? nextgre.timedPlans(mainframe) : 0L;
            return NeuralWork.samplePlans(mainframe, statement.item(), timed, via, statement.path(), by);
        }
        final StorageKey key = keyOf(mainframe, statement.item());
        if (key == null) {
            return NeuralWork.Outcome.refused(NeuralTexts.NOTHING_TO_SAMPLE.with(statement.item()));
        }
        return statement.source() == IqlAiStatement.Source.STOCK
                ? NeuralWork.sampleStock(mainframe, key, via, statement.path(), by)
                : NeuralWork.sample(mainframe, key, statement.quantity(), statement.from(), via, statement.path(), by);
    }

    /* The item a statement names, by its id or by the name the game shows, what the network holds first. */
    @Nullable
    private static StorageKey keyOf(final MainframeBlockEntity mainframe, final String item) {
        final StorageKey byId = StorageKey.byName(item);
        if (byId != null || mainframe.networkUuid() == null || !(mainframe.getLevel() instanceof ServerLevel level)) {
            return byId;
        }
        return ItemNames.exactly(item, NetworkStorage.of(level, mainframe.networkUuid()).query());
    }
}
