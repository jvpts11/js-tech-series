/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.id.StableNames;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * One OpenSouk site (computers/docs/design/teracoin.md, "OpenSouk"): a marketplace on a server, its accounts, its
 * listings, its orders and the messages between buyers and sellers. One account buys and sells; a listing is items,
 * held in the site's network until sold, a file, each sale a copy, or anything else in words, whose TRC the site holds
 * until the buyer confirms or three game days pass. Every sale pays the site's owner its fee, from 0 to 100%; a
 * dispute is decided by the site's admin. The TRC themselves move on the chain, from the site's escrow address: this
 * says who is owed what. Pure.
 */
public final class SoukSite {

    private final String id;
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private final List<Listing> listings = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private final List<Message> messages = new ArrayList<>();
    private final List<Payout> owed = new ArrayList<>();
    private int feePermille = DEFAULT_FEE;
    private String feeAddress = "";
    private String escrow = "";
    private String escrowKey = "";
    private int nextListing = 1;
    private int nextOrder = 1;
    private long version;

    /** The fee a new site takes, in thousandths: 2%. */
    public static final int DEFAULT_FEE = 20;
    /** The most a fee may be: all of a sale. */
    public static final int MOST_FEE = 1000;
    /** How long the TRC of a listing of anything else wait for the buyer: three game days. */
    public static final long HOLD_TICKS = 3L * 24_000L;
    /** The letters of a name, a title at most. */
    public static final int NAME_MOST = 24;
    public static final int TITLE_MOST = 64;
    public static final int TEXT_MOST = 256;
    /** The most of a file a listing keeps, in letters: 64 KB. */
    public static final int FILE_MOST = 65_536;
    /** The name of the site's admin, whose account is made from the site's own network and decides its disputes. */
    public static final String ADMIN = "admin";
    /** The days a seller counts as new. */
    public static final long NEW_DAYS = 7L;
    /* The messages kept, the oldest forgotten first. */
    private static final int MESSAGES_KEPT = 512;

    public SoukSite(final String id) {
        this.id = id;
    }

    /** The site, by its server's node. */
    public String id() {
        return id;
    }

    /** A number that grows with every change, so whoever keeps the site knows when it has something to save. */
    public long version() {
        return version;
    }

    public int feePermille() {
        return feePermille;
    }

    /** Sets the owner's fee, from 0 to 100%, and the address it goes to. */
    public void setFee(final int permille, final String address) {
        feePermille = Math.max(0, Math.min(MOST_FEE, permille));
        feeAddress = address.trim();
        version++;
    }

    /** The address the site's fee goes to; with none, the site takes no fee. */
    public String feeAddress() {
        return feeAddress;
    }

    /** The address the site holds what buyers paid at, until it pays the seller. */
    public String escrow() {
        return escrow;
    }

    /** The key that spends from the escrow address; the site's alone. */
    public String escrowKey() {
        return escrowKey;
    }

    /** Gives the site its escrow address, once. */
    public void useEscrow(final String address, final String key) {
        if (escrow.isEmpty()) {
            escrow = address;
            escrowKey = key;
            version++;
        }
    }

    /**
     * Makes the account {@code name} with its password's hash and the wallet its sales are paid to; the admin's only
     * when {@code ownNetwork}, from the site's own network. How it went.
     */
    public JoinResult join(final String name, final String passwordHash, final WalletRef payout, final long day,
                           final boolean ownNetwork) {
        final String clean = name.trim();
        if (clean.isEmpty() || clean.length() > NAME_MOST || clean.contains(" ")) {
            return JoinResult.BAD_NAME;
        }
        if (accounts.containsKey(key(clean))) {
            return JoinResult.TAKEN;
        }
        if (ADMIN.equalsIgnoreCase(clean) && !ownNetwork) {
            return JoinResult.ADMIN_ELSEWHERE;
        }
        if (payout.address().isBlank()) {
            return JoinResult.NO_PAYOUT;
        }
        final Account made = new Account(clean, passwordHash, payout.address(), day);
        made.wallets.add(new WalletRef(payout.address(), payout.label(), payout.where(), true));
        accounts.put(key(clean), made);
        if (ADMIN.equalsIgnoreCase(clean)) {
            // The owner's fee goes to the admin's wallet.
            feeAddress = payout.address();
        }
        version++;
        return JoinResult.MADE;
    }

    /** Makes the account {@code name}, paid into the address {@code payout}, from another network. */
    public JoinResult join(final String name, final String passwordHash, final String payout, final long day) {
        return join(name, passwordHash, new WalletRef(payout, "", "", true), day, false);
    }

    /** Whether {@code name} signs in with {@code passwordHash}. */
    public boolean signIn(final String name, final String passwordHash) {
        final Account account = accounts.get(key(name.trim()));
        return account != null && account.passwordHash.equals(passwordHash);
    }

