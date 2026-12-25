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
import dev.jstech.computers.ai.LoadWindow;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.ai.SpokenWindow;
import dev.jstech.computers.ai.StockSeries;
import dev.jstech.computers.ai.TrainWork;
import dev.jstech.computers.ai.WeightWriting;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.engine.nextgre.NextgreExtensions;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The AI's one door (computers/docs/design/ai.md): what IQL, Σ# and the Neural Manager ask of a network's AI goes
 * through here, which finds the files, the models and the machines, checks what can be done, and hands the Mainframe
 * the Operation. It also writes the weights of the models being made and lets go of the models of machines switched
 * off, every second.
 */
public final class NeuralWork {

    /** The tokens a forecasting model takes for each reading, or each timed plan, it learns. */
    public static final long TOKENS_PER_READING = 1_000L;

    /* How often the models being made and the machines with models loaded are looked at. */
    private static final int EVERY = 20;
    /* How long a disk that is there and refuses a model's weights is asked again before the model is dropped. */
    private static final long GIVES_UP_AFTER = 600L;
    /* A file's name that ends in its generation: gold-gan-v3. */
    private static final Pattern GENERATION = Pattern.compile("(.*)-v(\\d+)", Pattern.CASE_INSENSITIVE);

    private NeuralWork() {
    }

