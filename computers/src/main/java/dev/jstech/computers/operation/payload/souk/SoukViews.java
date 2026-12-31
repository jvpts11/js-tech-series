/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.souk;

import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.souk.SoukDelivery;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.souk.SoukPath;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.souk.SoukTerminals;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;

/** What each page of OpenSouk shows, as the site answers a browser ({@link SoukPayload.View}). */
final class SoukViews {

    /** The items of the network a listing of items is chosen from, at most. */
    private static final int MOST_STOCK = 24;

    private SoukViews() {
    }

    /** The view of a site that is not up: its server is off, the service stopped, or nothing answers there. */
    static SoukPayload.View down(final SoukPayload.Ask ask) {
        return new SoukPayload.View(ask.host(), ask.urlHost(), ask.target(), "", "", SoukActions.NOTE_SITE_DOWN, "",
                SoukPayload.Site.NONE, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                SoukPayload.Held.NONE, List.of());
    }

    /** The view of the page {@code c} asked from, after what it did. */
    static SoukPayload.View view(final SoukPayloads.Asked c) {
        final MinecraftServer server = c.level.getServer();
        final SoukPath path = c.path();
        final SoukSite state = c.state;
        final String network = NetworkNames.of(server, c.site.network()).orElse(ShortId.of(c.site.network()
                .asString()));
        final SoukPayload.Site site = new SoukPayload.Site(c.site.hostname(), c.site.address(), network,
                c.ask.secure() ? SoukService.certificate(server, c.site, c.ask.urlHost()) : "", state.escrow(),
                state.feePermille(), state.feeAddress(), state.accounts().size(), state.openListings());
        final List<SoukPayload.Card> cards = new ArrayList<>();
        final List<SoukPayload.OrderRow> orders = new ArrayList<>();
        List<SoukPayload.WalletRow> wallets = List.of();
        List<SoukPayload.Deliver> deliver = List.of();
        List<SoukPayload.Stock> stock = List.of();
        List<SoukPayload.FileRow> files = List.of();
        final List<SoukPayload.MessageRow> messages = new ArrayList<>();
        SoukPayload.Held held = SoukPayload.Held.NONE;
        final boolean signed = !c.account.isEmpty();
        if (path.browses()) {
            state.browse(path.page().kind(), path.query()).forEach(listing -> cards.add(card(c, listing)));
        }
        switch (path.page()) {
            case LISTING, CHECKOUT -> {
                final SoukSite.Listing listing = state.listing(path.number());
                if (listing != null) {
                    cards.add(card(c, listing));
                    if (listing.kind() == SoukSite.Kind.ITEM) {
                        deliver = ways(c);
                    }
                }
                wallets = signed ? wallets(c) : List.of();
            }
            case ORDERS -> {
                if (signed) {
                    state.ordersOf(c.account).forEach(order -> orders.add(row(c, order)));
                }
            }
            case SELLING, PROFILE -> {
                if (signed) {
                    state.listingsOf(c.account).forEach(listing -> cards.add(card(c, listing)));
                    state.salesOf(c.account).forEach(order -> orders.add(row(c, order)));
                }
            }
            case WALLETS -> wallets = signed ? wallets(c) : List.of();
            case JOIN -> wallets = wallets(c);
            case SELL -> {
                stock = stock(c, path.query());
                files = documents(c);
            }
            case MESSAGES -> {
                if (signed) {
                    state.messagesOf(c.account).forEach(message -> messages.add(new SoukPayload.MessageRow(
                            message.from(), message.to(), message.listing(), message.text(), message.day())));
                }
            }
            case ADMIN -> {
                if (SoukSite.isAdmin(c.account)) {
                    state.disputes().forEach(order -> orders.add(row(c, order)));
                    final long[] items = state.itemsHeld();
                    final long[] trc = state.trcHeld();
                    held = new SoukPayload.Held(items[0], (int) items[1], trc[0], (int) trc[1],
                            state.newSellers(c.day()));
                } else if (c.note == SoukActions.NOTE_NONE) {
                    c.note = SoukActions.NOTE_ADMIN_ONLY;
                }
            }
            default -> {
            }
        }
        return new SoukPayload.View(c.ask.host(), c.ask.urlHost(), c.ask.target(), c.token, c.account, c.note,
                c.noteText, site, cards, orders, wallets, deliver, stock, messages, held, files);
    }

    /* The files of the computer's documents a listing may sell: those the site takes, of 64 KB at most. */
    private static List<SoukPayload.FileRow> documents(final SoukPayloads.Asked c) {
        final FileService files = c.files();
        final OsDef os = c.machine.installedOs();
        if (files == null || os == null) {
            return List.of();
        }
        final String folder = "C:/" + SystemLayout.documentsDirFor(os, OsRegistry.kernelOf(os));
        final String shown = FileService.shown(c.machine, folder);
        final List<SoukPayload.FileRow> out = new ArrayList<>();
        for (final String name : files.list(folder)) {
            final String path = folder + "/" + name;
            final long bytes = name.endsWith("/") ? -1L : files.sizeOf(path);
            if (bytes >= 0L && bytes <= SoukSite.FILE_MOST) {
                out.add(new SoukPayload.FileRow(path, name, (int) bytes, shown));
            }
        }
        return out;
    }

