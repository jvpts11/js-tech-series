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
        final RefusedOverflow refused = home.refusedOverflow();
        for (final FederationPath path : WanFederation.of(level).granting(network, WanRight.STORE,
                level.getGameTime())) {
            final NetworkUuid target = path.target();
            if (refused.waits(target, key, level.getGameTime())) {
                continue;
            }
            final MainframeBlockEntity far = DataWires.mainframeOf(level, target);
            if (far != null && FederatedOperation.roomFor(level, far, key) > 0L) {
                return home.submitFederated(FederatedOperation.store(level, path, key, amount, unplaced -> {
                    if (unplaced >= amount) {
                        refused.refused(target, key, level.getGameTime());
                    }
                    back.accept(unplaced);
                }), OperationPriority.DEFAULT);
            }
        }
        return null;
    }
}
