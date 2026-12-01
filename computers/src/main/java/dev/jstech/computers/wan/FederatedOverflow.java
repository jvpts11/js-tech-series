/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.IOverflow;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.function.LongConsumer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Where a network keeps what it has no room for (computers/docs/design/network.md): only once nothing of its own has
 * room, on the first network it is federated with, in the order of its ports, that lets it keep its overflow there and
 * has room for it. What that network has no room for either comes back.
 */
public final class FederatedOverflow {

    private FederatedOverflow() {
    }

    /** The overflow of the network {@code home}'s Mainframe runs. */
    public static IOverflow of(final MainframeBlockEntity home) {
        return (key, amount, back) -> keep(home, key, amount, back);
    }

    @Nullable
    private static INetworkOperation keep(final MainframeBlockEntity home, final StorageKey key, final long amount,
                                          final LongConsumer back) {
        final NetworkUuid network = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || network == null) {
            return null;
        }
        for (final FederationPath path : WanFederation.of(level).granting(network, WanRight.STORE,
                level.getGameTime())) {
            final MainframeBlockEntity far = DataWires.mainframeOf(level, path.target());
            if (far != null && hasRoom(level, far, key)) {
                return home.submitFederated(FederatedOperation.store(level, path, key, amount, back),
                        OperationPriority.DEFAULT);
            }
        }
        return null;
    }

    /* Whether the network {@code far} runs has room for one of {@code key}. */
    private static boolean hasRoom(final ServerLevel level, final MainframeBlockEntity far, final StorageKey key) {
        final long one = key.weight(1L);
        for (final ItemLocation room : far.networkIndex().freeSpace(level, far.networkUuid())) {
            if (room.quantity() >= one) {
                return true;
            }
        }
        return false;
    }
}
