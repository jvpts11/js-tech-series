/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;

/**
 * An {@link IDataSink} into a network's own storage, written at once and never handed on to a federated network: where
 * an order puts what it brings in from one, for its ingredients to be taken from.
 *
 * @param level   where the network is
 * @param network the network written into
 */
public record NetworkStorageSink(ServerLevel level, NetworkUuid network) implements IDataSink {

    @Override
    public long insert(final StorageKey key, final long amount, final boolean simulate) {
        final NetworkStorage storage = NetworkStorage.of(level, network);
        if (simulate) {
            return Math.min(amount, Math.max(0L, storage.capacity() - storage.used()));
        }
        return storage.insert(key, amount);
    }
}
