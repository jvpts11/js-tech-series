/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.core.persistence.SaveLayout;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * What the world knows of its networks' AI (computers/docs/design/ai.md): the models and datasets each network's
 * programs have seen, by the file each is in (the file is the truth, this is its catalogue), the models loaded in each
 * machine's video memory, the untrained models whose weights are still being written, and the tokens each network
 * generated in the last hour, minute by minute.
 */
public final class NeuralState extends SavedData {

    private final Map<NetworkUuid, Catalog> catalogs = new HashMap<>();
    private final Map<NodeUuid, List<Loaded>> loaded = new HashMap<>();
    private final List<Creation> creations = new ArrayList<>();
    private final Map<NetworkUuid, Tokens> tokens = new HashMap<>();
    /* Each machine's own tokens of the last hour, for its This PC page; kept while the server runs, not saved. */
    private final Map<NodeUuid, Tokens> machineTokens = new HashMap<>();

    public static final SaveLayout LAYOUT = SaveLayout.of(JsComputers.MODID + ":neural");
    /** How many minutes of tokens a network's history keeps. */
    public static final int HISTORY_MINUTES = 60;

    private static final String FILE = "jsc_neural";
    private static final long TICKS_A_MINUTE = 1_200L;

    /** The state of {@code server}'s world. */
    public static NeuralState of(final MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), FILE);
    }

    public static SavedData.Factory<NeuralState> factory() {
        return new SavedData.Factory<>(NeuralState::new, NeuralState::load);
    }

    /** Every model {@code network}'s programs have seen, in the order they were seen. */
    public List<ModelEntry> models(final NetworkUuid network) {
        final Catalog catalog = catalogs.get(network);
        return catalog == null ? List.of() : List.copyOf(catalog.models.values());
    }

    /** Every dataset {@code network}'s programs have seen. */
    public List<DatasetEntry> datasets(final NetworkUuid network) {
        final Catalog catalog = catalogs.get(network);
        return catalog == null ? List.of() : List.copyOf(catalog.datasets.values());
    }

    /**
     * The model of {@code network} called {@code name}: by the name the player gave it or by its file's name, the
     * case not minded; empty when none is.
     */
    public Optional<ModelEntry> model(final NetworkUuid network, final String name) {
        final String wanted = name.toLowerCase(Locale.ROOT);
        for (final ModelEntry entry : models(network)) {
            if (entry.model().name().toLowerCase(Locale.ROOT).equals(wanted)
                    || NeuralFiles.stem(entry.path()).toLowerCase(Locale.ROOT).equals(wanted)
                    || entry.path().equalsIgnoreCase(name)) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    /** The model with id {@code id} on {@code network}, whatever its file is called. */
    public Optional<ModelEntry> model(final NetworkUuid network, final UUID id) {
        for (final ModelEntry entry : models(network)) {
            if (entry.model().id().equals(id)) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    /** Writes down what a model's file holds now, where it is. */
    public void seeModel(final NetworkUuid network, final NodeUuid via, final String path, final ModelFile model) {
        catalog(network).models.put(key(via, path), new ModelEntry(via, path, model));
        // Every machine with it loaded serves what it learned last only after loading it again, as a real one.
        setDirty();
    }

    /** Writes down what a dataset's file holds now, where it is. */
    public void seeDataset(final NetworkUuid network, final NodeUuid via, final String path,
                           final DatasetFile dataset) {
        catalog(network).datasets.put(key(via, path), new DatasetEntry(via, path, dataset));
        setDirty();
    }

    /** Forgets the model in the file at {@code path}: it was deleted, or is no longer a model. */
    public void forgetModel(final NetworkUuid network, final NodeUuid via, final String path) {
        final Catalog catalog = catalogs.get(network);
        if (catalog != null && catalog.models.remove(key(via, path)) != null) {
            setDirty();
        }
    }

    /** Forgets the dataset in the file at {@code path}. */
    public void forgetDataset(final NetworkUuid network, final NodeUuid via, final String path) {
        final Catalog catalog = catalogs.get(network);
        if (catalog != null && catalog.datasets.remove(key(via, path)) != null) {
            setDirty();
        }
    }

    /** The models loaded in {@code machine}'s memory. */
    public List<Loaded> loaded(final NodeUuid machine) {
        return Collections.unmodifiableList(loaded.getOrDefault(machine, List.of()));
    }

    /** Every machine with models loaded, and its models. */
    public Map<NodeUuid, List<Loaded>> allLoaded() {
        return Collections.unmodifiableMap(loaded);
    }

    /** Loads {@code model} into {@code machine}, placed as {@code offload} says; one already loaded is replaced. */
    public void load(final NodeUuid machine, final Loaded model) {
        final List<Loaded> list = loaded.computeIfAbsent(machine, any -> new ArrayList<>());
        list.removeIf(each -> each.model().id().equals(model.model().id()));
        list.add(model);
        setDirty();
    }

    /** Unloads the model with id {@code model} from {@code machine}; whether it was loaded. */
    public boolean unload(final NodeUuid machine, final UUID model) {
        final List<Loaded> list = loaded.get(machine);
        if (list == null || !list.removeIf(each -> each.model().id().equals(model))) {
            return false;
        }
        if (list.isEmpty()) {
            loaded.remove(machine);
        }
        setDirty();
        return true;
    }

    /** Unloads everything from {@code machine}: it was switched off, and its video memory let go. */
    public void unloadAll(final NodeUuid machine) {
        if (loaded.remove(machine) != null) {
            setDirty();
        }
    }

    /** The untrained models whose weights are being written. */
    public List<Creation> creations() {
        return Collections.unmodifiableList(creations);
    }

    /** Starts writing a new model's weights. */
    public void startCreation(final Creation creation) {
        creations.add(creation);
        setDirty();
    }

    /** Replaces a creation with its next state; a finished one is let go of. */
    public void creationAt(final int index, @Nullable final Creation now) {
        if (now == null) {
            creations.remove(index);
        } else {
            creations.set(index, now);
        }
        setDirty();
    }

    /** Counts {@code count} tokens generated on {@code network} at game time {@code now}. */
    public void countTokens(final NetworkUuid network, final long now, final long count) {
        if (count > 0L) {
            tokens.computeIfAbsent(network, any -> new Tokens()).add(now / TICKS_A_MINUTE, count);
        }
    }

    /** The tokens {@code network} generated each minute of the last hour, the oldest first, as of game time now. */
    public long[] tokensLastHour(final NetworkUuid network, final long now) {
        final Tokens history = tokens.get(network);
        return history == null ? new long[HISTORY_MINUTES] : history.lastHour(now / TICKS_A_MINUTE);
    }

    /** Counts {@code count} tokens the machine {@code node} generated at game time {@code now}, for its own page. */
    public void countMachineTokens(final NodeUuid node, final long now, final long count) {
        if (count > 0L) {
            machineTokens.computeIfAbsent(node, any -> new Tokens()).add(now / TICKS_A_MINUTE, count);
        }
    }

    /** The tokens the machine {@code node} generated each minute of the last hour, the oldest first. */
    public long[] machineTokensLastHour(final NodeUuid node, final long now) {
        final Tokens history = machineTokens.get(node);
        return history == null ? new long[HISTORY_MINUTES] : history.lastHour(now / TICKS_A_MINUTE);
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final ListTag networks = new ListTag();
        for (final Map.Entry<NetworkUuid, Catalog> entry : catalogs.entrySet()) {
            final CompoundTag one = new CompoundTag();
            one.putUUID("Network", entry.getKey().value());
            final ListTag models = new ListTag();
            for (final ModelEntry model : entry.getValue().models.values()) {
                models.add(file(model.via(), model.path(), model.model().write()));
            }
            final ListTag datasets = new ListTag();
            for (final DatasetEntry dataset : entry.getValue().datasets.values()) {
                datasets.add(file(dataset.via(), dataset.path(), dataset.dataset().write()));
            }
            one.put("Models", models);
            one.put("Datasets", datasets);
            final Tokens history = tokens.get(entry.getKey());
            if (history != null) {
                one.putLong("TokensMinute", history.minute);
                one.putLongArray("Tokens", history.minutes);
            }
            networks.add(one);
        }
        tag.put("Networks", networks);
        final ListTag machines = new ListTag();
        for (final Map.Entry<NodeUuid, List<Loaded>> entry : loaded.entrySet()) {
            for (final Loaded model : entry.getValue()) {
                final CompoundTag one = file(model.via(), model.path(), model.model().write());
                one.putUUID("Machine", entry.getKey().value());
                one.putUUID("Network", model.network().value());
                one.putLong("Vram", model.offload().vramBytes());
                one.putLong("Memory", model.offload().memoryBytes());
                machines.add(one);
            }
        }
        tag.put("Loaded", machines);
        final ListTag making = new ListTag();
        for (final Creation creation : creations) {
            final CompoundTag one = file(creation.via(), creation.path(), creation.model().write());
            one.putUUID("Network", creation.network().value());
            one.putLong("Total", creation.totalTicks());
            one.putLong("Done", creation.doneTicks());
            making.add(one);
        }
        tag.put("Creating", making);
        return LAYOUT.stamp(tag);
    }

    private static NeuralState load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final CompoundTag tag = LAYOUT.read(saved);
        final NeuralState state = new NeuralState();
        for (final Tag element : tag.getList("Networks", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            if (!one.hasUUID("Network")) {
                continue;
            }
            final NetworkUuid network = new NetworkUuid(one.getUUID("Network"));
            final Catalog catalog = state.catalog(network);
            for (final Tag model : one.getList("Models", Tag.TAG_COMPOUND)) {
                final CompoundTag line = (CompoundTag) model;
                final ModelFile file = ModelFile.read(line.getString("Text"));
                if (file != null && line.hasUUID("Via")) {
                    final NodeUuid via = new NodeUuid(line.getUUID("Via"));
                    catalog.models.put(key(via, line.getString("Path")),
                            new ModelEntry(via, line.getString("Path"), file));
                }
            }
            for (final Tag dataset : one.getList("Datasets", Tag.TAG_COMPOUND)) {
                final CompoundTag line = (CompoundTag) dataset;
                final DatasetFile file = DatasetFile.read(line.getString("Text"));
                if (file != null && line.hasUUID("Via")) {
                    final NodeUuid via = new NodeUuid(line.getUUID("Via"));
                    catalog.datasets.put(key(via, line.getString("Path")),
                            new DatasetEntry(via, line.getString("Path"), file));
                }
            }
            if (one.contains("Tokens")) {
                final Tokens history = new Tokens();
                history.minute = one.getLong("TokensMinute");
                final long[] read = one.getLongArray("Tokens");
                System.arraycopy(read, 0, history.minutes, 0, Math.min(read.length, HISTORY_MINUTES));
                state.tokens.put(network, history);
            }
        }
        for (final Tag element : tag.getList("Loaded", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            final ModelFile file = ModelFile.read(one.getString("Text"));
            if (file != null && one.hasUUID("Machine") && one.hasUUID("Via") && one.hasUUID("Network")) {
                state.loaded.computeIfAbsent(new NodeUuid(one.getUUID("Machine")), any -> new ArrayList<>())
                        .add(new Loaded(new NetworkUuid(one.getUUID("Network")), new NodeUuid(one.getUUID("Via")),
                                one.getString("Path"), file, new Offload(Math.max(0L, one.getLong("Vram")),
                                Math.max(0L, one.getLong("Memory")))));
            }
        }
        for (final Tag element : tag.getList("Creating", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            final ModelFile file = ModelFile.read(one.getString("Text"));
            if (file != null && one.hasUUID("Network") && one.hasUUID("Via")) {
                state.creations.add(new Creation(new NetworkUuid(one.getUUID("Network")),
                        new NodeUuid(one.getUUID("Via")), one.getString("Path"), file,
                        Math.max(1L, one.getLong("Total")), Math.max(0L, one.getLong("Done"))));
            }
        }
        return state;
    }

    private Catalog catalog(final NetworkUuid network) {
        return catalogs.computeIfAbsent(network, any -> new Catalog());
    }

    private static String key(final NodeUuid via, final String path) {
        return via.value() + "|" + path;
    }

    private static CompoundTag file(final NodeUuid via, final String path, final String text) {
        final CompoundTag one = new CompoundTag();
        one.putUUID("Via", via.value());
        one.putString("Path", path);
        one.putString("Text", text);
        return one;
    }

    /**
     * A model a network's programs have seen.
     *
     * @param via   the computer that reaches its file
     * @param path  the file's path as that computer reaches it
     * @param model what the file held when it was last seen
     */
    public record ModelEntry(NodeUuid via, String path, ModelFile model) {
    }

    /** A dataset a network's programs have seen, as {@link ModelEntry}. */
    public record DatasetEntry(NodeUuid via, String path, DatasetFile dataset) {
    }

    /**
     * A model loaded in a machine's memory.
     *
     * @param network the network of the machine it is loaded on
     * @param via     the computer whose disk it was loaded from
     * @param path    its file there
     * @param model   what it held when loaded: a machine serves what it loaded until it loads again
     * @param offload how much of it is in video memory and how much in system memory
     */
    public record Loaded(NetworkUuid network, NodeUuid via, String path, ModelFile model, Offload offload) {
    }

    /**
     * An untrained model whose weights are being written at its disk's speed.
     *
     * @param network    its network
     * @param via        the computer writing it
     * @param path       its file there
     * @param model      the model, written in full when it is done
     * @param totalTicks how long writing it takes
     * @param doneTicks  how long it has been written
     */
    public record Creation(NetworkUuid network, NodeUuid via, String path, ModelFile model, long totalTicks,
                           long doneTicks) {

        /** How much of its weights is written, in thousandths. */
        public int permille() {
            return (int) Math.min(ModelFile.WRITTEN, doneTicks * ModelFile.WRITTEN / Math.max(1L, totalTicks));
        }
    }

    /** A network's catalogue. */
    private static final class Catalog {
        private final Map<String, ModelEntry> models = new LinkedHashMap<>();
        private final Map<String, DatasetEntry> datasets = new LinkedHashMap<>();
    }

    /** A network's tokens of the last hour, one counter a minute in a ring. */
    private static final class Tokens {
        private final long[] minutes = new long[HISTORY_MINUTES];
        private long minute;

        private void add(final long now, final long count) {
            roll(now);
            final int at = (int) Math.floorMod(now, (long) HISTORY_MINUTES);
            minutes[at] = minutes[at] > Long.MAX_VALUE - count ? Long.MAX_VALUE : minutes[at] + count;
        }

        private long[] lastHour(final long now) {
            roll(now);
            final long[] out = new long[HISTORY_MINUTES];
            for (int i = 0; i < HISTORY_MINUTES; i++) {
                out[i] = minutes[(int) Math.floorMod(now - HISTORY_MINUTES + 1 + i, (long) HISTORY_MINUTES)];
            }
            return out;
        }

        /* Clears the minutes passed since the last count, so an hour-old count is not read as this minute's. */
        private void roll(final long now) {
            if (now <= minute) {
                return;
            }
            final long gap = Math.min(HISTORY_MINUTES, now - minute);
            for (long m = 1; m <= gap; m++) {
                minutes[(int) Math.floorMod(minute + m, (long) HISTORY_MINUTES)] = 0L;
            }
            minute = now;
        }
    }
}
