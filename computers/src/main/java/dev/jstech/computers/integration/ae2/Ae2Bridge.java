/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.ae2;

import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.crafting.CalculationStrategy;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.crafting.ICraftingService;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.AEKeyFilter;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import com.google.common.collect.ImmutableSet;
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
import dev.jstech.core.text.GameText;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * An ME Computational Interface's adapter (computers/docs/AE2_AND_REFINED_STORAGE.md): its node on the ME network
 * at its face, taking a channel, through which each network takes, stores and has made what the other holds and
 * makes. AE2 is lent our network's storage as a cell it mounts, and is offered everything our network makes as AE2 lets
 * a Level Emitter offer what it makes: AE2 plans it without a pattern and waits for it, and the interface has it made
 * here and hands it over. Our network is lent AE2's storage as another store of its own, and offered what AE2 makes,
 * which an order draws on when it falls short, AE2's crafting job bringing it. Items and fluids cross, and Mekanism's
 * chemicals with Applied Mekanistics installed.
 */
final class Ae2Bridge implements IBridgeAdapter, IInWorldGridNodeHost, IGridNodeListener<Ae2Bridge>,
        IStorageProvider, ICraftingProvider, ICraftingRequester, IForeignGrid {

    private final NetworkBridgeBlockEntity bridge;
    private final IManagedGridNode node;
    private final OursForAe2 ours = new OursForAe2();
    private final Ae2Store lent = new Ae2Store();
    private final IForeignSupply supply = new Ae2Supply();
    private final NetworkBridges.Crafts crafts = new NetworkBridges.Crafts();
    private final List<Asked> asked = new ArrayList<>();
    private Set<AEKey> emitable = Set.of();
    private Set<StorageKey> aeMakes = Set.of();
    private boolean created;
    /* Whether it speaks for our network to the ME network, when several interfaces join the two (BridgeLeads). */
    private boolean leading;
    private int clock;
    private @Nullable ServerLevel level;
    private @Nullable NetworkUuid network;

    /* How often AE2's waiting jobs are served, and what each network makes looked at again, in ticks. */
    private static final int SERVE_EVERY = 20;
    private static final int MAKES_EVERY = 100;
    /* What the node draws from the ME network, idle, in AE per tick. */
    private static final double IDLE_POWER = 1.0;
    /*
     * Our storage's priority in the ME network: the lowest, so AE2 fills its own cells first, as our network fills
     * its own drives before AE2's. AE2 takes from the lowest priority first, as from any storage it overflows into.
     */
    private static final int OURS_LAST = Integer.MIN_VALUE;

    Ae2Bridge(final NetworkBridgeBlockEntity bridge) {
        this.bridge = bridge;
        this.node = GridHelper.createManagedNode(this, this)
                .setInWorldNode(true)
                .setTagName("ae2_node")
                .setVisualRepresentation(bridge.getBlockState().getBlock())
                .setIdlePowerUsage(IDLE_POWER)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setExposedOnSides(EnumSet.of(bridge.face()))
                .addService(IStorageProvider.class, this)
                .addService(ICraftingProvider.class, this)
                .addService(ICraftingRequester.class, this);
    }

    @Override
    public void tick(final ServerLevel server, final @Nullable NetworkUuid at) {
        this.level = server;
        this.network = at;
        if (!created) {
            created = true;
            node.create(server, bridge.getBlockPos());
            server.invalidateCapabilities(bridge.getBlockPos());
        }
        final IGrid grid = node.getGrid();
        final long now = server.getGameTime();
        lead(at != null && grid != null && node.isActive() && BridgeLeads.leads(at, grid, bridge, now));
        if (at == null || !node.isActive()) {
            return;
        }
        if (leading) {
            ForeignStores.of(server).publish(bridge.node(), at, lent, now);
            ForeignSupplies.of(server).publish(bridge.getBlockPos().asLong(), at, supply, now);
            if (clock % MAKES_EVERY == 0) {
                lookAtMakes(server, at);
            }
            if (clock % SERVE_EVERY == 0) {
                serveJobs(server, at);
            }
            clock++;
        }
        for (final Asked one : List.copyOf(asked)) {
            one.tick();
        }
        asked.removeIf(Asked::over);
    }

    @Override
    public void removed() {
        // Nothing carries a job on once its interface is gone, so whoever waits for one is told it is over.
        asked.forEach(Asked::lost);
        asked.clear();
        node.destroy();
        created = false;
    }

    @Override
    public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        node.saveToNBT(tag);
    }

    @Override
    public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
        node.loadFromNBT(tag);
    }

    @Override
    public @Nullable IGridNode getGridNode(final Direction side) {
        return side == bridge.face() ? node.getNode() : null;
    }

    @Override
    public AECableType getCableConnectionType(final Direction side) {
        return AECableType.SMART;
    }

    @Override
    public void onSaveChanges(final Ae2Bridge owner, final IGridNode changed) {
        bridge.setChanged();
    }

    @Override
    public void mountInventories(final IStorageMounts mounts) {
        mounts.mount(ours, OURS_LAST);
    }

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        return List.of();
    }

    @Override
    public boolean pushPattern(final IPatternDetails pattern, final KeyCounter[] inputs) {
        return false;
    }

    @Override
    public boolean isBusy() {
        return false;
    }

    @Override
    public Set<AEKey> getEmitableItems() {
        return emitable;
    }

    @Override
    public ImmutableSet<ICraftingLink> getRequestedJobs() {
        final ImmutableSet.Builder<ICraftingLink> links = ImmutableSet.builder();
        for (final Asked one : asked) {
            if (one.link != null) {
                links.add(one.link);
            }
        }
        return links.build();
    }

    @Override
    public long insertCraftedItems(final ICraftingLink link, final AEKey what, final long amount,
                                   final Actionable mode) {
        final StorageKey made = Ae2Keys.ours(what);
        for (final Asked one : asked) {
            if (one.link == link && made != null) {
                return one.take(made, amount, mode == Actionable.SIMULATE);
            }
        }
        return 0L;
    }

    @Override
    public void jobStateChange(final ICraftingLink link) {
        for (final Asked one : asked) {
            if (one.link == link) {
                one.ended();
            }
        }
    }

    @Override
    public @Nullable IGridNode getActionableNode() {
        return node.getNode();
    }

    @Override
    public String mod() {
        return IForeignGrid.AE2;
    }

    @Override
    public Map<StorageKey, Long> held() {
        // Read with ours shown to AE2 as nothing: a RECEIVE of all it holds asked for our own stock as well.
        return NetworkBridges.read(lent::readNow);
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
        // What AE2 makes for a program comes to our network, as what it makes for an order does.
        return ForeignGrids.jobOf(supply.bring(key, amount, true,
                (made, count, simulate) -> NetworkBridges.insert(server, at, made, count, simulate)));
    }

    @Override
    public List<Cpu> cpus() {
        final IGrid grid = node.getGrid();
        final List<Cpu> out = new ArrayList<>();
        if (grid == null) {
            return out;
        }
        int number = 1;
        for (final ICraftingCPU cpu : grid.getCraftingService().getCpus()) {
            final Component named = cpu.getName();
            out.add(new Cpu(named == null ? "CPU " + number : named.getString(), cpu.isBusy(),
                    cpu.getAvailableStorage()));
            number++;
        }
        return out;
    }

    @Override
    public double energy() {
        final IGrid grid = node.getGrid();
        return grid == null ? 0D : grid.getEnergyService().getStoredPower();
    }

    /*
     * Whether it speaks for our network to this ME network from now on: another interface between the same two does it
     * otherwise, and what both hold and make is told once. Newly speaking, it looks at everything at once; no longer,
     * it offers AE2 nothing to emit.
     */
    private void lead(final boolean speaks) {
        if (speaks == leading) {
            return;
        }
        leading = speaks;
        clock = 0;
        if (!speaks) {
            aeMakes = Set.of();
            if (!emitable.isEmpty()) {
                emitable = Set.of();
                ICraftingProvider.requestUpdate(node);
            }
        }
    }

    private IActionSource source() {
        return IActionSource.ofMachine(this);
    }

    /* {@code key} as AE2 keeps it, by the registries of the level the interface stands in; null where AE2 has none. */
    private @Nullable AEKey ae2(final StorageKey key) {
        final ServerLevel server = level;
        return server == null ? null : Ae2Keys.ae2(key, server.registryAccess());
    }

    /*
     * What each network makes, looked at again: ours, offered to AE2 to emit, AE2 told when it changed; and AE2's,
     * offered to our orders, what it makes only because we offered it left out.
     */
    private void lookAtMakes(final ServerLevel server, final NetworkUuid at) {
        final Set<AEKey> ourMakes = new HashSet<>();
        for (final StorageKey key : NetworkBridges.makes(server, at)) {
            final AEKey theirs = ae2(key);
            if (theirs != null) {
                ourMakes.add(theirs);
            }
        }
        if (!ourMakes.equals(emitable)) {
            emitable = Set.copyOf(ourMakes);
            ICraftingProvider.requestUpdate(node);
        }
        final IGrid grid = node.getGrid();
        final Set<StorageKey> theirs = new HashSet<>();
        if (grid != null) {
            for (final AEKey key : grid.getCraftingService().getCraftables(AEKeyFilter.none())) {
                final StorageKey ourKey = Ae2Keys.ours(key);
                if (ourKey != null && !emitable.contains(key)) {
                    theirs.add(ourKey);
                }
            }
        }
        aeMakes = Set.copyOf(theirs);
    }

    /*
     * AE2's crafting jobs waiting for something our network makes: what our storage holds of it handed to them, and
     * the rest had made here, a craft at a time.
     */
    private void serveJobs(final ServerLevel server, final NetworkUuid at) {
        final IGrid grid = node.getGrid();
        if (grid == null) {
            return;
        }
        final ICraftingService crafting = grid.getCraftingService();
        for (final AEKey key : emitable) {
            final long owed = crafting.getRequestedAmount(key);
            final StorageKey ourKey = Ae2Keys.ours(key);
            if (ourKey == null) {
                continue;
            }
            if (owed <= 0L) {
                crafts.forget(ourKey);
                continue;
            }
            final long have = NetworkBridges.count(server, at, ourKey);
            long handed = 0L;
            if (have > 0L) {
                final long taken = NetworkBridges.extract(server, at, ourKey, Math.min(owed, have), false);
                handed = NetworkBridges.read(() -> grid.getStorageService().getInventory().insert(key, taken,
                        Actionable.MODULATE, source()));
                if (handed < taken) {
                    NetworkBridges.insert(server, at, ourKey, taken - handed, false);
                }
            }
            if (owed > handed) {
                crafts.ensure(server, at, ourKey, owed - handed, NetworkBridgeTexts.AE2.english());
            }
        }
    }

    /* Our network's storage as AE2 mounts it: its own items, fluids and chemicals, never what it sees of AE2's. */
    private final class OursForAe2 implements MEStorage {

        @Override
        public void getAvailableStacks(final KeyCounter out) {
            final ServerLevel server = level;
            final NetworkUuid at = network;
            if (NetworkBridges.reading() || !leading || server == null || at == null) {
                return;
            }
            for (final Map.Entry<StorageKey, Long> held : NetworkBridges.stock(server, at).entrySet()) {
                final AEKey theirs = held.getValue() > 0L ? ae2(held.getKey()) : null;
                if (theirs != null) {
                    out.add(theirs, held.getValue());
                }
            }
        }

        @Override
        public long insert(final AEKey what, final long amount, final Actionable mode, final IActionSource from) {
            final ServerLevel server = level;
            final NetworkUuid at = network;
            final StorageKey key = Ae2Keys.ours(what);
            if (NetworkBridges.reading() || !leading || server == null || at == null || key == null || ours(from)) {
                return 0L;
            }
            return NetworkBridges.insert(server, at, key, amount, mode == Actionable.SIMULATE);
        }

        @Override
        public long extract(final AEKey what, final long amount, final Actionable mode, final IActionSource from) {
            final ServerLevel server = level;
            final NetworkUuid at = network;
            final StorageKey key = Ae2Keys.ours(what);
            if (NetworkBridges.reading() || !leading || server == null || at == null || key == null || ours(from)) {
                return 0L;
            }
            return NetworkBridges.extract(server, at, key, amount, mode == Actionable.SIMULATE);
        }

        @Override
        public Component getDescription() {
            return GameText.component(NetworkBridgeTexts.OUR_STORAGE);
        }

        private boolean ours(final IActionSource from) {
            return from.machine().filter(machine -> machine == Ae2Bridge.this).isPresent();
        }
    }

    /* AE2's storage lent to our network: its own items, fluids and chemicals, read with ours shown to it as nothing. */
    private final class Ae2Store extends NetworkBridges.LentStore {

        @Override
        protected Map<StorageKey, Long> readNow() {
            final IGrid grid = node.getGrid();
            final Map<StorageKey, Long> held = new HashMap<>();
            if (grid == null) {
                return held;
            }
            final KeyCounter counted = new KeyCounter();
            grid.getStorageService().getInventory().getAvailableStacks(counted);
            for (final var entry : counted) {
                final StorageKey key = entry.getLongValue() > 0L ? Ae2Keys.ours(entry.getKey()) : null;
                if (key != null) {
                    held.merge(key, entry.getLongValue(), Long::sum);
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
            final IGrid grid = node.getGrid();
            final AEKey theirs = ae2(key);
            if (grid == null || theirs == null) {
                return 0L;
            }
            final long taken = NetworkBridges.read(() -> grid.getStorageService().getInventory()
                    .extract(theirs, amount, Actionable.MODULATE, source()));
            stale();
            return taken;
        }

        @Override
        public long give(final StorageKey key, final long amount) {
            final IGrid grid = node.getGrid();
            final AEKey theirs = ae2(key);
            if (grid == null || theirs == null) {
                return 0L;
            }
            final long given = NetworkBridges.read(() -> grid.getStorageService().getInventory()
                    .insert(theirs, amount, Actionable.MODULATE, source()));
            stale();
            return given;
        }
    }

    /* What AE2 makes, as our orders draw on it: never its stock, which our network already holds as its own. */
    private final class Ae2Supply implements IForeignSupply {

        @Override
        public String name() {
            return NetworkBridgeTexts.AE2.english();
        }

        @Override
        public Map<StorageKey, Long> stock() {
            return Map.of();
        }

        @Override
        public Set<StorageKey> makes() {
            return aeMakes;
        }

        @Override
        public @Nullable Delivery bring(final StorageKey key, final long amount, final boolean made,
                                        final IDataSink into) {
            final IGrid grid = node.getGrid();
            final ServerLevel server = level;
            final AEKey theirs = ae2(key);
            if (!made || grid == null || server == null || theirs == null) {
                return null;
            }
            final Future<ICraftingPlan> planning = grid.getCraftingService().beginCraftingCalculation(server,
                    Ae2Bridge.this::source, theirs, amount, CalculationStrategy.REPORT_MISSING_ITEMS);
            final Asked one = new Asked(key, amount, into, planning);
            asked.add(one);
            return one;
        }
    }

    /* A crafting job of AE2's an order of ours asked for: planned, submitted, then its results taken as they come. */
    private final class Asked implements IForeignSupply.Delivery {

        private final StorageKey key;
        private final long amount;
        private final IDataSink into;
        private @Nullable Future<ICraftingPlan> planning;
        private @Nullable ICraftingLink link;
        private long brought;
        private boolean stopped;
        private @Nullable OperationFailure failure;

        private Asked(final StorageKey key, final long amount, final IDataSink into,
                      final Future<ICraftingPlan> planning) {
            this.key = key;
            this.amount = amount;
            this.into = into;
            this.planning = planning;
        }

        @Override
        public void tick() {
            final Future<ICraftingPlan> waiting = planning;
            if (stopped || failure != null || waiting == null || !waiting.isDone()) {
                return;
            }
            planning = null;
            final ICraftingPlan plan;
            try {
                plan = waiting.get();
            } catch (final InterruptedException | ExecutionException broken) {
                failure = OperationFailure.of(NetworkBridgeTexts.AE2_REFUSED, key.displayName().getString());
                return;
            }
            if (!plan.missingItems().isEmpty()) {
                final AEKey lacking = plan.missingItems().getFirstKey();
                failure = OperationFailure.of(NetworkBridgeTexts.AE2_MISSING, key.displayName().getString(),
                        lacking == null ? "" : lacking.getDisplayName().getString());
                return;
            }
            final IGrid grid = node.getGrid();
            final ICraftingSubmitResult submitted = grid == null ? null
                    : grid.getCraftingService().submitJob(plan, Ae2Bridge.this, null, false, source());
            if (submitted == null || !submitted.successful() || submitted.link() == null) {
                failure = OperationFailure.of(NetworkBridgeTexts.AE2_REFUSED, key.displayName().getString());
                return;
            }
            link = submitted.link();
        }

        /* What the job made, put into the order's pool: how much it took. */
        long take(final StorageKey made, final long offered, final boolean simulate) {
            if (stopped || !made.equals(key)) {
                return 0L;
            }
            final long room = Math.min(offered, amount - brought);
            if (room <= 0L) {
                return 0L;
            }
            final long accepted = into.insert(made, room, simulate);
            if (!simulate) {
                brought += accepted;
            }
            return accepted;
        }

        void ended() {
            final ICraftingLink job = link;
            if (job != null && job.isCanceled() && brought < amount && failure == null) {
                failure = OperationFailure.of(NetworkBridgeTexts.AE2_CANCELLED, key.displayName().getString());
            }
        }

        /* Its interface is gone, broken or its chunk unloaded: AE2 ends the job of a node that is no longer there. */
        void lost() {
            if (!done()) {
                failure = OperationFailure.of(NetworkBridgeTexts.AE2_CANCELLED, key.displayName().getString());
            }
        }

        boolean over() {
            return done() && (link == null || link.isDone() || link.isCanceled());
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
            if (link != null) {
                link.cancel();
            }
        }
    }
}
