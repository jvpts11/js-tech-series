/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ContextWindow;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What a TRAIN is about to teach: the model, the dataset, and how much of it the model has yet to learn, or why there
 * is nothing it can teach. A TRAIN on a machine of the network and one across a supercomputer's nodes ask the same,
 * so both are refused for the same reasons in the same words.
 *
 * @param model         the model, or null when it is refused
 * @param dataset       the dataset, or null when it is refused
 * @param tokensPerItem the tokens each sample costs
 * @param unseen        the samples the model has yet to learn
 * @param refusal       why it cannot be taught; empty when it can
 */
record Lesson(@Nullable NeuralState.ModelEntry model, @Nullable NeuralState.DatasetEntry dataset, long tokensPerItem,
              long unseen, Text refusal) {

    /** Whether there is something to teach. */
    boolean stands() {
        return refusal.isEmpty() && model != null && dataset != null;
    }

    /**
     * The lesson of the model called {@code modelName}, wherever on the network its file is, on the dataset at
     * {@code datasetPath} as the computer {@code via} reaches it.
     */
    static Lesson of(final ServerLevel level, final NetworkUuid network, final String modelName,
                     final String datasetPath, final NodeUuid via) {
        final Optional<NeuralState.ModelEntry> model = NeuralWork.findModel(level, network, modelName);
        if (model.isEmpty()) {
            return refused(NeuralTexts.NO_SUCH_MODEL.with(modelName));
        }
        if (!model.get().model().made()) {
            return refused(NeuralTexts.NOT_MADE.with(modelName, model.get().model().writtenPermille() / 10));
        }
        if (model.get().model().speaks()) {
            return refused(NeuralTexts.COMES_TRAINED.with(modelName));
        }
        final Optional<NeuralState.DatasetEntry> dataset = NeuralWork.readDataset(level, network, via, datasetPath);
        if (dataset.isEmpty()) {
            return refused(NeuralTexts.NO_SUCH_DATASET.with(datasetPath));
        }
        final Architecture architecture = model.get().model().architecture();
        final DatasetFile data = dataset.get().dataset();
        final long tokensPerItem;
        if (data.kind() == DatasetFile.Kind.ITEMS) {
            if (!architecture.generates()) {
                return refused(NeuralTexts.NOT_A_GENERATOR.with(modelName, NeuralWork.verbOf(architecture)));
            }
            tokensPerItem = AiSettings.list().tokens(data.item());
            if (tokensPerItem <= 0L) {
                return refused(NeuralTexts.NOT_ON_LIST.with(ModelIcons.nameOf(data.item())));
            }
            if (!ContextWindow.fits(tokensPerItem, model.get().model().window())) {
                return refused(NeuralTexts.WINDOW_TOO_SMALL.with(ModelIcons.nameOf(data.item()), tokensPerItem,
                        modelName, model.get().model().window()));
            }
        } else if (data.kind() == DatasetFile.Kind.CUSTOM) {
            // An add-on's own kind of dataset says what a sample costs; J's Computers knows nothing else of it.
            tokensPerItem = AiTypes.dataset(data.source()).map(type -> Math.max(1L, type.tokensPerSample()))
                    .orElse(0L);
            if (tokensPerItem <= 0L) {
                return refused(NeuralTexts.NO_SUCH_DATASET.with(datasetPath));
            }
        } else {
            if (!architecture.forecasts()) {
                return refused(NeuralTexts.NOT_A_FORECASTER.with(modelName, NeuralWork.verbOf(architecture)));
            }
            tokensPerItem = NeuralWork.TOKENS_PER_READING;
        }
        if (data.learnable() <= 0L) {
            return refused(NeuralTexts.NOTHING_IN_DATASET.with(datasetPath));
        }
        // Each sample is learned once: a dataset the model learned whole teaches it nothing until it grows.
        final long unseen = model.get().model().unseen(data);
        if (unseen <= 0L) {
            return refused(NeuralTexts.LEARNED_ALREADY.with(modelName, datasetPath));
        }
        return new Lesson(model.get(), dataset.get(), tokensPerItem, unseen, Text.EMPTY);
    }

    private static Lesson refused(final Text why) {
        return new Lesson(null, null, 0L, 0L, why);
    }
}
