/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.shop;

import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.souk.SoukState;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.uuid.NetworkUuid;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * What a Crypto Shop Terminal does with TRC (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"): it sells
 * the shop's items out of the network's storage into its tray, paid at once from the buyer's wallet to the shop's;
 * it buys the items put in its tray at the shop's prices, paid from the shop's buying wallet; and it hands the
 * OpenSouk orders waiting at it to the wallet that paid for them.
 */
public final class ShopTrade {

    /** The tick a day of the game is, for the sales log. */
    public static final long DAY_TICKS = 24_000L;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String STICK = "stick";
    /** The name a phone's wallet goes by at a terminal. */
    public static final String PHONE = "phone";
    private static final List<String> WALLET_FOLDERS = List.of("", "Wallets");

    private ShopTrade() {
    }

    /**
     * The wallet a buyer pays from, or is paid into, at {@code terminal}: the Coldkey in its stick slot, or the first
     * wallet's file on the USB stick there; with nothing in the slot, the wallet of the phone {@code player} holds,
     * tapped on the pad; none else.
     */
    public static Optional<WalletFiles.Wallet> payer(final ServerLevel level,
                                                     final CryptoShopTerminalBlockEntity terminal,
                                                     @Nullable final Player player) {
        final ItemStack stack = terminal.stick().getStackInSlot(0);
        if (stack.isEmpty()) {
            return player == null ? Optional.empty() : phone(level, player);
        }
        final TeracoinChain chain = TeracoinState.of(level.getServer()).chain();
        if (stack.getItem() instanceof ColdkeyItem) {
            final boolean fresh = !stack.has(ComputingComponents.COLDKEY.get());
            final WalletFiles.Wallet wallet = Coldkeys.walletOf(stack, Coldkeys.SCHEME + STICK, chain, RANDOM);
            if (fresh) {
                TeracoinState.of(level.getServer()).setDirty();
                terminal.setChanged();
            }
            return Optional.of(wallet);
        }
        for (final String folder : WALLET_FOLDERS) {
            final List<DiskFilesystem.FileEntry> entries = DiskFilesystem.list(stack, folder,
                    FilesystemKind.HIERARCHICAL);
            for (final DiskFilesystem.FileEntry entry : entries) {
                if (entry.path().toLowerCase(Locale.ROOT).endsWith(WalletFiles.EXTENSION)) {
                    final Optional<WalletFiles.Wallet> wallet = DiskFilesystem.read(stack, entry.path())
                            .flatMap(text -> WalletFiles.parse(entry.path(), text));
                    if (wallet.isPresent()) {
                        return wallet;
                    }
                }
            }
        }
        return Optional.empty();
    }

    /** Whether the wallet the terminal pays from is a Coldkey's, which signs on its button. */
    public static boolean coldkey(final CryptoShopTerminalBlockEntity terminal) {
        return terminal.stick().getStackInSlot(0).getItem() instanceof ColdkeyItem;
    }

    /**
     * Sells the {@code basket} (how many of each of the terminal's listings, in their order) to the stick's wallet,
     * {@code signed} by a Coldkey when it is one: paid, then taken out of the network's storage into the tray.
     */
    public static Result buy(final ServerLevel level, final CryptoShopTerminalBlockEntity terminal,
                             @Nullable final Player player, final List<Integer> basket, final boolean signed) {
        final NetworkUuid network = terminal.network();
        if (network == null) {
            return Result.NO_NETWORK;
        }
        final ShopBook book = ShopsState.of(level.getServer()).book(network.asString());
        if (book.payout().isEmpty()) {
            return Result.NO_SHOP;
        }
        final List<ShopBook.Offer> offers = book.on(terminal.terminalName(), false);
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final List<Line> lines = new ArrayList<>();
        // The whole basket is put in a copy of the tray first: every line of it has to fit beside the others.
        final ItemStackHandler filled = copyOf(terminal.tray());
        final Map<StorageKey, Long> wanted = new HashMap<>();
        long total = 0L;
        for (int i = 0; i < basket.size() && i < offers.size(); i++) {
            final int count = basket.get(i);
            if (count <= 0) {
                continue;
            }
            final Optional<StorageKey> key = SoukItems.decode(offers.get(i).item(), level.registryAccess());
            if (key.isEmpty() || storage.count(key.get()) < wanted.merge(key.get(), (long) count, Long::sum)) {
                return Result.NO_STOCK;
            }
            if (sinkOf(filled).insert(key.get(), count, false) < count) {
                return Result.TRAY_FULL;
            }
            lines.add(new Line(offers.get(i), key.get(), count));
            if (offers.get(i).price() > (Long.MAX_VALUE - total) / count) {
                return Result.TOO_LITTLE;
            }
            total += offers.get(i).price() * count;
        }
        if (lines.isEmpty()) {
            return Result.NOTHING;
        }
        final Optional<WalletFiles.Wallet> wallet = payer(level, terminal, player);
        if (wallet.isEmpty()) {
            return Result.NO_WALLET;
        }
        if (coldkey(terminal) && !signed) {
            return Result.SIGN_ON_COLDKEY;
        }
        if (!takeOut(storage, wanted)) {
            return Result.NO_STOCK;
        }
        final MinecraftServer server = level.getServer();
        final TeracoinState chains = TeracoinState.of(server);
        final long now = server.overworld().getGameTime();
        final long dayTime = server.overworld().getDayTime();
        final TeracoinChain.SendResult sent = chains.chain().send(wallet.get().address(), wallet.get().key(),
                book.payout(), total, "Shop: " + terminal.terminalName(), now, dayTime);
        chains.setDirty();
        if (sent != TeracoinChain.SendResult.SENT) {
            wanted.forEach((key, count) -> putBack(storage, key, count));
            return sent == TeracoinChain.SendResult.TOO_MUCH ? Result.TOO_LITTLE : Result.NO_WALLET;
        }
        for (int slot = 0; slot < filled.getSlots(); slot++) {
            terminal.tray().setStackInSlot(slot, filled.getStackInSlot(slot));
        }
        final List<String> what = new ArrayList<>();
        int items = 0;
        for (final Line line : lines) {
            book.count(false, line.offer().item(), line.count());
            what.add(line.count() + " " + line.key().displayName().getString());
            items += line.count();
        }
        // One line in the log for the whole basket.
        book.log(new ShopBook.Sale(dayTime / DAY_TICKS, dayTime % DAY_TICKS, terminal.terminalName(), false,
                String.join(", ", what), items, total, wallet.get().address()));
        ShopsState.of(server).noteChanges();
        shownOnColdkey(terminal, chains.chain().balance(wallet.get().address()));
        terminal.setChanged();
        return Result.DONE;
    }

    /* The Coldkey in the terminal's slot, if one is, shows what its wallet holds once the trade is done. */
    private static void shownOnColdkey(final CryptoShopTerminalBlockEntity terminal, final long balance) {
        final ItemStack stick = terminal.stick().getStackInSlot(0);
        if (stick.getItem() instanceof ColdkeyItem) {
            // A copy goes back in the slot, so whoever has the terminal's window open is sent the change.
            final ItemStack told = stick.copy();
            if (Coldkeys.saw(told, balance)) {
                terminal.stick().setStackInSlot(0, told);
            }
        }
    }

    /**
     * Buys what the tray holds that the shop buys, at its prices, paid from the shop's buying wallet into the stick's
     * wallet: the items go into the network's storage, what it has no room for and what the shop does not buy stay.
     */
    public static Result sell(final ServerLevel level, final CryptoShopTerminalBlockEntity terminal,
                              @Nullable final Player player) {
        final NetworkUuid network = terminal.network();
        if (network == null) {
            return Result.NO_NETWORK;
        }
        final MinecraftServer server = level.getServer();
        final ShopBook book = ShopsState.of(server).book(network.asString());
        if (book.buyAddress().isEmpty()) {
            return Result.NO_SHOP;
        }
        final Optional<WalletFiles.Wallet> wallet = payer(level, terminal, player);
        if (wallet.isEmpty()) {
            return Result.NO_WALLET;
        }
        final long worth = worth(level, terminal, book);
        if (worth <= 0L) {
            return Result.NOTHING;
        }
        final TeracoinState chains = TeracoinState.of(server);
        // Its key is tried before anything is taken: a shop whose wallet cannot sign pays nobody.
        if (!chains.chain().owns(book.buyAddress(), book.buyKey())
                || !Coin.TRC.valid(wallet.get().address()) || chains.chain().balance(book.buyAddress()) < worth) {
            return Result.SHOP_CANNOT_PAY;
        }
        final NetworkStorage storage = NetworkStorage.of(level, network);
        long total = 0L;
        int items = 0;
        final List<String> what = new ArrayList<>();
        final FieldItemHandler tray = terminal.tray();
        for (int slot = 0; slot < tray.getSlots(); slot++) {
            final ItemStack stack = tray.getStackInSlot(slot);
            final ShopBook.Offer offer = stack.isEmpty() ? null : buyOffer(level, terminal, book, stack);
            if (offer == null) {
                continue;
            }
            final int stored = storage.insert(stack.copy());
            if (stored <= 0) {
                continue;
            }
            tray.extractItem(slot, stored, false);
            total += offer.price() * stored;
            items += stored;
            what.add(stored + " " + stack.getHoverName().getString());
            book.count(true, offer.item(), stored);
        }
        if (total <= 0L) {
            return Result.NO_STOCK;
        }
        final long now = server.overworld().getGameTime();
        final long dayTime = server.overworld().getDayTime();
        chains.chain().send(book.buyAddress(), book.buyKey(), wallet.get().address(), total,
                "Shop: " + terminal.terminalName(), now, dayTime);
        chains.setDirty();
        book.log(new ShopBook.Sale(dayTime / DAY_TICKS, dayTime % DAY_TICKS, terminal.terminalName(), true,
                String.join(", ", what), items, total, wallet.get().address()));
        ShopsState.of(server).noteChanges();
        shownOnColdkey(terminal, chains.chain().balance(wallet.get().address()));
        terminal.setChanged();
        return Result.DONE;
    }

    /** What the tray's items the shop buys are worth at its prices, in units of TRC. */
    public static long worth(final ServerLevel level, final CryptoShopTerminalBlockEntity terminal,
                             final ShopBook book) {
        long total = 0L;
        for (int slot = 0; slot < terminal.tray().getSlots(); slot++) {
            final ItemStack stack = terminal.tray().getStackInSlot(slot);
            final ShopBook.Offer offer = stack.isEmpty() ? null : buyOffer(level, terminal, book, stack);
            if (offer != null) {
                total += offer.price() * stack.getCount();
            }
        }
        return total;
    }

    /** The OpenSouk orders waiting at {@code terminal} for the wallet on its stick, oldest first. */
    public static List<Waiting> waiting(final ServerLevel level, final CryptoShopTerminalBlockEntity terminal,
                                        @Nullable final Player player) {
        final NetworkUuid network = terminal.network();
        // An address is anybody's to write down: only the wallet whose key spends from it is given what it paid for.
        final Optional<WalletFiles.Wallet> wallet = payer(level, terminal, player).filter(found ->
                TeracoinState.of(level.getServer()).chain().owns(found.address(), found.key()));
        if (network == null || wallet.isEmpty()) {
            return List.of();
        }
        final List<Waiting> out = new ArrayList<>();
        for (final SoukSite site : SoukState.of(level.getServer()).sites()) {
            final Optional<SoukService.Site> up = SoukService.byId(level.getServer(), site.id());
            if (up.isEmpty() || !up.get().network().equals(network)) {
                continue;
            }
            for (final SoukSite.Order order : site.ordersAt(terminal.terminalName())) {
                final SoukSite.Listing listing = site.listing(order.listing());
                if (listing != null && order.paidFrom().equals(wallet.get().address())) {
                    out.add(new Waiting(site.id(), order.id(), order.title(), listing.item(), listing.count()));
                }
            }
        }
        return out;
    }

    /** Hands the OpenSouk order {@code order} of the site {@code site} out into the tray. */
    public static Result collect(final ServerLevel level, final CryptoShopTerminalBlockEntity terminal,
                                 @Nullable final Player player, final String site, final int order) {
        for (final Waiting waiting : waiting(level, terminal, player)) {
            if (!waiting.site().equals(site) || waiting.order() != order) {
                continue;
            }
            final Optional<StorageKey> key = SoukItems.decode(waiting.item(), level.registryAccess());
            final NetworkUuid network = terminal.network();
            if (key.isEmpty() || network == null) {
                return Result.NO_STOCK;
            }
            final ItemStackHandler filled = copyOf(terminal.tray());
            if (sinkOf(filled).insert(key.get(), waiting.count(), false) < waiting.count()) {
                return Result.TRAY_FULL;
            }
            if (!takeOut(NetworkStorage.of(level, network), Map.of(key.get(), (long) waiting.count()))) {
                return Result.NO_STOCK;
            }
            for (int slot = 0; slot < filled.getSlots(); slot++) {
                terminal.tray().setStackInSlot(slot, filled.getStackInSlot(slot));
            }
            SoukState.of(level.getServer()).site(site).delivered(order, terminal.terminalName());
            SoukState.of(level.getServer()).noteChanges();
            terminal.setChanged();
            return Result.DONE;
        }
        return Result.NOT_FOR_YOU;
    }

    /* The wallet of the phone in either of {@code player}'s hands, or none. */
    private static Optional<WalletFiles.Wallet> phone(final ServerLevel level, final Player player) {
        for (final InteractionHand hand : InteractionHand.values()) {
            final UUID id = Portables.id(player.getItemInHand(hand));
            final PortableState state = id == null ? null : PortableDevices.get(level.getServer()).find(id);
            if (state != null && !state.walletAddress().isEmpty()) {
                return Optional.of(new WalletFiles.Wallet(PHONE, PHONE, state.walletAddress(), state.walletKey()));
            }
        }
        return Optional.empty();
    }

    /* The offer of the shop buying {@code stack} at this terminal, or null when it does not. */
    private static ShopBook.Offer buyOffer(final ServerLevel level, final CryptoShopTerminalBlockEntity terminal,
                                           final ShopBook book, final ItemStack stack) {
        final String item = SoukItems.encode(StorageKey.of(stack), level.registryAccess());
        for (final ShopBook.Offer offer : book.on(terminal.terminalName(), true)) {
            if (offer.item().equals(item)) {
                return offer;
            }
        }
        return null;
    }

    /*
     * Takes all of {@code wanted} out of the network's storage, or none of it: what a store there would not give up,
     * whatever it said it held, is no sale.
     */
    private static boolean takeOut(final NetworkStorage storage, final Map<StorageKey, Long> wanted) {
        final Map<StorageKey, Long> taken = new LinkedHashMap<>();
        for (final Map.Entry<StorageKey, Long> one : wanted.entrySet()) {
            final long got = storage.select(one.getKey(), one.getValue(), (key, amount, simulate) -> amount);
            taken.put(one.getKey(), got);
            if (got < one.getValue()) {
                taken.forEach((key, count) -> putBack(storage, key, count));
                return false;
            }
        }
        return true;
    }

    private static void putBack(final NetworkStorage storage, final StorageKey key, final long count) {
        long left = count;
        while (left > 0L) {
            final int chunk = (int) Math.min(left, key.stack(1).getMaxStackSize());
            if (storage.insert(key.stack(chunk)) <= 0) {
                return;
            }
            left -= chunk;
        }
    }

    private static ItemStackHandler copyOf(final FieldItemHandler tray) {
        final ItemStackHandler copy = new ItemStackHandler(tray.getSlots());
        for (int slot = 0; slot < tray.getSlots(); slot++) {
            copy.setStackInSlot(slot, tray.getStackInSlot(slot).copy());
        }
        return copy;
    }

    /* A tray as a place items are handed out into. */
    private static IDataSink sinkOf(final ItemStackHandler tray) {
        return (key, amount, simulate) -> {
            if (!key.isItem()) {
                return 0L;
            }
            final int most = key.stack(1).getMaxStackSize();
            long left = amount;
            for (int slot = 0; slot < tray.getSlots() && left > 0L; slot++) {
                final int chunk = (int) Math.min(left, most);
                final ItemStack rest = tray.insertItem(slot, key.stack(chunk), simulate);
                left -= chunk - rest.getCount();
            }
            return amount - left;
        };
    }

    /** What came of a trade, with the id the window is told it by; 0 is left for no trade yet. */
    public enum Result implements IStableId {
        DONE(1),
        /** The terminal's back has no data cable. */
        NO_NETWORK(2),
        /** Shop Manager has not set where sales are paid, or the wallet it buys from. */
        NO_SHOP(3),
        /** No wallet in the stick slot. */
        NO_WALLET(4),
        SIGN_ON_COLDKEY(5),
        /** The wallet holds less than the basket costs. */
        TOO_LITTLE(6),
        NO_STOCK(7),
        /** The tray has no room: take what is in it first. */
        TRAY_FULL(8),
        NOTHING(9),
        /** The shop's buying wallet holds less than the items are worth. */
        SHOP_CANNOT_PAY(10),
        NOT_FOR_YOU(11),
        /** The shop took off or priced again a listing in the basket since the buyer picked it: nothing is paid. */
        CHANGED(12);

        private final int id;

        private static final StableIds<Result> IDS = StableIds.of(Result.class);

        Result(final int id) {
            this.id = id;
        }

        /** The result that declares {@code id}, or null when none does: no trade yet. */
        @Nullable
        public static Result find(final int id) {
            return IDS.find(id);
        }

        @Override
        public int id() {
            return id;
        }
    }

    /** An OpenSouk order waiting at a terminal: its site, its number, its title, its items and how many. */
    public record Waiting(String site, int order, String title, String item, int count) {
    }

    /* One line of a basket: the offer, its item, and how many. */
    private record Line(ShopBook.Offer offer, StorageKey key, int count) {
    }
}
