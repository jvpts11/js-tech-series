/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the Neural Manager's window and screen say (computers/docs/design/ai.md). */
@TextHolder
public final class NeuralManagerTexts {

    public static final TextKey TITLE = TextKey.of("jsc.neural_manager.title", "Neural Manager");
    public static final TextKey OVERVIEW = TextKey.of("jsc.neural_manager.overview", "Overview");
    public static final TextKey MODELS = TextKey.of("jsc.neural_manager.models", "Models");
    public static final TextKey DATASETS = TextKey.of("jsc.neural_manager.datasets", "Datasets");
    public static final TextKey TRAININGS = TextKey.of("jsc.neural_manager.trainings", "Trainings");
    public static final TextKey SERVERS = TextKey.of("jsc.neural_manager.servers", "Servers");
    public static final TextKey THIS_PC = TextKey.of("jsc.neural_manager.this_pc", "This PC");
    public static final TextKey OVERVIEW_SUB = TextKey.of("jsc.neural_manager.overview_sub",
            "everything the network's AI is doing now");
    public static final TextKey MODELS_SUB = TextKey.of("jsc.neural_manager.models_sub",
            "models on the network's disks: %s, loaded: %s");
    public static final TextKey DATASETS_SUB = TextKey.of("jsc.neural_manager.datasets_sub",
            "datasets are files on the network's disks");
    public static final TextKey TRAININGS_SUB = TextKey.of("jsc.neural_manager.trainings_sub",
            "%s - machines on: %s, trainings running: %s");
    public static final TextKey TRAININGS_SUB_BARE = TextKey.of("jsc.neural_manager.trainings_sub_bare",
            "machines on: %s, trainings running: %s");
    public static final TextKey TRAINED = TextKey.of("jsc.neural_manager.trained", "The last trainings");
    public static final TextKey WAFERS = TextKey.of("jsc.neural_manager.wafers", "CS-3: %s, %s on the wafer");
    public static final TextKey RACK = TextKey.of("jsc.neural_manager.rack", "AI Rack %s");
    public static final TextKey CDU_WATER = TextKey.of("jsc.neural_manager.cdu_water", "CDU %s C in, %s C out");
    public static final TextKey CDU_IDLE = TextKey.of("jsc.neural_manager.cdu_idle", "CDU idle");
    public static final TextKey NO_CDU = TextKey.of("jsc.neural_manager.no_cdu", "no CDU");
    public static final TextKey SHELF = TextKey.of("jsc.neural_manager.shelf", "Power Shelf %s of %s");
    public static final TextKey NO_SHELF = TextKey.of("jsc.neural_manager.no_shelf", "no Power Shelf");
    public static final TextKey JOINED = TextKey.of("jsc.neural_manager.joined", "Interconnect %s joined");
    public static final TextKey NO_SWITCH = TextKey.of("jsc.neural_manager.no_switch", "no Interconnect");
    public static final TextKey GIGABYTES = TextKey.of("jsc.neural_manager.gigabytes", "%s GB");
    public static final TextKey MEGABYTES = TextKey.of("jsc.neural_manager.megabytes", "%s MB");
    public static final TextKey TERABYTES = TextKey.of("jsc.neural_manager.terabytes", "%s TB");
    public static final TextKey SERVERS_SUB = TextKey.of("jsc.neural_manager.servers_sub",
            "machines: %s, cards: %s, video memory: %s");
    public static final TextKey GENERATE = TextKey.of("jsc.neural_manager.generate", "Generate");
    public static final TextKey TRAIN = TextKey.of("jsc.neural_manager.train", "Train");
    public static final TextKey SAMPLE = TextKey.of("jsc.neural_manager.sample", "Sample");
    public static final TextKey SEARCH = TextKey.of("jsc.neural_manager.search", "Search");
    public static final TextKey ASKING = TextKey.of("jsc.neural_manager.asking", "Asking the network...");

