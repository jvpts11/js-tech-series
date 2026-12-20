/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.ClusterManagerStatePayload.WireCluster;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The Cluster Manager's views of one cluster (its nodes, map and queue; a section's servers, inventory and
 * diagnostics), which the Inventory shows on its right when a supercomputer, a datacenter section or an AI cluster is
 * chosen among its groups.
 */
interface IClusterViews {

    /** Every cluster the manager reaches, of every kind. */
    List<WireCluster> clusters();

    /** The cluster whose views show, or null when a group of servers does. */
    @Nullable
    WireCluster shown();

    /** Shows {@code cluster}'s views, or none. */
    void show(@Nullable WireCluster cluster);
}
