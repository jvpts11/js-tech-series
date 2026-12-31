/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.NetworkStorageSink;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.INetworkView;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.util.Sizes;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What a Logistics Uplink's item face shows a Create Packager standing against it, as a chest shows its slots: a slot
 * for each kind of item it lets Create see, and a last slot, always empty, that takes what comes in. Of the network at
 * its back it shows as many as that network has beyond what the uplink keeps; of a network federated with it, all
 * that network lets it see (computers/docs/CREATE.md). Taking from a slot takes at once, never what a craft holds
 * reserved: first from its own network, then from the federated networks that let it take, in its ports' order, as
 * crossing the line. A Packager asks how much it may take and then takes, trusting the answer, so the answer is always
 * what the taking finds. Putting in stores into its own network at once. The slots are worked out once a tick, so a
 * Packager reading them and then taking from one finds the same item there.
 */
final class UplinkInventory implements IItemHandler, INetworkView {

    private final LogisticsUplinkBlockEntity uplink;
    /* The kinds shown and how many each, as worked out at the tick {@code shownAt}. */
    private List<Shown> shown = List.of();
    private long shownAt = Long.MIN_VALUE;
    /* Whether the slots are being worked out now, so something that reads them on the way finds none. */
    private boolean working;

    UplinkInventory(final LogisticsUplinkBlockEntity uplink) {
        this.uplink = uplink;
    }

    @Override
    public int getSlots() {
        return slots().size() + 1;
    }

    @Override
    public ItemStack getStackInSlot(final int slot) {
        final List<Shown> now = slots();
        if (slot < 0 || slot >= now.size()) {
            return ItemStack.EMPTY;
        }
        final Shown one = now.get(slot);
        return one.key().stack((int) Math.min(Integer.MAX_VALUE, one.seen()));
    }

    @Override
    public ItemStack insertItem(final int slot, final ItemStack stack, final boolean simulate) {
        final ServerLevel level = uplink.serverLevel();
        final NetworkUuid network = uplink.network();
        if (stack.isEmpty() || level == null || network == null) {
            return stack;
        }
        final StorageKey key = StorageKey.of(stack);
        final long room = new NetworkStorageSink(level, network).insert(key, stack.getCount(), true);
        final long stored = simulate ? room : NetworkStorage.of(level, network).insert(key, Math.min(room,
                stack.getCount()));
        if (!simulate && stored > 0L) {
            uplink.unpacked(key, stored);
        }
        return stored >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount((int) (stack.getCount() - stored));
    }

