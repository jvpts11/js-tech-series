/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the AI's Operations say, as they answer and as they fail (computers/docs/design/ai.md). */
@TextHolder
public final class NeuralTexts {

    public static final TextKey NOT_ON_LIST = TextKey.of("jsc.neural.not_on_list",
            "%s is not on the AI's list: it cannot be generated");
    public static final TextKey NO_SUCH_MODEL = TextKey.of("jsc.neural.no_such_model", "No model called %s");
    public static final TextKey NO_SUCH_ARCHITECTURE = TextKey.of("jsc.neural.no_such_architecture",
            "No such architecture on this server");
    public static final TextKey NO_SUCH_DATASET = TextKey.of("jsc.neural.no_such_dataset", "No dataset at %s");
    public static final TextKey WAITS_TO_WRITE = TextKey.of("jsc.neural.waits_to_write",
            "Trained, and waiting to write %s");
    public static final TextKey NOT_A_DATASET = TextKey.of("jsc.neural.not_a_dataset",
            "%s holds no dataset of items to train on");
    public static final TextKey NOT_MADE = TextKey.of("jsc.neural.not_made",
            "%s is still being written (%s%%)");
    public static final TextKey NO_LOADED_MODEL = TextKey.of("jsc.neural.no_loaded_model",
            "No loaded model knows %s: load one that does");
    public static final TextKey DOES_NOT_KNOW = TextKey.of("jsc.neural.does_not_know",
            "%s does not know %s: TRAIN it on samples of it first");
    public static final TextKey HX1_NEEDS_SERVICE = TextKey.of("jsc.neural.hx1_needs_service",
            "The Tallas HX1 in %s knows %s, but the computer has nothing to serve it: install an inference service,"
                    + " as vServe, or an AI framework there");
    public static final TextKey SERVES_AS_LOADED = TextKey.of("jsc.neural.serves_as_loaded",
            "%s is still in the memory of %s as it was: LOAD it again to use what it learned");
    public static final TextKey WINDOW_TOO_SMALL = TextKey.of("jsc.neural.window_too_small",
            "%s takes %s tokens, more than the window of %s (%s)");
    public static final TextKey NOTHING_TO_SAMPLE = TextKey.of("jsc.neural.nothing_to_sample",
            "Nothing of %s to sample there");
    public static final TextKey NOT_WRITTEN = TextKey.of("jsc.neural.not_written", "Could not write %s");
    public static final TextKey FILE_GONE = TextKey.of("jsc.neural.file_gone",
            "The model at %s is gone, so what it learned was lost");
    public static final TextKey NOT_WRITTEN_GIVEN_BACK = TextKey.of("jsc.neural.not_written_given_back",
            "Could not write %s: the %s items read went back to storage");
    public static final TextKey NOT_WRITTEN_SOME_WAIT = TextKey.of("jsc.neural.not_written_some_wait",
            "Could not write %s: %s of the items read went back to storage, and %s go back as soon as there is room");
    public static final TextKey NOTHING_IN_DATASET = TextKey.of("jsc.neural.nothing_in_dataset",
            "%s holds nothing to learn from");
    public static final TextKey PATH_TAKEN = TextKey.of("jsc.neural.path_taken",
            "%s holds something else already: sample into another file");
    public static final TextKey FILE_THERE = TextKey.of("jsc.neural.file_there",
            "%s is there already, and a new model would wipe it: name another file, as %s");
    public static final TextKey LEARNED_ALREADY = TextKey.of("jsc.neural.learned_already",
            "%s learned all of %s already: SAMPLE more into it first");
    public static final TextKey NO_MACHINE = TextKey.of("jsc.neural.no_machine",
            "No machine to train on: an AI Server, or a computer with an AI framework, on and on the network");
    public static final TextKey NO_SUCH_MACHINE = TextKey.of("jsc.neural.no_such_machine",
            "No machine called %s with an AI framework or an inference service");
    public static final TextKey DOES_NOT_FIT = TextKey.of("jsc.neural.does_not_fit",
            "%s (%s) does not fit in %s's video memory and memory");
    public static final TextKey MACHINE_GONE = TextKey.of("jsc.neural.machine_gone", "%s went off");
    public static final TextKey STORAGE_FULL = TextKey.of("jsc.neural.storage_full",
            "Storage is full: generation waits for room");
    public static final TextKey NO_TRAINING_DATA = TextKey.of("jsc.neural.no_training_data",
            "%s has no timed plans to sample");
    public static final TextKey NOT_A_FORECASTER = TextKey.of("jsc.neural.not_a_forecaster",
            "%s is a %s, which does not forecast");
    public static final TextKey COMES_TRAINED = TextKey.of("jsc.neural.comes_trained",
            "%s is a language model: it comes trained, and learns no dataset of yours");
    public static final TextKey NOT_A_GENERATOR = TextKey.of("jsc.neural.not_a_generator",
            "%s is a %s, which only forecasts");
    public static final TextKey COLLAPSED = TextKey.of("jsc.neural.collapsed",
            "%s collapsed: %s%% of what it learned was synthetic, and what it misses comes out as AI Slop");
    public static final TextKey INTERRUPTED = TextKey.of("jsc.neural.interrupted",
            "%s lost power: training goes back to its last checkpoint");
    public static final TextKey CORRUPT_CHECKPOINT = TextKey.of("jsc.neural.corrupt_checkpoint",
            "%s's checkpoint was corrupted by its heat: training starts over");
    public static final TextKey NOT_AN_AI_STATEMENT = TextKey.of("jsc.neural.not_an_ai_statement",
            "Type SAMPLE, TRAIN, INFER, LOAD or UNLOAD");

    public static final TextKey SAMPLE_QUEUED = TextKey.of("jsc.neural.sample_queued",
            "SAMPLE %s %s into %s queued (%s)");
    public static final TextKey SAMPLE_STOCK_QUEUED = TextKey.of("jsc.neural.sample_stock_queued",
            "SAMPLE %s days of the stock of %s into %s queued (%s)");
    public static final TextKey SAMPLE_PLANS_QUEUED = TextKey.of("jsc.neural.sample_plans_queued",
            "SAMPLE %s timed plans of %s into %s queued (%s)");
    public static final TextKey TRAIN_QUEUED = TextKey.of("jsc.neural.train_queued",
            "TRAIN %s on %s: %s tokens, about %s (%s)");
    public static final TextKey INFER_QUEUED = TextKey.of("jsc.neural.infer_queued",
            "INFER %s %s queued on %s (%s)");
    /** Where an INFER that names no server puts what it makes, in its answer. */
    public static final TextKey THE_NETWORK = TextKey.of("jsc.neural.the_network", "the network");
    public static final TextKey LOAD_QUEUED = TextKey.of("jsc.neural.load_queued",
            "LOAD %s on %s: %s in video memory, %s in memory, about %s (%s)");
    public static final TextKey LOAD_QUEUED_WINDOW = TextKey.of("jsc.neural.load_queued_window",
            "LOAD %s on %s with a window of %s of its %s tokens: %s in video memory, %s in memory, about %s (%s)");
    public static final TextKey LOADING_ALREADY = TextKey.of("jsc.neural.loading_already",
            "%s is loading on %s already: %s%%, about %s left");
    public static final TextKey UNLOADED = TextKey.of("jsc.neural.unloaded", "Unloaded %s from %s");
    public static final TextKey NOT_LOADED = TextKey.of("jsc.neural.not_loaded", "%s is not loaded on %s");
    public static final TextKey CREATING = TextKey.of("jsc.neural.creating",
            "Writing %s's weights (%s) on %s: about %s");

    private NeuralTexts() {
    }
}
