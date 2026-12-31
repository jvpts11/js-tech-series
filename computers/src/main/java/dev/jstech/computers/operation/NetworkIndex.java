/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.backup.LossCause;
import dev.jstech.computers.backup.NetworkLosses;
import dev.jstech.computers.block.part.ExternalStorageBusPart;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.database.IndexWeight;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.index.Allocation;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.operation.index.IndexHealth;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.operation.index.StorageAllocator;
import dev.jstech.computers.operation.index.StorageLockTable;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DataCompression;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.neural.NeuralDemand;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.jstechseries.operation.IOperationResult;
import dev.jstech.core.jstechseries.operation.OperationDispatch;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * The live catalog of what the network's public storage holds, kept in the Mainframe's RAM.
 */
public final class NetworkIndex {

    private final Map<StorageKey, List<ItemLocation>> catalog = new LinkedHashMap<>();
    private final StorageLockTable<StorageKey> locks = new StorageLockTable<>();
    /* The holds players and jobs take by hand, each a hold of its own in the lock table above. */
    private final HandLocks handLocks = new HandLocks(new HandTable());
    private final Map<NodeUuid, Long> indexedModCounts = new LinkedHashMap<>();
    /* The storage nodes that left the network, until the Mainframe asks which; any caller of a pass may find them. */
    private final Set<NodeUuid> left = new HashSet<>();
    // What the index is currently worth trusting, so hot events and ghost rows stop being invisible.
    private final IndexHealth health =
            new IndexHealth();
    /* The index split among the frames: each part's weight, the orchestrator's first, and the hop to it in ticks. */
    private long[] partWeights = {1L};
    private int[] partHops = {0};

    /** How much read latency the Predictive Cache service saves its bay, in percent. */
    private static final int PREDICTIVE_CACHE_CUT_PERCENT = 15;
    /**
     * The same with a forecasting model loaded on the bay's machine (computers/docs/design/ai.md): the cache gets 81%
     * of what is asked for right instead of 64%, and reads come back 20% sooner.
     */
    private static final int PREDICTIVE_CACHE_MODEL_CUT_PERCENT = 20;
    /* Another mod's storage network reads as slowly as an External Storage Bus's inventory: ten times a hard disk. */
    private static final int FOREIGN_LATENCY = StorageTier.HDD.latencyTicks() * 10;
    private static final double TICKS_PER_SECOND = 20.0;
    private static final double WHOLE_PERCENT = 100.0;

    /** The index's own health: what a hot event left unconfirmed and what a mass removal orphaned. */
    public IndexHealth health() {
        return health;
    }
    /**
     * How many rebuilds have been asked for, so that only the newest one publishes what it built.
     *
     * <p>A rebuild reads the whole network and hands the answer back later, and two of them can be in the air
     * at once. Whichever finished last used to win, which is not the same as whichever was asked for last: a
     * rebuild started before a change could land after one started after it, and put the network back the way
     * it was before the change with nothing to say it had. Each one now carries the count it was asked at, and
     * an older one that comes back late gives up rather than speaking over a newer one.
     *
     * <p>Read from the thread doing the building as well as from the one asking, so it is volatile.
     */
    private volatile long rebuildsAsked;

    /*
     * Counts every change to the catalog, so whatever watches what the network holds can tell in one comparison that
     * nothing changed since it last looked, and do nothing on a network standing still.
     */
    private long version;

    /** A number that changes whenever what the catalog says the network holds does; equal means nothing changed. */
    public long version() {
        return version;
    }

