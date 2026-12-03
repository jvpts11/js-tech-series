/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.operation.IForeignStore;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.NetworkStorageSink;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Our side of a network bridge, the same for AE2 and Refined Storage: what of ours it shows the other network, what it
 * takes in and gives out for it, what our network can make for it, and the crafts the other network asks of ours.
 *
 * <p>Each network sees only the other's own: while a bridge serves the other mod from our storage, every bridge's lent
 * store of the other mod shows nothing ({@link #serving()}); while a bridge reads the other mod's storage for ours,
 * every bridge's storage lent to the other mod shows nothing ({@link #reading()}). So nothing is counted twice, and a
 * call never comes back round to where it started.
 */
public final class NetworkBridges {

    private static final ThreadLocal<int[]> SERVING = ThreadLocal.withInitial(() -> new int[1]);
    private static final ThreadLocal<int[]> READING = ThreadLocal.withInitial(() -> new int[1]);

    private NetworkBridges() {
    }

    /** Whether a bridge is serving the other mod from our storage on this thread now. */
    public static boolean serving() {
        return SERVING.get()[0] > 0;
    }

    /** Whether a bridge is reading the other mod's storage for ours on this thread now. */
    public static boolean reading() {
        return READING.get()[0] > 0;
    }

    /** {@code work} done serving the other mod from our storage, the other mod's stores shown as nothing meanwhile. */
    public static <T> T serve(final Supplier<T> work) {
        final int[] depth = SERVING.get();
        depth[0]++;
        try {
            return work.get();
        } finally {
            depth[0]--;
        }
    }

    /** {@code work} done reading the other mod's storage for ours, ours shown to it as nothing meanwhile. */
    public static <T> T read(final Supplier<T> work) {
        final int[] depth = READING.get();
        depth[0]++;
        try {
            return work.get();
        } finally {
            depth[0]--;
        }
    }

    /** What our network holds of its own, by key, as the other mod is shown it. */
    public static Map<StorageKey, Long> stock(final ServerLevel level, final NetworkUuid network) {
        return serve(() -> Map.copyOf(NetworkStorage.of(level, network).query()));
    }

    /** How much of {@code key} our network holds of its own. */
    public static long count(final ServerLevel level, final NetworkUuid network, final StorageKey key) {
        return serve(() -> NetworkStorage.of(level, network).count(key));
    }

    /** Puts up to {@code amount} of {@code key} into our network for the other mod: how much it took. */
    public static long insert(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                              final long amount, final boolean simulate) {
        return serve(() -> simulate ? new NetworkStorageSink(level, network).insert(key, amount, true)
                : NetworkStorage.of(level, network).insert(key, amount));
    }

    /**
     * Takes up to {@code amount} of {@code key} out of our network for the other mod, never what a craft holds
     * reserved: how much it gave.
     */
    public static long extract(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                               final long amount, final boolean simulate) {
        return serve(() -> {
            final NetworkStorage storage = NetworkStorage.of(level, network);
            if (simulate) {
                return Math.min(amount, storage.count(key));
            }
            final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
            final IDataSink taken = (what, moved, sim) -> moved;
            return mainframe != null ? storage.selectUnreserved(key, amount, taken, mainframe.networkIndex())
                    : storage.select(key, amount, taken);
        });
    }

    /** What our network can make: what each of its bench patterns and machine recipes makes. */
    public static Set<StorageKey> makes(final ServerLevel level, final NetworkUuid network) {
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        if (mainframe == null || mainframe.networkOperations().planner() == null) {
            return Set.of();
        }
        final Set<StorageKey> made = new HashSet<>();
        for (final CraftingPattern bench : mainframe.networkPatterns()) {
            made.add(StorageKey.of(bench.result()));
        }
        for (final NetworkRecipe recipe : mainframe.networkMachineRecipes()) {
            final StorageKey result = recipe.resultKey();
            if (result != null) {
                made.add(result);
            }
        }
        return Set.copyOf(made);
    }

    /**
     * Each of our network's recipes as another mod's pattern shows it, one per result: what one run takes from
     * outside it and how many of its result it makes. A recipe that takes nothing it can name is left out.
     */
    public static List<Offer> offers(final ServerLevel level, final NetworkUuid network) {
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        if (mainframe == null || mainframe.networkOperations().planner() == null) {
            return List.of();
        }
        final Map<StorageKey, Offer> offers = new LinkedHashMap<>();
        for (final CraftingPattern bench : mainframe.networkPatterns()) {
            offer(offers, StorageKey.of(bench.result()), bench.ingredientTotals(), bench.result().getCount());
        }
        for (final NetworkRecipe recipe : mainframe.networkMachineRecipes()) {
            final StorageKey result = recipe.resultKey();
            if (result == null) {
                continue;
            }
            if (recipe.proc().isPresent()) {
                final ProcessingPattern machine = recipe.proc().get();
                final Map<StorageKey, Long> takes = new LinkedHashMap<>();
                for (final StorageKey key : machine.inputKeys()) {
                    takes.put(key, machine.need(key, 1L));
                }
                final ProcessingPattern.ProcessingOutput out = machine.primaryOutput();
                offer(offers, result, takes, out == null ? 0L : out.amount());
            } else if (recipe.multi().isPresent()) {
                offer(offers, result, recipe.multi().get().outsideInputs(), recipe.multi().get().yieldPerRun());
            } else if (recipe.bench().isPresent()) {
                final CraftingPattern bench = recipe.bench().get();
                offer(offers, result, bench.ingredientTotals(), bench.result().getCount());
            }
        }
        return List.copyOf(offers.values());
    }

    private static void offer(final Map<StorageKey, Offer> offers, final StorageKey result,
                              final Map<StorageKey, Long> takes, final long yields) {
        final Map<StorageKey, Long> named = new LinkedHashMap<>();
        takes.forEach((key, amount) -> {
            if (amount > 0L && !key.equals(result)) {
                named.put(key, amount);
            }
        });
        if (!named.isEmpty() && yields > 0L) {
            /* In the recipe's own order: another mod tells two patterns apart by their ingredients' order. */
            offers.putIfAbsent(result, new Offer(result, Collections.unmodifiableMap(named), yields));
        }
    }

    /** One of our recipes as another mod's pattern shows it: its result, what one run takes, how many it makes. */
    public record Offer(StorageKey result, Map<StorageKey, Long> takes, long yields) {
    }

    /**
     * The crafts the other network asked of ours through one bridge: for each key, the crafts started and not yet
     * over, so asking again for what is already being made starts nothing more.
     */
    public static final class Crafts {

        private final Map<StorageKey, Started> started = new HashMap<>();

        /**
         * Has our network make enough of {@code key} that, with what it holds and what is being made, {@code owed}
         * are there: on the main thread. {@code label} names who asked, for the craft's rows.
         */
        public void ensure(final ServerLevel level, final NetworkUuid network, final StorageKey key, final long owed,
                           final String label) {
            final Started now = started.get(key);
            if (now != null && !now.operation().isDone()) {
                return;
            }
            final long missing = owed - count(level, network, key);
            if (missing <= 0L) {
                started.remove(key);
                return;
            }
            final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
            final INetworkOperation craft = mainframe == null ? null
                    : mainframe.networkOperations().craft(CraftRequest.of(key, missing, true, label, null));
            if (craft == null) {
                started.remove(key);
            } else {
                started.put(key, new Started(craft));
            }
        }

        /** Forgets what was asked of {@code key}: the other network no longer waits for it. */
        public void forget(final StorageKey key) {
            started.remove(key);
        }

        /** Whether a craft of {@code key} it started is still under way. */
        public boolean making(final StorageKey key) {
            final Started now = started.get(key);
            return now != null && !now.operation().isDone();
        }

        private record Started(INetworkOperation operation) {
        }
    }

    /** The other mod's storage lent to our network, as each adapter keeps it: read again every so often. */
    public abstract static class LentStore implements IForeignStore {

        private Map<StorageKey, Long> seen = Map.of();
        private long signature;
        private long readAt;
        /* Never read yet, or changed through it since: read at the next look, whenever the last read was. */
        private boolean unread = true;

        /** How often it reads the other mod's storage, in ticks. */
        public static final int READ_EVERY = 20;

        /** What the other mod holds of its own, read now: with ours shown to it as nothing. */
        protected abstract Map<StorageKey, Long> readNow();

        /** The game time now, on the server. */
        protected abstract long now();

        @Override
        public Map<StorageKey, Long> view() {
            if (serving()) {
                return Map.of();
            }
            final long time = now();
            if (unread || time - readAt >= READ_EVERY || time < readAt) {
                unread = false;
                readAt = time;
                seen = read(this::readNow);
                long sum = 0L;
                for (final Map.Entry<StorageKey, Long> held : seen.entrySet()) {
                    sum += held.getKey().hashCode() * 31L + held.getValue();
                }
                signature = sum;
            }
            return seen;
        }

        @Override
        public long count(final StorageKey key) {
            return view().getOrDefault(key, 0L);
        }

        @Override
        public long signature() {
            view();
            return signature;
        }

        /** Read again at the next look: what it holds just changed through it. */
        protected void stale() {
            unread = true;
        }

        /* It claims no room of its own: our network fills its own storage first, and this only as a last place. */
        @Override
        public long room() {
            return 0L;
        }
    }
}
