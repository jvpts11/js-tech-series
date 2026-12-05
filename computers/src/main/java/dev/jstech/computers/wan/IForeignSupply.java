/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;

/**
 * Another mod's network a block of J's Computers joins one of ours to, as an order draws on it when its own network
 * leaves it short (computers/docs/design/network.md): Create's logistics network through a Logistics Uplink, AE2's
 * through an ME Computational Interface, Refined Storage's through a Refined Computational Interface. It is drawn on
 * after the networks ours is federated with.
 */
public interface IForeignSupply {

    /** What it is called on the order's rows: the other network, and the block joining it. */
    String name();

    /** What it holds that an order may take, by key. */
    Map<StorageKey, Long> stock();

    /** What it can craft for an order; none for a network that makes nothing on request. */
    Set<StorageKey> makes();

    /**
     * Starts bringing {@code amount} of {@code key}, made there first when {@code made}, into {@code into}, the order's
     * own pool: on the main thread; null when it cannot start.
     */
    @Nullable Delivery bring(StorageKey key, long amount, boolean made, IDataSink into);

    /** One thing on its way from another mod's network. */
    interface Delivery {

        /** Carries it on a tick: on the main thread. */
        void tick();

        /** Whether it is over, all brought or failed. */
        boolean done();

        /** How much has come into the order's pool so far. */
        long brought();

        /** Why it failed; null while it has not. */
        @Nullable OperationFailure failure();

        /** Stops it; what was on its way stays where it is. */
        void cancel();
    }
}
