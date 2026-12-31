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
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.slurry.ISlurryWork;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobWork;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.slurry.SlurryTexts;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
    /*
     * A job's detail read back: the model's computer and path, then the dataset's. A file's name may hold the
     * separator itself, so the two computers' ids, whose shape no path has, say where each path ends.
     */
    private static final Pattern DETAIL = Pattern.compile("([0-9a-fA-F-]{36})\\|(.*?)\\|([0-9a-fA-F-]{36})\\|(.*)");

    private SupercomputerTraining() {
    }

    /**
     * Sends a TRAIN of the model called {@code modelName} on the dataset at {@code datasetPath}, as node {@code via}
     * reaches it, to {@code hub}'s queue on {@code nodes} nodes; refused, saying why, when the model or the dataset is
     * not there, when there is nothing in it the model can learn, and when the queue already has the same TRAIN: the
     * second would find it all learned and give the machine's time for nothing.
     */
    public static Slurry.Submission run(final ServerLevel level, final NetworkUuid network,
                                        final HbwInterfaceBlockEntity hub, final String modelName,
                                        final String datasetPath, final NodeUuid via, final int nodes,
                                        @Nullable final UUID owner) {
        final Lesson lesson = Lesson.of(level, network, modelName, datasetPath, via);
        if (!lesson.stands()) {
            return Slurry.Submission.refused(Slurry.Refusal.NOTHING_TO_WORK_ON, lesson.refusal());
        }
        final NeuralState.ModelEntry model = lesson.model();
        final int used = Math.max(1, nodes);
        final double seconds = (double) TrainWork.work(lesson.unseen(), lesson.tokensPerItem())
                / (TOKENS_PER_NODE_SECOND * used);
        final String detail = String.join(SEPARATOR, model.via().value().toString(), model.path(),
                via.value().toString(), lesson.dataset().path());
        for (final SlurryJob job : Slurry.jobs(level, network)) {
            if (job.kind() == JobKind.TRAIN && !job.state().over() && job.detail().equals(detail)) {
                return Slurry.Submission.refused(Slurry.Refusal.QUEUED_ALREADY,
                        SlurryTexts.QUEUED_ALREADY.with(job.id()));
            }
        }
        return Slurry.submit(level, network, hub, JobKind.TRAIN, model.model().name(), used,
                JobWork.of(used, Math.max(1.0, seconds)), detail, owner);
    }

    private static void finished(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
        final Matcher files = DETAIL.matcher(job.detail());
        if (!files.matches()) {
            return;
        }
        final NodeUuid modelVia;
        final NodeUuid datasetVia;
        try {
            modelVia = new NodeUuid(UUID.fromString(files.group(1)));
            datasetVia = new NodeUuid(UUID.fromString(files.group(3)));
        } catch (final IllegalArgumentException unreadable) {
            return;
        }
        final String modelPath = files.group(2);
        final String datasetPath = files.group(4);
        final ModelFile model = NeuralFiles.read(level, network, modelVia, modelPath).map(ModelFile::read)
                .orElse(null);
        final DatasetFile dataset = NeuralFiles.read(level, network, datasetVia, datasetPath).map(DatasetFile::read)
                .orElse(null);
        // The machine's time is spent whatever happens, so what came of it for nothing is said in the network's log.
        if (model == null) {
            warn(level, network, NeuralTexts.FILE_GONE.with(modelPath));
            return;
        }
        if (dataset == null) {
            warn(level, network, NeuralTexts.NO_SUCH_DATASET.with(datasetPath));
            return;
        }
        final ModelFile trained = model.trainedOn(dataset, model.parent());
        if (!NeuralFiles.write(level, network, modelVia, modelPath, trained.write())) {
            warn(level, network, NeuralTexts.NOT_WRITTEN.with(modelPath));
            return;
        }
        NeuralState.of(level.getServer()).seeModel(network, modelVia, modelPath, trained);
        if (trained.collapsed()) {
            // Whoever sent the job watched the model collapse.
            if (job.owner().isPresent()) {
                JscEvents.award(level.getServer(), job.owner().get(), JscEvents.MODEL_COLLAPSE, null);
            } else {
                JscEvents.awardActing(level, JscEvents.MODEL_COLLAPSE, null);
            }
        }
    }

    private static void warn(final ServerLevel level, final NetworkUuid network, final Text why) {
        NetworkEvents.record(level, network, EventLevel.WARN, null, "", why);
    }
}