    public static final TextKey TOKENS_HOUR = TextKey.of("jsc.neural_manager.tokens_hour",
            "Tokens a second, the last hour");
    public static final TextKey OF_LOADED = TextKey.of("jsc.neural_manager.of_loaded", "%s of %s");
    public static final TextKey LOADED = TextKey.of("jsc.neural_manager.loaded", "loaded");
    public static final TextKey AT_PERCENT = TextKey.of("jsc.neural_manager.at_percent", "%s at %s%%");
    public static final TextKey LEFT = TextKey.of("jsc.neural_manager.left", "%s left");
    public static final TextKey NONE_RUNNING = TextKey.of("jsc.neural_manager.none_running", "none running");
    public static final TextKey SYNTHETIC_IN_STORAGE = TextKey.of("jsc.neural_manager.synthetic_in_storage",
            "Synthetic in storage");
    public static final TextKey OUTSIDE = TextKey.of("jsc.neural_manager.outside",
            "Outside the networks: %s %s come back synthetic");
    public static final TextKey NOTHING_SYNTHETIC = TextKey.of("jsc.neural_manager.nothing_synthetic",
            "Nothing in storage was made by models.");
    public static final TextKey AI_SERVERS = TextKey.of("jsc.neural_manager.ai_servers", "AI Servers");
    public static final TextKey CLOCK = TextKey.of("jsc.neural_manager.clock", "clock %s%%");
    public static final TextKey NEEDS_LOOK = TextKey.of("jsc.neural_manager.needs_look", "Needs a look");
    public static final TextKey NOTHING_NEEDS = TextKey.of("jsc.neural_manager.nothing_needs",
            "Nothing needs a look.");

    public static final TextKey NON_SYNTHETIC = TextKey.of("jsc.neural_manager.non_synthetic", "non-synthetic");
    public static final TextKey SYNTH = TextKey.of("jsc.neural_manager.synth", "%s%% synth");
    public static final TextKey SYNTHETIC_SHARE = TextKey.of("jsc.neural_manager.synthetic_share",
            "%s%% synthetic");
    public static final TextKey COLLAPSED = TextKey.of("jsc.neural_manager.collapsed", "Collapsed");
    public static final TextKey FORECAST = TextKey.of("jsc.neural_manager.forecast", "forecast");
    public static final TextKey NOT_TRAINED = TextKey.of("jsc.neural_manager.not_trained", "not trained");
    public static final TextKey LANGUAGE_MODEL = TextKey.of("jsc.neural_manager.language_model", "language model");
    public static final TextKey LOADING = TextKey.of("jsc.neural_manager.loading", "loading on %s, %s%%");
    public static final TextKey LOADING_SHORT = TextKey.of("jsc.neural_manager.loading_short", "loading, %s%%");
    public static final TextKey AND_MORE = TextKey.of("jsc.neural_manager.and_more", "and %s more");
    public static final TextKey CREATING = TextKey.of("jsc.neural_manager.creating", "creating, %s%%");
    public static final TextKey COLLAPSED_NOTE = TextKey.of("jsc.neural_manager.collapsed_note",
            "Collapsed: %s%% of its samples were synthetic.");
    public static final TextKey KNOWS = TextKey.of("jsc.neural_manager.knows", "Knows");
    public static final TextKey KNOWS_NOTHING = TextKey.of("jsc.neural_manager.knows_nothing",
            "Nothing yet: a TRAIN teaches it.");
    public static final TextKey TALKS = TextKey.of("jsc.neural_manager.talks", "It talks, and comes trained.");
    public static final TextKey LINEAGE = TextKey.of("jsc.neural_manager.lineage", "Lineage");
    public static final TextKey LOADED_ON = TextKey.of("jsc.neural_manager.loaded_on", "on %s");
    public static final TextKey FINE_TUNE = TextKey.of("jsc.neural_manager.fine_tune", "Fine-tune...");
    public static final TextKey DELETE = TextKey.of("jsc.neural_manager.delete", "Delete");
    public static final TextKey LOAD = TextKey.of("jsc.neural_manager.load", "Load");
    public static final TextKey UNLOAD = TextKey.of("jsc.neural_manager.unload", "Unload");
    public static final TextKey RENAME = TextKey.of("jsc.neural_manager.rename", "Name and icon...");
    public static final TextKey NEW_MODEL = TextKey.of("jsc.neural_manager.new_model", "New Model...");
    public static final TextKey NEW_MODEL_NAME = TextKey.of("jsc.neural_manager.new_model_name", "New model");
    public static final TextKey NO_MODELS = TextKey.of("jsc.neural_manager.no_models",
            "No models yet: New Model makes one.");

