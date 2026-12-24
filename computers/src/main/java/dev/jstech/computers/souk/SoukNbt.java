/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * How an OpenSouk site is written into a save and read back. What is on its way as it is written is counted where a
 * world read from that save would have it: the networks' own save keeps the items, by the network whose hands they are
 * in, so an order half across is neither sent whole again nor paid for twice.
 */
public final class SoukNbt {

    /* Where an order in dispute stood before it, not in what an earlier version saved. */
    private static final String BEFORE = "Before";
    /* How much of a listing on its way was there, and how much of a closed one is still to go home; as above. */
    private static final String ARRIVED = "Arrived";
    private static final String GOING_HOME = "GoingHome";

    private SoukNbt() {
    }

    public static CompoundTag save(final SoukSite site) {
        final SoukSite.Saved saved = site.saved();
        final CompoundTag tag = new CompoundTag();
        tag.putString("Id", saved.id());
        tag.putInt("Fee", saved.feePermille());
        tag.putString("FeeAddress", saved.feeAddress());
        tag.putString("Escrow", saved.escrow());
        tag.putString("EscrowKey", saved.escrowKey());
        tag.putInt("NextListing", saved.nextListing());
        tag.putInt("NextOrder", saved.nextOrder());
        final ListTag accounts = new ListTag();
        for (final SoukSite.Account one : saved.accounts()) {
            final CompoundTag a = new CompoundTag();
            a.putString("Name", one.name());
            a.putString("Password", one.passwordHash());
            a.putString("Payout", one.payout());
            a.putLong("Since", one.since());
            a.putInt("Sales", one.sales());
            a.putInt("Stars", one.starsTotal());
            a.putInt("Ratings", one.ratings());
            final ListTag wallets = new ListTag();
            for (final SoukSite.WalletRef wallet : one.wallets()) {
                final CompoundTag w = new CompoundTag();
                w.putString("Address", wallet.address());
                w.putString("Label", wallet.label());
                w.putString("Where", wallet.where());
                w.putBoolean("Receives", wallet.receives());
                wallets.add(w);
            }
            a.put("Wallets", wallets);
            accounts.add(a);
        }
        tag.put("Accounts", accounts);
        final ListTag listings = new ListTag();
        for (final SoukSite.Listing one : saved.listings()) {
            final CompoundTag l = new CompoundTag();
            l.putInt("Id", one.id());
            l.putString("Kind", one.kind().serializedName());
            l.putString("Seller", one.seller());
            l.putString("Title", one.title());
            l.putString("Text", one.text());
            l.putLong("Price", one.price());
            l.putString("Item", one.item());
            l.putInt("Count", one.count());
            l.putString("FileName", one.fileName());
            l.putString("File", one.file());
            l.putInt("Copies", one.copies());
            l.putLong("Day", one.day());
            l.putString("Place", one.place());
            l.putString("Origin", one.origin());
            l.putInt("Sold", one.sold());
            l.putBoolean("Closed", one.closed());
            if (one.arriving()) {
                l.putBoolean("Arriving", true);
                l.putInt(ARRIVED, SoukTransfers.landed(saved.id(), SoukTransfers.Way.TO_SITE, one.id()));
            }
            final int goingHome = one.goingHome()
                    - SoukTransfers.landed(saved.id(), SoukTransfers.Way.LISTING_HOME, one.id());
            if (goingHome > 0) {
                l.putInt(GOING_HOME, goingHome);
            }
            listings.add(l);
        }
        tag.put("Listings", listings);
        final ListTag orders = new ListTag();
        for (final SoukSite.Order one : saved.orders()) {
            final CompoundTag o = new CompoundTag();
            o.putInt("Id", one.id());
            o.putInt("Listing", one.listing());
            o.putString("Kind", one.kind().serializedName());
            o.putString("Title", one.title());
            o.putString("Buyer", one.buyer());
            o.putString("Seller", one.seller());
            o.putLong("Price", one.price());
            o.putLong("Fee", one.fee());
            o.putString("DeliverTo", one.deliverTo());
            o.putString("PaidFrom", one.paidFrom());
            o.putLong("PaidAt", one.paidAt());
            o.putLong("Day", one.day());
            o.putString("State", one.state().serializedName());
            o.putString("DeliveredTo", one.deliveredTo());
            o.putString("Reason", one.reason());
            o.putBoolean("Released", one.released());
            o.putInt("Stars", one.stars());
            final int sent = one.sent() + SoukTransfers.landed(saved.id(), SoukTransfers.Way.TO_BUYER, one.id())
                    + SoukTransfers.landed(saved.id(), SoukTransfers.Way.ORDER_HOME, one.id());
            if (sent > 0) {
                o.putInt("Sent", sent);
            }
            if (one.state() == SoukSite.OrderState.DISPUTED) {
                o.putString(BEFORE, one.before().serializedName());
            }
            if (one.goesBack()) {
                o.putBoolean("GoesBack", true);
            }
            orders.add(o);
        }
        tag.put("Orders", orders);
        final ListTag messages = new ListTag();
        for (final SoukSite.Message one : saved.messages()) {
            final CompoundTag m = new CompoundTag();
            m.putString("From", one.from());
            m.putString("To", one.to());
            m.putInt("Listing", one.listing());
            m.putString("Text", one.text());
            m.putLong("Day", one.day());
            messages.add(m);
        }
        tag.put("Messages", messages);
        final ListTag owed = new ListTag();
        for (final SoukSite.Payout one : saved.owed()) {
            final CompoundTag p = new CompoundTag();
            p.putString("Address", one.address());
            p.putLong("Amount", one.amount());
            p.putInt("Order", one.order());
            p.putString("Kind", one.kind().serializedName());
            owed.add(p);
        }
        tag.put("Owed", owed);
        return tag;
    }

