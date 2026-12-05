/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuValidity;
import dev.jstech.core.menu.SyncedValue;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * A Logistics Uplink's screen, in J's Computers' device look, as a bus's: CONFIGURE (its name, the way it is joined,
 * what Create sees, how many of each it keeps, whether it takes Create's orders and whether the network's crafts order
 * from Create), CREATE STOCK (what Create's network holds, and an order), ACTIVITY (each package an Operation) and
 * SOFTWARE (its address, IQL and Sigma). A setting is a button; its name and an order travel by
 * {@link UplinkPayload}. Create's stock travels with the menu as it changes.
 */
public final class LogisticsUplinkMenu extends CoreMenu {

    private final LogisticsUplinkBlockEntity uplink;
    private final SyncedValue<List<Stocked>> stock;

    /** Shows Create everything; then only the filter's items; then every item but the filter's. */
    public static final int BUTTON_SHOWS = 0;
    /** Keeps one less, one more, sixty-four less, sixty-four more of each. */
    public static final int BUTTON_KEEP_LESS = 3;
    public static final int BUTTON_KEEP_MORE = 4;
    public static final int BUTTON_KEEP_LESS_MANY = 5;
    public static final int BUTTON_KEEP_MORE_MANY = 6;
    /** Takes Create's orders; refuses them. */
    public static final int BUTTON_TAKES = 7;
    public static final int BUTTON_REFUSES = 8;
    /** The network's crafts order from Create; never. */
    public static final int BUTTON_CRAFTS = 9;
    public static final int BUTTON_NO_CRAFTS = 10;
    /** Sets a filter slot to the item the player holds on the cursor, or clears it with none. */
    public static final int BUTTON_FILTER = 11;
    /** How many kinds of Create's stock the screen is sent. */
    public static final int MOST_SHOWN = 54;
    /** A step of the keep's buttons that move it far. */
    public static final long MANY = 64;

    public LogisticsUplinkMenu(final int containerId, final Inventory inventory,
                               final LogisticsUplinkBlockEntity uplink) {
        super(ComputingMenus.LOGISTICS_UPLINK_MENU.get(), containerId, inventory, MenuValidity.blockEntity(uplink));
        this.uplink = uplink;
        this.stock = synced("stock", Stocked.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_SHOWN)), List.of(),
                () -> shownStock(uplink.createStock()));
        for (int mode = LogisticsUplinkBlockEntity.EVERYTHING; mode <= LogisticsUplinkBlockEntity.ALL_BUT_THESE;
             mode++) {
            final int chosen = mode;
            button(BUTTON_SHOWS + mode, player -> uplink.setShows(chosen));
        }
        button(BUTTON_KEEP_LESS, player -> uplink.setKeep(uplink.keep() - 1));
        button(BUTTON_KEEP_MORE, player -> uplink.setKeep(uplink.keep() + 1));
        button(BUTTON_KEEP_LESS_MANY, player -> uplink.setKeep(uplink.keep() - MANY));
        button(BUTTON_KEEP_MORE_MANY, player -> uplink.setKeep(uplink.keep() + MANY));
        button(BUTTON_TAKES, player -> uplink.setTakesOrders(true));
        button(BUTTON_REFUSES, player -> uplink.setTakesOrders(false));
        button(BUTTON_CRAFTS, player -> uplink.setForCrafts(true));
        button(BUTTON_NO_CRAFTS, player -> uplink.setForCrafts(false));
        for (int slot = 0; slot < LogisticsUplinkBlockEntity.FILTER_SLOTS; slot++) {
            final int chosen = slot;
            button(BUTTON_FILTER + slot, player -> uplink.setFilter(chosen, getCarried()));
        }
    }

    /** Opens the screen of the uplink at {@code pos} for {@code player}, on the server. */
    public static InteractionResult open(final Level level, final BlockPos pos, final Player player,
                                         final Component title) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof LogisticsUplinkBlockEntity uplink) {
            serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new LogisticsUplinkMenu(id, inventory,
                    uplink), title), buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** The client's menu, on its own copy of the uplink standing where the server said. */
    public static LogisticsUplinkMenu fromNetwork(final int containerId, final Inventory inventory,
                                                  final RegistryFriendlyByteBuf buf) {
        final BlockPos pos = buf.readBlockPos();
        final BlockEntity there = inventory.player.level().getBlockEntity(pos);
        if (!(there instanceof LogisticsUplinkBlockEntity uplink)) {
            throw new IllegalStateException("a menu was opened on a Logistics Uplink at " + pos
                    + " the client does not have");
        }
        return new LogisticsUplinkMenu(containerId, inventory, uplink);
    }

    /** The uplink as the side this menu lives on sees it. */
    public LogisticsUplinkBlockEntity uplink() {
        return uplink;
    }

    /** Where the uplink stands. */
    public BlockPos uplinkPos() {
        return uplink.getBlockPos();
    }

    /** What Create's network holds, the most of each kind first, as the server last sent it. */
    public List<Stocked> stock() {
        return stock.get();
    }

    /* Create's stock the screen shows: the most of each kind first, at most what fits. */
    private static List<Stocked> shownStock(final Map<StorageKey, Long> stocked) {
        final List<Stocked> shown = new ArrayList<>();
        stocked.entrySet().stream().filter(entry -> entry.getKey().isItem())
                .sorted(Map.Entry.<StorageKey, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(MOST_SHOWN)
                .forEach(entry -> shown.add(new Stocked(entry.getKey().stack(1), entry.getValue())));
        return List.copyOf(shown);
    }

    /** One kind of Create's stock, as the screen shows it: the item, and how many. */
    public record Stocked(ItemStack item, long count) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Stocked> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Stocked::item,
                ByteBufCodecs.VAR_LONG, Stocked::count,
                Stocked::new);

        /** Equal by what they show, as an item stack is not, so the screen is sent only what changed. */
        @Override
        public boolean equals(final Object other) {
            return other instanceof Stocked that && count == that.count
                    && ItemStack.isSameItemSameComponents(item, that.item);
        }

        @Override
        public int hashCode() {
            return Long.hashCode(count) * 31 + ItemStack.hashItemAndComponents(item);
        }
    }
}
