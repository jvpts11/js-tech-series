/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.synthetic;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.OutsideBalance;
import dev.jstech.core.persistence.SaveLayout;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The world's book of synthetic items (computers/docs/design/ai.md): the outside balance, what left any network
 * synthetic and has not come back, item by item in each item's base unit. It is the world's, kept with its overworld,
 * so no player and no network can wash items by passing them out and in.
 */
public final class SyntheticBook extends SavedData {

    private final OutsideBalance outside = new OutsideBalance();
    /*
     * What the SAMPLEs under way read synthetic and wrote nowhere yet, by Operation, each in its item's base units. A
     * save counts it on the balance: a world read from that save gives the items back as plain ones, their SAMPLE gone.
     */
    private final Map<UUID, Read> beingRead = new HashMap<>();

    public static final SaveLayout LAYOUT = SaveLayout.of(JsComputers.MODID + ":synthetic");

    private static final String FILE = "jsc_synthetic";
    private static final String OUTSIDE = "Outside";
    private static final String ITEM = "Item";
    private static final String UNITS = "Units";

    /** The book of {@code server}'s world. */
    public static SyntheticBook of(final MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), FILE);
    }

    public static SavedData.Factory<SyntheticBook> factory() {
        return new SavedData.Factory<>(SyntheticBook::new, SyntheticBook::load);
    }

    /** The outside balance; whoever changes it marks the book changed. */
    public OutsideBalance outside() {
        return outside;
    }

    /** Marks the book changed, to be written at the next save. */
    public void changed() {
        setDirty();
    }

    /**
     * The SAMPLE {@code operation} holds {@code units} synthetic base units of {@code item}, read and written nowhere
     * yet; 0 once it wrote them or gave them back.
     */
    public void holds(final UUID operation, final String item, final long units) {
        if (units > 0L) {
            beingRead.put(operation, new Read(item, units));
            setDirty();
        } else if (beingRead.remove(operation) != null) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final Map<String, Long> balance = new LinkedHashMap<>(outside.all());
        beingRead.values().forEach(read -> balance.merge(read.item(), read.units(), Long::sum));
        final ListTag list = new ListTag();
        for (final Map.Entry<String, Long> entry : balance.entrySet()) {
            final CompoundTag one = new CompoundTag();
            one.putString(ITEM, entry.getKey());
            one.putLong(UNITS, entry.getValue());
            list.add(one);
        }
        tag.put(OUTSIDE, list);
        return LAYOUT.stamp(tag);
    }

    private static SyntheticBook load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final CompoundTag tag = LAYOUT.read(saved);
        final SyntheticBook book = new SyntheticBook();
        for (final Tag element : tag.getList(OUTSIDE, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            book.outside.restore(one.getString(ITEM), one.getLong(UNITS));
        }
        return book;
    }

    /* What one SAMPLE under way holds: the base unit its item is measured in, and how many of it are synthetic. */
    private record Read(String item, long units) {
    }
}
