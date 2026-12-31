/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import net.minecraft.world.item.Item;

import java.util.Map;

/**
 * An {@link INodeStore} exposing only the published share of a Personal Computer's disk-backed storage. The network can SELECT from a PC's public area but never write into it (a PC is a read-only source), so {@link #insert} accepts nothing and the private remainder is invisible here.
 */
final class PcPublicNodeStore implements INodeStore {

    private final LocalStore store;

    PcPublicNodeStore(final LocalStore store) {
        this.store = store;
    }

    @Override
    public Map<StorageKey, Long> view() {
        return store.publicView();
    }

    @Override
    public long count(final StorageKey key) {
        return store.publicView().getOrDefault(key, 0L);
    }

    @Override
    public long count(final Item item) {
        final Item kept = StorageKey.kept(item);
        long sum = 0L;
        for (final Map.Entry<StorageKey, Long> entry : store.publicView().entrySet()) {
            if (entry.getKey().item() == kept) {
                sum += entry.getValue();
            }
        }
        return sum;
    }

    @Override
    public long extract(final StorageKey key, final long amount) {
        return store.extractPublic(key, amount);
    }

    @Override
    public long insert(final StorageKey key, final long amount) {
        return 0L; // a PC's public area is a SELECT-source only, never an INSERT target
    }

    @Override
    public void giveBack(final StorageKey key, final long amount) {
        store.insert(key, amount);
    }

    @Override
    public long capacity() {
        return store.publicCapacity();
    }

    @Override
    public long used() {
        long sum = 0L;
        for (final Long held : store.publicView().values()) {
            sum += held;
        }
        return sum;
    }

    /* The published share is a slice of the same disks, so it costs what an item costs on them. */
    @Override
    public long capacityMb() {
        return store.megabytesFor(capacity());
    }

    @Override
    public long usedMb() {
        return store.megabytesFor(used());
    }
}
