/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.util.Sizes;
import net.minecraft.world.item.Item;

import java.util.Map;

/**
 * An {@link INodeStore} over another mod's storage network lent to ours: its megabytes counted as the network counts an
 * item that is not on its drives, four to one, as an External Storage Bus's inventory is.
 */
final class ForeignNodeStore implements INodeStore {

    private final IForeignStore store;

    /** What an item takes, in megabytes, in storage that is not a drive's. */
    private static final long MB_PER_ITEM = 4L;

    ForeignNodeStore(final IForeignStore store) {
        this.store = store;
    }

    @Override
    public Map<StorageKey, Long> view() {
        return store.view();
    }

    @Override
    public long count(final StorageKey key) {
        return store.count(key);
    }

    @Override
    public long count(final Item item) {
        return store.count(StorageKey.of(item));
    }

    @Override
    public long extract(final StorageKey key, final long amount) {
        return store.take(key, amount);
    }

    @Override
    public long insert(final StorageKey key, final long amount) {
        return store.give(key, amount);
    }

    @Override
    public long capacity() {
        return Sizes.plus(used(), store.room());
    }

    @Override
    public long used() {
        long weight = 0L;
        for (final Map.Entry<StorageKey, Long> held : store.view().entrySet()) {
            weight = Sizes.plus(weight, held.getKey().weight(held.getValue()));
        }
        return Math.ceilDiv(Math.max(0L, weight), StorageKey.MB_EQ_PER_ITEM);
    }

    @Override
    public long capacityMb() {
        return capacity() * MB_PER_ITEM;
    }

    @Override
    public long usedMb() {
        return used() * MB_PER_ITEM;
    }
}