    /** Changes the password of {@code name}, the old one given. Whether it did. */
    public boolean setPassword(final String name, final String oldHash, final String newHash) {
        final Account account = account(name);
        if (account == null || !account.passwordHash.equals(oldHash)) {
            return false;
        }
        account.passwordHash = newHash;
        version++;
        return true;
    }

    /** Whether {@code name} is the site's admin. */
    public static boolean isAdmin(final String name) {
        return ADMIN.equalsIgnoreCase(name.trim());
    }

    /** How many accounts were made since {@code day} less {@link #NEW_DAYS}. */
    public int newSellers(final long day) {
        int count = 0;
        for (final Account one : accounts.values()) {
            if (day - one.since < NEW_DAYS) {
                count++;
            }
        }
        return count;
    }

    /** The account {@code name}, or null. */
    @Nullable
    public Account account(final String name) {
        return accounts.get(key(name.trim()));
    }

    /** Every account, in the order they were made. */
    public List<Account> accounts() {
        return List.copyOf(accounts.values());
    }

    /** Adds the wallet {@code wallet} to the account {@code name}, its address alone kept, not its key. */
    public void addWallet(final String name, final WalletRef wallet) {
        final Account account = account(name);
        if (account == null || wallet.address().isBlank()) {
            return;
        }
        final boolean receives = wallet.address().equals(account.payout);
        account.wallets.removeIf(one -> one.address().equals(wallet.address()));
        account.wallets.add(new WalletRef(wallet.address(), wallet.label(), wallet.where(), receives));
        version++;
    }

    /** Takes the wallet of {@code address} off the account {@code name}, unless sales are paid into it. */
    public boolean removeWallet(final String name, final String address) {
        final Account account = account(name);
        if (account == null || address.equals(account.payout)) {
            return false;
        }
        final boolean gone = account.wallets.removeIf(one -> one.address().equals(address));
        if (gone) {
            version++;
        }
        return gone;
    }

    /** Makes the wallet of {@code address} the one the account {@code name} is paid into. */
    public void setPayout(final String name, final String address) {
        final Account account = account(name);
        if (account == null) {
            return;
        }
        if (account.wallets.stream().noneMatch(wallet -> wallet.address().equals(address))) {
            return;
        }
        account.payout = address;
        for (int i = 0; i < account.wallets.size(); i++) {
            final WalletRef wallet = account.wallets.get(i);
            account.wallets.set(i, new WalletRef(wallet.address(), wallet.label(), wallet.where(),
                    wallet.address().equals(address)));
        }
        if (isAdmin(name)) {
            feeAddress = address;
        }
        version++;
    }

    /** Puts up a listing by {@code seller}. The listing, or null when the seller has no account. */
    @Nullable
    public Listing list(final String seller, final Kind kind, final String title, final String text, final long price,
                        final String item, final int count, final String fileName, final String file, final int copies,
                        final long day) {
        return list(seller, kind, title, text, price, new Goods(item, count, fileName, file, copies), day,
                new Origin("", ""));
    }

    /**
     * Puts up a listing by {@code seller} of {@code goods}, from the network {@code origin}. The listing, or null when
     * the seller has no account.
     */
    @Nullable
    public Listing list(final String seller, final Kind kind, final String title, final String text, final long price,
                        final Goods goods, final long day, final Origin origin) {
        if (account(seller) == null || title.isBlank() || price <= 0L) {
            return null;
        }
        final Listing made = new Listing(nextListing++, kind, account(seller).name, clip(title, TITLE_MOST),
                clip(text, TEXT_MOST), price, goods.item(), Math.max(0, goods.count()), goods.fileName(),
                clip(goods.file(), FILE_MOST), Math.max(0, goods.copies()), day, clip(origin.name(), NAME_MOST * 2),
                origin.network());
        listings.add(made);
        version++;
        return made;
    }

    /** The listings of {@code seller}, newest first, closed ones too. */
    public List<Listing> listingsOf(final String seller) {
        final List<Listing> out = new ArrayList<>();
        for (int i = listings.size() - 1; i >= 0; i--) {
            if (listings.get(i).seller.equalsIgnoreCase(seller)) {
                out.add(listings.get(i));
            }
        }
        return out;
    }

    /** How many listings are open. */
    public int openListings() {
        int count = 0;
        for (final Listing one : listings) {
            if (one.open()) {
                count++;
            }
        }
        return count;
    }

    /** The orders of {@code seller}'s listings, newest first. */
    public List<Order> salesOf(final String seller) {
        final List<Order> out = new ArrayList<>();
        for (int i = orders.size() - 1; i >= 0; i--) {
            if (orders.get(i).seller.equalsIgnoreCase(seller)) {
                out.add(orders.get(i));
            }
        }
        return out;
    }