    public static final TextKey SAMPLES_FROM = TextKey.of("jsc.neural_manager.samples_from", "%s samples from %s");
    public static final TextKey DAYS_OF = TextKey.of("jsc.neural_manager.days_of", "%s days of stock");
    public static final TextKey PLANS_OF = TextKey.of("jsc.neural_manager.plans_of", "%s timed plans");
    public static final TextKey ALL_SERVERS = TextKey.of("jsc.neural_manager.all_servers", "all servers");
    public static final TextKey SAMPLE_BUTTON = TextKey.of("jsc.neural_manager.sample_button", "Sample...");
    public static final TextKey TRAIN_BUTTON = TextKey.of("jsc.neural_manager.train_button", "Train...");
    public static final TextKey DATASETS_LEGEND = TextKey.of("jsc.neural_manager.datasets_legend",
            "Green is non-synthetic, red synthetic: what models made. A model trained on half red or more collapses;"
                    + " one trained on AI Slop makes AI Slop.");
    public static final TextKey NO_DATASETS = TextKey.of("jsc.neural_manager.no_datasets",
            "No datasets yet: SAMPLE reads one.");

    public static final TextKey ACCURACY_ON = TextKey.of("jsc.neural_manager.accuracy_on", "Accuracy on %s");
    public static final TextKey REACHES = TextKey.of("jsc.neural_manager.reaches", "reaches %s%%");
    public static final TextKey NOW = TextKey.of("jsc.neural_manager.now", "now");
    public static final TextKey CHECKPOINT_EVERY = TextKey.of("jsc.neural_manager.checkpoint_every",
            "a checkpoint, every %s");
    public static final TextKey LEARNS_FROM = TextKey.of("jsc.neural_manager.learns_from", "What it learns from");
    public static final TextKey DATASET_SAMPLES = TextKey.of("jsc.neural_manager.dataset_samples",
            "%s, %s samples");
    public static final TextKey NON_SYNTHETIC_SHARE = TextKey.of("jsc.neural_manager.non_synthetic_share",
            "non-synthetic %s%%");
    public static final TextKey VALIDATION = TextKey.of("jsc.neural_manager.validation", "Validation");
    public static final TextKey TRAINING_LINE = TextKey.of("jsc.neural_manager.training_line",
            "%s INTO %s");
    public static final TextKey TRAINING_WHERE = TextKey.of("jsc.neural_manager.training_where",
            "on %s - %s%% - %s");
    public static final TextKey NEW_TRAINING = TextKey.of("jsc.neural_manager.new_training", "New training...");
    public static final TextKey PAUSE = TextKey.of("jsc.neural_manager.pause", "Pause");
    public static final TextKey RESUME = TextKey.of("jsc.neural_manager.resume", "Resume");
    public static final TextKey STOP = TextKey.of("jsc.neural_manager.stop", "Stop");
    public static final TextKey STOP_NOTE = TextKey.of("jsc.neural_manager.stop_note",
            "Stop writes a checkpoint first.");
    public static final TextKey NO_TRAINING = TextKey.of("jsc.neural_manager.no_training_runs",
            "No training runs.");
    public static final TextKey WAITS = TextKey.of("jsc.neural_manager.waits", "waits");
    public static final TextKey FREE = TextKey.of("jsc.neural_manager.free", "free");
    public static final TextKey NO_MACHINES = TextKey.of("jsc.neural_manager.no_machines",
            "No machine with an AI framework or an inference service is on the network.");

