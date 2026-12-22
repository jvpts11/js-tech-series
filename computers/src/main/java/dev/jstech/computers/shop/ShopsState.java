/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.shop;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The world's shops, one for each network whose Shop Manager set one up (computers/docs/design/teracoin.md, "The
 * Crypto Shop Terminal"), saved with the world: what its terminals sell and buy, at what prices, and their log.
 */
public final class ShopsState extends SavedData {

    private final Map<String, ShopBook> books = new LinkedHashMap<>();
    private final Map<String, Long> versions = new LinkedHashMap<>();

    private static final String FILE = "jsc_shops";

    public static ShopsState of(final MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), FILE);
    }

    public static SavedData.Factory<ShopsState> factory() {
        return new SavedData.Factory<>(ShopsState::new, ShopsState::load);
    }

    /** The shop of the network {@code network}, made the first time. */
    public ShopBook book(final String network) {
        return books.computeIfAbsent(network, ShopBook::new);
    }

    /** Marks the state changed when any shop changed since it was last saved. */
    public void noteChanges() {
        for (final ShopBook book : books.values()) {
            final Long saved = versions.get(book.network());
            if (saved == null || saved != book.version()) {
                versions.put(book.network(), book.version());
                setDirty();
            }
        }
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final ListTag list = new ListTag();
        for (final ShopBook book : books.values()) {
            list.add(save(book.saved()));
        }
        tag.put("Shops", list);
        return tag;
    }

    private static ShopsState load(final CompoundTag tag, final HolderLookup.Provider registries) {
        final ShopsState state = new ShopsState();
        for (final Tag one : tag.getList("Shops", Tag.TAG_COMPOUND)) {
            final ShopBook book = ShopBook.restore(load((CompoundTag) one));
            state.books.put(book.network(), book);
            state.versions.put(book.network(), book.version());
        }
        return state;
    }

    private static CompoundTag save(final ShopBook.Saved saved) {
        final CompoundTag tag = new CompoundTag();
        tag.putString("Network", saved.network());
        tag.putString("Name", saved.name());
        tag.putString("Payout", saved.payout());
        tag.putString("PayoutLabel", saved.payoutLabel());
        tag.putString("BuyAddress", saved.buyAddress());
        tag.putString("BuyKey", saved.buyKey());
        tag.putString("BuyLabel", saved.buyLabel());
        tag.put("Sells", offers(saved.sells()));
        tag.put("Buys", offers(saved.buys()));
        final ListTag log = new ListTag();
        for (final ShopBook.Sale sale : saved.log()) {
            final CompoundTag s = new CompoundTag();
            s.putLong("Day", sale.day());
            s.putLong("Time", sale.time());
            s.putString("Terminal", sale.terminal());
            s.putBoolean("Bought", sale.bought());
            s.putString("What", sale.what());
            s.putInt("Items", sale.items());
            s.putLong("Amount", sale.amount());
            s.putString("Address", sale.address());
            log.add(s);
        }
        tag.put("Log", log);
        return tag;
    }

    private static ShopBook.Saved load(final CompoundTag tag) {
        final List<ShopBook.Sale> log = new ArrayList<>();
        for (final Tag one : tag.getList("Log", Tag.TAG_COMPOUND)) {
            final CompoundTag s = (CompoundTag) one;
            log.add(new ShopBook.Sale(s.getLong("Day"), s.getLong("Time"), s.getString("Terminal"),
                    s.getBoolean("Bought"), s.getString("What"), s.getInt("Items"), s.getLong("Amount"),
                    s.getString("Address")));
        }
        return new ShopBook.Saved(tag.getString("Network"), tag.getString("Name"), tag.getString("Payout"),
                tag.getString("PayoutLabel"), tag.getString("BuyAddress"), tag.getString("BuyKey"),
                tag.getString("BuyLabel"), offers(tag.getList("Sells", Tag.TAG_COMPOUND)),
                offers(tag.getList("Buys", Tag.TAG_COMPOUND)), log);
    }

    private static ListTag offers(final List<ShopBook.Offer> offers) {
        final ListTag list = new ListTag();
        for (final ShopBook.Offer offer : offers) {
            final CompoundTag o = new CompoundTag();
            o.putString("Item", offer.item());
            o.putLong("Price", offer.price());
            o.putLong("Count", offer.count());
            final ListTag terminals = new ListTag();
            offer.terminals().forEach(name -> terminals.add(StringTag.valueOf(name.toLowerCase(Locale.ROOT))));
            o.put("Terminals", terminals);
            list.add(o);
        }
        return list;
    }

    private static List<ShopBook.Offer> offers(final ListTag list) {
        final List<ShopBook.Offer> out = new ArrayList<>();
        for (final Tag one : list) {
            final CompoundTag o = (CompoundTag) one;
            final Set<String> terminals = new HashSet<>();
            for (final Tag name : o.getList("Terminals", Tag.TAG_STRING)) {
                terminals.add(name.getAsString());
            }
            out.add(new ShopBook.Offer(o.getString("Item"), o.getLong("Price"), Set.copyOf(terminals),
                    o.getLong("Count")));
        }
        return out;
    }
}