    public static SoukSite load(final CompoundTag tag) {
        final List<SoukSite.Account> accounts = new ArrayList<>();
        for (final Tag element : tag.getList("Accounts", Tag.TAG_COMPOUND)) {
            final CompoundTag a = (CompoundTag) element;
            final List<SoukSite.WalletRef> wallets = new ArrayList<>();
            for (final Tag w : a.getList("Wallets", Tag.TAG_COMPOUND)) {
                final CompoundTag wallet = (CompoundTag) w;
                wallets.add(new SoukSite.WalletRef(wallet.getString("Address"), wallet.getString("Label"),
                        wallet.getString("Where"), wallet.getBoolean("Receives")));
            }
            accounts.add(SoukSite.Account.restore(a.getString("Name"), a.getString("Password"), a.getString("Payout"),
                    a.getLong("Since"), wallets, a.getInt("Sales"), a.getInt("Stars"), a.getInt("Ratings")));
        }
        final List<SoukSite.Listing> listings = new ArrayList<>();
        for (final Tag element : tag.getList("Listings", Tag.TAG_COMPOUND)) {
            final CompoundTag l = (CompoundTag) element;
            listings.add(SoukSite.Listing.restore(l.getInt("Id"), SoukSite.Kind.named(l.getString("Kind")),
                    l.getString("Seller"), l.getString("Title"), l.getString("Text"), l.getLong("Price"),
                    l.getString("Item"), l.getInt("Count"), l.getString("FileName"), l.getString("File"),
                    l.getInt("Copies"), l.getLong("Day"), l.getString("Place"), l.getString("Origin"),
                    l.getInt("Sold"), l.getBoolean("Closed")).coming(l.getBoolean("Arriving"))
                    .with(l.getInt(ARRIVED), l.getInt(GOING_HOME)));
        }
        final List<SoukSite.Order> orders = new ArrayList<>();
        for (final Tag element : tag.getList("Orders", Tag.TAG_COMPOUND)) {
            final CompoundTag o = (CompoundTag) element;
            orders.add(SoukSite.Order.restore(o.getInt("Id"), o.getInt("Listing"),
                    SoukSite.Kind.named(o.getString("Kind")), o.getString("Title"), o.getString("Buyer"),
                    o.getString("Seller"), o.getLong("Price"), o.getLong("Fee"), o.getString("DeliverTo"),
                    o.getString("PaidFrom"), o.getLong("PaidAt"), o.getLong("Day"),
                    SoukSite.OrderState.named(o.getString("State")), o.getString("DeliveredTo"),
                    o.getString("Reason"), o.getBoolean("Released"), o.getInt("Stars")).alreadySent(o.getInt("Sent"))
                    .settledFrom(before(o), o.getBoolean("GoesBack")));
        }
        final List<SoukSite.Message> messages = new ArrayList<>();
        for (final Tag element : tag.getList("Messages", Tag.TAG_COMPOUND)) {
            final CompoundTag m = (CompoundTag) element;
            messages.add(new SoukSite.Message(m.getString("From"), m.getString("To"), m.getInt("Listing"),
                    m.getString("Text"), m.getLong("Day")));
        }
        final List<SoukSite.Payout> owed = new ArrayList<>();
        for (final Tag element : tag.getList("Owed", Tag.TAG_COMPOUND)) {
            final CompoundTag p = (CompoundTag) element;
            owed.add(new SoukSite.Payout(p.getString("Address"), p.getLong("Amount"), p.getInt("Order"),
                    SoukSite.PayoutKind.named(p.getString("Kind"))));
        }
        return SoukSite.restore(new SoukSite.Saved(tag.getString("Id"), tag.contains("Fee") ? tag.getInt("Fee")
                : SoukSite.DEFAULT_FEE, tag.getString("FeeAddress"), tag.getString("Escrow"),
                tag.getString("EscrowKey"), tag.getInt("NextListing"), tag.getInt("NextOrder"), accounts, listings,
                orders, messages, owed));
    }

    /*
     * Where the saved order {@code o} stood before its dispute: as it says, or, saved by a version that did not say,
     * at the terminal its items wait at when it names one.
     */
    private static SoukSite.OrderState before(final CompoundTag o) {
        if (o.contains(BEFORE)) {
            return SoukSite.OrderState.named(o.getString(BEFORE));
        }
        return o.getString("DeliveredTo").isEmpty() ? SoukSite.OrderState.PAID : SoukSite.OrderState.AT_TERMINAL;
    }
}