    public static final TextKey MODEL = TextKey.of("jsc.neural_manager.model", "Model");
    public static final TextKey ITEM = TextKey.of("jsc.neural_manager.item", "Item");
    public static final TextKey HOW_MANY = TextKey.of("jsc.neural_manager.how_many", "How many");
    public static final TextKey INTO = TextKey.of("jsc.neural_manager.into", "Into");
    public static final TextKey PRIORITY = TextKey.of("jsc.neural_manager.priority", "Priority");
    public static final TextKey WHAT_IT_TAKES = TextKey.of("jsc.neural_manager.what_it_takes",
            "What it will take");
    public static final TextKey TIME = TextKey.of("jsc.neural_manager.time", "Time");
    public static final TextKey GOOD = TextKey.of("jsc.neural_manager.good", "Good");
    public static final TextKey MISSES = TextKey.of("jsc.neural_manager.misses", "Misses");
    public static final TextKey TIME_LINE = TextKey.of("jsc.neural_manager.time_line",
            "about %s at %s a second on %s");
    public static final TextKey GOOD_LINE = TextKey.of("jsc.neural_manager.good_line", "about %s %s (%s%%)");
    public static final TextKey MISSES_LINE = TextKey.of("jsc.neural_manager.misses_line", "about %s AI Slop");
    public static final TextKey ON_SERVERS = TextKey.of("jsc.neural_manager.on_servers",
            "%s on the servers, and how many models made");
    public static final TextKey INTO_NOTE = TextKey.of("jsc.neural_manager.into_note",
            "Into keeps what models make on its own server.");
    public static final TextKey ANY_MODEL = TextKey.of("jsc.neural_manager.any_model", "any loaded model");
    public static final TextKey THE_NETWORK = TextKey.of("jsc.neural_manager.the_network", "the network");
    public static final TextKey CANCEL = TextKey.of("jsc.neural_manager.cancel", "Cancel");
    public static final TextKey CLOSE = TextKey.of("jsc.neural_manager.close", "Close");
    public static final TextKey KNOWS_NO_ITEM = TextKey.of("jsc.neural_manager.knows_no_item",
            "No model here has learned an item yet: Sample one, then Train a model on it.");
    public static final TextKey NOTHING_TO_SAMPLE = TextKey.of("jsc.neural_manager.nothing_to_sample",
            "The network holds no item models can learn to make.");
    public static final TextKey HELD_AND_USED_UP = TextKey.of("jsc.neural_manager.held_and_used_up",
            "The network holds %s. The ones sampled are used up.");
    public static final TextKey DATASET = TextKey.of("jsc.neural_manager.dataset", "Dataset");
    public static final TextKey MACHINE = TextKey.of("jsc.neural_manager.machine", "Machine");
    public static final TextKey CHECKPOINT_MINUTES = TextKey.of("jsc.neural_manager.checkpoint_minutes",
            "Checkpoint (min)");
    public static final TextKey THE_FASTEST = TextKey.of("jsc.neural_manager.the_fastest", "the fastest");
    public static final TextKey FROM = TextKey.of("jsc.neural_manager.from", "From");
    public static final TextKey FILE = TextKey.of("jsc.neural_manager.file", "File");
    public static final TextKey EVERY_SERVER = TextKey.of("jsc.neural_manager.every_server", "every server");
    public static final TextKey NAME = TextKey.of("jsc.neural_manager.name", "Name");
    public static final TextKey ARCHITECTURE = TextKey.of("jsc.neural_manager.architecture", "Architecture");
    public static final TextKey PARAMETERS = TextKey.of("jsc.neural_manager.parameters", "Parameters");
    public static final TextKey WINDOW = TextKey.of("jsc.neural_manager.window", "Window");
    public static final TextKey CREATE = TextKey.of("jsc.neural_manager.create", "Create");
    public static final TextKey CREATING_TITLE = TextKey.of("jsc.neural_manager.creating_title", "Creating %s");
    public static final TextKey CREATING_LINE = TextKey.of("jsc.neural_manager.creating_line",
            "creating %s: %s, %s weights, %s");
    public static final TextKey WRITTEN = TextKey.of("jsc.neural_manager.written", "%s of %s written, %s%%");
    public static final TextKey CREATING_NOTE = TextKey.of("jsc.neural_manager.creating_note",
            "An untrained model knows nothing: its weights start at random, and a TRAIN teaches them. It can be"
                    + " trained once it is written.");
    public static final TextKey BACKGROUND = TextKey.of("jsc.neural_manager.background", "Run in background");
    public static final TextKey NAME_AND_ICON = TextKey.of("jsc.neural_manager.name_and_icon", "Name and icon");
    public static final TextKey KEEPS_NAME = TextKey.of("jsc.neural_manager.keeps_name",
            "%s, which keeps its name");
    public static final TextKey ITEMS = TextKey.of("jsc.neural_manager.items", "Items");
    public static final TextKey SYMBOLS = TextKey.of("jsc.neural_manager.symbols", "Symbols");
    public static final TextKey ANY_ITEM = TextKey.of("jsc.neural_manager.any_item", "Any item, or a symbol.");
    public static final TextKey TILE = TextKey.of("jsc.neural_manager.tile", "Tile");
    public static final TextKey PREVIEW = TextKey.of("jsc.neural_manager.preview", "Preview");
    public static final TextKey SAVE = TextKey.of("jsc.neural_manager.save", "Save");

