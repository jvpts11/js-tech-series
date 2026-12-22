/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * How the items of OpenSouk's listings move (computers/docs/design/teracoin.md, "OpenSouk"): into the site network's
 * storage when listed from another network, out to the buyer's network when sold, each by a federation's send of
 * what a network keeps, where the network they go to lets the other send; collected at a Crypto Shop Terminal of the
 * site's network otherwise. Items listed on the site's own network stay where they are.
 */
public final class SoukDelivery {

    /** How an order's way to its buyer is written: a network's id, or a terminal's name. */
    public static final String TO_NETWORK = "network:";
    public static final String TO_TERMINAL = "terminal:";

    private SoukDelivery() {
    }

    /**
     * Sends the items of {@code order} to the network it was bought for: none move when it is the site's own. Whether
     * they left, the order delivered then.
     */
    public static boolean toBuyer(final ServerLevel level, final SoukService.Site site, final SoukSite state,
                                  final SoukSite.Order order) {
        final Optional<NetworkUuid> buyer = networkOf(order.deliverTo());
        final SoukSite.Listing listing = state.listing(order.listing());
        if (buyer.isEmpty() || listing == null) {
            return false;
        }
        final String name = NetworkNames.of(level.getServer(), buyer.get()).orElse(ShortId.of(buyer.get().asString()));
        if (buyer.get().equals(site.network())) {
            state.delivered(order.id(), name);
            return true;
        }
        final Optional<StorageKey> key = SoukItems.decode(listing.item(), level.registryAccess());
        if (key.isEmpty() || !send(level, site.network(), buyer.get(), key.get(), listing.count())) {
            return false;
        }
        state.delivered(order.id(), name);
        return true;
    }

    /**
     * Sends {@code count} of {@code key} from {@code from} into the site's network for a listing: nothing moves from
     * the site's own network. Whether they left.
     */
    public static boolean toSite(final ServerLevel level, final SoukService.Site site, final NetworkUuid from,
                                 final StorageKey key, final int count) {
        return from.equals(site.network()) || send(level, from, site.network(), key, count);
    }

    /** Sends the items of a listing taken down back to the network it was put up from, when the site may. */
    public static boolean back(final ServerLevel level, final SoukService.Site site, final SoukSite.Listing listing) {
        final Optional<NetworkUuid> origin = NetworkUuid.parse(listing.origin());
        final Optional<StorageKey> key = SoukItems.decode(listing.item(), level.registryAccess());
        if (origin.isEmpty() || key.isEmpty()) {
            return false;
        }
        return origin.get().equals(site.network()) || send(level, site.network(), origin.get(), key.get(),
                listing.count());
    }

    /** Whether the site's network may send items to {@code buyer}: the same network, or a federation that lets it. */
    public static boolean maySend(final ServerLevel level, final NetworkUuid from, final NetworkUuid to) {
        return from.equals(to) || pathFor(level, from, to).isPresent();
    }

    /** How many of {@code key} {@code network} keeps. */
    public static long kept(final ServerLevel level, final NetworkUuid network, final StorageKey key) {
        return NetworkStorage.of(level, network).count(key);
    }

    /** The network an order's way names, when it names one. */
    public static Optional<NetworkUuid> networkOf(final String deliverTo) {
        return deliverTo.startsWith(TO_NETWORK) ? NetworkUuid.parse(deliverTo.substring(TO_NETWORK.length()))
                : Optional.empty();
    }

    /** The terminal an order's way names, or empty. */
    public static String terminalOf(final String deliverTo) {
        return deliverTo.startsWith(TO_TERMINAL) ? deliverTo.substring(TO_TERMINAL.length()) : "";
    }

    /* Sends what {@code from} keeps of {@code key} to {@code to}, through the first federation that lets it. */
    private static boolean send(final ServerLevel level, final NetworkUuid from, final NetworkUuid to,
                                final StorageKey key, final long count) {
        final Optional<FederationPath> path = pathFor(level, from, to);
        final MainframeBlockEntity home = DataWires.mainframeOf(level, from);
        if (path.isEmpty() || home == null || kept(level, from, key) < count) {
            return false;
        }
        return home.submitFederated(FederatedOperation.sendStored(level, path.get(), key, count),
                OperationPriority.DEFAULT) != null;
    }

    private static Optional<FederationPath> pathFor(final ServerLevel level, final NetworkUuid from,
                                                    final NetworkUuid to) {
        final List<FederationPath> ways = WanFederation.of(level).reachable(from, level.getGameTime());
        for (final FederationPath path : ways) {
            if (path.target().equals(to) && path.allows(WanRight.SEND)) {
                return Optional.of(path);
            }
        }
        return Optional.empty();
    }
}