    /** What the site owes and has not paid yet, oldest first: its escrow had not received the buyer's TRC. */
    public List<Payout> owed() {
        return List.copyOf(owed);
    }

    /** The payment {@code payout} was made from the escrow. */
    public void settled(final Payout payout) {
        if (owed.remove(payout)) {
            version++;
        }
    }

    /** The listing {@code id}, or null. */
    @Nullable
    public Listing listing(final int id) {
        for (final Listing one : listings) {
            if (one.id == id) {
                return one;
            }
        }
        return null;
    }

    /** The open listings of {@code kind}, or of every kind for null, whose title holds {@code query}, newest first. */
    public List<Listing> browse(@Nullable final Kind kind, final String query) {
        final String sought = query.trim().toLowerCase(Locale.ROOT);
        final List<Listing> out = new ArrayList<>();
        for (int i = listings.size() - 1; i >= 0; i--) {
            final Listing one = listings.get(i);
            if (one.open() && (kind == null || one.kind == kind)
                    && (sought.isEmpty() || one.title.toLowerCase(Locale.ROOT).contains(sought))) {
                out.add(one);
            }
        }
        return out;
    }

    /** Takes the listing {@code id} down, its seller asking. Whether it was the seller's and open. */
    public boolean close(final int id, final String seller) {
        final Listing one = listing(id);
        if (one == null || !one.seller.equalsIgnoreCase(seller) || one.closed) {
            return false;
        }
        one.closed = true;
        version++;
        return true;
    }

    /** The items of the listing {@code id} left their network for the site's: it opens once they are there. */
    public void comingIn(final int id) {
        final Listing one = listing(id);
        if (one != null && !one.closed) {
            one.arriving = true;
            version++;
        }
    }

    /**
     * The items of the listing {@code id} are all in the site's network, when {@code whole}, and it opens; else they
     * never were, and it closes. Whether it is open now.
     */
    public boolean cameIn(final int id, final boolean whole) {
        final Listing one = listing(id);
        if (one == null || !one.arriving) {
            return false;
        }
        one.arriving = false;
        one.closed |= !whole;
        version++;
        return !one.closed;
    }

    /** The listings whose items are still on their way in. */
    public List<Listing> arriving() {
        return listings.stream().filter(Listing::arriving).toList();
    }

    /** {@code count} of the items of the closed listing {@code id} are in the site's network, its seller's to have. */
    public void goesHome(final int id, final long count) {
        final Listing one = listing(id);
        if (one != null && count > 0L) {
            one.goingHome = (int) Math.min(one.count, count);
            version++;
        }
    }

    /** {@code count} more of the items of the listing {@code id} are home again; how many are left to go. */
    public int wentHome(final int id, final long count) {
        final Listing one = listing(id);
        if (one == null) {
            return 0;
        }
        one.goingHome = (int) Math.max(0L, one.goingHome - Math.max(0L, count));
        version++;
        return one.goingHome;
    }

    /** The closed listings whose items are still in the site's network, to go home to their sellers, oldest first. */
    public List<Listing> listingsGoingHome() {
        final List<Listing> out = new ArrayList<>();
        for (final Listing one : listings) {
            if (one.goingHome > 0) {
                out.add(one);
            }
        }
        return out;
    }

    /**
     * {@code count} more of the items of the order {@code id} left the site for good, there in the buyer's network, or
     * home in the seller's once it was refunded; how many are left to go.
     */
    public int sent(final int id, final long count) {
        final Order one = order(id);
        final Listing listed = one == null ? null : listing(one.listing);
        if (one == null || listed == null) {
            return 0;
        }
        one.sent = (int) Math.min(listed.count, one.sent + Math.max(0L, count));
        version++;
        return listed.count - one.sent;
    }

    /**
     * {@code buyer} bought the listing {@code id}, paid from {@code paidFrom}, for {@code deliverTo}: a network's name,
     * a terminal's, or empty for a file or anything else. The order, or null when the listing cannot be bought.
     */
    @Nullable
    public Order buy(final int id, final String buyer, final String deliverTo, final String paidFrom, final long now,
                     final long day) {
        final Listing one = listing(id);
        if (one == null || !one.open() || account(buyer) == null || one.seller.equalsIgnoreCase(buyer)) {
            return null;
        }
        final long fee = feeAddress.isEmpty() ? 0L : one.price * feePermille / MOST_FEE;
        final OrderState state = one.kind == Kind.FILE ? OrderState.DELIVERED : OrderState.PAID;
        final Order made = new Order(nextOrder++, one.id, one.kind, one.title, account(buyer).name, one.seller,
                one.price, fee, deliverTo, paidFrom, now, day, state);
        orders.add(made);
        one.sold++;
        if (one.kind == Kind.ITEM || one.kind == Kind.OTHER || one.copies > 0 && one.sold >= one.copies) {
            // Items and anything else sell once; a file sells until its copies run out, or for ever.
            one.closed = true;
        }
        version++;
        return made;
    }