    @Override
    public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
        final List<Shown> now = slots();
        final ServerLevel level = uplink.serverLevel();
        final NetworkUuid network = uplink.network();
        if (slot < 0 || slot >= now.size() || amount <= 0 || level == null || network == null) {
            return ItemStack.EMPTY;
        }
        final Shown one = now.get(slot);
        final int wanted = (int) Math.min(Math.min(amount, one.takeable()), one.key().prototype().getMaxStackSize());
        if (wanted <= 0) {
            return ItemStack.EMPTY;
        }
        if (simulate) {
            return one.key().stack(wanted);
        }
        final Taken taken = new Taken();
        long moved = takeFrom(level, network, one.key(), Math.min(wanted, one.here()), taken);
        if (moved > 0L) {
            uplink.packed(one.key(), moved);
        }
        for (final Far far : one.far()) {
            if (moved >= wanted) {
                break;
            }
            final long across = takeFrom(level, far.network(), one.key(), Math.min(wanted - moved, far.takeable()),
                    taken);
            if (across > 0L) {
                uplink.packedAcross(one.key(), across, far.network(), far.name());
                moved += across;
            }
        }
        shownAt = Long.MIN_VALUE;
        return moved <= 0L ? ItemStack.EMPTY : one.key().stack((int) moved);
    }

    @Override
    public int getSlotLimit(final int slot) {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isItemValid(final int slot, final ItemStack stack) {
        return true;
    }

    /**
     * Whether its network has room for all of {@code items} together. A stack asked about alone counts the same free
     * room as the next, so a package of nine kinds passed where one fitted, and Create let the rest of it go.
     */
    boolean fits(final List<ItemStack> items) {
        final ServerLevel level = uplink.serverLevel();
        final NetworkUuid network = uplink.network();
        if (level == null || network == null) {
            return false;
        }
        final NetworkStorage storage = NetworkStorage.of(level, network);
        long promised = 0L;
        for (final ItemStack stack : items) {
            if (stack.isEmpty()) {
                continue;
            }
            final StorageKey key = StorageKey.of(stack);
            promised = Sizes.plus(promised, key.weight(stack.getCount()));
            if (promised > Sizes.times(storage.roomFor(key), key.weight(1L))) {
                return false;
            }
        }
        return true;
    }

    /** Forgets the slots worked out this tick: what it shows changed under them. */
    void stale() {
        shownAt = Long.MIN_VALUE;
    }

    /* The kinds shown this tick, worked out again once a tick, or after something was taken. */
    private List<Shown> slots() {
        final ServerLevel level = uplink.serverLevel();
        final NetworkUuid network = uplink.network();
        if (level == null || network == null || working || !uplink.takesOrders()) {
            return List.of();
        }
        final long now = level.getGameTime();
        if (shownAt == now) {
            return shown;
        }
        working = true;
        try {
            shown = workOut(level, network, now);
            shownAt = now;
        } finally {
            working = false;
        }
        return shown;
    }

    private List<Shown> workOut(final ServerLevel level, final NetworkUuid network, final long now) {
        final Map<StorageKey, Shown> worked = new LinkedHashMap<>();
        final NetworkStorage here = NetworkStorage.of(level, network);
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        for (final Map.Entry<StorageKey, Long> held : here.query().entrySet()) {
            final StorageKey key = held.getKey();
            if (!key.isItem() || !uplink.shows(key)) {
                continue;
            }
            final long offered = Math.min(held.getValue() - uplink.keep(), free(here, mainframe, key));
            if (offered > 0L) {
                worked.put(key, new Shown(key, offered, offered, List.of()));
            }
        }
        // A network seen more than once, through relays as well as straight, is counted once, on its first way.
        final Set<NetworkUuid> counted = new HashSet<>();
        for (final FederationPath path : WanFederation.of(level).granting(network, WanRight.SEE, now)) {
            final NetworkUuid farNetwork = path.target();
            if (!counted.add(farNetwork)) {
                continue;
            }
            final NetworkStorage there = NetworkStorage.of(level, farNetwork);
            final MainframeBlockEntity farMainframe = DataWires.mainframeOf(level, farNetwork);
            final boolean takes = path.allows(WanRight.TAKE);
            final String name = WanFederation.farNetworkName(level, path);
            for (final Map.Entry<StorageKey, Long> held : there.query().entrySet()) {
                final StorageKey key = held.getKey();
                if (!key.isItem() || held.getValue() <= 0L || !uplink.shows(key)) {
                    continue;
                }
                final Far far = new Far(farNetwork, name, takes ? free(there, farMainframe, key) : 0L);
                worked.merge(key, new Shown(key, held.getValue(), 0L, List.of(far)), Shown::with);
            }
        }
        final List<Shown> sorted = new ArrayList<>(worked.values());
        sorted.sort(Comparator.comparing(one -> one.key().fullId()));
        return List.copyOf(sorted);
    }

    /* How much of {@code key} a network holds free of what its crafts hold reserved, read as taking reads it. */
    private static long free(final NetworkStorage storage, @Nullable final MainframeBlockEntity mainframe,
                             final StorageKey key) {
        return mainframe == null ? storage.count(key) : storage.unreserved(key, mainframe.networkIndex());
    }

    /* Takes up to {@code amount} of {@code key} out of {@code network}'s storage, never what its crafts hold. */
    private static long takeFrom(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                 final long amount, final IDataSink taken) {
        if (amount <= 0L) {
            return 0L;
        }
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        return mainframe != null ? storage.selectUnreserved(key, amount, taken, mainframe.networkIndex())
                : storage.select(key, amount, taken);
    }

    /**
     * A kind shown: how many Create sees, how many its own network gives, and what each federated network that lets it
     * be seen holds of it, in its ports' order.
     */
    private record Shown(StorageKey key, long seen, long here, List<Far> far) {

        /* How many a Packager can take of it now: its own network's and what the federated ones let it take. */
        long takeable() {
            long total = here;
            for (final Far one : far) {
                total += one.takeable();
            }
            return total;
        }

        /* This kind, with what {@code more} shows of it as well. */
        Shown with(final Shown more) {
            final List<Far> both = new ArrayList<>(far);
            both.addAll(more.far());
            return new Shown(key, seen + more.seen(), here + more.here(), List.copyOf(both));
        }
    }

    /** A federated network that lets the uplink see a kind: its id, its name, and how many it lets be taken. */
    private record Far(NetworkUuid network, String name, long takeable) {
    }

    /* Where what is taken goes: nowhere but the stack handed to the Packager, so it takes all it is given. */
    private static final class Taken implements IDataSink {

        @Override
        public long insert(final StorageKey key, final long amount, final boolean simulate) {
            return amount;
        }
    }
}
