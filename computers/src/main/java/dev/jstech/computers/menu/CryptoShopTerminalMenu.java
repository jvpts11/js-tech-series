/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.computers.gui.layout.CryptoShopTerminalLayout;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.shop.ShopBook;
import dev.jstech.computers.shop.ShopTrade;
import dev.jstech.computers.shop.ShopsState;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuValidity;
import dev.jstech.core.menu.PlayerSlots;
import dev.jstech.core.menu.SlotGroup;
import dev.jstech.core.menu.SyncedValue;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * The Crypto Shop Terminal's window (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"): its tabs (what
 * it sells, what it buys, what waits for an OpenSouk buyer), the basket the player fills, kept on the server, and its
 * tray and stick slot. What the window shows travels as one value, worked out on the server a few times a second.
 */
public final class CryptoShopTerminalMenu extends CoreMenu {

    private final CryptoShopTerminalBlockEntity terminal;
    /* Who looks at the window: the phone in their hand pays when the stick slot is empty. */
    private final Player viewer;
    /*
     * What the buyer picked, by the item's saved form, at the price shown as it was picked: by its place in the list, a
     * listing taken off or priced again while someone buys would sell another thing, or at a price never shown.
     */
    private final Map<String, Picked> basket = new HashMap<>();
    private final SyncedValue<View> view;
    /* What the rows of the buying tab stand for, in their order, as the window was last told of them. */
    private List<ShopBook.Offer> shown = List.of();
    private int tab;
    private int note;
    private View cached = View.EMPTY;
    private long nextLook;

    public static final int TAB_BUY = 0;
    public static final int TAB_SELL = 1;
    public static final int TAB_COLLECT = 2;
    public static final int BUTTON_TAB = 0;
    public static final int BUTTON_PAY = 3;
    public static final int BUTTON_SELL = 4;
    public static final int BUTTON_CLEAR = 5;
    /** Pay, the Coldkey's right button pressed. */
    public static final int BUTTON_SIGN = 6;
    public static final int BUTTON_ADD = 100;
    public static final int BUTTON_LESS = 200;
    public static final int BUTTON_COLLECT = 300;
    /** The most of one listing a basket takes. */
    public static final int MOST_IN_BASKET = 64;
    private static final long LOOK_TICKS = 5L;
    private static final Picked NONE_PICKED = new Picked(0L, 0);

    public CryptoShopTerminalMenu(final int containerId, final Inventory inventory,
                                  final CryptoShopTerminalBlockEntity terminal) {
        super(ComputingMenus.CRYPTO_SHOP_TERMINAL_MENU.get(), containerId, inventory,
                MenuValidity.blockEntity(terminal));
        this.terminal = terminal;
        this.viewer = inventory.player;
        final GuiLayout layout = CryptoShopTerminalLayout.layout();
        final Slot[] tray = new Slot[CryptoShopTerminalLayout.TRAY];
        for (int i = 0; i < tray.length; i++) {
            final GuiLayout.SlotPosition at = layout.slotAt("tray_" + i);
            tray[i] = new SlotItemHandler(terminal.tray(), i, at.x(), at.y()) {
                @Override
                public boolean mayPlace(final ItemStack stack) {
                    // The tray takes what is sold to the shop; what the shop sells only comes out of it.
                    return tab() == TAB_SELL;
                }
            };
        }
        final SlotGroup trayGroup = slots(tray);
        final SlotGroup stickGroup = slots(slot(terminal.stick(), 0, layout.slotAt("stick")));
        final PlayerSlots inventorySlots = playerInventory(inventory, layout.playerInventoryAt());
        shiftClick(trayGroup, inventorySlots.all());
        shiftClick(stickGroup, inventorySlots.all());
        shiftClick(inventorySlots.all(), stickGroup, trayGroup);
        view = synced("view", View.STREAM_CODEC, View.EMPTY, this::look);
        for (int i = 0; i < 3; i++) {
            final int chosen = i;
            button(BUTTON_TAB + i, player -> {
                tab = chosen;
                basket.clear();
                // The rows of the tab before are nobody's to click any more: the new one's are worked out at once.
                shown = List.of();
                nextLook = 0L;
                note = 0;
            });
        }
        button(BUTTON_CLEAR, player -> basket.clear());
        button(BUTTON_PAY, player -> buy(player, false));
        button(BUTTON_SIGN, player -> buy(player, true));
        button(BUTTON_SELL, player -> trade(player, ShopTrade.sell(serverLevel(player), terminal, player)));
        for (int i = 0; i < ShopBook.MOST_OFFERS; i++) {
            final int chosen = i;
            button(BUTTON_ADD + i, player -> pick(chosen, 1));
            button(BUTTON_LESS + i, player -> pick(chosen, -1));
            button(BUTTON_COLLECT + i, player -> collect(player, chosen));
        }
    }

