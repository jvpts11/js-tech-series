/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.block.part.ExternalStorageBusPart;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.bus.BusSettings;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.Sizes;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Collection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A flat, capacity-bounded view of every Server's storage on one network, as a type → quantity model (not 64-per-slot inventories).
 */
public final class NetworkStorage {

    /**
     * One node's store paired with the node identity that selects it for filtering, whether it accepts inserts (a
     * PC's public area is a read-only SELECT-source), and which storage is filled first: the network's own is 0, an
     * External Storage Bus can be set above or below it.
     */
    private record Entry(NodeUuid node, INodeStore store, boolean acceptsInsert, int priority) {

        Entry(final NodeUuid node, final INodeStore store, final boolean acceptsInsert) {
            this(node, store, acceptsInsert, 0);
        }
    }

    private final List<Entry> entries;
    private final Map<NodeUuid, Entry> byNode;
    /* The stores in the order they are filled: the highest priority first, ties as the network lists them. */
    private final List<Entry> fillOrder;
    /* Whether every store the network has was in view when this was built; one in an unloaded chunk is left out. */
    private final boolean complete;

    private NetworkStorage(final List<Entry> entries, final boolean complete) {
        this.entries = entries;
        this.complete = complete;
        this.byNode = new HashMap<>(entries.size() * 2);
        for (final Entry entry : entries) {
            byNode.putIfAbsent(entry.node(), entry);
        }
        final List<Entry> filled = new ArrayList<>(entries);
        filled.sort(Comparator.comparingInt(Entry::priority).reversed());
        this.fillOrder = filled;
    }

    /**
     * The view built for one network this tick. Every Operation ticking on a network asks for the same
     * view, and building it walks every server of the network, so it is built once per tick and shared:
     * the stores inside are live, only the roster is a snapshot, and a server that leaves mid-tick reads
     * as empty through {@link ServerNodeStore} rather than through a stale host.
     */
    private record TickView(ServerLevel level, long gameTime, NetworkStorage storage) {
    }

    private static final Map<NetworkUuid, TickView> VIEWS = new HashMap<>();
    /* Another mod's storage network is filled last, after the network's own servers and its buses. */
    private static final int FOREIGN_PRIORITY = -1;

    /**
     * The storage of {@code network} this tick, read in the dimension its Mainframe stands in: {@code asked}, or
     * another one for a network reached over a link between dimensions.
     */
    public static NetworkStorage of(final ServerLevel asked, final NetworkUuid network) {
        final long now = asked.getGameTime();
        final TickView cached = VIEWS.get(network);
        if (cached != null && cached.gameTime() == now && cached.level().getServer() == asked.getServer()) {
            return cached.storage();
        }
        final ServerLevel level = DataWires.homeOf(asked, network);
        /*
         * A view is good for one tick. Anything older only pins the hosts (and their drives) of a network
         * nobody is asking about any more, possibly in a level that has since unloaded.
         */
        VIEWS.values().removeIf(view -> view.gameTime() != now || view.level().getServer() != level.getServer());
        final NetworkStorage built = build(level, network);
        VIEWS.put(network, new TickView(level, now, built));
        return built;
    }

    /** Whether any cached view predates {@code now}; for tests of the eviction above. */
    public static boolean holdsStaleViews(final long now) {
        for (final TickView view : VIEWS.values()) {
            if (view.gameTime() != now) {
                return true;
            }
        }
        return false;
    }