    // A machine seen from its cards: what is on them, how hard they work, and the computer's own page.
    public static final TextKey KILOBYTES = TextKey.of("jsc.neural_manager.kilobytes", "%s KB");
    public static final TextKey WATTS = TextKey.of("jsc.neural_manager.watts", "%s W");
    public static final TextKey KILOWATTS = TextKey.of("jsc.neural_manager.kilowatts", "%s kW");
    public static final TextKey SECONDS = TextKey.of("jsc.neural_manager.seconds", "%s s");
    public static final TextKey MINUTES = TextKey.of("jsc.neural_manager.minutes", "%s min");
    public static final TextKey MINUTES_SECONDS = TextKey.of("jsc.neural_manager.minutes_seconds", "%s min %s s");
    public static final TextKey HOURS_MINUTES = TextKey.of("jsc.neural_manager.hours_minutes", "%s h %s min");
    public static final TextKey TOKENS = TextKey.of("jsc.neural_manager.tokens", "%s tokens");
    public static final TextKey ANSWERING = TextKey.of("jsc.neural_manager.answering", "answering");
    public static final TextKey JUST_NOW = TextKey.of("jsc.neural_manager.just_now", "just now");
    public static final TextKey A_MINUTE_AGO = TextKey.of("jsc.neural_manager.a_minute_ago", "a minute ago");
    public static final TextKey MINUTES_AGO = TextKey.of("jsc.neural_manager.minutes_ago", "%s minutes ago");
    public static final TextKey HOURS_AGO = TextKey.of("jsc.neural_manager.hours_ago", "%s hours ago");
    public static final TextKey TALK_WAITING = TextKey.of("jsc.neural_manager.talk_waiting", "waits in memory");
    public static final TextKey CARDS_ROOM = TextKey.of("jsc.neural_manager.cards_room", "%s, %s of video memory");
    public static final TextKey CARDS_AS_ONE = TextKey.of("jsc.neural_manager.cards_as_one",
            "%s, %s of video memory as one");
    public static final TextKey NO_CARDS_ROOM = TextKey.of("jsc.neural_manager.no_cards_room",
            "No graphics card: its models run in its %s of memory");
    public static final TextKey NPU_OF = TextKey.of("jsc.neural_manager.npu_of", "neural processor, %s TOPS");
    public static final TextKey HX1_WITH = TextKey.of("jsc.neural_manager.hx1_with", "Tallas HX1 with %s in it");
    public static final TextKey ON_THE_CARDS = TextKey.of("jsc.neural_manager.on_the_cards", "On the cards");
    public static final TextKey IN_ITS_MEMORY = TextKey.of("jsc.neural_manager.in_its_memory", "In its memory");
    public static final TextKey NOTHING_ON_CARDS = TextKey.of("jsc.neural_manager.nothing_on_cards",
            "Nothing yet. A model loaded here fills them as it is read.");
    public static final TextKey WEIGHTS = TextKey.of("jsc.neural_manager.weights", "weights");
    public static final TextKey WEIGHTS_SPILLED = TextKey.of("jsc.neural_manager.weights_spilled",
            "weights, %s in memory");
    public static final TextKey READY_WINDOW = TextKey.of("jsc.neural_manager.ready_window", "its window, kept ready");
    public static final TextKey COMING = TextKey.of("jsc.neural_manager.coming", "coming off the drive");
    public static final TextKey CAST_IN = TextKey.of("jsc.neural_manager.cast_in", "cast in its HX1, tokens a second");
    public static final TextKey TALK_OF = TextKey.of("jsc.neural_manager.talk_of", "%s, %s");
    public static final TextKey TALK_WAITS = TextKey.of("jsc.neural_manager.talk_waits", "%s, waits in memory");
    public static final TextKey READ_AT = TextKey.of("jsc.neural_manager.read_at", "%s a second from its %s");
    public static final TextKey TO_GO = TextKey.of("jsc.neural_manager.to_go", "%s left");
    public static final TextKey WORK = TextKey.of("jsc.neural_manager.work", "Work");
    public static final TextKey TOKENS_A_SECOND = TextKey.of("jsc.neural_manager.tokens_a_second", "Tokens a second");
    public static final TextKey POWER = TextKey.of("jsc.neural_manager.power", "Power");
    public static final TextKey HOTTEST = TextKey.of("jsc.neural_manager.hottest", "Hottest");
    public static final TextKey CARD = TextKey.of("jsc.neural_manager.card", "Card");
    public static final TextKey TALKS_GROW = TextKey.of("jsc.neural_manager.talks_grow",
            "A conversation takes room as it is written, and gives it all back at /clear.");
    public static final TextKey VIDEO_MEMORY = TextKey.of("jsc.neural_manager.video_memory", "Video memory");
    public static final TextKey SYSTEM_MEMORY = TextKey.of("jsc.neural_manager.system_memory", "System memory");
    public static final TextKey WINDOWS = TextKey.of("jsc.neural_manager.windows", "Windows");
    public static final TextKey NAMED_SIZE = TextKey.of("jsc.neural_manager.named_size", "%s, %s");
    public static final TextKey SIZE_FREE = TextKey.of("jsc.neural_manager.size_free", "%s free");
    public static final TextKey ONE_TALK = TextKey.of("jsc.neural_manager.one_talk", "a conversation, %s");
    public static final TextKey SOME_TALKS = TextKey.of("jsc.neural_manager.some_talks", "%s conversations, %s");
    public static final TextKey CONVERSATIONS = TextKey.of("jsc.neural_manager.conversations", "Conversations");
    public static final TextKey NO_TALKS = TextKey.of("jsc.neural_manager.no_talks",
            "None yet. Each conversation with a model loaded here is listed while the model holds its thread.");
    public static final TextKey WHEN_FULL = TextKey.of("jsc.neural_manager.when_full",
            "When the card is full, the one left alone the longest waits in the computer's memory. It comes back when"
                    + " you answer it.");
    public static final TextKey UNLOAD_ONE = TextKey.of("jsc.neural_manager.unload_one", "Unload %s");
    public static final TextKey LOAD_ASK = TextKey.of("jsc.neural_manager.load_ask", "Load..");
    public static final TextKey UNLOADING_KEEPS = TextKey.of("jsc.neural_manager.unloading_keeps",
            "Unloading keeps every conversation. They read themselves in again when it is loaded.");