    /** The order {@code id}, or null. */
    @Nullable
    public Order order(final int id) {
        for (final Order one : orders) {
            if (one.id == id) {
                return one;
            }
        }
        return null;
    }

    /** {@code buyer}'s orders, newest first. */
    public List<Order> ordersOf(final String buyer) {
        final List<Order> out = new ArrayList<>();
        for (int i = orders.size() - 1; i >= 0; i--) {
            if (orders.get(i).buyer.equalsIgnoreCase(buyer)) {
                out.add(orders.get(i));
            }
        }
        return out;
    }

    /** The orders of items paid and not yet on their way, oldest first: their buyer's network was not reached. */
    public List<Order> ordersWaiting() {
        final List<Order> out = new ArrayList<>();
        for (final Order one : orders) {
            if (one.kind == Kind.ITEM && one.state == OrderState.PAID) {
                out.add(one);
            }
        }
        return out;
    }

    /** The orders of items waiting at the Crypto Shop Terminal called {@code terminal}, oldest first. */
    public List<Order> ordersAt(final String terminal) {
        final List<Order> out = new ArrayList<>();
        for (final Order one : orders) {
            if (one.kind == Kind.ITEM && one.state == OrderState.AT_TERMINAL
                    && one.deliveredTo.equalsIgnoreCase(terminal)) {
                out.add(one);
            }
        }
        return out;
    }

    /** The orders in dispute, oldest first, for the admin. */
    public List<Order> disputes() {
        final List<Order> out = new ArrayList<>();
        for (final Order one : orders) {
            if (one.state == OrderState.DISPUTED) {
                out.add(one);
            }
        }
        return out;
    }

    /** The items of an order reached its buyer, delivered to {@code where}. What the seller is owed. */
    public List<Payout> delivered(final int id, final String where) {
        final Order one = order(id);
        if (one == null || one.state != OrderState.PAID && one.state != OrderState.AT_TERMINAL) {
            return List.of();
        }
        one.state = OrderState.DELIVERED;
        one.deliveredTo = where;
        version++;
        return release(one);
    }

    /** The items of order {@code id} wait at the Crypto Shop Terminal {@code terminal} for their buyer. */
    public void atTerminal(final int id, final String terminal) {
        final Order one = order(id);
        if (one != null && one.state == OrderState.PAID) {
            one.state = OrderState.AT_TERMINAL;
            one.deliveredTo = terminal;
            version++;
        }
    }

    /** {@code buyer} confirms the order {@code id} of anything else was done: what the site now pays. */
    public List<Payout> confirm(final int id, final String buyer) {
        final Order one = order(id);
        if (one == null || one.kind != Kind.OTHER || one.state != OrderState.PAID
                || !one.buyer.equalsIgnoreCase(buyer)) {
            return List.of();
        }
        one.state = OrderState.CONFIRMED;
        version++;
        return release(one);
    }

    /** The payments of a file's sale, paid at once: the copy is the buyer's when bought. */
    public List<Payout> filePaid(final int id) {
        final Order one = order(id);
        return one == null || one.kind != Kind.FILE || one.released ? List.of() : release(one);
    }

    /** The orders of anything else whose three days passed with no dispute: paid to their sellers now. */
    public List<Payout> releaseDue(final long now) {
        final List<Payout> out = new ArrayList<>();
        for (final Order one : orders) {
            if (one.kind == Kind.OTHER && one.state == OrderState.PAID && now - one.paidAt >= HOLD_TICKS) {
                one.state = OrderState.CONFIRMED;
                out.addAll(release(one));
            }
        }
        if (!out.isEmpty()) {
            version++;
        }
        return out;
    }

    /** {@code buyer} disputes the order {@code id}, for {@code reason}: the admin decides. Whether it could. */
    public boolean dispute(final int id, final String buyer, final String reason) {
        final Order one = order(id);
        if (one == null || one.released || !one.buyer.equalsIgnoreCase(buyer)
                || one.state == OrderState.REFUNDED || one.state == OrderState.DISPUTED) {
            return false;
        }
        one.before = one.state;
        one.state = OrderState.DISPUTED;
        one.reason = clip(reason, TEXT_MOST);
        version++;
        return true;
    }

    /**
     * The admin decides the dispute of order {@code id}: the seller paid, or the buyer refunded. What it pays. Items
     * not delivered yet follow the TRC: their seller paid, the buyer still gets them, the order going on from where it
     * stood; the buyer refunded, they go back to their seller ({@link #ordersGoingBack}).
     */
    public List<Payout> decide(final int id, final boolean paySeller) {
        final Order one = order(id);
        if (one == null || one.state != OrderState.DISPUTED) {
            return List.of();
        }
        version++;
        if (paySeller) {
            one.state = one.kind == Kind.ITEM ? one.before : OrderState.CONFIRMED;
            return release(one);
        }
        one.state = OrderState.REFUNDED;
        one.goesBack = one.kind == Kind.ITEM;
        one.released = true;
        final Payout refund = new Payout(one.paidFrom, one.price, one.id, PayoutKind.REFUND);
        owed.add(refund);
        return List.of(refund);
    }

