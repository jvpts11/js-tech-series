/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.TrainWork;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.slurry.ISlurryWork;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobWork;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * A TRAIN in a supercomputer's Slurry queue (computers/docs/design/ai.md): a model taught a dataset's item across the
 * nodes and their cards, a job like any other in the queue, which writes the model's next generation when it is done.
 * The job carries where the model and the dataset are; their files are read again when it ends.
 */
public final class SupercomputerTraining {

    /** The nodes a TRAIN takes unless it is told. */
    public static final int NODES = 16;
    /** The tokens a reference node, five teraflops, trains with each second. */
    public static final long TOKENS_PER_NODE_SECOND = 50_000L;
    /** What a TRAIN does when its job is done: the model learns the dataset's item. */
    public static final ISlurryWork WORK = SupercomputerTraining::finished;

    private static final String SEPARATOR = "|";

    private SupercomputerTraining() {
    }

    /**
     * Sends a TRAIN of the model called {@code modelName} on the dataset at {@code datasetPath}, as node {@code via}
     * reaches it, to {@code hub}'s queue on {@code nodes} nodes; null when the model or the dataset cannot be found or
     * read, or the item is off the AI's list.
     */
    @Nullable
    public static Slurry.Submission run(final ServerLevel level, final NetworkUuid network,
                                        final HbwInterfaceBlockEntity hub, final String modelName,
                                        final String datasetPath, final NodeUuid via, final int nodes,
                                        @Nullable final UUID owner) {
        final Optional<NeuralState.ModelEntry> model = NeuralWork.findModel(level, network, modelName);
        final Optional<NeuralState.DatasetEntry> dataset = NeuralWork.readDataset(level, network, via, datasetPath);
        if (model.isEmpty() || dataset.isEmpty() || !model.get().model().made()) {
            return null;
        }
        final DatasetFile data = dataset.get().dataset();
        final long tokensPerItem = data.kind() == DatasetFile.Kind.ITEMS ? AiSettings.list().tokens(data.item())
                : NeuralWork.TOKENS_PER_READING;
        // Each sample is learned once: a dataset the model learned whole sends no job.
        final long unseen = model.get().model().unseen(data);
        if (tokensPerItem <= 0L || unseen <= 0L) {
            return null;
        }
        final int used = Math.max(1, nodes);
        final double seconds = (double) TrainWork.work(unseen, tokensPerItem) / (TOKENS_PER_NODE_SECOND * used);
        final String detail = String.join(SEPARATOR, model.get().via().value().toString(), model.get().path(),
                via.value().toString(), datasetPath);
        return Slurry.submit(level, network, hub, JobKind.TRAIN, model.get().model().name(), used,
                JobWork.of(used, Math.max(1.0, seconds)), detail, owner);
    }

    private static void finished(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
        final String[] parts = job.detail().split("\\|", -1);
        if (parts.length != 4) {
            return;
        }
        final NodeUuid modelVia;
        final NodeUuid datasetVia;
        try {
            modelVia = new NodeUuid(UUID.fromString(parts[0]));
            datasetVia = new NodeUuid(UUID.fromString(parts[2]));
        } catch (final IllegalArgumentException unreadable) {
            return;
        }
        final ModelFile model = NeuralFiles.read(level, network, modelVia, parts[1]).map(ModelFile::read)
                .orElse(null);
        final DatasetFile dataset = NeuralFiles.read(level, network, datasetVia, parts[3]).map(DatasetFile::read)
                .orElse(null);
        if (model == null || dataset == null) {
            return;
        }
        final ModelFile trained = model.trainedOn(dataset, model.parent());
        if (NeuralFiles.write(level, network, modelVia, parts[1], trained.write())) {
            NeuralState.of(level.getServer()).seeModel(network, modelVia, parts[1], trained);
            if (trained.collapsed()) {
                // Whoever sent the job watched the model collapse.
                if (job.owner().isPresent()) {
                    JscEvents.award(level.getServer(), job.owner().get(), JscEvents.MODEL_COLLAPSE, null);
                } else {
                    JscEvents.awardActing(level, JscEvents.MODEL_COLLAPSE, null);
                }
            }
        }
    }
}