    /** Hooks the weights being written and the machines switched off on the game bus, and lists the Plan Coach. */
    public static void listen() {
        NextgreExtensions.addStatistic(PlanCoach.listed());
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            if (event.getServer().getTickCount() % EVERY == 0) {
                tick(event.getServer());
            }
            TokenLeases.tick(event.getServer());
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> TokenLeases.clear());
    }

    /**
     * SAMPLE {@code demand} of {@code key} into the dataset at {@code into}, as node {@code via} reaches it; from the
     * server called {@code from}, or from the whole network when it is empty.
     */
    public static Outcome sample(final MainframeBlockEntity mainframe, final StorageKey key, final long demand,
                                 final String from, final NodeUuid via, final String into, final String label) {
        final String path = NeuralFiles.ofKind(into, DatasetFile.EXTENSION);
        final ServerLevel level = levelOf(mainframe);
        final NetworkUuid network = mainframe.networkUuid();
        if (level == null || network == null) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        Set<NodeUuid> servers = null;
        if (!from.isEmpty()) {
            final Optional<NetworkHosts.Host> server = NeuralFiles.hostNamed(level, network, from);
            if (server.isEmpty()) {
                return Outcome.refused(NeuralTexts.NO_SUCH_MACHINE.with(from));
            }
            servers = Set.of(server.get().node());
        }
        final Set<NodeUuid> allowed = servers;
        final SampleOperation operation = mainframe.submitNeural((lvl, net) ->
                SampleOperation.items(lvl, net, key, demand, allowed, from, via, path, label));
        return operation == null ? Outcome.refused(NeuralTexts.NO_MACHINE.text())
                : Outcome.started(NeuralTexts.SAMPLE_QUEUED.with(demand, shownName(key), path, shortId(operation)),
                        operation);
    }

    /** SAMPLE STOCK OF {@code key}: its stock, day by day, from the Operations log, into the dataset there. */
    public static Outcome sampleStock(final MainframeBlockEntity mainframe, final StorageKey key, final NodeUuid via,
                                      final String into, final String label) {
        final String path = NeuralFiles.ofKind(into, DatasetFile.EXTENSION);
        final SampleOperation operation = mainframe.submitNeural((lvl, net) -> SampleOperation.stock(lvl, net, key,
                () -> NetworkStorage.of(lvl, net).count(key), () -> changes(mainframe, key), via, path, label));
        return operation == null ? Outcome.refused(NeuralTexts.NO_MACHINE.text())
                : Outcome.started(NeuralTexts.SAMPLE_QUEUED.with(SampleOperation.STOCK_DAYS, shownName(key), path,
                        shortId(operation)), operation);
    }

    /** SAMPLE PLANS OF {@code database}: the plans its engine timed, which a model learns to cost. */
    public static Outcome samplePlans(final MainframeBlockEntity mainframe, final String database,
                                      final long timedPlans, final NodeUuid via, final String into,
                                      final String label) {
        final String path = NeuralFiles.ofKind(into, DatasetFile.EXTENSION);
        final StorageKey key = StorageKey.of(Items.MAP);
        final SampleOperation operation = mainframe.submitNeural((lvl, net) ->
                SampleOperation.plans(lvl, net, key, database, () -> timedPlans, via, path, label));
        return operation == null ? Outcome.refused(NeuralTexts.NO_MACHINE.text())
                : Outcome.started(NeuralTexts.SAMPLE_QUEUED.with(timedPlans, database, path, shortId(operation)),
                        operation);
    }

    /**
     * TRAIN the model called {@code modelName} on the dataset at {@code datasetPath}, as node {@code via} reaches it;
     * on the machine called {@code on}, or on the network's fastest trainer when it is empty.
     */
    public static Outcome train(final MainframeBlockEntity mainframe, final String modelName, final String datasetPath,
                                final NodeUuid via, final String on, final long checkpointTicks, final String label) {
        final ServerLevel level = levelOf(mainframe);
        final NetworkUuid network = mainframe.networkUuid();
        if (level == null || network == null) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        final Optional<NeuralState.ModelEntry> model = findModel(level, network, modelName);
        if (model.isEmpty()) {
            return Outcome.refused(NeuralTexts.NO_SUCH_MODEL.with(modelName));
        }
        if (!model.get().model().made()) {
            return Outcome.refused(NeuralTexts.NOT_MADE.with(modelName, model.get().model().writtenPermille() / 10));
        }
        if (model.get().model().speaks()) {
            return Outcome.refused(NeuralTexts.COMES_TRAINED.with(modelName));
        }
        final Optional<NeuralState.DatasetEntry> dataset = readDataset(level, network, via, datasetPath);
        if (dataset.isEmpty()) {
            return Outcome.refused(NeuralTexts.NO_SUCH_DATASET.with(datasetPath));
        }
        final Architecture architecture = model.get().model().architecture();
        final DatasetFile data = dataset.get().dataset();
        final long tokensPerItem;
        if (data.kind() == DatasetFile.Kind.ITEMS) {
            if (!architecture.generates()) {
                return Outcome.refused(NeuralTexts.NOT_A_GENERATOR.with(modelName, verbOf(architecture)));
            }
            tokensPerItem = AiSettings.list().tokens(data.item());
            if (tokensPerItem <= 0L) {
                return Outcome.refused(NeuralTexts.NOT_ON_LIST.with(data.item()));
            }
            if (!ContextWindow.fits(tokensPerItem, model.get().model().window())) {
                return Outcome.refused(NeuralTexts.WINDOW_TOO_SMALL.with(data.item(), tokensPerItem, modelName,
                        model.get().model().window()));
            }
        } else if (data.kind() == DatasetFile.Kind.CUSTOM) {
            // An add-on's own kind of dataset says what a sample costs; J's Computers knows nothing else of it.
            tokensPerItem = AiTypes.dataset(data.source()).map(type -> Math.max(1L, type.tokensPerSample()))
                    .orElse(0L);
            if (tokensPerItem <= 0L) {
                return Outcome.refused(NeuralTexts.NO_SUCH_DATASET.with(datasetPath));
            }
        } else {
            if (!architecture.forecasts()) {
                return Outcome.refused(NeuralTexts.NOT_A_FORECASTER.with(modelName, verbOf(architecture)));
            }
            tokensPerItem = TOKENS_PER_READING;
        }
        if (data.learnable() <= 0L) {
            return Outcome.refused(NeuralTexts.NOTHING_IN_DATASET.with(datasetPath));
        }
        // Each sample is learned once: a dataset the model learned whole teaches it nothing until it grows.
        final long unseen = model.get().model().unseen(data);
        if (unseen <= 0L) {
            return Outcome.refused(NeuralTexts.LEARNED_ALREADY.with(modelName, datasetPath));
        }
        final Optional<NeuralMachines.Found> machine = on.isEmpty() ? fastestTrainer(level, network)
                : NeuralMachines.named(level, network, on).filter(found -> found.machine().framework());
        if (machine.isEmpty()) {
            return Outcome.refused(on.isEmpty() ? NeuralTexts.NO_MACHINE.text() : NeuralTexts.NO_SUCH_MACHINE.with(on));
        }
        final long work = TrainWork.work(unseen, tokensPerItem);
        final NeuralMachines.Found trainer = machine.get();
        final TrainOperation operation = mainframe.submitNeural((lvl, net) -> TrainOperation.start(lvl, net,
                trainer.machine().node(), trainer.name(), model.get(), dataset.get(), work, checkpointTicks, label));
        if (operation == null) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        final long ticks = TrainWork.ticks(operation.workLeft(),
                trainer.machine().trainTokens(model.get().model().bytes()));
        return Outcome.started(NeuralTexts.TRAIN_QUEUED.with(shortId(operation), trainer.name(),
                UnitFormatter.forCurrentLocale().compact(work), NeuralMachines.duration(ticks), modelName), operation);
    }

    /**
     * INFER {@code demand} of {@code key}: with the model called {@code modelName} when it is given, into the server
     * called {@code into} when it is given.
     */
    public static Outcome infer(final MainframeBlockEntity mainframe, final StorageKey key, final long demand,
                                @Nullable final String modelName, final String into, final String label) {
        final ServerLevel level = levelOf(mainframe);
        final NetworkUuid network = mainframe.networkUuid();
        if (level == null || network == null) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        final String item = SyntheticFlow.nameOf(key);
        final long tokens = AiSettings.list().tokens(item);
        if (tokens <= 0L) {
            return Outcome.refused(NeuralTexts.NOT_ON_LIST.with(item));
        }
        NodeUuid target = null;
        if (!into.isEmpty()) {
            final Optional<NetworkHosts.Host> server = NeuralFiles.hostNamed(level, network, into);
            if (server.isEmpty()) {
                return Outcome.refused(NeuralTexts.NO_SUCH_MACHINE.with(into));
            }
            target = server.get().node();
        }
        if (modelName != null && findModel(level, network, modelName).isEmpty()) {
            return Outcome.refused(NeuralTexts.NO_SUCH_MODEL.with(modelName));
        }
        final NodeUuid intoNode = target;
        final InferOperation operation = mainframe.submitNeural((lvl, net) -> new InferOperation(lvl, net, key,
                demand, tokens, intoNode, into, modelName, label));
        return operation == null ? Outcome.refused(NeuralTexts.NO_MACHINE.text())
                : Outcome.started(NeuralTexts.INFER_QUEUED.with(demand, shownName(key), into.isEmpty()
                        ? NeuralTexts.THE_NETWORK.text() : Text.literal(into), shortId(operation)), operation);
    }

    /** LOAD the model called {@code modelName} on the machine called {@code on}, with the window that suits it. */
    public static Outcome load(final MainframeBlockEntity mainframe, final String modelName, final String on,
                               final String label) {
        return load(mainframe, modelName, on, 0L, label);
    }

    /**
     * LOAD the model called {@code modelName} on the machine called {@code on}, with a context window of {@code asked}
     * tokens, its own at most; 0 for its whole window or, where the machine has no memory for that, for what a language
     * model has room for ({@link SpokenWindow}) and what one of the network's needs ({@link LoadWindow}).
     */
    public static Outcome load(final MainframeBlockEntity mainframe, final String modelName, final String on,
                               final long asked, final String label) {
        final ServerLevel level = levelOf(mainframe);
        final NetworkUuid network = mainframe.networkUuid();
        if (level == null || network == null) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        final Optional<NeuralState.ModelEntry> model = findModel(level, network, modelName);
        if (model.isEmpty()) {
            return Outcome.refused(NeuralTexts.NO_SUCH_MODEL.with(modelName));
        }
        if (!model.get().model().made()) {
            return Outcome.refused(NeuralTexts.NOT_MADE.with(modelName, model.get().model().writtenPermille() / 10));
        }
        final Optional<NeuralMachines.Found> machine = NeuralMachines.named(level, network, on)
                .filter(found -> found.machine().serves() && found.machine().running());
        if (machine.isEmpty()) {
            return Outcome.refused(NeuralTexts.NO_SUCH_MACHINE.with(on));
        }
        final ModelFile whole = model.get().model();
        final Offload free = NeuralMachines.freeFor(NeuralState.of(level.getServer()), level, network, machine.get(),
                whole.id());
        // One that talks takes as much of its window as there is memory for; the network's own, what it needs of it.
        final ModelFile file = whole.windowed(asked > 0L ? Math.min(asked, whole.window()) : !whole.speaks()
                ? LoadWindow.of(whole, AiSettings.list()::tokens, free.vramBytes(), free.memoryBytes())
                : Math.max(Math.min(SpokenWindow.LEAST, whole.window()),
                        SpokenWindow.fitted(whole, free.vramBytes(), free.memoryBytes())));
        final long bytes = SpokenWindow.bytes(file, file.window());
        final Offload offload = Offload.place(bytes, free.vramBytes(), free.memoryBytes());
        if (offload == null) {
            return Outcome.refused(NeuralTexts.DOES_NOT_FIT.with(modelName, bytesText(bytes), on));
        }
        final long ticks = WeightWriting.ticks(file.bytes(), machine.get().machine().disk());
        final NeuralMachines.Found target = machine.get();
        final NeuralState.ModelEntry loading = new NeuralState.ModelEntry(model.get().via(), model.get().path(), file);
        final LoadOperation operation = mainframe.submitNeural((lvl, net) -> new LoadOperation(lvl, net,
                target.machine().node(), target.name(), loading, offload, ticks, ModelIcons.keyOf(file), label));
        if (operation == null) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        final String vram = bytesText(offload.vramBytes());
        final String memory = bytesText(offload.memoryBytes());
        return Outcome.started(file.window() == whole.window()
                ? NeuralTexts.LOAD_QUEUED.with(modelName, on, vram, memory, shortId(operation))
                : NeuralTexts.LOAD_QUEUED_WINDOW.with(modelName, on, file.window(), whole.window(), vram, memory,
                        shortId(operation)), operation);
    }

    /** UNLOAD the model called {@code modelName} from the machine called {@code from}; at once. */
    public static Outcome unload(final MainframeBlockEntity mainframe, final String modelName, final String from) {
        final ServerLevel level = levelOf(mainframe);
        final NetworkUuid network = mainframe.networkUuid();
        if (level == null || network == null) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        final Optional<NeuralMachines.Found> machine = NeuralMachines.named(level, network, from);
        if (machine.isEmpty()) {
            return Outcome.refused(NeuralTexts.NO_SUCH_MACHINE.with(from));
        }
        final NeuralState state = NeuralState.of(level.getServer());
        final List<NeuralState.Loaded> there = state.loaded(machine.get().machine().node());
        // The one at that path before any that shares the name: every generation fine-tuned from a model keeps it.
        final Optional<NeuralState.Loaded> asked = there.stream()
                .filter(loaded -> loaded.path().equalsIgnoreCase(modelName)).findFirst()
                .or(() -> there.stream().filter(loaded -> loaded.isCalled(modelName)).findFirst());
        if (asked.isEmpty()) {
            return Outcome.refused(NeuralTexts.NOT_LOADED.with(modelName, from));
        }
        state.unload(machine.get().machine().node(), asked.get().model().id());
        return Outcome.done(NeuralTexts.UNLOADED.with(modelName, from));
    }

    /**
     * Makes a new, untrained model at {@code into}, as node {@code via} reaches it: its file is written whole at once
     * (it weighs its parameters from the moment it is made), and its weights are written over the time its disk takes,
     * meanwhile it shows as being made and cannot be trained or loaded.
     */
    public static Outcome create(final MainframeBlockEntity mainframe, final NodeUuid via, final String into,
                                 final String name, final String icon, final String tile,
                                 @Nullable final Architecture architecture, final long parameters,
                                 final long window) {
        final String path = NeuralFiles.ofKind(into, ModelFile.EXTENSION);
        final ServerLevel level = levelOf(mainframe);
        final NetworkUuid network = mainframe.networkUuid();
        if (level == null || network == null || !mainframe.isRunning()) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        // A name nobody declared here, as an add-on's architecture the player's game has and the server does not.
        if (architecture == null) {
            return Outcome.refused(NeuralTexts.NO_SUCH_ARCHITECTURE.text());
        }
        final ModelFile model = ModelFile.create(UUID.randomUUID(), name, icon, tile, architecture, parameters,
                window);
        if (!NeuralFiles.write(level, network, via, path, model.write())) {
            return Outcome.refused(NeuralTexts.NOT_WRITTEN.with(path));
        }
        final NeuralState state = NeuralState.of(level.getServer());
        state.seeModel(network, via, path, model);
        final long ticks = WeightWriting.ticks(model.bytes(), NeuralFiles.host(level, network, via)
                .flatMap(NetworkHosts.Host::osHost).map(AiMachine::of).map(AiMachine::disk)
                .orElse(StorageTier.HDD));
        state.startCreation(new NeuralState.Creation(network, via, path, model, Math.max(1L, ticks), 0L));
        return Outcome.done(NeuralTexts.CREATING.with(name, bytesText(model.bytes()), path,
                NeuralMachines.duration(ticks)));
    }

    /**
     * Fine-tuning: a copy of {@code model} as its next generation ({@code gold-v3} after {@code gold-v2}), beside it,
     * knowing what it knew and with it as its parent, to train more items on. Copying its weights takes the time
     * writing them does.
     */
    public static Outcome fineTune(final MainframeBlockEntity mainframe, final NeuralState.ModelEntry model) {
        final ServerLevel level = levelOf(mainframe);
        final NetworkUuid network = mainframe.networkUuid();
        if (level == null || network == null || !mainframe.isRunning()) {
            return Outcome.refused(NeuralTexts.NO_MACHINE.text());
        }
        final Optional<NeuralState.ModelEntry> there = asItsFileIs(level, network, model);
        if (there.isEmpty()) {
            return Outcome.refused(NeuralTexts.NO_SUCH_MODEL.with(model.model().name()));
        }
        final ModelFile from = there.get().model();
        if (!from.made()) {
            return Outcome.refused(NeuralTexts.NOT_MADE.with(from.name(), from.writtenPermille() / 10));
        }
        if (from.speaks()) {
            return Outcome.refused(NeuralTexts.COMES_TRAINED.with(from.name()));
        }
        final String path = NeuralFiles.beside(model.path(), nextGeneration(NeuralFiles.stem(model.path())) + "."
                + ModelFile.EXTENSION);
        final ModelFile copy = new ModelFile(UUID.randomUUID(), from.name(), from.icon(), from.tile(),
                from.architecture(), from.parameters(), from.window(), from.known(), from.learnedSamples(),
                from.learnedSynthetic(), model.path(), 0, from.seen());
        if (!NeuralFiles.write(level, network, model.via(), path, copy.write())) {
            return Outcome.refused(NeuralTexts.NOT_WRITTEN.with(path));
        }
        final NeuralState state = NeuralState.of(level.getServer());
        state.seeModel(network, model.via(), path, copy);
        final long ticks = WeightWriting.ticks(copy.bytes(), NeuralFiles.host(level, network, model.via())
                .flatMap(NetworkHosts.Host::osHost).map(AiMachine::of).map(AiMachine::disk).orElse(StorageTier.HDD));
        state.startCreation(new NeuralState.Creation(network, model.via(), path, copy, Math.max(1L, ticks), 0L));
        return Outcome.done(NeuralTexts.CREATING.with(from.name(), bytesText(copy.bytes()), path,
                NeuralMachines.duration(ticks)));
    }

    /** The name of the generation after {@code stem}: {@code -v3} after {@code -v2}, {@code -v2} after no number. */
    public static String nextGeneration(final String stem) {
        final Matcher numbered = GENERATION.matcher(stem);
        if (numbered.matches()) {
            try {
                return numbered.group(1) + "-v" + (Long.parseLong(numbered.group(2)) + 1L);
            } catch (final NumberFormatException tooLong) {
                return stem + "-v2";
            }
        }
        return stem + "-v2";
    }

    /** Which generation the file {@code stem} is: 3 for {@code gold-v3}, 1 for one with no number. */
    public static long generationOf(final String stem) {
        final Matcher numbered = GENERATION.matcher(stem);
        if (!numbered.matches()) {
            return 1L;
        }
        try {
            return Long.parseLong(numbered.group(2));
        } catch (final NumberFormatException tooLong) {
            return 1L;
        }
    }

    /**
     * The model of {@code network} called {@code name}: from what its programs have seen, as its file is now, then from
     * its disks.
     */
    public static Optional<NeuralState.ModelEntry> findModel(final ServerLevel level, final NetworkUuid network,
                                                             final String name) {
        final NeuralState state = NeuralState.of(level.getServer());
        // One whose file is gone is forgotten and the next of that name looked at, until none is left.
        for (Optional<NeuralState.ModelEntry> seen = state.model(network, name); seen.isPresent();
                seen = state.model(network, name)) {
            final Optional<NeuralState.ModelEntry> now = asItsFileIs(level, network, seen.get());
            if (now.isPresent() && state.model(network, name).equals(now)) {
                return now;
            }
        }
        for (final NeuralFiles.Found found : NeuralFiles.search(level, network, ModelFile.EXTENSION)) {
            final ModelFile model = ModelFile.read(found.text());
            if (model != null) {
                state.seeModel(network, found.via(), found.path(), model);
            }
        }
        return state.model(network, name);
    }

    /** The dataset a SAMPLE wrote at {@code from}, as node {@code via} reaches it, read now. */
    public static Optional<NeuralState.DatasetEntry> readDataset(final ServerLevel level, final NetworkUuid network,
                                                                 final NodeUuid via, final String from) {
        final String path = NeuralFiles.ofKind(from, DatasetFile.EXTENSION);
        final Optional<DatasetFile> read = NeuralFiles.read(level, network, via, path).map(DatasetFile::read);
        read.ifPresent(dataset -> NeuralState.of(level.getServer()).seeDataset(network, via, path, dataset));
        return read.map(dataset -> new NeuralState.DatasetEntry(via, path, dataset));
    }

    /**
     * {@code seen}, a model of the network's catalogue, as its file holds it now, the catalogue made to agree: read
     * again when the file changed, forgotten when it is gone or is no model any more. As it was while the computer
     * that reaches it cannot be asked.
     */
    public static Optional<NeuralState.ModelEntry> asItsFileIs(final ServerLevel level, final NetworkUuid network,
                                                               final NeuralState.ModelEntry seen) {
        if (!NeuralFiles.answers(level, network, seen.via(), seen.path())) {
            return Optional.of(seen);
        }
        final NeuralState state = NeuralState.of(level.getServer());
        final Optional<ModelFile> now = NeuralFiles.read(level, network, seen.via(), seen.path())
                .map(ModelFile::read);
        if (now.isEmpty()) {
            state.forgetModel(network, seen.via(), seen.path());
            return Optional.empty();
        }
        if (now.get().equals(seen.model())) {
            return Optional.of(seen);
        }
        state.seeModel(network, seen.via(), seen.path(), now.get());
        return Optional.of(new NeuralState.ModelEntry(seen.via(), seen.path(), now.get()));
    }

    /** The network's machine that trains the fastest, an AI Server before a computer. */
    public static Optional<NeuralMachines.Found> fastestTrainer(final ServerLevel level, final NetworkUuid network) {
        return NeuralMachines.on(level, network).stream()
                .filter(found -> found.machine().running() && found.machine().framework())
                .max(Comparator.comparingLong((NeuralMachines.Found found) -> found.machine().trainTokens()));
    }

    /** What {@code key}'s stock did, Operation by Operation, as the Mainframe's log keeps it. */
    public static List<StockSeries.Change> changes(final MainframeBlockEntity mainframe, final StorageKey key) {
        final List<StockSeries.Change> out = new ArrayList<>();
        for (final OperationRecord record : mainframe.recentOperations()) {
            if (record.key() == null || !record.key().equals(key) || record.moved() <= 0L) {
                continue;
            }
            final long delta = switch (record.type()) {
                case OperationRecord.TYPE_INSERT, OperationRecord.TYPE_STORE, OperationRecord.TYPE_CRAFT,
                     OperationRecord.TYPE_FETCH, OperationRecord.TYPE_INFER, OperationRecord.TYPE_RECEIVE,
                     OperationRecord.TYPE_RESTORE -> record.moved();
                case OperationRecord.TYPE_SELECT, OperationRecord.TYPE_DELETE, OperationRecord.TYPE_DROP,
                     OperationRecord.TYPE_SAMPLE, OperationRecord.TYPE_SEND -> -record.moved();
                default -> 0L;
            };
            if (delta != 0L) {
                out.add(new StockSeries.Change(record.settledAt(), delta));
            }
        }
        return out;
    }

    /** {@code bytes} as a person reads a size: {@code 3.1GB}. */
    public static String bytesText(final long bytes) {
        return UnitFormatter.forCurrentLocale().compact(bytes, Unit.BYTES);
    }

    /* Writes the weights of the models being made, and lets go of what the switched-off machines held. */
    private static void tick(final MinecraftServer server) {
        final NeuralState state = NeuralState.of(server);
        final ServerLevel overworld = server.overworld();
        final List<NeuralState.Creation> refused = new ArrayList<>();
        for (int i = state.creations().size() - 1; i >= 0; i--) {
            final NeuralState.Creation creation = state.creations().get(i);
            final long done = creation.doneTicks() + EVERY;
            if (done < creation.totalTicks()) {
                state.creationAt(i, new NeuralState.Creation(creation.network(), creation.via(), creation.path(),
                        creation.model().writing((int) (done * ModelFile.WRITTEN / creation.totalTicks())),
                        creation.totalTicks(), done));
                continue;
            }
            // One whose file was deleted while its weights were written stays deleted.
            final boolean answers = NeuralFiles.answers(overworld, creation.network(), creation.via(),
                    creation.path());
            if (answers && NeuralFiles.sizeOf(overworld, creation.network(), creation.via(), creation.path()) < 0L) {
                state.creationAt(i, null);
                continue;
            }
            final ModelFile made = creation.model().writing(ModelFile.WRITTEN);
            if (NeuralFiles.write(overworld, creation.network(), creation.via(), creation.path(), made.write())) {
                state.seeModel(creation.network(), creation.via(), creation.path(), made);
                state.creationAt(i, null);
            } else if (answers) {
                // Its computer is there and will not take the file. One that is off or away is waited for instead.
                if (done >= creation.totalTicks() + GIVES_UP_AFTER) {
                    refused.add(creation);
                } else {
                    state.creationAt(i, new NeuralState.Creation(creation.network(), creation.via(), creation.path(),
                            creation.model(), creation.totalTicks(), done));
                }
            }
        }
        // Apart from the walk above, since forgetting a model lets go of its writing.
        for (final NeuralState.Creation creation : refused) {
            giveUp(overworld, state, creation);
        }
        // A machine switched off lets go of its video memory; one whose chunk is not loaded keeps it.
        final Set<NetworkUuid> networks = new HashSet<>();
        state.allLoaded().values().forEach(models -> models.forEach(model -> networks.add(model.network())));
        for (final NetworkUuid network : networks) {
            for (final NeuralMachines.Found found : NeuralMachines.on(overworld, network)) {
                if (!found.machine().running() && !state.loaded(found.machine().node()).isEmpty()) {
                    state.unloadAll(found.machine().node());
                }
            }
        }
        review(server, state);
    }

    /* Drops a model whose weights its disk would not take, with the file begun for it, and says so in the log. */
    private static void giveUp(final ServerLevel level, final NeuralState state,
                               final NeuralState.Creation creation) {
        NeuralFiles.delete(level, creation.network(), creation.via(), creation.path());
        state.forgetModel(creation.network(), creation.via(), creation.path());
        // Each dimension keeps the logs of its own networks.
        final ServerLevel home = runningIn(level.getServer(), creation.network());
        NetworkEvents.record(home == null ? level : home, creation.network(), EventLevel.WARN, creation.via(),
                NeuralFiles.host(level, creation.network(), creation.via()).map(NetworkHosts.Host::hostname)
                        .orElse(""), NeuralTexts.NOT_WRITTEN.with(creation.path()));
    }

    /*
     * Holds each network's catalogue to its disks, a file a second in turn: a player deletes, moves and copies over
     * files with any program, and nothing tells the catalogue, which would list for ever what is gone. A file is only
     * weighed, and opened when it is gone or weighs another thing: opened each time, its disk would never fall silent.
     */
    private static void review(final MinecraftServer server, final NeuralState state) {
        final int turn = server.getTickCount() / EVERY;
        for (final NetworkUuid network : state.networks()) {
            final List<NeuralState.ModelEntry> models = state.models(network);
            final List<NeuralState.DatasetEntry> datasets = state.datasets(network);
            final int files = models.size() + datasets.size();
            final ServerLevel level = files == 0 ? null : runningIn(server, network);
            if (level == null) {
                continue;
            }
            final int at = Math.floorMod(turn, files);
            if (at < models.size()) {
                final NeuralState.ModelEntry seen = models.get(at);
                if (NeuralFiles.sizeOf(level, network, seen.via(), seen.path()) != seen.model().bytes()) {
                    asItsFileIs(level, network, seen);
                }
                continue;
            }
            final NeuralState.DatasetEntry seen = datasets.get(at - models.size());
            if (NeuralFiles.sizeOf(level, network, seen.via(), seen.path()) == seen.dataset().bytes()
                    || !NeuralFiles.answers(level, network, seen.via(), seen.path())) {
                continue;
            }
            final Optional<DatasetFile> now = NeuralFiles.read(level, network, seen.via(), seen.path())
                    .map(DatasetFile::read);
            if (now.isEmpty()) {
                state.forgetDataset(network, seen.via(), seen.path());
            } else if (!now.get().equals(seen.dataset())) {
                state.seeDataset(network, seen.via(), seen.path(), now.get());
            }
        }
    }

    /* The dimension the Mainframe of {@code network} runs in, or null while none does. */
    @Nullable
    private static ServerLevel runningIn(final MinecraftServer server, final NetworkUuid network) {
        for (final ServerLevel level : server.getAllLevels()) {
            if (NetworkLookup.resolveMainframe(level, network) != null) {
                return level;
            }
        }
        return null;
    }

    private static String verbOf(final Architecture architecture) {
        return architecture.serializedName().toUpperCase(Locale.ROOT);
    }

    @Nullable
    private static ServerLevel levelOf(final MainframeBlockEntity mainframe) {
        return mainframe.getLevel() instanceof ServerLevel level ? level : null;
    }

    /* The item as its players read it, in their own language, rather than by its id. */
    private static Text shownName(final StorageKey key) {
        return GameText.of(key.displayName());
    }

    /* The Operation's id as its rows show it, which is what PAUSE and CANCEL take. */
    private static String shortId(final INetworkOperation operation) {
        return ShortId.of(operation.operationId().toString());
    }

    /**
     * What asking the AI came to.
     *
     * @param ok        whether it was done or started
     * @param said      what to tell the one who asked
     * @param operation the Operation started, or null for one done at once or refused
     */
    public record Outcome(boolean ok, Text said, @Nullable INetworkOperation operation) {

        static Outcome started(final Text said, final INetworkOperation operation) {
            return new Outcome(true, said, operation);
        }

        static Outcome done(final Text said) {
            return new Outcome(true, said, null);
        }

        static Outcome refused(final Text said) {
            return new Outcome(false, said, null);
        }
    }
}
