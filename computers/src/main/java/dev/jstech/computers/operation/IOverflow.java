/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.storage.StorageKey;
import java.util.function.LongConsumer;
import org.jetbrains.annotations.Nullable;

/**
 * Where a network keeps what it has no room for: on a network it is federated with that lets it
 * (computers/docs/design/network.md). A write that finds no room left here hands the rest on through this.
 */
@FunctionalInterface
public interface IOverflow {

    /**
     * Starts keeping {@code amount} of {@code key} elsewhere; {@code back} hears, once it is over, how much found no
     * room there either. Null when nowhere takes it, and then nothing was started.
     */
    @Nullable
    INetworkOperation keep(StorageKey key, long amount, LongConsumer back);
}
