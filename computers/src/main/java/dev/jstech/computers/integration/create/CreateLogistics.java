/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import dev.jstech.computers.storage.StorageKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Create's logistics network as a Logistics Uplink reaches it: the Packager against its item face, packing from it as
 * from a chest, its Stock Link's frequency, the network's summary of stock and an order broadcast to it, as Create's
 * own Factory Gauges place theirs.
 */
final class CreateLogistics implements ILogistics {

    @Override
    public @Nullable Link linkAt(final ServerLevel level, final BlockPos uplink, final Direction face) {
        final BlockPos at = uplink.relative(face);
        if (!level.isLoaded(at) || !(level.getBlockEntity(at) instanceof PackagerBlockEntity packager)) {
            return null;
        }
        // A Packager packs from the block behind it, opposite the way it faces: it must be the uplink.
        final Direction facing = packager.getBlockState().getOptionalValue(BlockStateProperties.FACING).orElse(null);
        if (facing == null || !at.relative(facing.getOpposite()).equals(uplink)) {
            return null;
        }
        for (final Direction side : Direction.values()) {
            final BlockPos beside = at.relative(side);
            if (level.isLoaded(beside) && level.getBlockEntity(beside) instanceof PackagerLinkBlockEntity link
                    && link.getPackager() == packager && link.behaviour != null && link.behaviour.freqId != null) {
                // Create reads the sign on a Packager only as redstone makes it pack, so it is read here first, as
                // Create's own computer peripheral reads it: an order of the uplink's goes to the sign's address.
                packager.updateSignAddress();
                final String address = packager.signBasedAddress == null ? "" : packager.signBasedAddress;
                return new Link(link.behaviour.freqId, address);
            }
        }
        return null;
    }

    @Override
    public Map<StorageKey, Long> stock(final UUID network, final IItemHandler ours) {
        final Map<StorageKey, Long> shownByUs = new HashMap<>();
        for (int slot = 0; slot < ours.getSlots(); slot++) {
            final ItemStack stack = ours.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                shownByUs.merge(StorageKey.of(stack), (long) stack.getCount(), Long::sum);
            }
        }
        final InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, false);
        final Map<StorageKey, Long> stock = new HashMap<>();
        for (final BigItemStack held : summary.getStacks()) {
            if (held.stack.isEmpty() || held.count <= 0) {
                continue;
            }
            final StorageKey key = StorageKey.of(held.stack);
            final long theirs = held.count - shownByUs.getOrDefault(key, 0L);
            if (theirs > 0L) {
                stock.merge(key, theirs, Long::sum);
            }
        }
        return stock;
    }

    @Override
    public boolean order(final UUID network, final ItemStack item, final int amount, final String address,
                         final IItemHandler ours) {
        if (item.isEmpty() || amount <= 0) {
            return false;
        }
        return LogisticsManager.broadcastPackageRequest(network, LogisticallyLinkedBehaviour.RequestType.PLAYER,
                PackageOrderWithCrafts.simple(List.of(new BigItemStack(item.copyWithCount(1), amount))),
                new IdentifiedInventory(null, ours), address);
    }

    @Override
    public int send(final ServerLevel level, final BlockPos uplink, final Direction face, final UUID network,
                    final ItemStack item, final int amount, final String address) {
        if (item.isEmpty() || amount <= 0 || linkAt(level, uplink, face) == null
                || !(level.getBlockEntity(uplink.relative(face)) instanceof PackagerBlockEntity ours)) {
            return 0;
        }
        /*
         * Create plans the request over every Packager of the network, as it plans a Stock Ticker's; only what falls to
         * the uplink's own is kept, so what goes out is this network's and none of the logistics network's own stock.
         */
        final Multimap<PackagerBlockEntity, PackagingRequest> planned = LogisticsManager.findPackagersForRequest(
                network, PackageOrderWithCrafts.simple(List.of(new BigItemStack(item.copyWithCount(1), amount))), null,
                address);
        final Multimap<PackagerBlockEntity, PackagingRequest> kept = HashMultimap.create();
        int packed = 0;
        for (final PackagingRequest request : planned.get(ours)) {
            kept.put(ours, request);
            packed += request.getCount();
        }
        if (packed > 0) {
            LogisticsManager.performPackageRequests(kept);
        }
        return packed;
    }
}
