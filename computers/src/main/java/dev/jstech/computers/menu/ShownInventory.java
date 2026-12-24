/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Tells a player's game what changes in the part of their inventory an open menu has no slot for. The game tells only
 * what the open menu holds, so what the player picks up or is given while a touch monitor holds a machine's screen
 * would not show until that screen closed.
 */
final class ShownInventory {

    private final Player player;
    /* The first slot of the inventory that is told: the menu's own slots tell those before it. */
    private final int first;
    /* Each slot from the first on, as the player's game was last told it. */
    private final List<ItemStack> told = new ArrayList<>();

    /** The whole inventory of {@code player}, for a menu with no slot of it. */
    ShownInventory(final Player player) {
        this(player, 0);
    }

    /** The slots of {@code player}'s inventory from {@code first} on, for a menu that holds those before it. */
    ShownInventory(final Player player, final int first) {
        this.player = player;
        this.first = first;
        final Inventory inventory = player.getInventory();
        for (int slot = first; slot < inventory.getContainerSize(); slot++) {
            this.told.add(inventory.getItem(slot).copy());
        }
    }

    /** Sends each slot that changed since the last time; on the server, as the menu tells its own changes. */
    void tell() {
        if (!(this.player instanceof ServerPlayer server)) {
            return;
        }
        final Inventory inventory = server.getInventory();
        for (int i = 0; i < this.told.size(); i++) {
            final ItemStack now = inventory.getItem(this.first + i);
            if (!ItemStack.matches(this.told.get(i), now)) {
                this.told.set(i, now.copy());
                server.connection.send(new ClientboundContainerSetSlotPacket(
                        ClientboundContainerSetSlotPacket.PLAYER_INVENTORY, 0, this.first + i, now));
            }
        }
    }
}
