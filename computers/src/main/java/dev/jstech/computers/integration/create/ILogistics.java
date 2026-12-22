/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.storage.StorageKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

/**
 * What a Logistics Uplink asks of Create's logistics network, naming nothing of Create's: the network the Packager
 * standing against its item face joins through its Stock Link, what that network holds, and an order delivered to the
 * Packager's address. Create's side answers once Create is met; without it there is no such network.
 */
public interface ILogistics {

    /** No logistics network. */
    ILogistics NONE = new ILogistics() {
        @Override
        public @Nullable Link linkAt(final ServerLevel level, final BlockPos uplink, final Direction face) {
            return null;
        }

        @Override
        public Map<StorageKey, Long> stock(final UUID network, final IItemHandler ours) {
            return Map.of();
        }

        @Override
        public boolean order(final UUID network, final ItemStack item, final int amount, final String address,
                             final IItemHandler ours) {
            return false;
        }

        @Override
        public int send(final ServerLevel level, final BlockPos uplink, final Direction face, final UUID network,
                        final ItemStack item, final int amount, final String address) {
            return 0;
        }
    };

    /**
     * The logistics network the Packager standing against {@code face} of the uplink at {@code uplink}, and packing
     * from it, joins through a Stock Link on it, with the Packager's address; null when there is no such Packager or
     * it has no Stock Link.
     */
    @Nullable Link linkAt(ServerLevel level, BlockPos uplink, Direction face);

    /** What the logistics network {@code network} holds, by key, besides what {@code ours} shows it. */
    Map<StorageKey, Long> stock(UUID network, IItemHandler ours);

    /**
     * Orders {@code amount} of {@code item} from the logistics network {@code network}, packed for {@code address},
     * never from {@code ours}: whether the order went out.
     */
    boolean order(UUID network, ItemStack item, int amount, String address, IItemHandler ours);

    /**
     * Packs {@code amount} of {@code item} for {@code address} through the Packager standing against {@code face} of
     * the uplink at {@code uplink}, out of what it packs from, this network, and from nowhere else of the logistics
     * network {@code network}: how many it took to pack.
     */
    int send(ServerLevel level, BlockPos uplink, Direction face, UUID network, ItemStack item, int amount,
             String address);

    /**
     * A logistics network an uplink is joined to.
     *
     * @param network the network's frequency, as its Stock Links are tuned to it
     * @param address the Packager's address, from the sign on it; empty when it has none
     */
    record Link(UUID network, String address) {
    }
}
