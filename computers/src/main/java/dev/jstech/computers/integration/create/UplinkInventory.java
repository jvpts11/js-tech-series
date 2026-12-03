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
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * What a Logistics Uplink's item face shows a Create Packager standing against it, as a chest shows its slots: the
 * network's storage at its back, a slot for each kind of item it lets Create see, holding as many as the network has
 * beyond what the uplink keeps, and a last slot, always empty, that takes what comes in. Taking from a slot takes from
 * the network at once, never what a craft holds reserved; putting in stores into it at once. The slots are worked out
 * once a tick, so a Packager reading them and then taking from one finds the same item there.
 */
final class UplinkInventory implements IItemHandler {

    private final LogisticsUplinkBlockEntity uplink;
    /* The kinds shown and how many each, as worked out at the tick {@code shownAt}. */
    private List<Shown> shown = List.of();
    private long shownAt = Long.MIN_VALUE;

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
        return one.key().stack((int) Math.min(Integer.MAX_VALUE, one.count()));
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
        final int wanted = (int) Math.min(Math.min(amount, one.count()), one.key().prototype().getMaxStackSize());
        if (wanted <= 0) {
            return ItemStack.EMPTY;
        }
        if (simulate) {
            return one.key().stack(wanted);
        }
        final Taken taken = new Taken();
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        final long moved = mainframe != null
                ? storage.selectUnreserved(one.key(), wanted, taken, mainframe.networkIndex())
                : storage.select(one.key(), wanted, taken);
        if (moved <= 0L) {
            return ItemStack.EMPTY;
        }
        uplink.packed(one.key(), moved);
        shownAt = Long.MIN_VALUE;
        return one.key().stack((int) moved);
    }

    @Override
    public int getSlotLimit(final int slot) {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isItemValid(final int slot, final ItemStack stack) {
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
        if (level == null || network == null || !uplink.takesOrders()) {
            return List.of();
        }
        final long now = level.getGameTime();
        if (shownAt == now) {
            return shown;
        }
        final List<Shown> worked = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> held : NetworkStorage.of(level, network).query().entrySet()) {
            final StorageKey key = held.getKey();
            final long beyond = held.getValue() - uplink.keep();
            if (key.isItem() && beyond > 0L && uplink.shows(key)) {
                worked.add(new Shown(key, beyond));
            }
        }
        worked.sort(Comparator.comparing(one -> one.key().fullId()));
        shown = List.copyOf(worked);
        shownAt = now;
        return shown;
    }

    /** A kind shown and how many of it. */
    private record Shown(StorageKey key, long count) {
    }

    /* Where what is taken goes: nowhere but the stack handed to the Packager, so it takes all it is given. */
    private static final class Taken implements IDataSink {

        @Override
        public long insert(final StorageKey key, final long amount, final boolean simulate) {
            return amount;
        }
    }
}
