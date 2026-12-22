/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.shop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * A network's shop (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"), as Shop Manager keeps it: its
 * name, the wallet its sales are paid into, the wallet it pays from when it buys, what its terminals sell and buy and
 * at what prices in TRC, on every terminal or on some by name, and the log of what they sold and bought. The items
 * themselves stay in the network's storage until a terminal hands them out. Pure.
 */
public final class ShopBook {

    private final String network;
    private final List<Offer> sells = new ArrayList<>();
    private final List<Offer> buys = new ArrayList<>();
    private final List<Sale> log = new ArrayList<>();
    private String name = "";
    private String payout = "";
    private String payoutLabel = "";
    private String buyAddress = "";
    private String buyKey = "";
    private String buyLabel = "";
    private long version;

    /** The most offers of each kind, and the sales kept, the oldest forgotten first. */
    public static final int MOST_OFFERS = 64;
    public static final int LOG_KEPT = 256;
    /** A listing with fewer in storage than this shows amber in Shop Manager. */
    public static final long LOW_STOCK = 16L;
    public static final int NAME_MOST = 32;

    public ShopBook(final String network) {
        this.network = network;
    }

    public String network() {
        return network;
    }

    /** A number that grows with every change, so whoever keeps the book knows when it has something to save. */
    public long version() {
        return version;
    }

    public String name() {
        return name;
    }

    public void setName(final String named) {
        name = clip(named.trim(), NAME_MOST);
        version++;
    }

    /** The address sales are paid into, and the name of its wallet. */
    public String payout() {
        return payout;
    }

    public String payoutLabel() {
        return payoutLabel;
    }

    public void setPayout(final String address, final String label) {
        payout = address.trim();
        payoutLabel = clip(label.trim(), NAME_MOST);
        version++;
    }

    /** The wallet the shop pays from when it buys: its address, its key and its name; empty while it buys nothing. */
    public String buyAddress() {
        return buyAddress;
    }

    public String buyKey() {
        return buyKey;
    }

    public String buyLabel() {
        return buyLabel;
    }

    public void setBuyWallet(final String address, final String key, final String label) {
        buyAddress = address.trim();
        buyKey = key.trim();
        buyLabel = clip(label.trim(), NAME_MOST);
        version++;
    }

    /** What the terminals sell, in the order it was listed. */
    public List<Offer> sells() {
        return List.copyOf(sells);
    }

    /** What the terminals buy. */
    public List<Offer> buys() {
        return List.copyOf(buys);
    }

    /**
     * Lists {@code item} to be sold at {@code price} (or bought, when {@code buying}) on the terminals named, every one
     * for none; a price for an item already listed is changed. Whether it was taken.
     */
    public boolean offer(final boolean buying, final String item, final long price, final Set<String> terminals) {
        final List<Offer> offers = buying ? buys : sells;
        if (item.isBlank() || price <= 0L) {
            return false;
        }
        final int at = indexOf(offers, item);
        final Offer made = new Offer(item, price, Set.copyOf(terminals), at < 0 ? 0L : offers.get(at).count());
        if (at >= 0) {
            offers.set(at, made);
        } else if (offers.size() < MOST_OFFERS) {
            offers.add(made);
        } else {
            return false;
        }
        version++;
        return true;
    }

    /** Takes {@code item} off what the terminals sell, or buy. Whether it was listed. */
    public boolean remove(final boolean buying, final String item) {
        final List<Offer> offers = buying ? buys : sells;
        final int at = indexOf(offers, item);
        if (at < 0) {
            return false;
        }
        offers.remove(at);
        version++;
        return true;
    }

    /** What the terminal {@code terminal} sells, or buys: the offers for every terminal and those naming it. */
    public List<Offer> on(final String terminal, final boolean buying) {
        final List<Offer> out = new ArrayList<>();
        for (final Offer offer : buying ? buys : sells) {
            if (offer.on(terminal)) {
                out.add(offer);
            }
        }
        return out;
    }