    /** The orders refunded whose items are still in the site's network, to go back to their sellers, oldest first. */
    public List<Order> ordersGoingBack() {
        final List<Order> out = new ArrayList<>();
        for (final Order one : orders) {
            if (one.goesBack) {
                out.add(one);
            }
        }
        return out;
    }

    /** The items of the refunded order {@code id} are home in their seller's network, or it had none left to send. */
    public void wentBack(final int id) {
        final Order one = order(id);
        if (one != null && one.goesBack) {
            one.goesBack = false;
            version++;
        }
    }

    /** {@code buyer} rates the seller of order {@code id}, one to five stars, once. Whether it took. */
    public boolean rate(final int id, final String buyer, final int stars) {
        final Order one = order(id);
        if (one == null || one.stars > 0 || !one.buyer.equalsIgnoreCase(buyer) || !one.released) {
            return false;
        }
        one.stars = Math.max(1, Math.min(5, stars));
        final Account seller = account(one.seller);
        if (seller != null) {
            seller.starsTotal += one.stars;
            seller.ratings++;
        }
        version++;
        return true;
    }

    /** {@code from} writes {@code text} to {@code to} about the listing {@code listing}. */
    public void message(final String from, final String to, final int listing, final String text, final long day) {
        if (account(from) == null || account(to) == null || text.isBlank()) {
            return;
        }
        messages.add(new Message(account(from).name, account(to).name, listing, clip(text, TEXT_MOST), day));
        while (messages.size() > MESSAGES_KEPT) {
            messages.remove(0);
        }
        version++;
    }

    /** The messages to or from {@code name}, newest first. */
    public List<Message> messagesOf(final String name) {
        final List<Message> out = new ArrayList<>();
        for (int i = messages.size() - 1; i >= 0; i--) {
            final Message one = messages.get(i);
            if (one.from().equalsIgnoreCase(name) || one.to().equalsIgnoreCase(name)) {
                out.add(one);
            }
        }
        return out;
    }

    /** How many of {@code item} the open listings and the undelivered orders hold in the site's storage. */
    public long heldOf(final String item) {
        long total = 0L;
        for (final Listing one : listings) {
            // One whose items are on their way counts too: they may be there already, and not yet heard of.
            if (one.kind == Kind.ITEM && !one.closed && one.item.equals(item)) {
                total += one.count;
            } else if (one.item.equals(item)) {
                // Taken down, what is still to go home to its seller is nobody else's to sell.
                total += one.goingHome;
            }
        }
        return total + owedOf(item, any -> true);
    }

    /** How many of {@code item} the orders paid so far still hold, of those {@code counted} says to count. */
    public long owedOf(final String item, final Predicate<Order> counted) {
        long total = 0L;
        for (final Order one : orders) {
            final Listing listed = listing(one.listing);
            // One in dispute may still be delivered, and one refunded still has its seller's items here.
            if (one.kind == Kind.ITEM && listed != null && listed.item.equals(item)
                    && (one.state == OrderState.PAID || one.state == OrderState.AT_TERMINAL
                    || one.state == OrderState.DISPUTED || one.goesBack) && counted.test(one)) {
                total += listed.count - one.sent;
            }
        }
        return total;
    }

    /** Every item the site holds in escrow, and in how many listings. */
    public long[] itemsHeld() {
        long items = 0L;
        long held = 0L;
        for (final Listing one : listings) {
            if (one.kind == Kind.ITEM && one.open()) {
                items += one.count;
                held++;
            }
        }
        return new long[]{items, held};
    }

    /** The TRC the site holds for orders not paid out yet, and in how many orders. */
    public long[] trcHeld() {
        long trc = 0L;
        long held = 0L;
        for (final Order one : orders) {
            if (!one.released) {
                trc += one.price;
                held++;
            }
        }
        return new long[]{trc, held};
    }

    /** The site as it is saved. */
    public Saved saved() {
        return new Saved(id, feePermille, feeAddress, escrow, escrowKey, nextListing, nextOrder,
                List.copyOf(accounts.values()), List.copyOf(listings), List.copyOf(orders), List.copyOf(messages),
                List.copyOf(owed));
    }

