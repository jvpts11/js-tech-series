/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.refined;

import com.refinedmods.refinedstorage.api.autocrafting.Ingredient;
import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.PatternLayout;
import com.refinedmods.refinedstorage.api.autocrafting.calculation.CancellationToken;
import com.refinedmods.refinedstorage.api.autocrafting.status.TaskStatus;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSink;
import com.refinedmods.refinedstorage.api.autocrafting.task.Task;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskId;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskImpl;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.autocrafting.AutocraftingNetworkComponent;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.patternprovider.PatternProviderNetworkNode;
import com.refinedmods.refinedstorage.api.network.node.GraphNetworkComponent;
import com.refinedmods.refinedstorage.api.network.node.container.NetworkNodeContainer;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.network.storage.StorageProvider;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.api.storage.Storage;
import com.refinedmods.refinedstorage.api.storage.composite.PriorityProvider;
import com.refinedmods.refinedstorage.api.storage.external.ExternalStorage;
import com.refinedmods.refinedstorage.api.storage.external.ExternalStorageProvider;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.support.network.ConnectionSink;
import com.refinedmods.refinedstorage.common.api.support.network.ConnectionStrategy;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.integration.BridgeLeads;
import dev.jstech.computers.integration.ForeignGrids;
import dev.jstech.computers.integration.IBridgeAdapter;
import dev.jstech.computers.integration.IForeignGrid;
import dev.jstech.computers.integration.NetworkBridgeBlockEntity;
import dev.jstech.computers.integration.NetworkBridgeTexts;
import dev.jstech.computers.integration.NetworkBridges;
import dev.jstech.computers.operation.ForeignStores;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.ForeignSupplies;
import dev.jstech.computers.wan.IForeignSupply;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.persistence.SavedValue;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * A Refined Computational Interface's adapter (computers/docs/AE2_AND_REFINED_STORAGE.md): its node
 * on the Refined Storage network at its face, through which each network takes, stores and has made what the other
 * holds and makes. Refined Storage is lent our network's storage as one of its own, and offered each of our recipes as
 * a processing pattern: its task sends the pattern's ingredients here, our network makes the result and the
 * interface hands it over. Our network is lent Refined Storage's storage as another store of its own, and offered
 * what it makes, which an order draws on when it falls short, a Refined Storage task bringing it. Items and fluids
 * cross, and Mekanism's chemicals with Refined Storage's Mekanism integration installed.
 */
final class RefinedBridge implements IBridgeAdapter, IForeignGrid {

    private final NetworkBridgeBlockEntity bridge;
    private final ExternalStorage shared;
    private final Node node;
    private final NetworkNodeContainerProvider provider;
    private final RefinedStore lent = new RefinedStore();
    private final IForeignSupply supply = new RefinedSupply();
    private final NetworkBridges.Crafts crafts = new NetworkBridges.Crafts();
    /* What Refined Storage's tasks wait for from us: the results of the patterns whose ingredients it sent. */
    private final Map<StorageKey, Long> owed = new LinkedHashMap<>();
    /* Our recipes as the node offers them, each pattern with its result, in the node's slots' order. */
    private final Map<Pattern, StorageKey> offered = new LinkedHashMap<>();
    private final List<Asked> asked = new ArrayList<>();
    private final Actor actor = () -> ACTOR;
    private Set<StorageKey> refinedMakes = Set.of();
    private boolean initialized;
    /*
     * Whether it shows each network the other's storage, when several interfaces join the two (BridgeLeads). The rest
     * keep offering our recipes and serving the tasks they were given: a task is one interface's alone, never two's.
     */
    private boolean leading;
    private int clock;
    private @Nullable ServerLevel level;
    private @Nullable NetworkUuid network;

