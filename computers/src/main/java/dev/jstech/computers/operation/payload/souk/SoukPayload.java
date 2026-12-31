/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.souk;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.storage.StorageKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What a browser showing OpenSouk (computers/docs/design/teracoin.md, "OpenSouk") and the site's server say to each
 * other: the page asks for what it shows and does what its buttons do ({@link Ask}), the site answers with the page's
 * whole view ({@link View}), and paying opens the computer's own Crypto Wallet on the payment ({@link PayOpen}).
 */
public final class SoukPayload {

    /** The letters of a text at most. */
    public static final int MOST_TEXT = 256;
    /** The most of each list sent. */
    public static final int MOST_ROWS = 64;
    private static final int MOST_ARGS = 8;

    private SoukPayload() {
    }

    /**
     * A page of OpenSouk asks its site, through the computer {@code host}'s network.
     *
     * @param urlHost the name the browser reached the site at
     * @param secure  whether it was reached over HTTPS
     * @param target  the page's path and query
     * @param action  what is asked, one of {@code SoukActions}
     * @param args    what the action needs, in its order
     * @param token   the session the browser keeps for the site, or empty before signing in
     * @param item    the items a listing of items sells, chosen from the network's storage
     */
    public record Ask(IHostAddress host, String urlHost, boolean secure, String target, int action, List<String> args,
                      String token, Optional<StorageKey> item) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Ask> TYPE = typeOf("souk_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    IHostAddress.write(buf, payload.host);
                    buf.writeUtf(payload.urlHost, MOST_TEXT);
                    buf.writeBoolean(payload.secure);
                    buf.writeUtf(payload.target, MOST_TEXT);
                    buf.writeVarInt(payload.action);
                    writeList(buf, payload.args, (b, text) -> b.writeUtf(text, MOST_TEXT));
                    buf.writeUtf(payload.token, MOST_TEXT);
                    buf.writeBoolean(payload.item.isPresent());
                    payload.item.ifPresent(key -> StorageKey.STREAM_CODEC.encode(buf, key));
                },
                buf -> new Ask(IHostAddress.read(buf), buf.readUtf(MOST_TEXT), buf.readBoolean(),
                        buf.readUtf(MOST_TEXT), buf.readVarInt(), readList(buf, b -> b.readUtf(MOST_TEXT)),
                        buf.readUtf(MOST_TEXT),
                        buf.readBoolean() ? Optional.of(StorageKey.STREAM_CODEC.decode(buf)) : Optional.empty()));

        public Ask {
            urlHost = clip(urlHost);
            target = clip(target);
            token = clip(token);
            args = args.stream().limit(MOST_ARGS).map(SoukPayload::clip).toList();
        }

        @Override
        public CustomPacketPayload.Type<Ask> type() {
            return TYPE;
        }
    }

    /**
     * The view of a page of OpenSouk, as its site answers.
     *
     * @param urlHost  the name the page was asked at
     * @param target   the page's path and query
     * @param token    the session to keep, empty once signed out
     * @param account  the account signed in, or empty
     * @param note     what came of the last action, one of {@code SoukActions}' notes
     * @param noteText what that note names: a path, a name, a number
     * @param site     the site and its server
     * @param cards    the listings the page shows
     * @param orders   the orders the page shows: the account's own, its sales, or the disputes for the admin
     * @param wallets  the account's wallets, then this computer's not yet added
     * @param deliver  where the items of the listing shown may go
     * @param stock    what the computer's network keeps, for a listing of items
     * @param messages the messages to and from the account
     * @param held     what the site holds, for the admin
     * @param files    the files of the computer's documents, for a listing of a file
     */
    public record View(IHostAddress host, String urlHost, String target, String token, String account, int note,
                       String noteText, Site site, List<Card> cards, List<OrderRow> orders, List<WalletRow> wallets,
                       List<Deliver> deliver, List<Stock> stock, List<MessageRow> messages, Held held,
                       List<FileRow> files) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<View> TYPE = typeOf("souk_view");
        public static final StreamCodec<RegistryFriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of(View::write,
                View::read);

        public View {
            cards = limit(cards);
            orders = limit(orders);
            wallets = limit(wallets);
            deliver = limit(deliver);
            stock = limit(stock);
            messages = limit(messages);
            files = limit(files);
        }

        @Override
        public CustomPacketPayload.Type<View> type() {
            return TYPE;
        }

        private static void write(final RegistryFriendlyByteBuf buf, final View view) {
            IHostAddress.write(buf, view.host);
            text(buf, view.urlHost);
            text(buf, view.target);
            text(buf, view.token);
            text(buf, view.account);
            buf.writeVarInt(view.note);
            text(buf, view.noteText);
            final Site site = view.site;
            text(buf, site.server());
            text(buf, site.address());
            text(buf, site.network());
            text(buf, site.certificate());
            text(buf, site.escrow());
            buf.writeVarInt(site.feePermille());
            text(buf, site.feeAddress());
            buf.writeVarInt(site.sellers());
            buf.writeVarInt(site.listings());
            writeList(buf, view.cards, (b, card) -> {
                b.writeVarInt(card.id());
                b.writeVarInt(card.kind());
                text(b, card.title());
                text(b, card.text());
                b.writeVarLong(card.price());
                text(b, card.seller());
                b.writeVarInt(card.ratingTenths());
                b.writeVarInt(card.sellerSales());
                b.writeVarLong(card.sellerSince());
                b.writeVarInt(card.sold());
                b.writeVarInt(card.copies());
                b.writeBoolean(card.open());
                b.writeBoolean(card.arriving());
                b.writeBoolean(card.item().isPresent());
                card.item().ifPresent(key -> StorageKey.STREAM_CODEC.encode(b, key));
                b.writeVarInt(card.count());
                text(b, card.fileName());
                b.writeVarInt(card.fileBytes());
                text(b, card.place());
            });
            writeList(buf, view.orders, (b, order) -> {
                b.writeVarInt(order.id());
                b.writeVarInt(order.kind());
                text(b, order.title());
                text(b, order.buyer());
                text(b, order.seller());
                b.writeVarLong(order.price());
                b.writeVarInt(order.state());
                text(b, order.deliveredTo());
                b.writeVarLong(order.ticksLeft());
                text(b, order.reason());
                b.writeBoolean(order.released());
                b.writeVarInt(order.stars());
                text(b, order.fileName());
                b.writeVarInt(order.arrived());
                b.writeVarInt(order.count());
                b.writeBoolean(order.noRoom());
            });
            writeList(buf, view.wallets, (b, wallet) -> {
                text(b, wallet.address());
                text(b, wallet.label());
                text(b, wallet.where());
                b.writeVarLong(wallet.balance());
                b.writeVarLong(wallet.pending());
                b.writeBoolean(wallet.receives());
                b.writeBoolean(wallet.added());
                text(b, wallet.path());
            });
            writeList(buf, view.deliver, (b, way) -> {
                b.writeBoolean(way.terminal());
                text(b, way.name());
                b.writeBoolean(way.allowed());
            });
            writeList(buf, view.stock, (b, held) -> {
                StorageKey.STREAM_CODEC.encode(b, held.key());
                b.writeVarLong(held.count());
            });
            writeList(buf, view.messages, (b, message) -> {
                text(b, message.from());
                text(b, message.to());
                b.writeVarInt(message.listing());
                text(b, message.text());
                b.writeVarLong(message.day());
            });
            final Held held = view.held;
            buf.writeVarLong(held.items());
            buf.writeVarInt(held.itemListings());
            buf.writeVarLong(held.trc());
            buf.writeVarInt(held.trcOrders());
            buf.writeVarInt(held.newSellers());
            writeList(buf, view.files, (b, file) -> {
                text(b, file.path());
                text(b, file.name());
                b.writeVarInt(file.bytes());
                text(b, file.folder());
            });
        }

        private static View read(final RegistryFriendlyByteBuf buf) {
            final IHostAddress host = IHostAddress.read(buf);
            final String urlHost = text(buf);
            final String target = text(buf);
            final String token = text(buf);
            final String account = text(buf);
            final int note = buf.readVarInt();
            final String noteText = text(buf);
            final Site site = new Site(text(buf), text(buf), text(buf), text(buf), text(buf), buf.readVarInt(),
                    text(buf), buf.readVarInt(), buf.readVarInt());
            final List<Card> cards = readList(buf, b -> new Card(b.readVarInt(), b.readVarInt(), text(b), text(b),
                    b.readVarLong(), text(b), b.readVarInt(), b.readVarInt(), b.readVarLong(), b.readVarInt(),
                    b.readVarInt(), b.readBoolean(), b.readBoolean(),
                    b.readBoolean() ? Optional.of(StorageKey.STREAM_CODEC.decode(b)) : Optional.empty(),
                    b.readVarInt(), text(b), b.readVarInt(), text(b)));
            final List<OrderRow> orders = readList(buf, b -> new OrderRow(b.readVarInt(), b.readVarInt(), text(b),
                    text(b), text(b), b.readVarLong(), b.readVarInt(), text(b), b.readVarLong(), text(b),
                    b.readBoolean(), b.readVarInt(), text(b), b.readVarInt(), b.readVarInt(), b.readBoolean()));
            final List<WalletRow> wallets = readList(buf, b -> new WalletRow(text(b), text(b), text(b),
                    b.readVarLong(), b.readVarLong(), b.readBoolean(), b.readBoolean(), text(b)));
            final List<Deliver> deliver = readList(buf, b -> new Deliver(b.readBoolean(), text(b), b.readBoolean()));
            final List<Stock> stock = readList(buf, b -> new Stock(StorageKey.STREAM_CODEC.decode(b),
                    b.readVarLong()));
            final List<MessageRow> messages = readList(buf, b -> new MessageRow(text(b), text(b), b.readVarInt(),
                    text(b), b.readVarLong()));
            final Held held = new Held(buf.readVarLong(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt(),
                    buf.readVarInt());
            final List<FileRow> files = readList(buf, b -> new FileRow(text(b), text(b), b.readVarInt(), text(b)));
            return new View(host, urlHost, target, token, account, note, noteText, site, cards, orders, wallets,
                    deliver, stock, messages, held, files);
        }
    }

    /**
     * Paying opens the computer's Crypto Wallet on the wallet that pays, asking to confirm.
     *
     * @param request     the payment waiting on the site's server
     * @param wallet      the path of the wallet that pays: its file's, or a Coldkey's
     * @param site        the name the site was reached at
     * @param certificate the network whose authority vouches for that name, or empty when none does
     * @param title       what is paid for: the listing
     * @param seller      who sells it
     * @param place       the network it was listed from, or empty
     * @param amount      what is paid, in units of TRC
     * @param from        the paying wallet's name
     * @param balance     the paying wallet's balance before
     * @param escrow      the site's escrow address the TRC go to
     * @param held        how long the site holds them, one of the {@code HELD_} constants
     * @param hasPin      whether the wallet has a PIN yet
     */
    public record PayOpen(IHostAddress host, long request, String wallet, String site, String certificate,
                          String title, String seller, String place, long amount, String from, long balance,
                          String escrow, int held, boolean hasPin) implements CustomPacketPayload {

        /** Held until the items reach the buyer. */
        public static final int HELD_ITEMS = 0;
        /** Paid out at once: a file is the buyer's when bought. */
        public static final int HELD_NONE = 1;
        /** Held until the buyer confirms, or three days pass. */
        public static final int HELD_CONFIRM = 2;

        public static final CustomPacketPayload.Type<PayOpen> TYPE = typeOf("souk_pay_open");
        public static final StreamCodec<RegistryFriendlyByteBuf, PayOpen> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    IHostAddress.write(buf, payload.host);
                    buf.writeVarLong(payload.request);
                    text(buf, payload.wallet);
                    text(buf, payload.site);
                    text(buf, payload.certificate);
                    text(buf, payload.title);
                    text(buf, payload.seller);
                    text(buf, payload.place);
                    buf.writeVarLong(payload.amount);
                    text(buf, payload.from);
                    buf.writeVarLong(payload.balance);
                    text(buf, payload.escrow);
                    buf.writeVarInt(payload.held);
                    buf.writeBoolean(payload.hasPin);
                },
                buf -> new PayOpen(IHostAddress.read(buf), buf.readVarLong(), text(buf), text(buf), text(buf),
                        text(buf), text(buf), text(buf), buf.readVarLong(), text(buf), buf.readVarLong(), text(buf),
                        buf.readVarInt(), buf.readBoolean()));

        @Override
        public CustomPacketPayload.Type<PayOpen> type() {
            return TYPE;
        }
    }

    /**
     * The site and its server: the server's name and address, the network it is on, the network whose authority
     * vouches for the name the browser used (empty for none), its escrow address, the owner's fee and where it goes,
     * and how many sellers and open listings it has.
     */
    public record Site(String server, String address, String network, String certificate, String escrow,
                       int feePermille, String feeAddress, int sellers, int listings) {

        public static final Site NONE = new Site("", "", "", "", "", 0, "", 0, 0);
    }

    /**
     * A listing as a card shows it: its kind ({@code SoukSite.Kind}'s ordinal), its words, price and seller with the
     * seller's rating, sales and first day, how many sold of how many copies, whether it can be bought, and its items,
     * its file or the network it was listed from; {@code arriving} while its items are still on their way to the site.
     */
    public record Card(int id, int kind, String title, String text, long price, String seller, int ratingTenths,
                       int sellerSales, long sellerSince, int sold, int copies, boolean open, boolean arriving,
                       Optional<StorageKey> item, int count, String fileName, int fileBytes, String place) {
    }

    /**
     * An order: its kind, what was bought from whom by whom, how it stands ({@code SoukSite.OrderState}'s ordinal),
     * where its items went, the ticks left before the site pays it alone, the dispute's reason, whether it is paid out,
     * its rating and its file's name; and, while its items are on their way, how many of how many are there and whether
     * the network they go to has no room for more.
     */
    public record OrderRow(int id, int kind, String title, String buyer, String seller, long price, int state,
                           String deliveredTo, long ticksLeft, String reason, boolean released, int stars,
                           String fileName, int arrived, int count, boolean noRoom) {
    }

    /**
     * A wallet: its address, name and where it is, its balance and what was sent to it that waits for a block, whether
     * sales are paid into it, whether the account has it (else it is one of this computer's, to add), and its path on
     * this computer, empty when it is not here.
     */
    public record WalletRow(String address, String label, String where, long balance, long pending, boolean receives,
                            boolean added, String path) {
    }

    /** Where items may go: the buyer's network through the federation, or a terminal; whether that way is open. */
    public record Deliver(boolean terminal, String name, boolean allowed) {
    }

    /** What the computer's network keeps of one item. */
    public record Stock(StorageKey key, long count) {
    }

    /** A file of the computer's documents: its path, its name, its size and its folder as the system shows it. */
    public record FileRow(String path, String name, int bytes, String folder) {
    }

    /** A message between two accounts, about a listing. */
    public record MessageRow(String from, String to, int listing, String text, long day) {
    }

    /** What the site holds, for its admin: items in escrow and in how many listings, TRC and in how many orders. */
    public record Held(long items, int itemListings, long trc, int trcOrders, int newSellers) {

        public static final Held NONE = new Held(0L, 0, 0L, 0, 0);
    }

    static String clip(final String text) {
        return text.length() > MOST_TEXT ? text.substring(0, MOST_TEXT) : text;
    }

    private static <T> List<T> limit(final List<T> list) {
        return List.copyOf(list.size() > MOST_ROWS ? list.subList(0, MOST_ROWS) : list);
    }

    private static void text(final RegistryFriendlyByteBuf buf, final String text) {
        buf.writeUtf(clip(text), MOST_TEXT);
    }

    private static String text(final RegistryFriendlyByteBuf buf) {
        return buf.readUtf(MOST_TEXT);
    }

    private static <T> void writeList(final RegistryFriendlyByteBuf buf, final List<T> list,
                                      final BiConsumer<RegistryFriendlyByteBuf, T> one) {
        final int size = Math.min(MOST_ROWS, list.size());
        buf.writeVarInt(size);
        for (int i = 0; i < size; i++) {
            one.accept(buf, list.get(i));
        }
    }

    private static <T> List<T> readList(final RegistryFriendlyByteBuf buf,
                                        final Function<RegistryFriendlyByteBuf, T> one) {
        final int size = Math.min(MOST_ROWS, buf.readVarInt());
        final List<T> out = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            out.add(one.apply(buf));
        }
        return out;
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> typeOf(final String name) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, name));
    }
}