    /**
     * Where the items of a listing may go for the computer asking: its own network, through the federation when it
     * is another and lets the site's network send to it; and each terminal of the site's network.
     */
    static List<SoukPayload.Deliver> ways(final SoukPayloads.Asked c) {
        final List<SoukPayload.Deliver> out = new ArrayList<>();
        final NetworkUuid mine = c.machine.networkUuid();
        if (mine != null) {
            out.add(new SoukPayload.Deliver(false, NetworkNames.of(c.level.getServer(), mine)
                    .orElse(ShortId.of(mine.asString())), SoukDelivery.maySend(c.level, c.site.network(), mine)));
        }
        for (final String terminal : SoukTerminals.names(c.level, c.site.network())) {
            out.add(new SoukPayload.Deliver(true, terminal, true));
        }
        return out;
    }

    private static SoukPayload.Card card(final SoukPayloads.Asked c, final SoukSite.Listing listing) {
        final SoukSite.Account seller = c.state.account(listing.seller());
        final Optional<StorageKey> item = SoukItems.decode(listing.item(), c.level.registryAccess());
        return new SoukPayload.Card(listing.id(), listing.kind().id(), listing.title(), listing.text(),
                listing.price(), listing.seller(), seller == null ? 0 : seller.ratingTenths(),
                seller == null ? 0 : seller.sales(), seller == null ? 0L : seller.since(), listing.sold(),
                listing.copies(), listing.open(), listing.arriving() && !listing.closed(), item, listing.count(),
                listing.fileName(), listing.file().length(), listing.place());
    }

    private static SoukPayload.OrderRow row(final SoukPayloads.Asked c, final SoukSite.Order order) {
        final SoukSite.Listing listing = c.state.listing(order.listing());
        final long left = order.kind() == SoukSite.Kind.OTHER && order.state() == SoukSite.OrderState.PAID
                ? Math.max(0L, SoukSite.HOLD_TICKS - (c.now() - order.paidAt())) : 0L;
        String where = order.deliveredTo();
        if (where.isEmpty()) {
            where = SoukDelivery.networkOf(order.deliverTo()).map(network -> NetworkNames.of(c.level.getServer(),
                    network).orElse(ShortId.of(network.asString()))).orElse(SoukDelivery.terminalOf(order.deliverTo()));
        }
        final boolean onItsWay = listing != null && order.kind() == SoukSite.Kind.ITEM
                && order.state() == SoukSite.OrderState.PAID;
        return new SoukPayload.OrderRow(order.id(), order.kind().id(), order.title(), order.buyer(),
                order.seller(), order.price(), order.state().id(), where, left, order.reason(),
                order.released(), order.stars(), listing == null ? "" : listing.fileName(),
                onItsWay ? SoukDelivery.arrived(c.state, order) : 0, onItsWay ? listing.count() : 0,
                onItsWay && SoukDelivery.noRoom(c.level, c.state, order, listing));
    }

    /*
     * The account's wallets, each with its balance, what is on its way to it and its path when it is on this computer,
     * then this computer's wallets the account does not have, to add or to be paid into.
     */
    private static List<SoukPayload.WalletRow> wallets(final SoukPayloads.Asked c) {
        final TeracoinState chains = TeracoinState.of(c.level.getServer());
        final List<WalletFiles.Wallet> here = c.localWallets();
        final List<SoukPayload.WalletRow> out = new ArrayList<>();
        final SoukSite.Account account = c.account.isEmpty() ? null : c.state.account(c.account);
        if (account != null) {
            for (final SoukSite.WalletRef wallet : account.wallets()) {
                final Coin coin = Coin.of(wallet.address());
                final String path = here.stream().filter(one -> one.address().equals(wallet.address()))
                        .map(WalletFiles.Wallet::path).findFirst().orElse("");
                out.add(new SoukPayload.WalletRow(wallet.address(), wallet.label(), wallet.where(),
                        coin == null ? 0L : chains.chain(coin).balance(wallet.address()),
                        coin == null ? 0L : chains.chain(coin).pendingIn(wallet.address()), wallet.receives(), true,
                        path));
            }
        }
        for (final WalletFiles.Wallet wallet : here) {
            if (account != null && account.wallets().stream().anyMatch(one -> one.address().equals(wallet.address()))) {
                continue;
            }
            final SoukSite.WalletRef ref = c.walletRef(wallet);
            out.add(new SoukPayload.WalletRow(wallet.address(), ref.label(), ref.where(),
                    chains.chain().balance(wallet.address()), chains.chain().pendingIn(wallet.address()), false, false,
                    wallet.path()));
        }
        return out;
    }

    /* What the computer's network keeps, most first, of the items whose names hold {@code query}. */
    private static List<SoukPayload.Stock> stock(final SoukPayloads.Asked c, final String query) {
        final NetworkUuid mine = c.machine.networkUuid();
        if (mine == null) {
            return List.of();
        }
        final String sought = query.trim().toLowerCase(Locale.ROOT);
        final List<SoukPayload.Stock> out = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> held : NetworkStorage.of(c.level, mine).query().entrySet()) {
            if (held.getKey().isItem() && (sought.isEmpty()
                    || held.getKey().displayName().getString().toLowerCase(Locale.ROOT).contains(sought))) {
                out.add(new SoukPayload.Stock(held.getKey(), held.getValue()));
            }
        }
        out.sort(Comparator.comparingLong(SoukPayload.Stock::count).reversed());
        return out.size() > MOST_STOCK ? out.subList(0, MOST_STOCK) : out;
    }
}