    private static NetworkStorage build(final ServerLevel level, final NetworkUuid network) {
        final NetworkSystem system = NetworkSystem.get(level);
        final List<Entry> entries = new ArrayList<>();
        boolean complete = true;
        for (final ServerNode server : system.serversOf(network)) {
            final var loc = system.locationOf(server.nodeUuid()).orElse(null);
            if (loc == null) {
                continue;
            }
            final BlockPos at = BlockPos.of(loc.rackPos());
            complete &= level.isLoaded(at);
            if (Loaded.blockEntity(level, at) instanceof IServerHost host) {
                entries.add(new Entry(server.nodeUuid(), new ServerNodeStore(host.getServerStorage(loc.slot())), true));
            }
        }
        /*
         * A Personal Computer contributes only the published share of its disks, as a SELECT-source.
         * With the default-private permille this list is empty until the owner publishes some storage.
         */
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(network)) {
            final BlockPos at = BlockPos.of(pc.pos());
            complete &= level.isLoaded(at);
            if (Loaded.blockEntity(level, at) instanceof PersonalComputerBlockEntity pcBe) {
                entries.add(new Entry(pc.nodeUuid(), new PcPublicNodeStore(pcBe.localStore()), false));
            }
        }
        // An External Storage Bus lends the network the inventory it faces, read and written as its access allows.
        for (final ExternalStorageBusPart bus : ExternalStores.of(level, network)) {
            entries.add(new Entry(bus.node(), new ExternalNodeStore(bus), bus.access() != BusSettings.READ_ONLY,
                    bus.fillPriority()));
        }
        complete &= !ExternalStores.anyWaitingToLoad(level, network);
        // Another mod's storage network a block lends it, filled after the network's own and its buses'.
        for (final ForeignStores.Mount mount : ForeignStores.of(level).of(network, level.getGameTime())) {
            entries.add(new Entry(mount.node(), new ForeignNodeStore(mount.store()), true, FOREIGN_PRIORITY));
        }
        return new NetworkStorage(entries, complete);
    }

    public static NetworkStorage ofServers(final ServerLevel level, final Collection<NodeUuid> nodes) {
        final NetworkSystem system = NetworkSystem.get(level);
        final List<Entry> entries = new ArrayList<>();
        boolean complete = true;
        for (final NodeUuid node : nodes) {
            final var loc = system.locationOf(node).orElse(null);
            if (loc == null) {
                continue;
            }
            final BlockPos at = BlockPos.of(loc.rackPos());
            complete &= level.isLoaded(at);
            if (Loaded.blockEntity(level, at) instanceof IServerHost host) {
                entries.add(new Entry(node, new ServerNodeStore(host.getServerStorage(loc.slot())), true));
            }
        }
        return new NetworkStorage(entries, complete);
    }

    /**
     * Whether every store the network has was in view when this was built. A server, a computer or a bus in a chunk
     * that is not loaded is left out of what this counts, so a count of nothing may only mean it is out of reach.
     */
    public boolean complete() {
        return complete;
    }

    /**
     * How many items the whole network can hold: every server's drives, plus whatever share the personal
     * computers on it have published.
     */
    public long capacity() {
        long sum = 0L;
        for (final Entry entry : entries) {
            sum += entry.store().capacity();
        }
        return sum;
    }

    /** How many it is holding, counted the same way, so the two are always comparable. */
    public long used() {
        long sum = 0L;
        for (final Entry entry : entries) {
            sum += entry.store().used();
        }
        return sum;
    }

    /** How much of {@code key} the nodes that take things in have room for, by what one of it weighs. */
    public long roomFor(final StorageKey key) {
        long items = 0L;
        for (final Entry entry : fillOrder) {
            if (entry.acceptsInsert()) {
                items += Math.max(0L, entry.store().capacity() - entry.store().used());
            }
        }
        return Sizes.times(items, StorageKey.MB_EQ_PER_ITEM) / key.weight(1L);
    }

    /** The same pair in megabytes: each node asked what its own drives charge for an item. */
    public long capacityMb() {
        long sum = 0L;
        for (final Entry entry : entries) {
            sum += entry.store().capacityMb();
        }
        return sum;
    }

    public long usedMb() {
        long sum = 0L;
        for (final Entry entry : entries) {
            sum += entry.store().usedMb();
        }
        return sum;
    }

    /** The same pair for one node, or zeroes when it is not on this network. */
    public long capacityOf(final NodeUuid node) {
        final Entry entry = byNode.get(node);
        return entry == null ? 0L : entry.store().capacity();
    }

    /** How many items that node is holding. */
    public long usedOf(final NodeUuid node) {
        final Entry entry = byNode.get(node);
        return entry == null ? 0L : entry.store().used();
    }

    public Map<StorageKey, Long> query() {
        final Map<StorageKey, Long> totals = new HashMap<>();
        for (final Entry entry : entries) {
            entry.store().view().forEach((key, count) -> totals.merge(key, count, Long::sum));
        }
        return totals;
    }

    /** Everything held and how much of it on each storage, in the order they are read: every one is read once. */
    public Map<StorageKey, Map<NodeUuid, Long>> heldWhere() {
        final Map<StorageKey, Map<NodeUuid, Long>> held = new HashMap<>();
        for (final Entry entry : entries) {
            entry.store().view().forEach((key, count) -> {
                if (count > 0L) {
                    held.computeIfAbsent(key, any -> new LinkedHashMap<>()).merge(entry.node(), count, Long::sum);
                }
            });
        }
        return held;
    }

    public long count(final Item item) {
        long total = 0L;
        for (final Entry entry : entries) {
            total += entry.store().count(item);
        }
        return total;
    }

    public long count(final StorageKey key) {
        long total = 0L;
        for (final Entry entry : entries) {
            total += entry.store().count(key);
        }
        return total;
    }

    public Map<NodeUuid, Long> breakdown(final StorageKey key) {
        final Map<NodeUuid, Long> perServer = new LinkedHashMap<>();
        for (final Entry entry : entries) {
            final long count = entry.store().count(key);
            if (count > 0L) {
                perServer.merge(entry.node(), count, Long::sum);
            }
        }
        return perServer;
    }

    public long select(final StorageKey key, final long amount, final IDataSink destination) {
        return select(key, amount, destination, null);
    }

    public long select(final Item item, final long amount, final IDataSink destination) {
        return select(StorageKey.of(item), amount, destination, null);
    }

    public long select(final StorageKey key, final long amount, final IDataSink destination,
                       @Nullable final Set<NodeUuid> allowed) {
        long total = 0L;
        for (final long pulled : selectBreakdown(key, amount, destination, allowed).values()) {
            total += pulled;
        }
        return total;
    }

    /**
     * Like {@link #select(StorageKey, long, IDataSink)}, but leaves on each server what the operations of
     * {@code index} hold reserved there, read against what the server really holds: a job that is no step of the
     * craft that reserved a thing never takes it from under that craft.
     */
    public long selectUnreserved(final StorageKey key, final long amount, final IDataSink destination,
                                 final NetworkIndex index) {
        long moved = 0L;
        for (final Entry entry : entries) {
            if (moved >= amount) {
                break;
            }
            final long free = entry.store().count(key) - index.reservedOn(key, entry.node());
            if (free <= 0L) {
                continue;
            }
            final long wanted = Math.min(amount - moved, free);
            final long got = pull(entry.store(), key, wanted, destination);
            moved += got;
            if (got < wanted) {
                break; // the destination is full and no other node can help
            }
        }
        return moved;
    }

    /**
     * How much of {@code key} the operations of {@code index} leave free, read as {@link #selectUnreserved} reads it:
     * what it would take into a destination with room for all of it.
     */
    public long unreserved(final StorageKey key, final NetworkIndex index) {
        long free = 0L;
        for (final Entry entry : entries) {
            free += Math.max(0L, entry.store().count(key) - index.reservedOn(key, entry.node()));
        }
        return free;
    }

    public Map<NodeUuid, Long> selectBreakdown(final StorageKey key, final long amount,
                                               final IDataSink destination,
                                               @Nullable final Set<NodeUuid> allowed) {
        final Map<NodeUuid, Long> pulled = new LinkedHashMap<>();
        long moved = 0L;
        for (final Entry entry : entries) {
            if (allowed != null && !allowed.contains(entry.node())) {
                continue;
            }
            final long wanted = Math.min(amount - moved, entry.store().count(key));
            final long got = pull(entry.store(), key, amount - moved, destination);
            if (got > 0L) {
                moved += got;
                pulled.merge(entry.node(), got, Long::sum);
            }
            if (moved >= amount || got < wanted) {
                break; // done, or the destination is full and no other node can help
            }
        }
        return pulled;
    }

    /**
     * Pulls up to {@code amount} of {@code key} from one node straight into the destination, the per-source
     * step of a SELECT, found by node in constant time instead of a walk over the whole network.
     */
    public long pullFrom(final NodeUuid node, final StorageKey key, final long amount, final IDataSink destination) {
        final Entry entry = byNode.get(node);
        return entry == null ? 0L : pull(entry.store(), key, amount, destination);
    }

    /**
     * Moves batches of {@code key} from one store into the destination until the amount, the store or the destination
     * runs out. Each batch leaves the store before it is handed over, and only what came out of it is: a store can
     * count more than it lets go of, as an inventory with a face that gives nothing does.
     */
    private static long pull(final INodeStore store, final StorageKey key, final long amount,
                             final IDataSink destination) {
        final long batchSize = key.batch();
        long moved = 0L;
        long available = store.count(key);
        while (moved < amount && available > 0L) {
            final long batch = Math.min(Math.min(amount - moved, available), batchSize);
            final long room = Math.min(batch, destination.insert(key, batch, true));
            final long out = room <= 0L ? 0L : store.extract(key, room);
            if (out <= 0L) {
                break; // the destination is full, or the store lets go of nothing
            }
            final long accepted = destination.insert(key, out, false);
            moved += accepted;
            available -= out;
            if (accepted < out) {
                store.giveBack(key, out - accepted);
                break;
            }
        }
        return moved;
    }

    public int insert(final ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        return (int) insert(StorageKey.of(stack), stack.getCount());
    }

    /**
     * Inserts {@code amount} of a key (item OR fluid) into the network, returning how much was stored. This is
     * the key-typed counterpart of {@link #insert(ItemStack)}, used to put a machine craft's fluid (or item)
     * output back into the network.
     */
    public long insert(final StorageKey key, final long amount) {
        if (key == null || amount <= 0L) {
            return 0L;
        }
        long remaining = amount;
        for (final Entry entry : fillOrder) {
            if (remaining <= 0L) {
                break;
            }
            if (!entry.acceptsInsert()) {
                continue; // never write into a PC's public area
            }
            remaining -= entry.store().insert(key, remaining);
        }
        return amount - remaining;
    }

    public long drop(final Item item, final long amount) {
        final StorageKey key = StorageKey.of(item);
        long destroyed = 0L;
        for (final Entry entry : entries) {
            if (destroyed >= amount) {
                break;
            }
            final long want = amount - destroyed;
            destroyed += SyntheticFlow.destroying(() -> entry.store().extract(key, want));
        }
        return destroyed;
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }
}
