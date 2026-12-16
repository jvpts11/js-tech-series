/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkInteractorPayload;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.storage.StorageKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The storage of an example network, as a manual pictures the Network Interactor: two servers holding what a base a
 * few days old has gathered, its Mainframe online.
 */
final class InteractorExample {

    /* Every item a network keeps is four megabytes of its disks. */
    private static final long MB_AN_ITEM = 4L;
    private static final long CAPACITY_ITEMS = 65_536L;
    private static final int SERVERS = 2;

    private InteractorExample() {
    }

    /** The example network's storage, as its machine at {@code host} would send it. */
    static NetworkInteractorPayload of(final IHostAddress host) {
        final List<NetworkItemEntry> items = new ArrayList<>();
        long used = 0L;
        for (final Stock stock : List.of(new Stock(Items.COBBLESTONE, 18_432), new Stock(Items.STONE, 6_400),
                new Stock(Items.COAL, 4_096), new Stock(Items.REDSTONE, 3_120), new Stock(Items.SAND, 2_560),
                new Stock(Items.IRON_INGOT, 2_340), new Stock(Items.OAK_PLANKS, 1_536),
                new Stock(Items.COPPER_INGOT, 1_280), new Stock(Items.OAK_LOG, 960), new Stock(Items.STICK, 840),
                new Stock(Items.LAPIS_LAZULI, 704), new Stock(Items.GLASS, 512), new Stock(Items.GOLD_INGOT, 448),
                new Stock(Items.TORCH, 320), new Stock(Items.QUARTZ, 288), new Stock(Items.DIAMOND, 64))) {
            items.add(new NetworkItemEntry(StorageKey.of(stock.item()), stock.count()));
            used += stock.count();
        }
        return new NetworkInteractorPayload(host, items, List.of(), true, used, SERVERS, List.of(), List.of(),
                CAPACITY_ITEMS, used * MB_AN_ITEM, CAPACITY_ITEMS * MB_AN_ITEM);
    }

    /* How many of an item the example network holds. */
    private record Stock(Item item, long count) {
    }
}
