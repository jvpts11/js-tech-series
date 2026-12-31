/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.shop.ShopManagerPayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.unify.Unification;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The items the Shop Manager's Add item offers (computers/docs/design/teracoin.md): to sell, what the network keeps; to
 * buy, every item there is, what the network keeps first, since a shop mostly buys what it has not. Narrowed by the
 * words typed, in an item's name or in its id. The items' names are read once each time the box opens.
 */
final class ShopItemSearch {

    /* Every row there is, with what it is found by. */
    private List<Named> all = List.of();
    private List<Row> found = List.of();
    private String words = "";

    /** Starts over on what the network keeps, {@code stock}, and on every other item too for {@code everyItem}. */
    void open(final List<ShopManagerPayload.Stock> stock, final boolean everyItem) {
        final List<Named> rows = new ArrayList<>();
        final Set<StorageKey> kept = new HashSet<>();
        for (final ShopManagerPayload.Stock one : stock) {
            kept.add(one.key());
            rows.add(named(one.key(), one.count()));
        }
        if (everyItem) {
            final List<Named> others = new ArrayList<>();
            for (final Item item : BuiltInRegistries.ITEM) {
                final StorageKey key = item == Items.AIR || Unification.isHidden(item) ? null : StorageKey.of(item);
                // Several mods' copies of one thing are that thing once, as the network keeps it.
                if (key != null && kept.add(key)) {
                    others.add(named(key, 0L));
                }
            }
            others.sort(Comparator.comparing(Named::name));
            rows.addAll(others);
        }
        all = List.copyOf(rows);
        find("");
    }

    /** Narrows the rows to those {@code typed} is in the name or the id of. */
    void find(final String typed) {
        words = typed;
        final String wanted = typed.strip().toLowerCase(Locale.ROOT);
        found = all.stream().filter(row -> wanted.isEmpty() || row.name().toLowerCase(Locale.ROOT).contains(wanted)
                || row.id().contains(wanted)).map(row -> new Row(row.key(), row.name(), row.count())).toList();
    }

    /** What was last searched for. */
    String words() {
        return words;
    }

    List<Row> rows() {
        return found;
    }

    private static Named named(final StorageKey key, final long count) {
        return new Named(key, key.displayName().getString(), key.id().toLowerCase(Locale.ROOT), count);
    }

    /**
     * An item offered.
     *
     * @param name  its name, in the player's language
     * @param count how many the network keeps
     */
    record Row(StorageKey key, String name, long count) {
    }

    /* A row and its id, which it is found by too. */
    private record Named(StorageKey key, String name, String id, long count) {
    }
}
