/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

/**
 * An {@link IDataSink} over any {@link IWeightedStore}, so a timed SELECT/MOVE can stream any data (items or fluids) into a Server's store or a computer's local storage, bounded by the store's free data weight.
 */
public final class StoreSink implements IDataSink {

    private final IWeightedStore store;

    public StoreSink(final IWeightedStore store) {
        this.store = store;
    }

    @Override
    public long insert(final StorageKey key, final long amount, final boolean simulate) {
        if (amount <= 0L) {
            return 0L;
        }
        if (simulate) {
            final long loose = Math.min(amount, store.freeWeight() / key.weight(1L));
            return loose >= amount || !(store instanceof LocalStore local) ? loose
                    : Math.min(amount, loose + local.pourable(key, amount - loose));
        }
        // A fluid a statement brings to a computer fills the empty containers kept there first, as items to take out.
        final long poured = store instanceof LocalStore local ? local.pour(key, amount) : 0L;
        return poured + store.insert(key, amount - poured);
    }
}
