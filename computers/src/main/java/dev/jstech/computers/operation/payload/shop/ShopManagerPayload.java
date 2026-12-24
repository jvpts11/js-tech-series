/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.shop;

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
import net.minecraft.world.item.ItemStack;

/**
 * What Shop Manager (computers/docs/design/teracoin.md, "The Crypto Shop Terminal") and the shop of the computer's
 * network say to each other: the window asks and changes ({@link Ask}), the shop answers with its whole state
 * ({@link State}).
 */
public final class ShopManagerPayload {

    public static final int LOOK = 0;
    /** List an item to sell: its price in TRC, the terminals it is on (empty for every one); the item. */
    public static final int ADD_SELL = 1;
    /** Change the price of the listing at an index: the index, the price. */
    public static final int PRICE_SELL = 2;
    public static final int REMOVE_SELL = 3;
    public static final int ADD_BUY = 4;
    public static final int PRICE_BUY = 5;
    public static final int REMOVE_BUY = 6;
    /** Rename a terminal: its name now, its new name. */
    public static final int RENAME = 7;
    /** Name the shop. */
    public static final int SET_NAME = 8;
    /** Have sales paid into one of this computer's wallets: its path. */
    public static final int SET_PAYOUT = 9;
    /** Have the shop buy with one of this computer's wallets: its path. */
    public static final int SET_BUY_WALLET = 10;

    public static final int NOTE_NONE = 0;
    public static final int NOTE_DONE = 1;
    public static final int NOTE_NAME_TAKEN = 2;
    public static final int NOTE_NO_PRICE = 3;
    public static final int NOTE_NO_ITEM = 4;
    public static final int NOTE_NO_NETWORK = 5;
    public static final int NOTE_NO_TERMINAL = 6;
    /** The shop lists as many items to sell, or to buy, as a shop keeps. */
    public static final int NOTE_FULL = 7;
    /** The computer has no such wallet, or, to buy with, one whose key does not spend from it. */
    public static final int NOTE_NO_WALLET = 8;

    /** A terminal online, out of stock of a listing, or on no network. */
    public static final int ONLINE = 0;
    public static final int OUT_OF_STOCK = 1;
    public static final int MOST_ROWS = 64;
    private static final int MOST_TEXT = 256;
    private static final int MOST_ARGS = 6;

    private ShopManagerPayload() {
    }