    // Where a model is loaded.
    public static final TextKey LOAD_ONE = TextKey.of("jsc.neural_manager.load_one", "Load %s");
    public static final TextKey WEIGHTS_AND_TOKENS = TextKey.of("jsc.neural_manager.weights_and_tokens",
            "%s of weights, and %s for each token of a conversation.");
    public static final TextKey ONLY_WEIGHTS = TextKey.of("jsc.neural_manager.only_weights", "%s of weights.");
    public static final TextKey NO_CARDS = TextKey.of("jsc.neural_manager.no_cards", "no graphics card");
    public static final TextKey FITS = TextKey.of("jsc.neural_manager.fits", "Fits.");
    public static final TextKey FITS_WHOLE = TextKey.of("jsc.neural_manager.fits_whole",
            "Fits. A conversation can use its whole %s tokens.");
    public static final TextKey FITS_SHARED = TextKey.of("jsc.neural_manager.fits_shared",
            "Fits, with %s tokens to share between conversations.");
    public static final TextKey FITS_MANY = TextKey.of("jsc.neural_manager.fits_many",
            "Fits, with room for %s conversations of %s tokens.");
    public static final TextKey WOULD_SPILL = TextKey.of("jsc.neural_manager.would_spill",
            "%s would spill into its memory: ten times slower.");
    public static final TextKey RUNS_IN_MEMORY = TextKey.of("jsc.neural_manager.runs_in_memory",
            "Fits, in its own memory.");
    public static final TextKey THERE_ALREADY = TextKey.of("jsc.neural_manager.there_already",
            "On it already: loading it again takes in what it learned since.");
    public static final TextKey TOO_LARGE = TextKey.of("jsc.neural_manager.too_large",
            "Too large for its video memory and its memory together.");
    public static final TextKey FOR_TALKS = TextKey.of("jsc.neural_manager.for_talks", "For conversations");
    public static final TextKey AS_NEEDED = TextKey.of("jsc.neural_manager.as_needed", "as they need it");
    public static final TextKey OR_AT_MOST = TextKey.of("jsc.neural_manager.or_at_most", "or at most");
    public static final TextKey READ_IN = TextKey.of("jsc.neural_manager.read_in", "Read in %s from its %s");

