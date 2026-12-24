/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;

/**
 * The items on their way between networks for OpenSouk, watched until they are there: a listing opens only once all
 * of its items are in the site's network, and an order is delivered, its seller owed, only once all of them are in the
 * buyer's. What did not go is not counted as gone: a listing that lost its items on the way closes, whatever did come
 * sent home, and an order goes on being sent, the rest of it alone. What goes home to a seller, from a listing taken
 * down or an order refunded, is watched the same way, and what found no room there is sent again.
 *
 * <p>Nothing here is saved, as the Operations are not: a save counts what the network each transfer goes to has in its
 * hands by then ({@link #landed}), and the rest went home as the world closed, so a world opened again finds a listing
 * still on its way with nobody carrying its items, and an order whose rest is simply sent again.
 */
final class SoukTransfers {

    private static final Map<Key, Going> GOING = new HashMap<>();

    private SoukTransfers() {
    }

    /** Whether the items of {@code id}, an order or a listing of the site {@code site}, go {@code way} now. */
    static boolean going(final String site, final Way way, final int id) {
        return GOING.containsKey(new Key(site, way, id));
    }

    /** Whether anything is on its way: a save then writes how much of it is there, which nothing else says changed. */
    static boolean any() {
        return !GOING.isEmpty();
    }

    /** Watches {@code operation}, which takes the items of {@code id}, of {@code key}, out of {@code from}. */
    static void watch(final String site, final Way way, final int id, final NetworkUuid from, final StorageKey key,
                      final FederatedOperation operation) {
        GOING.put(new Key(site, way, id), new Going(from, key, operation));
    }

    /** Calls the items of {@code id} back: its listing was taken down, or its buyer refunded. */
    static void callBack(final String site, final Way way, final int id) {
        final Going going = GOING.get(new Key(site, way, id));
        if (going != null) {
            going.operation().cancel();
        }
    }

    /**
     * How many of the items of {@code id} going {@code way} are in the hands of the network they go to and not counted
     * yet: were the world read again from a save written now, they would be there.
     */
    static int landed(final String site, final Way way, final int id) {
        final Going going = GOING.get(new Key(site, way, id));
        return going == null ? 0 : (int) Math.min(Integer.MAX_VALUE, going.operation().landed());
    }

    /**
     * How many of {@code key} the network {@code from} still keeps that a send already asked for: it takes them out
     * of storage only as it starts, and nothing else may promise them meanwhile.
     */
    static long promised(final NetworkUuid from, final StorageKey key) {
        long total = 0L;
        for (final Going going : GOING.values()) {
            if (going.from().equals(from) && going.key().equals(key)) {
                total += going.operation().notTaken();
            }
        }
        return total;
    }

    /** Settles every transfer of {@code state}'s site that is over, and the listings nothing brings in any more. */
    static void settle(final MinecraftServer server, final SoukSite state) {
        final List<Key> over = new ArrayList<>();
        GOING.forEach((key, going) -> {
            // Over, not done: one still holding what found no room at home moves nothing more for the order it was of.
            if (key.site().equals(state.id()) && going.operation().isOver()) {
                over.add(key);
            }
        });
        for (final Key key : over) {
            final long moved = GOING.remove(key).operation().moved();
            switch (key.way()) {
                case TO_BUYER -> orderOver(server, state, key.id(), moved);
                case TO_SITE -> listingOver(state, key.id(), moved);
                case ORDER_HOME -> {
                    if (state.sent(key.id(), moved) <= 0) {
                        state.wentBack(key.id());
                    }
                }
                case LISTING_HOME -> state.wentHome(key.id(), moved);
            }
        }
        for (final SoukSite.Listing listing : state.arriving()) {
            if (!going(state.id(), Way.TO_SITE, listing.id())) {
                listingOver(state, listing.id(), listing.arrived());
            }
        }
    }

    /** Forgets every transfer, as the world closes. */
    static void clear() {
        GOING.clear();
    }

    private static void orderOver(final MinecraftServer server, final SoukSite state, final int id,
                                  final long moved) {
        final SoukSite.Order order = state.order(id);
        if (order != null && state.sent(id, moved) <= 0) {
            state.delivered(id, SoukDelivery.networkOf(order.deliverTo())
                    .map(network -> SoukDelivery.nameOf(server, network)).orElse(order.deliverTo()));
        }
    }

    private static void listingOver(final SoukSite state, final int id, final long moved) {
        final SoukSite.Listing listing = state.listing(id);
        if (listing != null && !state.cameIn(id, moved >= listing.count())) {
            // Taken down, or short of items, by the time these came: they go home again, asked for until they are.
            state.goesHome(id, moved);
        }
    }

    /** Which way the items of an order or of a listing go. */
    enum Way {
        /** An order's, to the network of its buyer. */
        TO_BUYER,
        /** A listing's, into the site's network. */
        TO_SITE,
        /** A refunded order's, home to its seller. */
        ORDER_HOME,
        /** Those of a listing that closed, home to its seller. */
        LISTING_HOME
    }

    /* Whose items a transfer carries, an order's or a listing's of a site, and which way. */
    private record Key(String site, Way way, int id) {
    }

    /* What is on its way: the network it left, what it is, and the Operation carrying it. */
    private record Going(NetworkUuid from, StorageKey key, FederatedOperation operation) {
    }
}