    /** Shop Manager on the computer {@code host} asks the shop of its network. */
    public record Ask(IHostAddress host, int action, List<String> args, Optional<StorageKey> item)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Ask> TYPE = typeOf("shop_manager_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    IHostAddress.write(buf, payload.host);
                    buf.writeVarInt(payload.action);
                    writeList(buf, payload.args, ShopManagerPayload::text);
                    buf.writeBoolean(payload.item.isPresent());
                    payload.item.ifPresent(key -> StorageKey.STREAM_CODEC.encode(buf, key));
                },
                buf -> new Ask(IHostAddress.read(buf), buf.readVarInt(), readList(buf, ShopManagerPayload::text),
                        buf.readBoolean() ? Optional.of(StorageKey.STREAM_CODEC.decode(buf)) : Optional.empty()));

        public Ask {
            args = args.stream().limit(MOST_ARGS).map(ShopManagerPayload::clip).toList();
        }

        @Override
        public CustomPacketPayload.Type<Ask> type() {
            return TYPE;
        }
    }

    /**
     * The shop, as its window shows it: its name and its network's, where sales are paid and what it buys with, what
     * its terminals sell and buy, its log, its terminals, the network's items and this computer's wallets to pick,
     * today's takings and the note of the last change.
     */
    public record State(IHostAddress host, boolean linked, String name, String network, String payoutLabel,
                        String payout, String buyLabel, String buyAddress, List<Offer> sells, List<Offer> buys,
                        List<Logged> log, List<Terminal> terminals, List<Stock> stock, List<Wallet> wallets,
                        long soldToday, long boughtToday, int note) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<State> TYPE = typeOf("shop_manager_state");
        public static final StreamCodec<RegistryFriendlyByteBuf, State> STREAM_CODEC = StreamCodec.of(State::write,
                State::read);

        public State {
            sells = List.copyOf(sells);
            buys = List.copyOf(buys);
            log = List.copyOf(log);
            terminals = List.copyOf(terminals);
            stock = List.copyOf(stock);
            wallets = List.copyOf(wallets);
        }

        @Override
        public CustomPacketPayload.Type<State> type() {
            return TYPE;
        }

        private static void write(final RegistryFriendlyByteBuf buf, final State state) {
            IHostAddress.write(buf, state.host);
            buf.writeBoolean(state.linked);
            for (final String text : List.of(state.name, state.network, state.payoutLabel, state.payout,
                    state.buyLabel, state.buyAddress)) {
                text(buf, text);
            }
            for (final List<Offer> offers : List.of(state.sells, state.buys)) {
                writeList(buf, offers, (b, offer) -> {
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(b, offer.icon());
                    b.writeVarLong(offer.price());
                    b.writeVarLong(offer.inStorage());
                    b.writeVarLong(offer.count());
                    text(b, offer.terminals());
                });
            }
            writeList(buf, state.log, (b, logged) -> {
                b.writeVarLong(logged.day());
                b.writeVarLong(logged.time());
                text(b, logged.terminal());
                b.writeBoolean(logged.bought());
                text(b, logged.what());
                b.writeVarLong(logged.amount());
                text(b, logged.address());
            });
            writeList(buf, state.terminals, (b, terminal) -> {
                text(b, terminal.name());
                b.writeVarInt(terminal.x());
                b.writeVarInt(terminal.y());
                b.writeVarInt(terminal.z());
                b.writeVarInt(terminal.sells());
                b.writeVarLong(terminal.today());
                b.writeVarInt(terminal.state());
                text(b, terminal.outOf());
            });
            writeList(buf, state.stock, (b, held) -> {
                StorageKey.STREAM_CODEC.encode(b, held.key());
                b.writeVarLong(held.count());
            });
            writeList(buf, state.wallets, (b, wallet) -> {
                text(b, wallet.path());
                text(b, wallet.label());
                text(b, wallet.address());
            });
            buf.writeVarLong(state.soldToday);
            buf.writeVarLong(state.boughtToday);
            buf.writeVarInt(state.note);
        }

        private static State read(final RegistryFriendlyByteBuf buf) {
            final IHostAddress host = IHostAddress.read(buf);
            final boolean linked = buf.readBoolean();
            final String name = text(buf);
            final String network = text(buf);
            final String payoutLabel = text(buf);
            final String payout = text(buf);
            final String buyLabel = text(buf);
            final String buyAddress = text(buf);
            final Function<RegistryFriendlyByteBuf, Offer> offer = b -> new Offer(
                    ItemStack.OPTIONAL_STREAM_CODEC.decode(b), b.readVarLong(), b.readVarLong(), b.readVarLong(),
                    text(b));
            final List<Offer> sells = readList(buf, offer);
            final List<Offer> buys = readList(buf, offer);
            final List<Logged> log = readList(buf, b -> new Logged(b.readVarLong(), b.readVarLong(), text(b),
                    b.readBoolean(), text(b), b.readVarLong(), text(b)));
            final List<Terminal> terminals = readList(buf, b -> new Terminal(text(b), b.readVarInt(), b.readVarInt(),
                    b.readVarInt(), b.readVarInt(), b.readVarLong(), b.readVarInt(), text(b)));
            final List<Stock> stock = readList(buf, b -> new Stock(StorageKey.STREAM_CODEC.decode(b),
                    b.readVarLong()));
            final List<Wallet> wallets = readList(buf, b -> new Wallet(text(b), text(b), text(b)));
            return new State(host, linked, name, network, payoutLabel, payout, buyLabel, buyAddress, sells, buys, log,
                    terminals, stock, wallets, buf.readVarLong(), buf.readVarLong(), buf.readVarInt());
        }
    }

    /** An item the terminals sell or buy: its picture, its price, how many the network keeps, sold or bought. */
    public record Offer(ItemStack icon, long price, long inStorage, long count, String terminals) {
    }

    /** A line of the log. */
    public record Logged(long day, long time, String terminal, boolean bought, String what, long amount,
                         String address) {
    }

    /**
     * A terminal: its name, where it stands, how many listings it sells, what it took today, how it stands and, out of
     * stock, of what.
     */
    public record Terminal(String name, int x, int y, int z, int sells, long today, int state, String outOf) {
    }

    /** What the network keeps of one item, for a new listing. */
    public record Stock(StorageKey key, long count) {
    }

    /** A wallet of this computer: its path, its name and its address. */
    public record Wallet(String path, String label, String address) {
    }

    static String clip(final String text) {
        return text.length() > MOST_TEXT ? text.substring(0, MOST_TEXT) : text;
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