    /** Opens the window of the terminal at {@code pos} for {@code player}, on the server. */
    public static InteractionResult open(final Level level, final BlockPos pos, final Player player,
                                         final Component title) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof CryptoShopTerminalBlockEntity terminal) {
            serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new CryptoShopTerminalMenu(id,
                    inventory, terminal), title), buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** The client's menu, on its own copy of the terminal standing where the server said. */
    public static CryptoShopTerminalMenu fromNetwork(final int containerId, final Inventory inventory,
                                                     final RegistryFriendlyByteBuf buf) {
        final BlockPos pos = buf.readBlockPos();
        final BlockEntity there = inventory.player.level().getBlockEntity(pos);
        if (!(there instanceof CryptoShopTerminalBlockEntity terminal)) {
            throw new IllegalStateException("a menu was opened on a Crypto Shop Terminal at " + pos
                    + " the client does not have");
        }
        return new CryptoShopTerminalMenu(containerId, inventory, terminal);
    }

    public CryptoShopTerminalBlockEntity terminal() {
        return terminal;
    }

    /** What the window shows, as the server last sent it. */
    public View view() {
        return view.get();
    }

    /** The tab shown: on the server the menu's, on the client what the server said. */
    public int tab() {
        return onClient() ? view.get().tab() : tab;
    }

    /* One more of what row {@code row} of the list shows in the basket, or with {@code change} -1 one fewer. */
    private void pick(final int row, final int change) {
        if (row >= shown.size()) {
            return;
        }
        final ShopBook.Offer offer = shown.get(row);
        final Picked had = basket.getOrDefault(offer.item(), new Picked(offer.price(), 0));
        final int count = Math.clamp(had.count() + change, 0, MOST_IN_BASKET);
        if (count == 0) {
            basket.remove(offer.item());
        } else {
            basket.put(offer.item(), new Picked(had.price(), count));
        }
    }

    private void buy(final Player player, final boolean signed) {
        final ServerLevel level = serverLevel(player);
        final NetworkUuid network = terminal.network();
        final List<ShopBook.Offer> offers = network == null ? List.of()
                : ShopsState.of(level.getServer()).book(network.asString()).on(terminal.terminalName(), false);
        if (network != null && !asPicked(offers)) {
            trade(player, ShopTrade.Result.CHANGED);
            return;
        }
        final ShopTrade.Result result = ShopTrade.buy(level, terminal, player, counts(offers), signed);
        if (result == ShopTrade.Result.DONE) {
            basket.clear();
        }
        trade(player, result);
    }

    /*
     * Whether the shop, offering {@code offers} now, still sells everything in the basket at the price it was picked
     * at. What it does not is put right in the basket, so the buyer sees it gone or at its price now and pays again,
     * or not.
     */
    private boolean asPicked(final List<ShopBook.Offer> offers) {
        final Map<String, Long> prices = new HashMap<>();
        offers.forEach(offer -> prices.put(offer.item(), offer.price()));
        boolean same = true;
        for (final String item : List.copyOf(basket.keySet())) {
            final Picked picked = basket.get(item);
            final Long price = prices.get(item);
            if (price == null) {
                basket.remove(item);
                same = false;
            } else if (price != picked.price()) {
                basket.put(item, new Picked(price, picked.count()));
                same = false;
            }
        }
        return same;
    }

    /* How many of each of {@code offers} the basket holds, in their order. */
    private List<Integer> counts(final List<ShopBook.Offer> offers) {
        final List<Integer> out = new ArrayList<>(offers.size());
        for (final ShopBook.Offer offer : offers) {
            out.add(basket.getOrDefault(offer.item(), NONE_PICKED).count());
        }
        return out;
    }

    private void collect(final Player player, final int index) {
        final List<ShopTrade.Waiting> waiting = ShopTrade.waiting(serverLevel(player), terminal, player);
        trade(player, index < waiting.size() ? ShopTrade.collect(serverLevel(player), terminal, player,
                waiting.get(index).site(), waiting.get(index).order()) : ShopTrade.Result.NOT_FOR_YOU);
    }

    private void trade(final Player player, final ShopTrade.Result result) {
        note = result.id();
        nextLook = 0L;
    }

    /* What the window shows, worked out again a few times a second. */
    private View look() {
        if (!(terminal.getLevel() instanceof ServerLevel level)) {
            return View.EMPTY;
        }
        if (level.getGameTime() < nextLook) {
            return cached.withBasket(counts(shown), tab, note);
        }
        nextLook = level.getGameTime() + LOOK_TICKS;
        shown = List.of();
        final NetworkUuid network = terminal.network();
        final ShopBook book = network == null ? null : ShopsState.of(level.getServer()).book(network.asString());
        final List<Row> rows = new ArrayList<>();
        long sellWorth = 0L;
        if (book != null) {
            if (tab == TAB_COLLECT) {
                for (final ShopTrade.Waiting waiting : ShopTrade.waiting(level, terminal, viewer)) {
                    final ItemStack icon = SoukItems.decode(waiting.item(), level.registryAccess())
                            .map(key -> key.stack(1)).orElse(ItemStack.EMPTY);
                    rows.add(new Row(icon, waiting.title(), 0L, waiting.count()));
                }
            } else {
                final NetworkStorage storage = NetworkStorage.of(level, network);
                final List<ShopBook.Offer> offers = book.on(terminal.terminalName(), tab == TAB_SELL);
                if (tab == TAB_BUY) {
                    shown = offers;
                }
                for (final ShopBook.Offer offer : offers) {
                    final Optional<StorageKey> key = SoukItems.decode(offer.item(), level.registryAccess());
                    final ItemStack icon = key.map(found -> found.stack(1)).orElse(ItemStack.EMPTY);
                    rows.add(new Row(icon, icon.getHoverName().getString(), offer.price(),
                            key.map(storage::count).orElse(0L)));
                }
            }
            sellWorth = ShopTrade.worth(level, terminal, book);
        }
        final Optional<WalletFiles.Wallet> payer = ShopTrade.payer(level, terminal, viewer);
        final long balance = payer.map(wallet -> TeracoinState.of(level.getServer()).chain().balance(
                wallet.address())).orElse(0L);
        final long day = level.getServer().overworld().getDayTime() / ShopTrade.DAY_TICKS;
        final ShopBook.Day today = book == null ? new ShopBook.Day(0L, 0L, 0L) : book.day(day, terminal.terminalName());
        cached = new View(tab, book == null ? "" : book.name(), terminal.terminalName(),
                network == null ? "" : NetworkNames.of(level.getServer(), network).orElse(ShortId.of(
                        network.asString())),
                network != null, rows, counts(shown), payer.map(WalletFiles.Wallet::file).orElse(""), balance,
                ShopTrade.coldkey(terminal), today.items(), today.sold(), sellWorth, note);
        return cached;
    }

    private static ServerLevel serverLevel(final Player player) {
        return (ServerLevel) player.level();
    }

    /* How many of a listing are in the basket, and the price it was shown at as the first was put there. */
    private record Picked(long price, int count) {
    }

    /** A row of the list: the item's picture, its name or an order's title, its price, and how many are left. */
    public record Row(ItemStack icon, String name, long price, long left) {
    }

    /**
     * What the window shows: the tab, the shop's and the terminal's names and the network's, whether it is on one,
     * the rows, the basket, the wallet on the stick and its balance (and whether it is a Coldkey), today's sold items
     * and TRC, what the tray's items are worth to the shop, and the note of the last trade (0 for none, else the id
     * of its {@link ShopTrade.Result}).
     */
    public record View(int tab, String shop, String terminal, String network, boolean linked, List<Row> rows,
                       List<Integer> basket, String wallet, long balance, boolean coldkey, long soldItems,
                       long soldTrc, long sellWorth, int note) {

        public static final View EMPTY = new View(TAB_BUY, "", "", "", false, List.of(), List.of(), "", 0L, false,
                0L, 0L, 0L, 0);
        private static final int MOST_TEXT = 128;
        public static final StreamCodec<RegistryFriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of(View::write,
                View::read);

        public View {
            rows = List.copyOf(rows);
            basket = List.copyOf(basket);
        }

        View withBasket(final List<Integer> now, final int shown, final int noted) {
            return new View(shown, shop, terminal, network, linked, rows, now, wallet, balance, coldkey, soldItems,
                    soldTrc, sellWorth, noted);
        }

        private static void write(final RegistryFriendlyByteBuf buf, final View view) {
            buf.writeVarInt(view.tab);
            buf.writeUtf(view.shop, MOST_TEXT);
            buf.writeUtf(view.terminal, MOST_TEXT);
            buf.writeUtf(view.network, MOST_TEXT);
            buf.writeBoolean(view.linked);
            final int rows = Math.min(ShopBook.MOST_OFFERS, view.rows.size());
            buf.writeVarInt(rows);
            for (int i = 0; i < rows; i++) {
                final Row row = view.rows.get(i);
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, row.icon());
                buf.writeUtf(row.name().length() > MOST_TEXT ? row.name().substring(0, MOST_TEXT) : row.name(),
                        MOST_TEXT);
                buf.writeVarLong(row.price());
                buf.writeVarLong(row.left());
            }
            final int lines = Math.min(ShopBook.MOST_OFFERS, view.basket.size());
            buf.writeVarInt(lines);
            for (int i = 0; i < lines; i++) {
                buf.writeVarInt(view.basket.get(i));
            }
            buf.writeUtf(view.wallet, MOST_TEXT);
            buf.writeVarLong(view.balance);
            buf.writeBoolean(view.coldkey);
            buf.writeVarLong(view.soldItems);
            buf.writeVarLong(view.soldTrc);
            buf.writeVarLong(view.sellWorth);
            buf.writeVarInt(view.note);
        }

        private static View read(final RegistryFriendlyByteBuf buf) {
            final int tab = buf.readVarInt();
            final String shop = buf.readUtf(MOST_TEXT);
            final String terminal = buf.readUtf(MOST_TEXT);
            final String network = buf.readUtf(MOST_TEXT);
            final boolean linked = buf.readBoolean();
            final int rows = Math.min(ShopBook.MOST_OFFERS, buf.readVarInt());
            final List<Row> read = new ArrayList<>(rows);
            for (int i = 0; i < rows; i++) {
                read.add(new Row(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT), buf.readVarLong(),
                        buf.readVarLong()));
            }
            final int lines = Math.min(ShopBook.MOST_OFFERS, buf.readVarInt());
            final List<Integer> basket = new ArrayList<>(lines);
            for (int i = 0; i < lines; i++) {
                basket.add(buf.readVarInt());
            }
            return new View(tab, shop, terminal, network, linked, read, basket, buf.readUtf(MOST_TEXT),
                    buf.readVarLong(), buf.readBoolean(), buf.readVarLong(), buf.readVarLong(), buf.readVarLong(),
                    buf.readVarInt());
        }

        /** Equal by what they show, as an item stack is not, so the window is sent only what changed. */
        @Override
        public boolean equals(final Object other) {
            if (!(other instanceof View that) || tab != that.tab || linked != that.linked || balance != that.balance
                    || coldkey != that.coldkey || soldItems != that.soldItems || soldTrc != that.soldTrc
                    || sellWorth != that.sellWorth || note != that.note || !shop.equals(that.shop)
                    || !terminal.equals(that.terminal) || !network.equals(that.network) || !wallet.equals(that.wallet)
                    || !basket.equals(that.basket) || rows.size() != that.rows.size()) {
                return false;
            }
            for (int i = 0; i < rows.size(); i++) {
                final Row a = rows.get(i);
                final Row b = that.rows.get(i);
                if (a.price() != b.price() || a.left() != b.left() || !a.name().equals(b.name())
                        || !ItemStack.isSameItemSameComponents(a.icon(), b.icon())) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public int hashCode() {
            return 31 * (31 * tab + rows.size()) + basket.hashCode() + Long.hashCode(balance) + note;
        }
    }
}
