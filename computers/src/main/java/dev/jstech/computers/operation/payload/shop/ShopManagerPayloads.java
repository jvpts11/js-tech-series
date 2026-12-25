/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.shop;

import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.computers.client.os.ShopManagerApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.shop.ShopBook;
import dev.jstech.computers.shop.ShopTerminals;
import dev.jstech.computers.shop.ShopTrade;
import dev.jstech.computers.shop.ShopsState;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The server's side of Shop Manager (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"): the shop is its
 * computer's network's, what it sells and buys kept by the world, its terminals found where they stand.
 */
public final class ShopManagerPayloads {

    private static final int MOST_STOCK = 48;

    private ShopManagerPayloads() {
    }

    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, ShopManagerPayload.Ask.TYPE, ShopManagerPayload.Ask.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(ShopManagerPayload.Ask::host,
                        asked -> asked.action() == ShopManagerPayload.LOOK), ShopManagerPayloads::handle);
        registrar.playToClient(ShopManagerPayload.State.TYPE, ShopManagerPayload.State.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ShopManagerApp.accept(payload)));
    }

    /** Does what {@code ask} asks, and the shop's state after; null when the computer asking is gone. */
    @Nullable
    public static ShopManagerPayload.State answer(final ShopManagerPayload.Ask ask, final ServerLevel level) {
        if (!(Hosts.at(level, ask.host()) instanceof IOsHost machine)) {
            return null;
        }
        final NetworkUuid network = machine.networkUuid();
        if (network == null) {
            return none(ask, ShopManagerPayload.NOTE_NO_NETWORK);
        }
        final ShopsState shops = ShopsState.of(level.getServer());
        final ShopBook book = shops.book(network.asString());
        final int note = act(level, machine, network, book, ask);
        shops.noteChanges();
        return state(level, machine, network, book, ask, note);
    }

    private static void handle(final ShopManagerPayload.Ask ask, final ServerPlayer player, final ServerLevel level) {
        final ShopManagerPayload.State state = answer(ask, level);
        if (state != null) {
            PacketDistributor.sendToPlayer(player, state);
        }
    }

    private static int act(final ServerLevel level, final IOsHost machine, final NetworkUuid network,
                           final ShopBook book, final ShopManagerPayload.Ask ask) {
        return switch (ask.action()) {
            case ShopManagerPayload.ADD_SELL, ShopManagerPayload.ADD_BUY -> {
                final long price = Trc.parse(arg(ask, 0));
                if (ask.item().isEmpty()) {
                    yield ShopManagerPayload.NOTE_NO_ITEM;
                }
                if (price <= 0L) {
                    yield ShopManagerPayload.NOTE_NO_PRICE;
                }
                final boolean buying = ask.action() == ShopManagerPayload.ADD_BUY;
                final String item = SoukItems.encode(ask.item().get(), level.registryAccess());
                yield book.offer(buying, item, price, terminals(arg(ask, 1))) ? ShopManagerPayload.NOTE_DONE
                        : notListed(book, buying, item);
            }
            case ShopManagerPayload.PRICE_SELL, ShopManagerPayload.PRICE_BUY -> {
                final boolean buying = ask.action() == ShopManagerPayload.PRICE_BUY;
                final List<ShopBook.Offer> offers = buying ? book.buys() : book.sells();
                final int index = number(arg(ask, 0));
                final long price = Trc.parse(arg(ask, 1));
                if (index < 0 || index >= offers.size() || price <= 0L) {
                    yield ShopManagerPayload.NOTE_NO_PRICE;
                }
                book.offer(buying, offers.get(index).item(), price, offers.get(index).terminals());
                yield ShopManagerPayload.NOTE_DONE;
            }
            case ShopManagerPayload.REMOVE_SELL, ShopManagerPayload.REMOVE_BUY -> {
                final boolean buying = ask.action() == ShopManagerPayload.REMOVE_BUY;
                final List<ShopBook.Offer> offers = buying ? book.buys() : book.sells();
                final int index = number(arg(ask, 0));
                yield index >= 0 && index < offers.size() && book.remove(buying, offers.get(index).item())
                        ? ShopManagerPayload.NOTE_DONE : ShopManagerPayload.NOTE_NO_ITEM;
            }
            case ShopManagerPayload.RENAME -> rename(level, network, book, arg(ask, 0), arg(ask, 1));
            case ShopManagerPayload.SET_NAME -> {
                book.setName(arg(ask, 0));
                yield ShopManagerPayload.NOTE_DONE;
            }
            case ShopManagerPayload.SET_PAYOUT, ShopManagerPayload.SET_BUY_WALLET -> {
                final Optional<WalletFiles.Wallet> wallet = wallet(level, machine, arg(ask, 0));
                // The shop pays from its buying wallet by itself: one whose key does not spend from it never could.
                if (wallet.isEmpty() || ask.action() == ShopManagerPayload.SET_BUY_WALLET
                        && !TeracoinState.of(level.getServer()).chain().owns(wallet.get().address(),
                                wallet.get().key())) {
                    yield ShopManagerPayload.NOTE_NO_WALLET;
                }
                final String label = label(wallet.get());
                if (ask.action() == ShopManagerPayload.SET_PAYOUT) {
                    book.setPayout(wallet.get().address(), label);
                } else {
                    book.setBuyWallet(wallet.get().address(), wallet.get().key(), label);
                }
                yield ShopManagerPayload.NOTE_DONE;
            }
            default -> ShopManagerPayload.NOTE_NONE;
        };
    }

    /*
     * Renames the terminal of the network called {@code from} to {@code to}, a name no other of them has. A listing
     * says which terminals it is on by their names, so the listings on this one follow it: left with the old name they
     * would be on none, until another terminal took that name.
     */
    private static int rename(final ServerLevel level, final NetworkUuid network, final ShopBook book,
                              final String from, final String to) {
        final String named = to.trim();
        final CryptoShopTerminalBlockEntity terminal = ShopTerminals.of(level).named(network, from);
        if (terminal == null) {
            return ShopManagerPayload.NOTE_NO_TERMINAL;
        }
        final CryptoShopTerminalBlockEntity other = ShopTerminals.of(level).named(network, named);
        if (named.isEmpty() || named.length() > ShopBook.NAME_MOST || other != null && other != terminal) {
            return ShopManagerPayload.NOTE_NAME_TAKEN;
        }
        final String was = terminal.terminalName().toLowerCase(Locale.ROOT);
        terminal.rename(named);
        follow(book, false, was, named.toLowerCase(Locale.ROOT));
        follow(book, true, was, named.toLowerCase(Locale.ROOT));
        return ShopManagerPayload.NOTE_DONE;
    }

    /* Puts the terminal's new name in the place of its old one on every listing that names it. */
    private static void follow(final ShopBook book, final boolean buying, final String was, final String now) {
        for (final ShopBook.Offer offer : buying ? book.buys() : book.sells()) {
            final Set<String> on = new HashSet<>();
            for (final String terminal : offer.terminals()) {
                on.add(terminal.equalsIgnoreCase(was) ? now : terminal);
            }
            if (!on.equals(offer.terminals())) {
                book.offer(buying, offer.item(), offer.price(), on);
            }
        }
    }

    /* Why the book did not take a listing of {@code item}: it lists as many as it keeps, or there is no such item. */
    private static int notListed(final ShopBook book, final boolean buying, final String item) {
        final int listed = (buying ? book.buys() : book.sells()).size();
        return !item.isBlank() && listed >= ShopBook.MOST_OFFERS ? ShopManagerPayload.NOTE_FULL
                : ShopManagerPayload.NOTE_NO_ITEM;
    }

    private static ShopManagerPayload.State state(final ServerLevel level, final IOsHost machine,
                                                  final NetworkUuid network, final ShopBook book,
                                                  final ShopManagerPayload.Ask ask, final int note) {
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final List<ShopManagerPayload.Offer> sells = offers(level, storage, book.sells());
        final List<ShopManagerPayload.Offer> buys = offers(level, storage, book.buys());
        final List<ShopManagerPayload.Logged> log = new ArrayList<>();
        for (final ShopBook.Sale sale : book.log()) {
            log.add(new ShopManagerPayload.Logged(sale.day(), sale.time(), sale.terminal(), sale.bought(), sale.what(),
                    sale.amount(), sale.address()));
        }
        final long day = level.getServer().overworld().getDayTime() / ShopTrade.DAY_TICKS;
        final List<ShopManagerPayload.Terminal> terminals = new ArrayList<>();
        for (final CryptoShopTerminalBlockEntity terminal : ShopTerminals.of(level).on(network)) {
            final BlockPos pos = terminal.getBlockPos();
            final List<ShopBook.Offer> on = book.on(terminal.terminalName(), false);
            String out = "";
            for (final ShopBook.Offer offer : on) {
                final Optional<StorageKey> key = SoukItems.decode(offer.item(), level.registryAccess());
                if (key.isPresent() && storage.count(key.get()) <= 0L) {
                    out = key.get().displayName().getString();
                    break;
                }
            }
            terminals.add(new ShopManagerPayload.Terminal(terminal.terminalName(), pos.getX(), pos.getY(), pos.getZ(),
                    on.size() == book.sells().size() ? -1 : on.size(), book.day(day, terminal.terminalName()).sold(),
                    out.isEmpty() ? ShopManagerPayload.ONLINE : ShopManagerPayload.OUT_OF_STOCK, out));
        }
        final List<ShopManagerPayload.Stock> stock = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> held : storage.query().entrySet()) {
            if (held.getKey().isItem()) {
                stock.add(new ShopManagerPayload.Stock(held.getKey(), held.getValue()));
            }
        }
        stock.sort(Comparator.comparingLong(ShopManagerPayload.Stock::count).reversed());
        final List<ShopManagerPayload.Wallet> wallets = new ArrayList<>();
        final FileService files = machine.services() == null ? null : machine.services().files();
        if (files != null) {
            for (final WalletFiles.Wallet wallet : WalletPayloads.all(files, machine,
                    TeracoinState.of(level.getServer()))) {
                wallets.add(new ShopManagerPayload.Wallet(wallet.path(), label(wallet), wallet.address()));
            }
        }
        final ShopBook.Day today = book.day(day, null);
        return new ShopManagerPayload.State(ask.host(), true, book.name(),
                NetworkNames.of(level.getServer(), network).orElse(ShortId.of(network.asString())), book.payoutLabel(),
                book.payout(), book.buyLabel(), book.buyAddress(), sells, buys, log, terminals,
                stock.size() > MOST_STOCK ? stock.subList(0, MOST_STOCK) : stock, wallets, today.sold(),
                today.bought(), note);
    }

    private static ShopManagerPayload.State none(final ShopManagerPayload.Ask ask, final int note) {
        return new ShopManagerPayload.State(ask.host(), false, "", "", "", "", "", "", List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), 0L, 0L, note);
    }

    private static List<ShopManagerPayload.Offer> offers(final ServerLevel level, final NetworkStorage storage,
                                                         final List<ShopBook.Offer> offers) {
        final List<ShopManagerPayload.Offer> out = new ArrayList<>();
        for (final ShopBook.Offer offer : offers) {
            final Optional<StorageKey> key = SoukItems.decode(offer.item(), level.registryAccess());
            out.add(new ShopManagerPayload.Offer(key.map(found -> found.stack(1)).orElse(ItemStack.EMPTY),
                    offer.price(), key.map(storage::count).orElse(0L), offer.count(),
                    String.join(", ", offer.terminals())));
        }
        return out;
    }

    /* The terminals a listing is on, as typed: names apart by commas, none (or "all") for every one. */
    private static Set<String> terminals(final String typed) {
        final Set<String> out = new HashSet<>();
        for (final String name : typed.split(",")) {
            final String clean = name.trim().toLowerCase(Locale.ROOT);
            if (!clean.isEmpty() && !"all".equals(clean)) {
                out.add(clean);
            }
        }
        return out;
    }

    private static Optional<WalletFiles.Wallet> wallet(final ServerLevel level, final IOsHost machine,
                                                       final String path) {
        final FileService files = machine.services() == null ? null : machine.services().files();
        return files == null || path.isBlank() ? Optional.empty()
                : WalletPayloads.read(machine, files, path, TeracoinState.of(level.getServer()));
    }

    /* A wallet's name as Shop Manager shows it: its file's name, or a Coldkey's. */
    private static String label(final WalletFiles.Wallet wallet) {
        return Coldkeys.names(wallet.path()) ? wallet.file() : wallet.file().endsWith(WalletFiles.EXTENSION)
                ? wallet.file() : wallet.file() + WalletFiles.EXTENSION;
    }

    private static String arg(final ShopManagerPayload.Ask ask, final int index) {
        return index < ask.args().size() ? ask.args().get(index) : "";
    }

    private static int number(final String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (final NumberFormatException notANumber) {
            return -1;
        }
    }
}