    /** The site as it was saved. */
    public static SoukSite restore(final Saved saved) {
        final SoukSite out = new SoukSite(saved.id());
        out.feePermille = Math.max(0, Math.min(MOST_FEE, saved.feePermille()));
        out.feeAddress = saved.feeAddress();
        out.escrow = saved.escrow();
        out.escrowKey = saved.escrowKey();
        out.nextListing = Math.max(1, saved.nextListing());
        out.nextOrder = Math.max(1, saved.nextOrder());
        for (final Account one : saved.accounts()) {
            out.accounts.put(key(one.name), one);
        }
        out.listings.addAll(saved.listings());
        out.orders.addAll(saved.orders());
        out.messages.addAll(saved.messages());
        out.owed.addAll(saved.owed());
        return out;
    }

    /*
     * Pays an order out: the seller's payout less the fee, and the fee to the owner, each owed until the escrow sends
     * it.
     */
    private List<Payout> release(final Order one) {
        if (one.released) {
            return List.of();
        }
        one.released = true;
        final Account seller = account(one.seller);
        final List<Payout> out = new ArrayList<>();
        if (seller != null) {
            out.add(new Payout(seller.payout, one.price - one.fee, one.id, PayoutKind.SALE));
            seller.sales++;
        }
        if (one.fee > 0L) {
            out.add(new Payout(feeAddress, one.fee, one.id, PayoutKind.FEE));
        }
        owed.addAll(out);
        return out;
    }

