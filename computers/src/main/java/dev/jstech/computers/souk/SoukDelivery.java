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
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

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
     * Sends the items of {@code order} to the network it was bought for, what did not reach it before alone: none move
     * when it is the site's own, which has them at once. Elsewhere the order is delivered, and its seller owed, once
     * all of them are there ({@link SoukTransfers}). Whether they are there or on their way.
     */
    public static boolean toBuyer(final ServerLevel level, final SoukService.Site site, final SoukSite state,
                                  final SoukSite.Order order) {
        final Optional<NetworkUuid> buyer = networkOf(order.deliverTo());
        final SoukSite.Listing listing = state.listing(order.listing());
        if (buyer.isEmpty() || listing == null) {
            return false;
        }
        final int left = listing.count() - order.sent();
        if (left <= 0 || buyer.get().equals(site.network())) {
            state.delivered(order.id(), nameOf(level.getServer(), buyer.get()));
            return true;
        }
        if (SoukTransfers.going(state.id(), SoukTransfers.Way.TO_BUYER, order.id())) {
            return true;
        }
        final Optional<StorageKey> key = SoukItems.decode(listing.item(), level.registryAccess());
        final FederatedOperation sent = key.isEmpty() ? null
                : send(level, site.network(), buyer.get(), key.get(), left);
        if (sent == null) {
            return false;
        }
        SoukTransfers.watch(state.id(), SoukTransfers.Way.TO_BUYER, order.id(), site.network(), key.get(), sent);
        return true;
    }

    /**
     * Sends {@code count} of {@code key} from {@code from}, another network, into the site's for a listing: the send,
     * for {@link #bring} to follow, or none when they cannot leave.
     */
    public static Optional<FederatedOperation> toSite(final ServerLevel level, final SoukService.Site site,
                                                      final NetworkUuid from, final StorageKey key, final int count) {
        return Optional.ofNullable(send(level, from, site.network(), key, count));
    }

    /** The items of {@code listing} are what {@code sent} brings from {@code from}: it opens once all are there. */
    public static void bring(final SoukSite state, final SoukSite.Listing listing, final NetworkUuid from,
                             final StorageKey key, final FederatedOperation sent) {
        state.comingIn(listing.id());
        SoukTransfers.watch(state.id(), SoukTransfers.Way.TO_SITE, listing.id(), from, key, sent);
    }

    /**
     * Sends the items of a listing taken down back where they came from: those still on their way turn round, and the
     * others go home, asked again until they are there ({@link #home}).
     */
    public static void takenDown(final ServerLevel level, final SoukService.Site site, final SoukSite.Listing listing) {
        if (listing.arriving()) {
            SoukTransfers.callBack(site.id(), SoukTransfers.Way.TO_SITE, listing.id());
            return;
        }
        final SoukSite state = SoukState.of(level.getServer()).site(site.id());
        state.goesHome(listing.id(), listing.count());
        home(level, site, state, listing);
    }

    /**
     * Sends the items of {@code listing}, closed, that are still in the site's network home to the one it was put up
     * from. Asked again until all of them are there: a network that may not be sent to, or has no room, gets them once
     * it may or has.
     */
    public static void home(final ServerLevel level, final SoukService.Site site, final SoukSite state,
                            final SoukSite.Listing listing) {
        if (listing.goingHome() <= 0
                || SoukTransfers.going(state.id(), SoukTransfers.Way.LISTING_HOME, listing.id())) {
            return;
        }
        if (atHome(level, site, listing)) {
            state.wentHome(listing.id(), listing.goingHome());
            return;
        }
        sendHome(level, site, SoukTransfers.Way.LISTING_HOME, listing.id(), listing, listing.goingHome());
    }

    /** What the players of {@code network} call it, or its short id. */
    static String nameOf(final MinecraftServer server, final NetworkUuid network) {
        return NetworkNames.of(server, network).orElse(ShortId.of(network.asString()));
    }

    /**
     * Sends the items of {@code order}, refunded, back to the network its seller put them up from: those that never
     * reached the buyer alone, the ones on their way there called back first. Asked again until all of them are there,
     * for as long as the site may not send there or that network has no room for them.
     */
    public static void toSeller(final ServerLevel level, final SoukService.Site site, final SoukSite state,
                                final SoukSite.Order order) {
        if (SoukTransfers.going(state.id(), SoukTransfers.Way.TO_BUYER, order.id())) {
            SoukTransfers.callBack(state.id(), SoukTransfers.Way.TO_BUYER, order.id());
            return;
        }
        if (SoukTransfers.going(state.id(), SoukTransfers.Way.ORDER_HOME, order.id())) {
            return;
        }
        final SoukSite.Listing listing = state.listing(order.listing());
        final int left = listing == null ? 0 : listing.count() - order.sent();
        if (left <= 0 || atHome(level, site, listing)) {
            state.wentBack(order.id());
            return;
        }
        sendHome(level, site, SoukTransfers.Way.ORDER_HOME, order.id(), listing, left);
    }

    /** Whether the site's network may send items to {@code buyer}: the same network, or a federation that lets it. */
    public static boolean maySend(final ServerLevel level, final NetworkUuid from, final NetworkUuid to) {
        return from.equals(to) || pathFor(level, from, to).isPresent();
    }

    /** How many of {@code key} {@code network} keeps, beyond what is about to leave it for a listing or an order. */
    public static long kept(final ServerLevel level, final NetworkUuid network, final StorageKey key) {
        return Math.max(0L, NetworkStorage.of(level, network).count(key) - SoukTransfers.promised(network, key));
    }

    /**
     * Whether the site's network still has the items of {@code listing} in its storage, beyond what it owes the orders
     * paid before it: anybody on that network may take them out of it, listed or not, and an order paid for items that
     * are gone would hold its buyer's TRC with nothing to deliver.
     */
    public static boolean inStock(final ServerLevel level, final SoukService.Site site, final SoukSite state,
                                  final SoukSite.Listing listing) {
        final Optional<StorageKey> key = SoukItems.decode(listing.item(), level.registryAccess());
        // An order on its way has its items out of what the network keeps already, and is not owed them twice.
        return key.isPresent() && kept(level, site.network(), key.get()) - state.owedOf(listing.item(),
                order -> !SoukTransfers.going(state.id(), SoukTransfers.Way.TO_BUYER, order.id())) >= listing.count();
    }

    /** How many of the items of {@code order} are in its buyer's network by now, counted as they get there. */
    public static int arrived(final SoukSite state, final SoukSite.Order order) {
        return order.sent() + SoukTransfers.landed(state.id(), SoukTransfers.Way.TO_BUYER, order.id());
    }

    /**
     * Whether the network {@code order} goes to has room for none of its items now, so none leave the site until it
     * makes some. Those crossing already have theirs, and a network that is not loaded cannot say: neither is said to
     * be short of it.
     */
    public static boolean noRoom(final ServerLevel level, final SoukSite state, final SoukSite.Order order,
                                 final SoukSite.Listing listing) {
        if (SoukTransfers.going(state.id(), SoukTransfers.Way.TO_BUYER, order.id())) {
            return false;
        }
        final Optional<NetworkUuid> buyer = networkOf(order.deliverTo());
        final MainframeBlockEntity there = buyer.isEmpty() ? null : DataWires.mainframeOf(level, buyer.get());
        return there != null && SoukItems.decode(listing.item(), level.registryAccess())
                .filter(key -> FederatedOperation.roomFor(level, there, key) <= 0L).isPresent();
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

    /* Whether the items of a listing have no way home to make: put up from the site's own network, they are there. */
    private static boolean atHome(final ServerLevel level, final SoukService.Site site,
                                  final SoukSite.Listing listing) {
        final Optional<NetworkUuid> origin = NetworkUuid.parse(listing.origin());
        return origin.isEmpty() || origin.get().equals(site.network())
                || SoukItems.decode(listing.item(), level.registryAccess()).isEmpty();
    }

    /*
     * Sends {@code count} of the items of {@code listing} to the network it was put up from, when the site may, and
     * has them watched for {@code id}: what they are counted home by is what gets there, not their having left.
     */
    private static void sendHome(final ServerLevel level, final SoukService.Site site, final SoukTransfers.Way way,
                                 final int id, final SoukSite.Listing listing, final int count) {
        final Optional<NetworkUuid> origin = NetworkUuid.parse(listing.origin());
        final Optional<StorageKey> key = SoukItems.decode(listing.item(), level.registryAccess());
        final FederatedOperation sent = origin.isEmpty() || key.isEmpty() ? null
                : send(level, site.network(), origin.get(), key.get(), count);
        if (sent != null) {
            SoukTransfers.watch(site.id(), way, id, site.network(), key.get(), sent);
        }
    }

    /* Sends what {@code from} keeps of {@code key} to {@code to}, through the first federation that lets it. */
    @Nullable
    private static FederatedOperation send(final ServerLevel level, final NetworkUuid from, final NetworkUuid to,
                                           final StorageKey key, final long count) {
        final Optional<FederationPath> path = pathFor(level, from, to);
        final MainframeBlockEntity home = DataWires.mainframeOf(level, from);
        if (path.isEmpty() || home == null || kept(level, from, key) < count) {
            return null;
        }
        return home.submitFederated(FederatedOperation.sendStored(level, path.get(), key, count),
                OperationPriority.DEFAULT);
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