    public static final TextKey MENU = TextKey.of("jsc.neural_manager.menu", "File  Model  Dataset  View  Help");
    public static final TextKey KIND = TextKey.of("jsc.neural_manager.kind", "Kind");
    public static final TextKey WHERE = TextKey.of("jsc.neural_manager.where", "Where");
    /** A model by what it is and the machine whose disk it is on, and its file the same way. */
    public static final TextKey KIND_ON = TextKey.of("jsc.neural_manager.kind_on", "%s, %s");
    public static final TextKey FILE_ON = TextKey.of("jsc.neural_manager.file_on", "%s on %s");
    public static final TextKey ON_DISK = TextKey.of("jsc.neural_manager.on_disk", "on disk");
    public static final TextKey TRAINING = TextKey.of("jsc.neural_manager.training", "Training");
    public static final TextKey CLASSIC_STATUS = TextKey.of("jsc.neural_manager.classic_status",
            "models: %s, training: %s");
    public static final TextKey CLASSIC_DETAIL = TextKey.of("jsc.neural_manager.classic_detail",
            "%s: knows %s, %s");
    public static final TextKey CLASSIC_TRAINED_ON = TextKey.of("jsc.neural_manager.classic_trained_on",
            "trained on %s samples, %s");
    public static final TextKey CLASSIC_PROGRESS = TextKey.of("jsc.neural_manager.classic_progress",
            "%s%%, %s left, checkpoint every %s");
    public static final TextKey FRAMEWORK_STATUS = TextKey.of("jsc.neural_manager.framework_status",
            "%s framework");

    public static final TextKey TUI_TITLE = TextKey.of("jsc.neural_manager.tui_title", "NEURAL MANAGER %s");
    public static final TextKey TUI_SIZE = TextKey.of("jsc.neural_manager.tui_size", "SIZE");
    public static final TextKey TUI_LOG = TextKey.of("jsc.neural_manager.tui_log", "LOG");
    public static final TextKey TUI_THIS_NETWORK = TextKey.of("jsc.neural_manager.tui_this_network", "This network");
    public static final TextKey TUI_KEYS = TextKey.of("jsc.neural_manager.tui_keys",
            "F4 Train  F5 Sample  F6 Infer");
    public static final TextKey TUI_QUIT = TextKey.of("jsc.neural_manager.tui_quit", "F10 Quit");
    public static final TextKey TUI_TRAINING = TextKey.of("jsc.neural_manager.tui_training",
            "%s on %s   %s samples");
    public static final TextKey TUI_MACHINE = TextKey.of("jsc.neural_manager.tui_machine", "%s   %s cards");
    public static final TextKey TUI_TOKENS = TextKey.of("jsc.neural_manager.tui_tokens",
            "tokens %s a second      memory %s");
    public static final TextKey TUI_IN_MEMORY = TextKey.of("jsc.neural_manager.tui_in_memory", "%s memory");

    private NeuralManagerTexts() {
    }
}