    /* How many of our recipes the node offers at most: its slots. */
    private static final int MOST_PATTERNS = 1024;
    /* What the node draws from the Refined Storage network, in its energy a tick. */
    private static final long ENERGY = 4L;
    /* How often what is owed is handed over and our storage shown again, and the recipes looked at, in ticks. */
    private static final int SERVE_EVERY = 20;
    private static final int OFFER_EVERY = 100;
    /* The name Refined Storage keeps for what our network does in it, as its tasks' owner. */
    private static final String ACTOR = "J's Computers";
    /* How long a task asked for us may run with no room of Refined Storage's own for its result, in ticks. */
    private static final long NO_ROOM_WAIT = 20L * 30;
    /* An asked task whose result has had room all along. */
    private static final long NOT_ROOMLESS = -1L;

    RefinedBridge(final NetworkBridgeBlockEntity bridge) {
        this.bridge = bridge;
        this.shared = new Shared(new OursForRefined());
        this.node = new Node();
        this.provider = RefinedStorageApi.INSTANCE.createNetworkNodeContainerProvider();
        provider.addContainer(RefinedStorageApi.INSTANCE.createNetworkNodeContainer(bridge, node)
                .connectionStrategy(new FaceOnly())
                .build());
    }

    @Override
    public void tick(final ServerLevel server, final @Nullable NetworkUuid at) {
        this.level = server;
        this.network = at;
        if (!initialized) {
            initialized = true;
            provider.initialize(server, () -> {
            });
        }
        final boolean active = at != null && powered();
        final long now = server.getGameTime();
        final Network refined = node.getNetwork();
        final boolean leads = active && refined != null && BridgeLeads.leads(at, refined, bridge, now);
        if (active != node.isActive() || leads != leading) {
            node.setActive(active);
            leading = leads;
            /* Shown again at once: off, or with another interface showing it, our storage shows it nothing. */
            shared.detectChanges();
        }
        node.doWork();
        if (!active) {
            return;
        }
        if (leading) {
            ForeignStores.of(server).publish(bridge.node(), at, lent, now);
            ForeignSupplies.of(server).publish(bridge.getBlockPos().asLong(), at, supply, now);
        }
        if (clock % OFFER_EVERY == 0) {
            lookAtMakes(server, at);
        }
        if (clock % SERVE_EVERY == 0) {
            shared.detectChanges();
            serveTasks(server, at);
        }
        clock++;
        for (final Asked one : List.copyOf(asked)) {
            one.tick();
        }
        asked.removeIf(Asked::done);
    }

    @Override
    public void removed() {
        // Nothing carries an order on once its interface is gone, so whoever waits for one is told it is over.
        asked.forEach(Asked::lost);
        asked.clear();
        if (initialized) {
            provider.remove(level);
            initialized = false;
        }
    }