    public void rebuild(final ServerLevel level, final NetworkUuid network) {
        version++;
        catalog.clear();
        indexedModCounts.clear();
        health.onFullRebuild(); // a rebuild from scratch settles every doubt the index carried
        if (network == null) {
            return;
        }
        final NetworkSystem system = NetworkSystem.get(level);
        for (final ServerNode server : system.serversOf(network)) {
            system.locationOf(server.nodeUuid()).ifPresent(loc -> {
                if (Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host) {
                    indexServer(host, loc.slot(), server.nodeUuid());
                    indexedModCounts.put(server.nodeUuid(), host.storageModCount(loc.slot()));
                }
            });
        }
        /*
         * A Personal Computer contributes only its published share. With the default-private permille
         * this adds nothing until the owner moves a slider, so a fresh PC stays invisible to SELECT.
         */
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos())) instanceof PersonalComputerBlockEntity pcBe) {
                indexPc(pcBe, pc.nodeUuid());
                indexedModCounts.put(pc.nodeUuid(), pcBe.storageModCount());
            }
        }
        for (final ExternalStorageBusPart bus : ExternalStores.of(level, network)) {
            indexExternal(bus);
            indexedModCounts.put(bus.node(), bus.signature());
        }
        for (final ForeignStores.Mount mount : ForeignStores.of(level).of(network, level.getGameTime())) {
            indexForeign(mount);
            indexedModCounts.put(mount.node(), mount.store().signature());
        }
    }

    public void analyzeIncremental(final ServerLevel level, final NetworkUuid network) {
        if (network == null) {
            version++;
            catalog.clear();
            indexedModCounts.clear();
            return;
        }
        final NetworkSystem system = NetworkSystem.get(level);
        // Resolve the live servers and pick out the ones needing a re-read.
        final Map<NodeUuid, NetworkSystem.ServerLocation> live = new LinkedHashMap<>();
        final List<NodeUuid> dirty = new ArrayList<>();
        for (final ServerNode server : system.serversOf(network)) {
            system.locationOf(server.nodeUuid()).ifPresent(loc -> {
                if (Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host) {
                    live.put(server.nodeUuid(), loc);
                    final Long seen = indexedModCounts.get(server.nodeUuid());
                    if (seen == null || seen != host.storageModCount(loc.slot())) {
                        dirty.add(server.nodeUuid());
                    }
                }
            });
        }
        /*
         * The same changes-only pass for Personal Computers, keyed on the PC's storage counter (bumped
         * both by a disk-content change and by a slider write, so re-publishing re-reads the view).
         */
        final Map<NodeUuid, PersonalComputerBlockEntity> livePcs = new LinkedHashMap<>();
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos())) instanceof PersonalComputerBlockEntity pcBe) {
                livePcs.put(pc.nodeUuid(), pcBe);
                final Long seen = indexedModCounts.get(pc.nodeUuid());
                if (seen == null || seen != pcBe.storageModCount()) {
                    dirty.add(pc.nodeUuid());
                }
            }
        }
        /*
         * An external inventory has no counter of its own (a hopper fills a chest without telling anyone), so what
         * stands for one is a sum over what the network sees in it, read again each pass.
         */
        final Map<NodeUuid, ExternalStorageBusPart> liveExternal = new LinkedHashMap<>();
        for (final ExternalStorageBusPart bus : ExternalStores.of(level, network)) {
            liveExternal.put(bus.node(), bus);
            final Long seen = indexedModCounts.get(bus.node());
            if (seen == null || seen != bus.signature()) {
                dirty.add(bus.node());
            }
        }
        // Another mod's storage network lent to it says by its signature when what it holds changed.
        final Map<NodeUuid, ForeignStores.Mount> liveForeign = new LinkedHashMap<>();
        for (final ForeignStores.Mount mount : ForeignStores.of(level).of(network, level.getGameTime())) {
            liveForeign.put(mount.node(), mount);
            final Long seen = indexedModCounts.get(mount.node());
            if (seen == null || seen != mount.store().signature()) {
                dirty.add(mount.node());
            }
        }
        /*
         * Nodes no longer on the network leave the catalog entirely, and the Operations that reach them are lost with
         * them. A node still on it whose chunk is not loaded only leaves the catalog until it loads, to be read again
         * then: what its Operations carry is not lost for a chunk let go.
         */
        final Set<NodeUuid> registered = new HashSet<>();
        system.serversOf(network).forEach(server -> registered.add(server.nodeUuid()));
        system.personalComputersOf(network).forEach(pc -> registered.add(pc.nodeUuid()));
        final List<NodeUuid> gone = new ArrayList<>();
        final List<NodeUuid> unloaded = new ArrayList<>();
        for (final NodeUuid indexed : indexedModCounts.keySet()) {
            if (!live.containsKey(indexed) && !livePcs.containsKey(indexed) && !liveExternal.containsKey(indexed)
                    && !liveForeign.containsKey(indexed)) {
                if (registered.contains(indexed) || ExternalStores.waitingToLoad(level, indexed)) {
                    unloaded.add(indexed);
                } else {
                    gone.add(indexed);
                }
            }
        }
        if (dirty.isEmpty() && gone.isEmpty() && unloaded.isEmpty()) {
            return; // nothing changed, the whole pass cost only counter comparisons
        }
        version++;
        /*
         * A node that left the network takes rows with it: those types were pointing at storage that
         * is no longer there, which is exactly what a vacuum exists to sweep up.
         */
        for (final NodeUuid node : gone) {
            final List<String> orphaned = typesHeldBy(node);
            if (!orphaned.isEmpty()) {
                health.markGhosts(orphaned, "srv-"
                        + node.asString().substring(0, Math.min(6, node.asString().length())));
            }
        }
        final Set<NodeUuid> stale = new HashSet<>(dirty);
        stale.addAll(gone);
        stale.addAll(unloaded);
        left.addAll(gone);
        dropServers(stale);
        for (final NodeUuid node : gone) {
            indexedModCounts.remove(node);
        }
        for (final NodeUuid node : unloaded) {
            indexedModCounts.remove(node);
        }
        for (final NodeUuid node : dirty) {
            final NetworkSystem.ServerLocation loc = live.get(node);
            if (loc != null
                    && Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host) {
                indexServer(host, loc.slot(), node);
                indexedModCounts.put(node, host.storageModCount(loc.slot()));
            } else if (livePcs.containsKey(node)) {
                final PersonalComputerBlockEntity pcBe = livePcs.get(node);
                indexPc(pcBe, node);
                indexedModCounts.put(node, pcBe.storageModCount());
            } else if (liveForeign.containsKey(node)) {
                final ForeignStores.Mount mount = liveForeign.get(node);
                indexForeign(mount);
                indexedModCounts.put(node, mount.store().signature());
            } else {
                final ExternalStorageBusPart bus = liveExternal.get(node);
                if (bus != null) {
                    indexExternal(bus);
                    indexedModCounts.put(node, bus.signature());
                }
            }
        }
    }

    /**
     * The storage nodes that left the network since this was last asked, and forgets them: what the Mainframe needs to
     * know which of its Operations the network split under (computers/docs/design/power.md).
     */
    public Set<NodeUuid> drainLeft() {
        if (left.isEmpty()) {
            return Set.of();
        }
        final Set<NodeUuid> out = Set.copyOf(left);
        left.clear();
        return out;
    }

    public int vacuum(final ServerLevel level, final NetworkUuid network) {
        final Set<NodeUuid> registered = new HashSet<>();
        if (network != null) {
            final NetworkSystem system = NetworkSystem.get(level);
            for (final ServerNode server : system.serversOf(network)) {
                registered.add(server.nodeUuid());
            }
            // PCs are indexed too; keeping their nodes registered stops vacuum treating them as ghosts.
            for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(network)) {
                registered.add(pc.nodeUuid());
            }
            for (final ExternalStorageBusPart bus : ExternalStores.of(level, network)) {
                registered.add(bus.node());
            }
            for (final ForeignStores.Mount mount : ForeignStores.of(level).of(network, level.getGameTime())) {
                registered.add(mount.node());
            }
        }
        int freed = 0;
        final var entries = catalog.entrySet().iterator();
        while (entries.hasNext()) {
            final List<ItemLocation> rows = entries.next().getValue();
            final var rowIt = rows.iterator();
            while (rowIt.hasNext()) {
                final ItemLocation row = rowIt.next();
                if (row.quantity() <= 0L || !registered.contains(row.server())) {
                    rowIt.remove();
                    freed++;
                }
            }
            if (rows.isEmpty()) {
                entries.remove();
            }
        }
        indexedModCounts.keySet().retainAll(registered);
        health.onVacuum(); // the ghost rows are gone, and with them the doubt they carried
        if (freed > 0) {
            version++;
        }
        return freed;
    }

    /** The item types the catalog currently attributes to one node, as registry-id strings. */
    private List<String> typesHeldBy(final NodeUuid node) {
        final List<String> types = new ArrayList<>();
        catalog.forEach((key, rows) -> {
            for (final ItemLocation row : rows) {
                if (row.server().equals(node) && row.quantity() > 0L) {
                    types.add(key.toString());
                    return;
                }
            }
        });
        return types;
    }

    /**
     * A hot event on a bay (a drive pulled out from under a running machine) left the catalog's
     * rows for that machine unconfirmed: they are flagged until a reindex re-reads the bay.
     */
    public void markBayHotPull(final NodeUuid server, final String label) {
        final List<String> affected = typesHeldBy(server);
        if (!affected.isEmpty()) {
            health.markStale(affected, label);
        }
    }

    private void dropServers(final Set<NodeUuid> servers) {
        final var entries = catalog.entrySet().iterator();
        while (entries.hasNext()) {
            final List<ItemLocation> rows = entries.next().getValue();
            rows.removeIf(row -> servers.contains(row.server()));
            if (rows.isEmpty()) {
                entries.remove();
            }
        }
    }

    private void indexServer(final IServerHost host, final int slot, final NodeUuid server) {
        final StorageTier tier = tierOf(host, slot);
        final int latency = latencyOf(host, slot, tier);
        host.getServerStorage(slot).view().forEach((key, quantity) -> {
            if (quantity > 0L) {
                catalog.computeIfAbsent(key, k -> new ArrayList<>())
                        .add(new ItemLocation(server, tier, quantity, latency));
            }
        });
    }

    /**
     * A server's read latency. Caching serves reads ahead of the drives, so the index records the latency
     * the query actually pays rather than the raw disk's. The read cache card is hardware in the server, its
     * cut set by its era; the Predictive Cache is software staging the hot items in RAM. They stack, because one
     * shortens the fetch and the other avoids it. A compressing bay adds the unpacking to whatever is left.
     */
    private static int latencyOf(final IServerHost host, final int slot, final StorageTier tier) {
        int cut = host.cacheCutPercent(slot);
        if (host.serviceUp(slot, Programs.PREDICTIVE_CACHE)) {
            cut += NeuralDemand.forecasting(host.getLevel(), host.unitHost(slot))
                    ? PREDICTIVE_CACHE_MODEL_CUT_PERCENT : PREDICTIVE_CACHE_CUT_PERCENT;
        }
        final int fetch = cut <= 0 ? tier.latencyTicks()
                : Math.max(1, tier.latencyTicks() * Math.max(0, 100 - cut) / 100);
        return fetch + DataCompression.readWait(host, slot);
    }

    /** One node's contents as read on the main thread, for a catalog built off it. */
    private record NodeSnapshot(NodeUuid node, StorageTier tier, int latencyTicks,
                                Map<StorageKey, Long> counts, long modCount) {
    }

    /**
     * Rebuilds the catalog without holding the tick: every disk is read now, on the main thread, into
     * plain count maps; a virtual thread builds the new catalog from them; the dispatcher swaps it in
     * whole on a later tick and runs {@code onDone}. Reads meanwhile see the old catalog, and the modification
     * counters recorded with the snapshot let the next incremental pass re-read anything that changed in
     * between, so the swap never hides a write.
     */
    public void rebuildAsync(final ServerLevel level, final NetworkUuid network,
                             final OperationDispatch dispatch,
                             @Nullable final Runnable onDone) {
        final long asked = ++this.rebuildsAsked;
        final List<NodeSnapshot> snapshots = new ArrayList<>();
        final NetworkSystem system = NetworkSystem.get(level);
        for (final ServerNode server : system.serversOf(network)) {
            system.locationOf(server.nodeUuid()).ifPresent(loc -> {
                if (Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host) {
                    final StorageTier tier = tierOf(host, loc.slot());
                    snapshots.add(new NodeSnapshot(server.nodeUuid(), tier, latencyOf(host, loc.slot(), tier),
                            new LinkedHashMap<>(host.getServerStorage(loc.slot()).view()),
                            host.storageModCount(loc.slot())));
                }
            });
        }
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos())) instanceof PersonalComputerBlockEntity pcBe) {
                snapshots.add(new NodeSnapshot(pc.nodeUuid(), StorageTier.HDD, StorageTier.HDD.latencyTicks(),
                        new LinkedHashMap<>(pcBe.localStore().publicView()), pcBe.storageModCount()));
            }
        }
        for (final ExternalStorageBusPart bus : ExternalStores.of(level, network)) {
            snapshots.add(new NodeSnapshot(bus.node(), StorageTier.HDD, bus.latencyTicks(), bus.visible(),
                    bus.signature()));
        }
        for (final ForeignStores.Mount mount : ForeignStores.of(level).of(network, level.getGameTime())) {
            snapshots.add(new NodeSnapshot(mount.node(), StorageTier.HDD, FOREIGN_LATENCY,
                    new LinkedHashMap<>(mount.store().view()), mount.store().signature()));
        }
        dispatch.submit(context -> {
            /*
             * Somebody asked again while this was waiting its turn. Building would only be work for an answer
             * that is already out of date and would not be published, so it is dropped here instead.
             */
            if (asked < this.rebuildsAsked) {
                context.onMainThread(() -> {
                    if (onDone != null) {
                        onDone.run();
                    }
                });
                return IOperationResult.success();
            }
            final Map<StorageKey, List<ItemLocation>> built = new LinkedHashMap<>();
            final Map<NodeUuid, Long> modCounts = new LinkedHashMap<>();
            for (final NodeSnapshot snapshot : snapshots) {
                snapshot.counts().forEach((key, quantity) -> {
                    if (quantity > 0L) {
                        built.computeIfAbsent(key, k -> new ArrayList<>()).add(
                                new ItemLocation(snapshot.node(), snapshot.tier(), quantity, snapshot.latencyTicks()));
                    }
                });
                modCounts.put(snapshot.node(), snapshot.modCount());
            }
            context.onMainThread(() -> {
                /*
                 * A newer rebuild was asked for while this one was building. Its answer is the one that counts,
                 * so this one goes no further than saying it is done: what it built describes a network that
                 * has already moved on.
                 */
                if (asked >= this.rebuildsAsked) {
                    version++;
                    catalog.clear();
                    catalog.putAll(built);
                    indexedModCounts.clear();
                    indexedModCounts.putAll(modCounts);
                    health.onFullRebuild(); // a rebuild from scratch settles every doubt the index carried
                }
                if (onDone != null) {
                    onDone.run();
                }
            });
            return IOperationResult.success();
        }, OperationPriority.MEDIUM_HIGH);
    }

    private void indexPc(final PersonalComputerBlockEntity pc, final NodeUuid node) {
        /*
         * A PC contributes only its published share, indexed at the slowest tier so it always sorts
         * last among SELECT sources: Servers are served first, a PC's published storage only as a
         * fallback. The private remainder is absent from publicView(), so SELECT can never reach it.
         */
        pc.localStore().publicView().forEach((key, quantity) -> {
            if (quantity > 0L) {
                catalog.computeIfAbsent(key, k -> new ArrayList<>())
                        .add(new ItemLocation(node, StorageTier.HDD, quantity));
            }
        });
    }

    /*
     * An External Storage Bus's inventory, at its own latency, ten times the slowest drive's, so a SELECT reads the
     * network's own storage first and an external inventory only after it.
     */
    private void indexExternal(final ExternalStorageBusPart bus) {
        bus.visible().forEach((key, quantity) -> {
            if (quantity > 0L) {
                catalog.computeIfAbsent(key, k -> new ArrayList<>())
                        .add(new ItemLocation(bus.node(), StorageTier.HDD, quantity, bus.latencyTicks()));
            }
        });
    }

    /*
     * Another mod's storage network lent to it, as slow as an external inventory, so a SELECT reads the network's own
     * storage first.
     */
    private void indexForeign(final ForeignStores.Mount mount) {
        mount.store().view().forEach((key, quantity) -> {
            if (quantity > 0L) {
                catalog.computeIfAbsent(key, k -> new ArrayList<>())
                        .add(new ItemLocation(mount.node(), StorageTier.HDD, quantity, FOREIGN_LATENCY));
            }
        });
    }

    public static long serverThroughputCap(final ServerLevel level, final NodeUuid server) {
        // An external inventory moves at a tenth of what its bus's cable carries.
        final ExternalStorageBusPart external = ExternalStores.find(level, server);
        if (external != null) {
            return external.throughput();
        }
        return NetworkSystem.get(level).locationOf(server)
                .map(loc -> Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host
                        ? hardwareCapOf(host, loc.slot()) : Long.MAX_VALUE)
                .orElse(Long.MAX_VALUE);
    }

    /**
     * How fast data crosses the network between its Mainframe and the block holding {@code server}, in items a tick:
     * what the slowest cable on the best way between them carries. Without a cable between them to tell (a store of
     * the Mainframe's own, a rack touching it), nothing on the network limits it.
     */
    public static long serverLinkCap(final ServerLevel level, final NetworkUuid network, final NodeUuid server) {
        final NetworkSystem system = NetworkSystem.get(level);
        final Optional<Long> mainframe = system.mainframePositionOf(network);
        final Optional<NetworkSystem.ServerLocation> holder = system.locationOf(server);
        if (mainframe.isEmpty() || holder.isEmpty()) {
            return Long.MAX_VALUE;
        }
        final ConnectivityIndex index = system.connectivity();
        return index.slowestBetween(index.bridgedBy(mainframe.get()), index.bridgedBy(holder.get().rackPos()))
                .map(DataLink::throughput).orElse(Long.MAX_VALUE);
    }

    /**
     * How many SubOperations {@code server} runs at once at its full pace: a lane a core of its processors, a SPARC T
     * more lanes and each slower; a store with no processors of its own runs any number at its whole pace.
     */
    public static ServerLanes serverLanes(final ServerLevel level, final NodeUuid server) {
        return NetworkSystem.get(level).locationOf(server)
                .map(loc -> Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host
                        ? lanesOf(host.buildIn(loc.slot()), runsFreeBsd(host.unitHost(loc.slot())))
                        : ServerLanes.WHOLE)
                .orElse(ServerLanes.WHOLE);
    }

    /*
     * Whether the server itself runs FreeBSD: its own system, read off its row, never the one its cabinet's monitor
     * happens to show.
     */
    private static boolean runsFreeBsd(final IOsHost unit) {
        final OsDef os = unit.installedOs();
        return os != null && os.platform() == Platform.FREEBSD;
    }

    private static ServerLanes lanesOf(@Nullable final ComputerBuild build, final boolean freeBsd) {
        if (build == null || build.cpus().isEmpty()) {
            return ServerLanes.WHOLE;
        }
        int cores = 0;
        for (final CpuSpec cpu : build.cpus()) {
            cores += cpu.cores();
        }
        final CpuSpec first = build.cpus().getFirst();
        return ServerLanes.of(cores, first.design() == null ? "" : first.design().arch().id(), freeBsd);
    }

    private static long hardwareCapOf(final IServerHost host, final int slot) {
        /*
         * The host has this build already and keeps it until the bay's parts change. Asking the item to
         * build it again, which is what this did, walked every part of a server on every transfer that named it.
         */
        final ComputerBuild build = host.buildIn(slot);
        if (build == null) {
            return Long.MAX_VALUE;
        }
        /*
         * A host over its thermal budget slows every machine in it, so the throughput a
         * server can promise the network drops with it. Its drives read and write each at its speed, an item
         * weighing 4 MB as data, and several drives add up.
         */
        return host.throttled(Math.min(Math.min(build.totalCapacity(), build.ramBuffer()), diskCapOf(host, slot)));
    }

    /**
     * What the drives of the server in {@code slot} of {@code host} move together, in items a tick: each at its
     * speed, as the balance scales it, and all of them by what their array makes of it; no cap for a server with no
     * drives of its own to wait on.
     */
    public static long diskCapOf(final IServerHost host, final int slot) {
        double perSecond = 0.0;
        for (final ItemStack drive : host.claimedDriveStacks(slot)) {
            if (HardwareRegistry.disk(drive) instanceof DiskSpec disk) {
                perSecond += disk.tier().itemsPerSecond() * ItemWork.diskScale();
            }
        }
        if (perSecond <= 0.0) {
            return Long.MAX_VALUE;
        }
        // Laid out as an array they move together: a whole stripe faster, one being rebuilt slower while it is.
        final int percent = host.raidModeOf(slot).throughputPercent(host.raidMemberCount(slot),
                host.claimedDriveStacks(slot).size(), host.raidRebuilding(slot));
        return Math.max(1L, (long) Math.ceil(perSecond * percent / WHOLE_PERCENT / TICKS_PER_SECOND));
    }

    /**
     * How long a read or a write of the server in {@code slot} of {@code host} waits for its drives with nothing else
     * in its way, in ticks: what a transfer pays before its first items, by the fastest drive the server claims.
     */
    public static int answerTicks(final IServerHost host, final int slot) {
        return tierOf(host, slot).latencyTicks();
    }

    private static StorageTier tierOf(final IServerHost host, final int slot) {
        /*
         * A server's drives live in its host's front-panel bays, so its access tier is the fastest
         * drive the unit claims there, since the Server item itself carries no disks.
         */
        StorageTier fastest = StorageTier.HDD;
        for (final ItemStack drive : host.claimedDriveStacks(slot)) {
            if (HardwareRegistry.disk(drive) instanceof DiskSpec disk) {
                fastest = fastest.faster(disk.tier());
            }
        }
        return fastest;
    }

    /** Returns the best (lowest) RAM staging latency in ticks for the server. Zero if unresolvable. */
    public static int serverRamLatencyTicks(final ServerLevel level, final NodeUuid server) {
        return NetworkSystem.get(level).locationOf(server)
                .map(loc -> Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host
                        ? ramLatencyOf(host, loc.slot()) : 0)
                .orElse(0);
    }

    private static int ramLatencyOf(final IServerHost host, final int slot) {
        // The host keeps this build until the bay's parts change, so no part is walked again here.
        final ComputerBuild build = host.buildIn(slot);
        return build == null ? 0 : build.bestRamLatencyTicks();
    }

    // Query (reads the in-RAM catalog, net of locks, never touches disks)

    public long available(final Item item) {
        return available(StorageKey.of(item));
    }

    public long available(final StorageKey key) {
        return available(key, null);
    }

    /** What is free of locks on the {@code allowed} servers, or on every server when {@code allowed} is null. */
    public long available(final StorageKey key, final Set<NodeUuid> allowed) {
        long total = 0L;
        for (final ItemLocation location : catalog.getOrDefault(key, List.of())) {
            if (allowed == null || allowed.contains(location.server())) {
                total += Math.max(0L, location.quantity() - locks.lockedOn(key, location.server()));
            }
        }
        return total;
    }

    public long grossAvailable(final StorageKey key, final Set<NodeUuid> allowed) {
        long total = 0L;
        for (final ItemLocation location : catalog.getOrDefault(key, List.of())) {
            if (allowed == null || allowed.contains(location.server())) {
                total += location.quantity();
            }
        }
        return total;
    }

    /** How much of {@code key} the operations running now hold reserved on {@code server}. */
    public long reservedOn(final StorageKey key, final NodeUuid server) {
        return locks.lockedOn(key, server);
    }

    /** How much of {@code key} the operations running now hold reserved, on every server. */
    public long reserved(final StorageKey key) {
        return locks.totalLocked(key);
    }

    public List<ItemLocation> locations(final StorageKey key) {
        final List<ItemLocation> out = new ArrayList<>();
        // A kind whose part of the index lies in a Subframe answers a hop later.
        final int hop = partHops[IndexWeight.partOf(key.registryId().getPath(), partWeights)];
        for (final ItemLocation location : catalog.getOrDefault(key, List.of())) {
            final long free = location.quantity() - locks.lockedOn(key, location.server());
            if (free > 0L) {
                out.add(location.withQuantity(free).later(hop));
            }
        }
        return out;
    }

    /** How many rows the index keeps: a kind of item on a server each, what its memory is weighed by. */
    public long catalogRows() {
        long rows = 0L;
        for (final List<ItemLocation> places : catalog.values()) {
            rows += places.size();
        }
        return rows;
    }

    /**
     * Splits the index among the frames: each a part as large as its {@code weights}, the orchestrator's first, an
     * Operation on a kind in another frame's part paying that frame's {@code hops} in ticks.
     */
    public void splitAmong(final long[] weights, final int[] hops) {
        if (weights.length == 0 || weights.length != hops.length) {
            partWeights = new long[] {1L};
            partHops = new int[] {0};
            return;
        }
        partWeights = weights.clone();
        partHops = hops.clone();
    }

    /*
     * The room every server has, measured once per tick: walking every cabinet costs a few
     * microseconds a server, and a busy base builds dozens of INSERTs a tick. Each INSERT reserves what
     * it plans to write, so the ones after it in the same tick see the room that is really left.
     */
    private long roomTick = Long.MIN_VALUE;
    private final Map<NodeUuid, ItemLocation> room = new LinkedHashMap<>();
    /*
     * The weight each INSERT under way has yet to write on each place, by Operation. A disk takes some ticks to answer,
     * and until it does nothing else shows that its room is spoken for: another INSERT would plan on the same room,
     * and be turned back there while other servers stand empty.
     */
    private final Map<UUID, Map<NodeUuid, Long>> writing = new HashMap<>();

    public List<ItemLocation> freeSpace(final ServerLevel level, final NetworkUuid network) {
        if (network == null) {
            return new ArrayList<>();
        }
        if (roomTick != level.getGameTime()) {
            roomTick = level.getGameTime();
            room.clear();
            final NetworkSystem system = NetworkSystem.get(level);
            for (final ServerNode server : system.serversOf(network)) {
                system.locationOf(server.nodeUuid()).ifPresent(loc -> {
                    if (Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host) {
                        final long freeWeight = host.getServerStorage(loc.slot()).freeWeight();
                        if (freeWeight > 0L) {
                            room.put(server.nodeUuid(), new ItemLocation(server.nodeUuid(),
                                    tierOf(host, loc.slot()), freeWeight));
                        }
                    }
                });
            }
            // An external inventory the network may write to, filled in the turn of its bus's priority.
            for (final ExternalStorageBusPart bus : ExternalStores.of(level, network)) {
                final long freeWeight = bus.room();
                if (freeWeight > 0L) {
                    room.put(bus.node(), new ItemLocation(bus.node(), StorageTier.HDD, freeWeight,
                            bus.latencyTicks(), bus.fillPriority()));
                }
            }
            for (final Map<NodeUuid, Long> planned : writing.values()) {
                takeRoom(planned);
            }
        }
        final List<ItemLocation> out = new ArrayList<>(room.size());
        for (final ItemLocation location : room.values()) {
            if (location.quantity() > 0L) {
                out.add(location);
            }
        }
        return out;
    }

    /**
     * The places of the network with room for {@code key}, each with how many of it go there, of {@code most} looked
     * for: a server by the weight it has free, an external inventory by what it takes of that very thing, and none
     * whose bus lets none of it in.
     */
    public List<ItemLocation> roomFor(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                      final long most) {
        final long unitWeight = Math.max(1L, key.weight(1L));
        final List<ItemLocation> out = new ArrayList<>();
        for (final ItemLocation place : freeSpace(level, network)) {
            final ExternalStorageBusPart bus = ExternalStores.find(level, place.server());
            final long free = place.quantity() / unitWeight;
            final long fits = bus == null || free <= 0L ? free : Math.min(free, bus.roomFor(key, Math.min(free, most)));
            if (fits > 0L) {
                out.add(place.withQuantity(fits));
            }
        }
        return out;
    }

    /**
     * Takes the room the INSERT {@code operation} is about to write on, {@code perServer} of a thing weighing
     * {@code unitWeight} each, out of what the ones after it see free, until it wrote it or lets it go.
     */
    public void reserveRoom(final UUID operation, final Map<NodeUuid, Long> perServer, final long unitWeight) {
        final Map<NodeUuid, Long> planned = new HashMap<>();
        perServer.forEach((server, quantity) -> planned.put(server, quantity * unitWeight));
        takeRoom(planned);
        writing.put(operation, planned);
    }

    /** The INSERT {@code operation} wrote that weight on {@code server}, whose disks now show it. */
    public void wroteRoom(final UUID operation, final NodeUuid server, final long weight) {
        final Map<NodeUuid, Long> planned = writing.get(operation);
        if (planned != null) {
            planned.computeIfPresent(server, (any, left) -> left > weight ? left - weight : null);
        }
    }

    /** The INSERT {@code operation} writes nothing more: the room it had yet to write on is free again. */
    public void letRoomGo(final UUID operation) {
        writing.remove(operation);
    }

    /* Takes those weights, by place, out of this tick's free-space picture. */
    private void takeRoom(final Map<NodeUuid, Long> weights) {
        weights.forEach((server, weight) -> room.computeIfPresent(server,
                (any, location) -> location.withQuantity(Math.max(0L, location.quantity() - weight))));
    }

    public Map<StorageKey, Long> snapshot() {
        final Map<StorageKey, Long> out = new LinkedHashMap<>();
        for (final StorageKey key : catalog.keySet()) {
            final long free = available(key);
            if (free > 0L) {
                out.put(key, free);
            }
        }
        return out;
    }

    /**
     * What a craft plans on: what is free, and what the holds the request {@code operation} may spend keep (those of
     * the request being made now, when it is null or was let spend none). A plan made on what is free alone would
     * read what was held for it as missing, and bring or make again what the network already has.
     */
    public Map<StorageKey, Long> planningStock(@Nullable final UUID operation) {
        final Map<StorageKey, Long> out = snapshot();
        handLocks.spendableBy(operation).forEach((key, held) -> out.merge(key, held, Long::sum));
        return out;
    }

    // Locking (reservations for in-flight Operations)

    public Allocation lock(final UUID operation, final StorageKey key, final long demand) {
        return lock(operation, key, demand, null);
    }

    public Allocation lock(final UUID operation, final Item item, final long demand) {
        return lock(operation, StorageKey.of(item), demand, null);
    }

    public Allocation lock(final UUID operation, final StorageKey key, final long demand,
                           final Set<NodeUuid> allowed) {
        // What a hold the request may spend keeps of the item is handed over first; the rest comes from what is free.
        final Map<NodeUuid, Long> spent = handLocks.spendFor(operation, key, demand);
        if (spent.isEmpty()) {
            return lockFree(operation, key, demand, allowed);
        }
        long spentTotal = 0L;
        for (final long quantity : spent.values()) {
            spentTotal += quantity;
        }
        final Allocation rest = spentTotal >= demand ? new Allocation(Map.of(), 0L)
                : lockFree(operation, key, demand - spentTotal, allowed);
        final Map<NodeUuid, Long> perServer = new LinkedHashMap<>(spent);
        rest.perServer().forEach((server, quantity) -> perServer.merge(server, quantity, Long::sum));
        return new Allocation(perServer, spentTotal + rest.allocated());
    }

    /**
     * How much of {@code key} the request {@code operation} could hold now on the {@code allowed} servers, or on any
     * when null: what is free, and what the hold it may spend keeps. Asked before {@link #lock}, which spends the hold
     * at once: a request that is not covered yet would let go of what it was handed, and the hold be gone.
     */
    public long lockable(final UUID operation, final StorageKey key, @Nullable final Set<NodeUuid> allowed) {
        final long free = available(key, allowed);
        final long spendable = handLocks.spendable(operation, key);
        return free > Long.MAX_VALUE - spendable ? Long.MAX_VALUE : free + spendable;
    }

    /** The holds taken by hand on this network's storage. */
    public HandLocks handLocks() {
        return handLocks;
    }

    /** Who holds some of each of {@code keys}: the ids of the Operations and holds keeping any of it. */
    public Map<StorageKey, List<UUID>> holdersOf(final Set<StorageKey> keys) {
        return locks.holdersOf(keys);
    }

    public void release(final UUID operation, final StorageKey key, final NodeUuid server, final long amount) {
        locks.release(operation, key, server, amount);
    }

    public void unlock(final UUID operation) {
        locks.unlock(operation);
    }

    public boolean isLocked(final UUID operation) {
        return locks.holdsLocks(operation);
    }

    /** What the hold {@code holder} keeps of {@code key}, on every server. */
    public long heldBy(final UUID holder, final StorageKey key) {
        return locks.heldBy(holder, key);
    }

    /** What the hold {@code holder} keeps of {@code key} on each server it keeps some on. */
    public Map<NodeUuid, Long> heldOn(final UUID holder, final StorageKey key) {
        return locks.heldOn(holder, key);
    }

    /** Where {@code key} lies and how many on each server, held or not. */
    public List<ItemLocation> grossLocations(final StorageKey key) {
        return List.copyOf(catalog.getOrDefault(key, List.of()));
    }

    // Manual locking (player-issued holds that make concurrent Operations WAIT)

    /**
     * Reserves up to {@code demand} of {@code key} across the network under a standing hold, so that
     * every Operation that later contends for it WAITs. A second lock on a type already held is a no-op.
     *
     * @param allowed the servers the hold may draw from, or {@code null} for the whole network
     * @return the amount actually held (0 if the type was already locked or nothing was free to hold)
     */
    public long manualLock(final StorageKey key, final long demand, final Set<NodeUuid> allowed) {
        return handLocks.take(HandLocks.Request.unnamed(key, demand, allowed)).held();
    }

    /**
     * Releases every standing hold on {@code key}, named or not.
     *
     * @return the amount that was held (0 if the type was not manually locked)
     */
    public long manualUnlock(final StorageKey key) {
        long held = 0L;
        for (final HandLocks.Released released : handLocks.letGoOf(key)) {
            held += released.lock().amount();
        }
        return held;
    }

    public int manualUnlockAll() {
        return handLocks.letGoAll();
    }

    public boolean isManuallyLocked(final StorageKey key) {
        return handLocks.holds(key);
    }

    public Map<StorageKey, Long> manualLockView() {
        return handLocks.totals();
    }

    /**
     * Puts back the holds a world was saved with, once the catalog has been read again.
     *
     * <p>A hold promises to last until somebody lets it go, and a world being closed is not somebody letting
     * it go. The reservation itself cannot be saved, because it points at where the things were and a reload
     * reads the network afresh, so what is kept is what was held and of what; each is then taken again
     * against what is there now. A hold that can no longer be met in full holds what it can, which is the
     * truth about the network rather than a promise the storage can no longer keep.
     *
     * @return how many of them could be taken again
     */
    public int restoreManualLocks(final Map<StorageKey, Long> held) {
        int taken = 0;
        for (final Map.Entry<StorageKey, Long> hold : held.entrySet()) {
            if (this.manualLock(hold.getKey(), hold.getValue(), null) > 0L) {
                taken++;
            }
        }
        return taken;
    }

    public void clear() {
        version++;
        catalog.clear();
        locks.clear();
        indexedModCounts.clear();
        handLocks.clear();
        left.clear();
        writing.clear();
    }

    // Readout (for the Mainframe terminal's Maintenance tab)

    public int catalogSize() {
        return catalog.size();
    }

    public int indexedServerCount() {
        return indexedModCounts.size();
    }

    public int activeLockCount() {
        return locks.lockingOperationCount();
    }

    public long usedWeight() {
        long weight = 0L;
        for (final Map.Entry<StorageKey, List<ItemLocation>> entry : catalog.entrySet()) {
            for (final ItemLocation location : entry.getValue()) {
                weight += entry.getKey().weight(location.quantity());
            }
        }
        return weight;
    }

    /** Whether the network has servers and not one of them takes anything new, for want of a system. */
    static boolean nothingKeeps(final ServerLevel level, final NetworkUuid network) {
        boolean any = false;
        for (final ServerNode server : NetworkSystem.get(level).serversOf(network)) {
            final ServerStore store = storeOf(level, server.nodeUuid());
            if (store != null && store.keeps()) {
                return false;
            }
            any |= store != null;
        }
        return any;
    }

    // DROP (destruction, irreversible; only the Mainframe Maintenance tab calls this)

    /** The store of the server that is node {@code server}, or null when its rack is not loaded. */
    @Nullable
    public static ServerStore storeOf(final ServerLevel level, final NodeUuid server) {
        return NetworkSystem.get(level).locationOf(server)
                .map(loc -> Loaded.blockEntity(level, BlockPos.of(loc.rackPos())) instanceof IServerHost host
                        ? host.getServerStorage(loc.slot()) : null)
                .orElse(null);
    }

    /*
     * Each DROP below writes what it destroyed in the network's book of losses, as dropped by {@code by}, the machine
     * that ran it, so a backup can give it back.
     */
    public long dropType(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                         @Nullable final Set<NodeUuid> allowed, final String by) {
        if (network == null) {
            return 0L;
        }
        long destroyed = 0L;
        for (final ServerNode server : NetworkSystem.get(level).serversOf(network)) {
            if (allowed != null && !allowed.contains(server.nodeUuid())) {
                continue;
            }
            final ServerStore store = storeOf(level, server.nodeUuid());
            if (store != null) {
                // Destroyed, not left: its synthetic ones go with it, not to the outside balance.
                destroyed += SyntheticFlow.destroying(() -> store.extract(key, store.count(key)));
            }
        }
        NetworkLosses.lost(level, network, Map.of(key, destroyed), LossCause.DROP, by, -1);
        return destroyed;
    }

    public long dropServer(final ServerLevel level, final NetworkUuid network, final NodeUuid server,
                           final String by) {
        // Only what is this network's own is its to destroy, whatever server a request names.
        final ServerStore store = network == null || NetworkSystem.get(level).serversOf(network).stream()
                .noneMatch(own -> own.nodeUuid().equals(server)) ? null : storeOf(level, server);
        if (store == null) {
            return 0L;
        }
        final Map<StorageKey, Long> destroyed = new HashMap<>();
        // Copy the keys first: extract mutates the store's view as it goes.
        for (final StorageKey key : new ArrayList<>(store.view().keySet())) {
            destroyed.merge(key, SyntheticFlow.destroying(() -> store.extract(key, store.count(key))), Long::sum);
        }
        NetworkLosses.lost(level, network, destroyed, LossCause.DROP, by, -1);
        long total = 0L;
        for (final long count : destroyed.values()) {
            total += count;
        }
        return total;
    }

    public long dropAll(final ServerLevel level, final NetworkUuid network, final String by) {
        if (network == null) {
            return 0L;
        }
        long destroyed = 0L;
        for (final ServerNode server : NetworkSystem.get(level).serversOf(network)) {
            destroyed += dropServer(level, network, server.nodeUuid(), by);
        }
        return destroyed;
    }

    /* Holds up to {@code demand} of {@code key} under {@code operation} out of what nothing holds yet. */
    private Allocation lockFree(final UUID operation, final StorageKey key, final long demand,
                                @Nullable final Set<NodeUuid> allowed) {
        final List<ItemLocation> sources;
        if (allowed == null) {
            sources = locations(key);
        } else {
            sources = new ArrayList<>();
            for (final ItemLocation location : locations(key)) {
                if (allowed.contains(location.server())) {
                    sources.add(location);
                }
            }
        }
        final Allocation plan = StorageAllocator.allocate(sources, demand);
        locks.lock(operation, key, plan.perServer());
        return plan;
    }

    /* The holds taken by hand are kept in this index's lock table, taken as the index takes its own. */
    private final class HandTable implements HandLocks.ITable {

        @Override
        public Allocation lock(final UUID id, final StorageKey key, final long demand,
                               @Nullable final Set<NodeUuid> allowed) {
            return lockFree(id, key, demand, allowed);
        }

        @Override
        public void unlock(final UUID id) {
            locks.unlock(id);
        }

        @Override
        public Map<NodeUuid, Long> heldOn(final UUID id, final StorageKey key) {
            return locks.heldOn(id, key);
        }

        @Override
        public Map<NodeUuid, Long> transfer(final UUID from, final UUID to, final StorageKey key, final long amount) {
            return locks.transfer(from, to, key, amount);
        }
    }
}