    /** The offer of {@code item}, or null. */
    @Nullable
    public Offer offerOf(final boolean buying, final String item) {
        final List<Offer> offers = buying ? buys : sells;
        final int at = indexOf(offers, item);
        return at < 0 ? null : offers.get(at);
    }

    /** A terminal sold, or bought, {@code count} of {@code item} as {@code sale} says: counted on its offer, logged. */
    public void record(final Sale sale, final String item, final int count) {
        count(sale.bought(), item, count);
        log(sale);
    }

    /** A terminal sold, or bought when {@code bought}, {@code count} more of {@code item}. */
    public void count(final boolean bought, final String item, final int count) {
        final List<Offer> offers = bought ? buys : sells;
        final int at = indexOf(offers, item);
        if (at >= 0) {
            final Offer was = offers.get(at);
            offers.set(at, new Offer(was.item(), was.price(), was.terminals(), was.count() + count));
            version++;
        }
    }

    /** Writes {@code sale} in the log, a basket's or a sale's whole line. */
    public void log(final Sale sale) {
        log.add(sale);
        while (log.size() > LOG_KEPT) {
            log.remove(0);
        }
        version++;
    }

    /** The log, newest first. */
    public List<Sale> log() {
        final List<Sale> out = new ArrayList<>(log);
        Collections.reverse(out);
        return out;
    }

    /** What the terminals took in on {@code day}: TRC sold for, TRC bought for, and the items sold. */
    public Day day(final long day, @Nullable final String terminal) {
        long sold = 0L;
        long bought = 0L;
        long items = 0L;
        for (final Sale sale : log) {
            if (sale.day() != day || terminal != null && !sale.terminal().equalsIgnoreCase(terminal)) {
                continue;
            }
            if (sale.bought()) {
                bought += sale.amount();
            } else {
                sold += sale.amount();
                items += sale.items();
            }
        }
        return new Day(sold, bought, items);
    }

    /** The book as it is saved. */
    public Saved saved() {
        return new Saved(network, name, payout, payoutLabel, buyAddress, buyKey, buyLabel, List.copyOf(sells),
                List.copyOf(buys), List.copyOf(log));
    }

    /** The book as it was saved. */
    public static ShopBook restore(final Saved saved) {
        final ShopBook out = new ShopBook(saved.network());
        out.name = saved.name();
        out.payout = saved.payout();
        out.payoutLabel = saved.payoutLabel();
        out.buyAddress = saved.buyAddress();
        out.buyKey = saved.buyKey();
        out.buyLabel = saved.buyLabel();
        out.sells.addAll(saved.sells());
        out.buys.addAll(saved.buys());
        out.log.addAll(saved.log());
        return out;
    }

    private static int indexOf(final List<Offer> offers, final String item) {
        for (int i = 0; i < offers.size(); i++) {
            if (offers.get(i).item().equals(item)) {
                return i;
            }
        }
        return -1;
    }

    private static String clip(final String text, final int most) {
        return text.length() > most ? text.substring(0, most) : text;
    }

    /**
     * An item a terminal sells or buys: the item's saved form, its price in units of TRC, the terminals it is on
     * (every one when none is named), and how many were sold or bought.
     */
    public record Offer(String item, long price, Set<String> terminals, long count) {

        /** Whether the terminal named {@code terminal} offers it. */
        public boolean on(final String terminal) {
            if (terminals.isEmpty()) {
                return true;
            }
            for (final String named : terminals) {
                if (named.toLowerCase(Locale.ROOT).equals(terminal.toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * What a terminal sold or bought: the day and the tick of the day, the terminal, whether the shop bought, what in
     * words, how many items, the TRC, and the address that paid or was paid.
     */
    public record Sale(long day, long time, String terminal, boolean bought, String what, int items, long amount,
                       String address) {
    }

    /** A day's takings: TRC sold for, TRC bought for, and items sold. */
    public record Day(long sold, long bought, long items) {
    }

    /** A book as it is saved. */
    public record Saved(String network, String name, String payout, String payoutLabel, String buyAddress,
                        String buyKey, String buyLabel, List<Offer> sells, List<Offer> buys, List<Sale> log) {
    }
}