    @Override
    public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final ListTag owing = new ListTag();
        // By the registries: an enchantment or a trim names one of theirs, and has no plain form.
        final RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        owed.forEach((key, amount) -> SavedValue.written(StorageKey.CODEC.encodeStart(ops, key), JsComputers.LOGGER,
                "a result owed to Refined Storage").ifPresent(id -> {
                    final CompoundTag one = new CompoundTag();
                    one.put("Key", id);
                    one.putLong("Amount", amount);
                    owing.add(one);
                }));
        tag.put("Owed", owing);
        final ListTag tasks = new ListTag();
        for (final Task task : node.getTasks()) {
            if (task instanceof TaskImpl kept) {
                RefinedTasks.write(kept.createSnapshot(), registries).ifPresent(tasks::add);
            }
        }
        tag.put("Tasks", tasks);
    }

    @Override
    public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
        owed.clear();
        final RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (final Tag one : tag.getList("Owed", Tag.TAG_COMPOUND)) {
            final CompoundTag owing = (CompoundTag) one;
            SavedValue.read(StorageKey.CODEC.parse(ops, owing.get("Key")), JsComputers.LOGGER,
                    "a result owed to Refined Storage")
                    .ifPresent(key -> owed.put(key, owing.getLong("Amount")));
        }
        if (node.getTasks().isEmpty()) {
            for (final Tag one : tag.getList("Tasks", Tag.TAG_COMPOUND)) {
                RefinedTasks.read(one, registries).ifPresent(task -> node.addTask(new TaskImpl(task)));
            }
        }
    }

    /** What Refined Storage's cables meet at its face. */
    NetworkNodeContainerProvider provider() {
        return provider;
    }

    @Override
    public String mod() {
        return IForeignGrid.REFINED;
    }

    @Override
    public Map<StorageKey, Long> held() {
        return lent.readNow();
    }

    @Override
    public long give(final StorageKey key, final long amount) {
        final ServerLevel server = level;
        final NetworkUuid at = network;
        if (server == null || at == null || amount <= 0L) {
            return 0L;
        }
        final long taken = NetworkBridges.extract(server, at, key, amount, false);
        final long given = lent.give(key, taken);
        if (given < taken) {
            NetworkBridges.insert(server, at, key, taken - given, false);
        }
        return given;
    }

    @Override
    public long take(final StorageKey key, final long amount) {
        final ServerLevel server = level;
        final NetworkUuid at = network;
        if (server == null || at == null || amount <= 0L) {
            return 0L;
        }
        final long taken = lent.take(key, amount);
        final long put = NetworkBridges.insert(server, at, key, taken, false);
        if (put < taken) {
            lent.give(key, taken - put);
        }
        return put;
    }

    @Override
    public @Nullable Job craft(final StorageKey key, final long amount) {
        final ServerLevel server = level;
        final NetworkUuid at = network;
        if (server == null || at == null || amount <= 0L) {
            return null;
        }
        // What Refined Storage makes for a program comes to our network, as what it makes for an order does.
        return ForeignGrids.jobOf(supply.bring(key, amount, true,
                (made, count, simulate) -> NetworkBridges.insert(server, at, made, count, simulate)));
    }

    @Override
    public List<Cpu> cpus() {
        // Refined Storage keeps no crafting processors apart: its tasks run on the network as a whole.
        return List.of();
    }

    @Override
    public double energy() {
        final Network refined = node.getNetwork();
        return refined == null ? 0D : refined.getComponent(EnergyNetworkComponent.class).getStored();
    }

    private boolean powered() {
        final Network refined = node.getNetwork();
        return refined != null && (!RefinedStorageApi.INSTANCE.isEnergyRequired()
                || refined.getComponent(EnergyNetworkComponent.class).getStored() >= node.getEnergyUsage());
    }

    private @Nullable StorageNetworkComponent root() {
        final Network refined = node.getNetwork();
        return refined == null ? null : refined.getComponent(StorageNetworkComponent.class);
    }

    private @Nullable AutocraftingNetworkComponent autocrafting() {
        final Network refined = node.getNetwork();
        return refined == null ? null : refined.getComponent(AutocraftingNetworkComponent.class);
    }

    /* What our network makes, offered again as patterns when it changed; and what Refined Storage makes. */
    private void lookAtMakes(final ServerLevel server, final NetworkUuid at) {
        final Map<Pattern, StorageKey> next = new LinkedHashMap<>();
        for (final NetworkBridges.Offer offer : NetworkBridges.offers(server, at)) {
            final Pattern pattern = patternOf(offer);
            if (pattern != null && next.size() < MOST_PATTERNS) {
                next.put(pattern, offer.result());
            }
        }
        if (!next.keySet().equals(offered.keySet())) {
            final int before = offered.size();
            int slot = 0;
            for (final Pattern pattern : next.keySet()) {
                node.setPattern(slot++, pattern);
            }
            for (; slot < before; slot++) {
                node.setPattern(slot, null);
            }
            offered.clear();
            offered.putAll(next);
        }
        final AutocraftingNetworkComponent making = autocrafting();
        final Set<StorageKey> theirs = new HashSet<>();
        if (making != null) {
            for (final ResourceKey key : making.getOutputs()) {
                final StorageKey ourKey = ours(key);
                if (ourKey != null && !offered.containsValue(ourKey)) {
                    theirs.add(ourKey);
                }
            }
        }
        refinedMakes = Set.copyOf(theirs);
    }

    /* One of our recipes as Refined Storage's pattern: null when it takes or makes what Refined Storage cannot keep. */
    private @Nullable Pattern patternOf(final NetworkBridges.Offer offer) {
        final ResourceKey result = refined(offer.result());
        if (result == null) {
            return null;
        }
        final List<Ingredient> ingredients = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> takes : offer.takes().entrySet()) {
            final ResourceKey taken = refined(takes.getKey());
            if (taken == null) {
                return null;
            }
            ingredients.add(new Ingredient(takes.getValue(), List.of(taken)));
        }
        final UUID id = UUID.nameUUIDFromBytes((bridge.node().value() + "/" + offer.result())
                .getBytes(StandardCharsets.UTF_8));
        return new Pattern(id, PatternLayout.external(ingredients,
                List.of(new ResourceAmount(result, offer.yields()))));
    }

    /*
     * Refined Storage's task sent a pattern's ingredients: into our network with them, and its result owed. They go
     * in whole or not at all; what our network could not take after all goes back to Refined Storage.
     */
    private ExternalPatternSink.Result accept(final Pattern pattern, final Collection<ResourceAmount> resources,
                                              final Action action) {
        final StorageKey made = offered.get(pattern);
        final ServerLevel server = level;
        final NetworkUuid at = network;
        if (made == null || server == null || at == null) {
            return ExternalPatternSink.Result.SKIPPED;
        }
        for (final ResourceAmount sent : resources) {
            final StorageKey key = ours(sent.resource());
            if (key == null || NetworkBridges.insert(server, at, key, sent.amount(), true) < sent.amount()) {
                return ExternalPatternSink.Result.REJECTED;
            }
        }
        if (action == Action.SIMULATE) {
            return ExternalPatternSink.Result.ACCEPTED;
        }
        final StorageNetworkComponent root = root();
        for (final ResourceAmount sent : resources) {
            final long taken = NetworkBridges.insert(server, at, ours(sent.resource()), sent.amount(), false);
            if (taken < sent.amount() && root != null) {
                NetworkBridges.read(() -> root.insert(sent.resource(), sent.amount() - taken, Action.EXECUTE, actor));
            }
        }
        owed.merge(made, pattern.layout().outputs().getFirst().amount(), Long::sum);
        return ExternalPatternSink.Result.ACCEPTED;
    }

    /*
     * What Refined Storage's tasks wait for from us, handed over from what our network holds, the rest had made here;
     * never more than its tasks still wait for, so a task cancelled there stops our craft for it. A result whose
     * pattern is not offered yet, as the world loads, waits for it.
     */
    private void serveTasks(final ServerLevel server, final NetworkUuid at) {
        final StorageNetworkComponent root = root();
        final AutocraftingNetworkComponent making = autocrafting();
        if (root == null || making == null) {
            return;
        }
        final Map<StorageKey, Long> waiting = resultsAwaited(making);
        for (final StorageKey key : List.copyOf(owed.keySet())) {
            if (!offered.containsValue(key)) {
                continue;
            }
            long left = Math.min(owed.get(key), waiting.getOrDefault(key, 0L));
            final ResourceKey theirs = refined(key);
            final long have = left <= 0L || theirs == null ? 0L : NetworkBridges.count(server, at, key);
            if (have > 0L) {
                final long taken = NetworkBridges.extract(server, at, key, Math.min(left, have), false);
                final long handed = NetworkBridges.read(() -> root.insert(theirs, taken, Action.EXECUTE, actor));
                if (handed < taken) {
                    NetworkBridges.insert(server, at, key, taken - handed, false);
                }
                left -= handed;
            }
            if (left <= 0L) {
                owed.remove(key);
                crafts.forget(key);
            } else {
                owed.put(key, left);
                crafts.ensure(server, at, key, left, NetworkBridgeTexts.REFINED.english());
            }
        }
    }

    /*
     * How much of each result of ours Refined Storage's tasks still wait for: a task counts as processing the
     * ingredients it sent and has not had the result of yet, so each offered pattern is awaited for as many runs as
     * its ingredients are processing. Ingredients other patterns share count for each of them: never too few.
     */
    private Map<StorageKey, Long> resultsAwaited(final AutocraftingNetworkComponent making) {
        final Map<ResourceKey, Long> processing = new HashMap<>();
        for (final TaskStatus status : making.getStatuses()) {
            for (final TaskStatus.Item item : status.items()) {
                if (item.processing() > 0L) {
                    processing.merge(item.resource(), item.processing(), Long::sum);
                }
            }
        }
        final Map<StorageKey, Long> waiting = new HashMap<>();
        for (final Map.Entry<Pattern, StorageKey> one : offered.entrySet()) {
            long runs = Long.MAX_VALUE;
            for (final Ingredient ingredient : one.getKey().layout().ingredients()) {
                long sent = 0L;
                for (final ResourceKey input : ingredient.inputs()) {
                    sent += processing.getOrDefault(input, 0L);
                }
                runs = Math.min(runs, sent / ingredient.amount());
            }
            if (runs > 0L && runs != Long.MAX_VALUE) {
                waiting.merge(one.getValue(), runs * one.getKey().layout().outputs().getFirst().amount(),
                        Long::sum);
            }
        }
        return waiting;
    }

    /* {@code key} as Refined Storage keeps it, by the level's registries; null where it has no kind for it. */
    private @Nullable ResourceKey refined(final StorageKey key) {
        final ServerLevel server = level;
        return server == null ? null : RefinedKeys.refined(key, server.registryAccess());
    }

    /* {@code key} as our network keeps it, by the level's registries; null where it has no kind for it. */
    private @Nullable StorageKey ours(final ResourceKey key) {
        final ServerLevel server = level;
        return server == null ? null : RefinedKeys.ours(key, server.registryAccess());
    }

    /*
     * What Refined Storage shows that is a network of ours lent to it, through this interface or any other one on it:
     * none of it is Refined Storage's own, and none can be taken from it for a network of ours.
     */
    private Map<ResourceKey, Long> shownByInterfaces() {
        final Map<ResourceKey, Long> shown = new HashMap<>();
        final Network refined = node.getNetwork();
        if (refined == null) {
            return shown;
        }
        for (final NetworkNodeContainer container : refined.getComponent(GraphNetworkComponent.class)
                .getContainers()) {
            if (container.getNode() instanceof Node other) {
                for (final ResourceAmount one : other.getStorage().getAll()) {
                    shown.merge(one.resource(), one.amount(), Long::sum);
                }
            }
        }
        return shown;
    }

    /* Whether an order of ours waits for {@code key} from Refined Storage: it is not to come back into our storage. */
    private boolean awaited(final StorageKey key) {
        for (final Asked one : asked) {
            if (one.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    /* The node at its face: Refined Storage's patterns of our recipes, and our storage as one of its own. */
    private final class Node extends PatternProviderNetworkNode implements StorageProvider {

        private Node() {
            super(ENERGY, MOST_PATTERNS);
        }

        @Override
        public Storage getStorage() {
            return shared;
        }

        @Override
        public ExternalPatternSink.Result accept(final Pattern pattern, final Collection<ResourceAmount> resources,
                                                 final Action action) {
            return RefinedBridge.this.accept(pattern, resources, action);
        }
    }

    /*
     * Our storage as one of Refined Storage's own, filled and drawn from last: Refined Storage fills its own disks
     * first, as our network fills its own drives before Refined Storage's.
     */
    private static final class Shared extends ExternalStorage implements PriorityProvider {

        Shared(final ExternalStorageProvider ours) {
            super(ours, (resource, by) -> {
            });
        }

        @Override
        public int getInsertPriority() {
            return Integer.MIN_VALUE;
        }

        @Override
        public int getExtractPriority() {
            return Integer.MIN_VALUE;
        }
    }

    /* Refined Storage's cables join it only at its face. */
    private final class FaceOnly implements ConnectionStrategy {

        @Override
        public void addOutgoingConnections(final ConnectionSink sink) {
            final Direction face = bridge.face();
            sink.tryConnectInSameDimension(bridge.getBlockPos().relative(face), face.getOpposite());
        }

        @Override
        public boolean canAcceptIncomingConnection(final Direction incoming, final BlockState connecting) {
            return incoming == bridge.face();
        }
    }

    /*
     * Our network's storage as Refined Storage sees it: its own items, fluids and chemicals, never what it sees of
     * Refined Storage's.
     */
    private final class OursForRefined implements ExternalStorageProvider {

        @Override
        public Iterator<ResourceAmount> iterator() {
            final ServerLevel server = level;
            final NetworkUuid at = network;
            if (NetworkBridges.reading() || !leading || server == null || at == null || !node.isActive()) {
                return List.<ResourceAmount>of().iterator();
            }
            final List<ResourceAmount> held = new ArrayList<>();
            for (final Map.Entry<StorageKey, Long> one : NetworkBridges.stock(server, at).entrySet()) {
                final ResourceKey theirs = one.getValue() > 0L ? refined(one.getKey()) : null;
                if (theirs != null) {
                    held.add(new ResourceAmount(theirs, one.getValue()));
                }
            }
            return held.iterator();
        }

        @Override
        public long insert(final ResourceKey what, final long amount, final Action action, final Actor by) {
            final StorageKey key = touched(what);
            if (key == null || awaited(key)) {
                return 0L;
            }
            return NetworkBridges.insert(level, network, key, amount, action == Action.SIMULATE);
        }

        @Override
        public long extract(final ResourceKey what, final long amount, final Action action, final Actor by) {
            final StorageKey key = touched(what);
            if (key == null) {
                return 0L;
            }
            return NetworkBridges.extract(level, network, key, amount, action == Action.SIMULATE);
        }

        /* The key of ours a resource is, or null when we keep no such thing, or while nothing of ours is touched. */
        private @Nullable StorageKey touched(final ResourceKey what) {
            if (NetworkBridges.reading() || !leading || level == null || network == null || !node.isActive()) {
                return null;
            }
            return ours(what);
        }
    }

    /* Refined Storage's storage lent to our network: its own items, fluids and chemicals, ours left out. */
    private final class RefinedStore extends NetworkBridges.LentStore {

        @Override
        protected Map<StorageKey, Long> readNow() {
            final StorageNetworkComponent root = root();
            final Map<StorageKey, Long> held = new HashMap<>();
            if (root == null) {
                return held;
            }
            final Map<ResourceKey, Long> shownOfOurs = shownByInterfaces();
            for (final ResourceAmount one : root.getAll()) {
                final long own = one.amount() - shownOfOurs.getOrDefault(one.resource(), 0L);
                final StorageKey key = own > 0L ? ours(one.resource()) : null;
                if (key != null) {
                    held.merge(key, own, Long::sum);
                }
            }
            return held;
        }

        @Override
        protected long now() {
            return level == null ? 0L : level.getGameTime();
        }

        @Override
        public long take(final StorageKey key, final long amount) {
            final StorageNetworkComponent root = root();
            final ResourceKey theirs = refined(key);
            if (root == null || theirs == null) {
                return 0L;
            }
            final long taken = NetworkBridges.read(() -> root.extract(theirs, amount, Action.EXECUTE, actor));
            stale();
            return taken;
        }

        @Override
        public long give(final StorageKey key, final long amount) {
            final StorageNetworkComponent root = root();
            final ResourceKey theirs = refined(key);
            if (root == null || theirs == null) {
                return 0L;
            }
            final long given = NetworkBridges.read(() -> root.insert(theirs, amount, Action.EXECUTE, actor));
            stale();
            return given;
        }
    }

    /* What Refined Storage makes, as our orders draw on it: never its stock, which our network already holds. */
    private final class RefinedSupply implements IForeignSupply {

        @Override
        public String name() {
            return NetworkBridgeTexts.REFINED.english();
        }

        @Override
        public Map<StorageKey, Long> stock() {
            return Map.of();
        }

        @Override
        public Set<StorageKey> makes() {
            return refinedMakes;
        }

        @Override
        public @Nullable Delivery bring(final StorageKey key, final long amount, final boolean made,
                                        final IDataSink into) {
            final AutocraftingNetworkComponent making = autocrafting();
            final ResourceKey theirs = refined(key);
            if (!made || making == null || theirs == null) {
                return null;
            }
            final Optional<TaskId> task = making.startTask(theirs, amount, actor, false, CancellationToken.NONE);
            final Asked one = new Asked(key, amount, into, task.orElse(null));
            asked.add(one);
            return one;
        }
    }

    /* A Refined Storage task an order of ours asked for: its result taken from Refined Storage once it is over. */
    private final class Asked implements IForeignSupply.Delivery {

        private final StorageKey key;
        private final long amount;
        private final IDataSink into;
        private final @Nullable TaskId task;
        private long brought;
        private boolean stopped;
        private @Nullable OperationFailure failure;
        /* The game time since which its result has had no room of Refined Storage's own, or none. */
        private long roomlessSince = NOT_ROOMLESS;

        private Asked(final StorageKey key, final long amount, final IDataSink into, final @Nullable TaskId task) {
            this.key = key;
            this.amount = amount;
            this.into = into;
            this.task = task;
            if (task == null) {
                failure = OperationFailure.of(NetworkBridgeTexts.REFINED_CANNOT, key.displayName().getString());
            }
        }

        @Override
        public void tick() {
            final AutocraftingNetworkComponent making = autocrafting();
            final StorageNetworkComponent root = root();
            final ResourceKey theirs = refined(key);
            if (done() || making == null || root == null || theirs == null) {
                return;
            }
            if (running(making)) {
                giveUpWithoutRoom(making, root, theirs);
                return;
            }
            final long taken = NetworkBridges.read(() -> root.extract(theirs, amount - brought, Action.EXECUTE,
                    actor));
            final long accepted = taken <= 0L ? 0L : into.insert(key, taken, false);
            if (accepted < taken) {
                NetworkBridges.read(() -> root.insert(theirs, taken - accepted, Action.EXECUTE, actor));
            }
            brought += accepted;
            if (brought < amount) {
                failure = OperationFailure.of(NetworkBridgeTexts.REFINED_ENDED, key.displayName().getString());
            }
        }

        /*
         * While the task runs, what it makes can only go to Refined Storage's own storage: ours keeps nothing an order
         * waits for from it. With no room there for a while, the task could never end, so the order gives up on it,
         * says why and stops the task, rather than wait for ever as if it were making something.
         */
        private void giveUpWithoutRoom(final AutocraftingNetworkComponent making, final StorageNetworkComponent root,
                                       final ResourceKey theirs) {
            final ServerLevel server = level;
            if (server == null) {
                return;
            }
            // Read with ours out of it, as everything Refined Storage is told of ours while we read it.
            final long room = NetworkBridges.read(() -> root.insert(theirs, 1L, Action.SIMULATE, actor));
            if (room > 0L) {
                roomlessSince = NOT_ROOMLESS;
                return;
            }
            final long now = server.getGameTime();
            if (roomlessSince == NOT_ROOMLESS) {
                roomlessSince = now;
            } else if (now - roomlessSince >= NO_ROOM_WAIT) {
                failure = OperationFailure.of(NetworkBridgeTexts.REFINED_NO_ROOM, key.displayName().getString());
                if (task != null) {
                    making.cancel(task);
                }
            }
        }

        @Override
        public boolean done() {
            return stopped || failure != null || brought >= amount;
        }

        @Override
        public long brought() {
            return brought;
        }

        @Override
        public @Nullable OperationFailure failure() {
            return failure;
        }

        @Override
        public void cancel() {
            stopped = true;
            final AutocraftingNetworkComponent making = autocrafting();
            if (task != null && making != null && running(making)) {
                making.cancel(task);
            }
        }

        /* Its interface is gone, broken or its chunk unloaded: what the task makes stays in Refined Storage. */
        private void lost() {
            if (!done()) {
                failure = OperationFailure.of(NetworkBridgeTexts.REFINED_GONE, key.displayName().getString());
            }
        }

        private boolean running(final AutocraftingNetworkComponent making) {
            for (final TaskStatus status : making.getStatuses()) {
                if (status.info().id().equals(task)) {
                    return true;
                }
            }
            return false;
        }
    }
}