    private static String key(final String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private static String clip(final String text, final int most) {
        final String trimmed = text.trim();
        return trimmed.length() > most ? trimmed.substring(0, most) : trimmed;
    }

    /** What a listing sells, with the id it travels by and the name it is saved by. */
    public enum Kind implements IStableId, IStableName {
        /** Items, held in the site's network until sold. */
        ITEM(0, "item"),
        /** A file, each sale a copy. */
        FILE(1, "file"),
        /** Anything else, in words, its TRC held until the buyer confirms. */
        OTHER(2, "other");

        private final int id;
        private final String serializedName;

        private static final StableIds<Kind> IDS = StableIds.of(Kind.class);
        private static final StableNames<Kind> NAMES = StableNames.of(Kind.class);

        Kind(final int id, final String serializedName) {
            this.id = id;
            this.serializedName = serializedName;
        }

        /** The kind that declares {@code id}, or null when none does. */
        @Nullable
        public static Kind find(final int id) {
            return IDS.find(id);
        }

        /** The kind saved as {@code name}; one no kind declares reads as {@link #OTHER}. */
        public static Kind named(final String name) {
            return NAMES.byName(name, OTHER);
        }

        @Override
        public int id() {
            return id;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }

    /** How an order stands, with the id it travels by and the name it is saved by. */
    public enum OrderState implements IStableId, IStableName {
        /** Paid, the site holding the TRC: items on their way, anything else not yet confirmed. */
        PAID(0, "paid"),
        /** Its items wait at a Crypto Shop Terminal for the buyer. */
        AT_TERMINAL(1, "at_terminal"),
        /** Delivered: items to the buyer's network or collected, a file downloaded. */
        DELIVERED(2, "delivered"),
        /** Anything else, confirmed by the buyer or after three days. */
        CONFIRMED(3, "confirmed"),
        /** In dispute, the admin to decide. */
        DISPUTED(4, "disputed"),
        /** Refunded to the buyer by the admin. */
        REFUNDED(5, "refunded");

        private final int id;
        private final String serializedName;

        private static final StableNames<OrderState> NAMES = StableNames.of(OrderState.class);

        OrderState(final int id, final String serializedName) {
            this.id = id;
            this.serializedName = serializedName;
        }

        /** The state saved as {@code name}; one no state declares reads as {@link #PAID}. */
        public static OrderState named(final String name) {
            return NAMES.byName(name, PAID);
        }

        @Override
        public int id() {
            return id;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }

    /** How an account was asked for. */
    public enum JoinResult {
        MADE,
        TAKEN,
        BAD_NAME,
        NO_PAYOUT,
        /** The admin's account is made from the site's own network only. */
        ADMIN_ELSEWHERE
    }

    /** What the site pays, with the name it is saved by. */
    public enum PayoutKind implements IStableName {
        /** A sale, to its seller. */
        SALE("sale"),
        /** The owner's fee. */
        FEE("fee"),
        /** A refund, to the wallet that paid. */
        REFUND("refund");

        private final String serializedName;

        private static final StableNames<PayoutKind> NAMES = StableNames.of(PayoutKind.class);

        PayoutKind(final String serializedName) {
            this.serializedName = serializedName;
        }

        /** The kind saved as {@code name}; one no kind declares reads as {@link #SALE}. */
        public static PayoutKind named(final String name) {
            return NAMES.byName(name, SALE);
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }

    /** A payment the site makes from its escrow address. */
    public record Payout(String address, long amount, int order, PayoutKind kind) {
    }

    /**
     * A wallet of an account: its address, its name, where it is ("Crypto Wallet on pc-3ee932", "hardware wallet"),
     * and whether sales are paid into it.
     */
    public record WalletRef(String address, String label, String where, boolean receives) {
    }

    /** A message between two accounts, about a listing. */
    public record Message(String from, String to, int listing, String text, long day) {
    }

    /**
     * What a listing sells: its items and how many (the item's saved form), or its file's name and text and the copies
     * it sells at most (0 for no limit); empty for anything else.
     */
    public record Goods(String item, int count, String fileName, String file, int copies) {

        /** Nothing but words: a listing of anything else. */
        public static final Goods WORDS = new Goods("", 0, "", "", 0);
    }

    /** The network a listing was put up from: its id, and the name its players gave it. */
    public record Origin(String network, String name) {
    }

    /** An account: who buys and sells, its password's hash, where its sales are paid, its wallets and its record. */
    public static final class Account {

        private final String name;
        private final long since;
        private String passwordHash;
        private final List<WalletRef> wallets = new ArrayList<>();
        private String payout;
        private int sales;
        private int starsTotal;
        private int ratings;

        public Account(final String name, final String passwordHash, final String payout, final long since) {
            this.name = name;
            this.passwordHash = passwordHash;
            this.payout = payout;
            this.since = since;
        }

        public String name() {
            return name;
        }

        public String passwordHash() {
            return passwordHash;
        }

        public String payout() {
            return payout;
        }

        public long since() {
            return since;
        }

        public List<WalletRef> wallets() {
            return Collections.unmodifiableList(wallets);
        }

        public int sales() {
            return sales;
        }

        public int ratings() {
            return ratings;
        }

        public int starsTotal() {
            return starsTotal;
        }

        /** Its rating in tenths of a star, 0 before its first. */
        public int ratingTenths() {
            return ratings == 0 ? 0 : starsTotal * 10 / ratings;
        }

        /** An account as it was saved. */
        public static Account restore(final String name, final String passwordHash, final String payout,
                                      final long since, final List<WalletRef> wallets, final int sales,
                                      final int starsTotal, final int ratings) {
            final Account out = new Account(name, passwordHash, payout, since);
            out.wallets.addAll(wallets);
            out.sales = sales;
            out.starsTotal = starsTotal;
            out.ratings = ratings;
            return out;
        }
    }

    /** A listing: what it sells, by whom, for how much, and how much of it has sold. */
    public static final class Listing {

        private final int id;
        private final Kind kind;
        private final String seller;
        private final String title;
        private final String text;
        private final long price;
        private final String item;
        private final int count;
        private final String fileName;
        private final String file;
        private final int copies;
        private final long day;
        private final String place;
        private final String origin;
        private int sold;
        private boolean closed;
        private boolean arriving;
        /* On its way as the world was saved, how many of its items were the site's network's by then. */
        private int arrived;
        /* Closed, how many of its items are still in the site's network and its seller's to have back. */
        private int goingHome;

        public Listing(final int id, final Kind kind, final String seller, final String title, final String text,
                       final long price, final String item, final int count, final String fileName, final String file,
                       final int copies, final long day, final String place, final String origin) {
            this.id = id;
            this.kind = kind;
            this.seller = seller;
            this.title = title;
            this.text = text;
            this.price = price;
            this.item = item;
            this.count = count;
            this.fileName = fileName;
            this.file = file;
            this.copies = copies;
            this.day = day;
            this.place = place;
            this.origin = origin;
        }

        public int id() {
            return id;
        }

        /** The network its seller listed it from, by the name its players gave it, or empty. */
        public String place() {
            return place;
        }

        /** The id of the network its seller listed it from, which its items go back to; empty when none. */
        public String origin() {
            return origin;
        }

        public Kind kind() {
            return kind;
        }

        public String seller() {
            return seller;
        }

        public String title() {
            return title;
        }

        public String text() {
            return text;
        }

        public long price() {
            return price;
        }

        /** The item's id, for a listing of items. */
        public String item() {
            return item;
        }

        public int count() {
            return count;
        }

        public String fileName() {
            return fileName;
        }

        public String file() {
            return file;
        }

        /** The copies a file sells at most, 0 for no limit. */
        public int copies() {
            return copies;
        }

        public long day() {
            return day;
        }

        public int sold() {
            return sold;
        }

        public boolean closed() {
            return closed;
        }

        /** Whether its items are still on their way into the site's network: nobody buys it before they are there. */
        public boolean arriving() {
            return arriving;
        }

        /** Whether it can still be bought. */
        public boolean open() {
            return !closed && !arriving;
        }

        /** How many of its items are still in the site's network, closed, and on their way home or waiting to be. */
        public int goingHome() {
            return goingHome;
        }

        /** Of a listing that was on its way as the world was saved, how many of its items were there by then. */
        int arrived() {
            return arrived;
        }

        /** The listing, its items on their way when {@code coming}; the same one, for chaining. */
        Listing coming(final boolean coming) {
            this.arriving = coming;
            return this;
        }

        /** The listing, {@code there} of its items there already and {@code home} to go home; for chaining. */
        Listing with(final int there, final int home) {
            this.arrived = Math.max(0, there);
            this.goingHome = Math.max(0, home);
            return this;
        }

        /** A listing as it was saved. */
        public static Listing restore(final int id, final Kind kind, final String seller, final String title,
                                      final String text, final long price, final String item, final int count,
                                      final String fileName, final String file, final int copies, final long day,
                                      final String place, final String origin, final int sold,
                                      final boolean closed) {
            final Listing out = new Listing(id, kind, seller, title, text, price, item, count, fileName, file, copies,
                    day, place, origin);
            out.sold = sold;
            out.closed = closed;
            return out;
        }
    }

    /** An order: what was bought, by whom from whom, for how much, how it stands and where it went. */
    public static final class Order {

        private final int id;
        private final int listing;
        private final Kind kind;
        private final String title;
        private final String buyer;
        private final String seller;
        private final long price;
        private final long fee;
        private final String deliverTo;
        private final String paidFrom;
        private final long paidAt;
        private final long day;
        private OrderState state;
        private String deliveredTo = "";
        private String reason = "";
        private boolean released;
        private int stars;
        private int sent;
        /* Where it stood when it was disputed, which it goes on from when its seller is paid. */
        private OrderState before = OrderState.PAID;
        /* Refunded, whether its items are still to go back to their seller. */
        private boolean goesBack;

        public Order(final int id, final int listing, final Kind kind, final String title, final String buyer,
                     final String seller, final long price, final long fee, final String deliverTo,
                     final String paidFrom, final long paidAt, final long day, final OrderState state) {
            this.id = id;
            this.listing = listing;
            this.kind = kind;
            this.title = title;
            this.buyer = buyer;
            this.seller = seller;
            this.price = price;
            this.fee = fee;
            this.deliverTo = deliverTo;
            this.paidFrom = paidFrom;
            this.paidAt = paidAt;
            this.day = day;
            this.state = state;
        }

        public int id() {
            return id;
        }

        public int listing() {
            return listing;
        }

        public Kind kind() {
            return kind;
        }

        public String title() {
            return title;
        }

        public String buyer() {
            return buyer;
        }

        public String seller() {
            return seller;
        }

        public long price() {
            return price;
        }

        public long fee() {
            return fee;
        }

        /** Where the buyer asked for its items: a network's name, a terminal's, or empty. */
        public String deliverTo() {
            return deliverTo;
        }

        public String paidFrom() {
            return paidFrom;
        }

        public long paidAt() {
            return paidAt;
        }

        public long day() {
            return day;
        }

        public OrderState state() {
            return state;
        }

        /** Where its items went, or the terminal they wait at. */
        public String deliveredTo() {
            return deliveredTo;
        }

        public String reason() {
            return reason;
        }

        /** Whether the site paid it out, or refunded it. */
        public boolean released() {
            return released;
        }

        public int stars() {
            return stars;
        }

        /**
         * How many of its items have left the site for good, when they went in more than one go: there in the buyer's
         * network, or, refunded, home in the seller's.
         */
        public int sent() {
            return sent;
        }

        /** The order, {@code count} of its items gone from the site for good already; the same one, for chaining. */
        Order alreadySent(final int count) {
            this.sent = Math.max(0, count);
            return this;
        }

        /** Where it stood when it was disputed: {@link OrderState#PAID} for one never disputed. */
        OrderState before() {
            return before;
        }

        /** Whether it was refunded and its items are still to go back to their seller. */
        public boolean goesBack() {
            return goesBack;
        }

        /** The order, disputed when it stood at {@code stood}, its items to go back when {@code back}; the same one. */
        Order settledFrom(final OrderState stood, final boolean back) {
            this.before = stood;
            this.goesBack = back;
            return this;
        }

        /** An order as it was saved. */
        public static Order restore(final int id, final int listing, final Kind kind, final String title,
                                    final String buyer, final String seller, final long price, final long fee,
                                    final String deliverTo, final String paidFrom, final long paidAt, final long day,
                                    final OrderState state, final String deliveredTo, final String reason,
                                    final boolean released, final int stars) {
            final Order out = new Order(id, listing, kind, title, buyer, seller, price, fee, deliverTo, paidFrom,
                    paidAt, day, state);
            out.deliveredTo = deliveredTo;
            out.reason = reason;
            out.released = released;
            out.stars = stars;
            return out;
        }
    }

    /** A site as it is saved. */
    public record Saved(String id, int feePermille, String feeAddress, String escrow, String escrowKey,
                        int nextListing, int nextOrder, List<Account> accounts, List<Listing> listings,
                        List<Order> orders, List<Message> messages, List<Payout> owed) {
    }
}
