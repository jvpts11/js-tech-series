/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Which stack of whose inventory each device carried is, by the device's id: what a device keeps is kept by that id,
 * and its item may have been copied with it, by a creative player or a command. Two stacks of one id in players'
 * inventories at once are a device and a copy of it; one that only changed hands, or slots, is the same device.
 * Kept on the server only, and never saved: it is learnt again on the first tick each is carried.
 */
public final class CarriedStacks {

    private final Map<UUID, Held> held = new HashMap<>();
    private final Function<ItemStack, UUID> idOf;

    /** The stacks whose devices go by the id {@code idOf} reads on them. */
    public CarriedStacks(final Function<ItemStack, UUID> idOf) {
        this.idOf = idOf;
    }

    /** {@code stack}, in {@code player}'s inventory this tick, is the device {@code id}. */
    public void carry(final UUID id, final ServerPlayer player, final ItemStack stack) {
        final Held last = held.get(id);
        if (last == null || last.stack() != stack || !last.player().equals(player.getUUID())) {
            held.put(id, new Held(player.getUUID(), stack));
        }
    }

    /**
     * Who has a stack other than {@code stack} that is the device {@code id} in their inventory now; null when the one
     * last carried as it has left the inventory it was in, or whoever carried it has left the server.
     */
    @Nullable
    public UUID otherCarrier(final MinecraftServer server, final UUID id, final ItemStack stack) {
        final Held last = held.get(id);
        if (last == null || last.stack() == stack || last.stack().isEmpty() || !id.equals(idOf.apply(last.stack()))) {
            return null;
        }
        final ServerPlayer player = server.getPlayerList().getPlayer(last.player());
        return player != null && player.getInventory().contains(one -> one == last.stack()) ? last.player() : null;
    }

    /** The device {@code id} is carried by nobody any more. */
    public void forget(final UUID id) {
        held.remove(id);
    }

    /** The server stopped: nothing is carried in it. */
    public void clear() {
        held.clear();
    }

    /* The stack a device was last carried as, and by whom. */
    private record Held(UUID player, ItemStack stack) {
    }
}
