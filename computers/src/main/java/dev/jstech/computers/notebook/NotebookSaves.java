/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.persistence.SaveLayout;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * What the save keeps of every notebook not standing on a desk, by its identity: its machine as it was last left,
 * carried or put away. A notebook resting in a chest is kept untouched however long it rests; only one whose item is
 * destroyed is let go. Those carried now are written as they are each time the world is saved.
 */
public final class NotebookSaves extends SavedData {

    private final Map<UUID, CompoundTag> machines = new HashMap<>();
    /* Who writes the machines carried now, each as it stands, when the world is saved. */
    @Nullable
    private Function<HolderLookup.Provider, Map<UUID, CompoundTag>> carried;

    public static final String DATA_NAME = "jsc_notebooks";
    /** The layout the file is saved in. */
    public static final SaveLayout LAYOUT = SaveLayout.of(JsComputers.MODID + ":notebooks");

    public NotebookSaves() {
    }

    public static SavedData.Factory<NotebookSaves> factory() {
        return new SavedData.Factory<>(NotebookSaves::new, NotebookSaves::load);
    }

    /** The server's store. */
    public static NotebookSaves get(final MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    /** Says where the machines carried now come from when the world is saved. */
    public void carriedFrom(final Function<HolderLookup.Provider, Map<UUID, CompoundTag>> source) {
        this.carried = source;
    }

    /** Keeps the machine of notebook {@code id} as {@code machine}. */
    public void keep(final UUID id, final CompoundTag machine) {
        machines.put(id, machine);
        setDirty();
    }

    /** Takes the machine of notebook {@code id} out of the store, to be carried or placed; null when none is kept. */
    @Nullable
    public CompoundTag take(final UUID id) {
        final CompoundTag machine = machines.remove(id);
        if (machine != null) {
            setDirty();
        }
        return machine;
    }

    /** Lets the machine of notebook {@code id} go, its item destroyed. */
    public void forget(final UUID id) {
        if (machines.remove(id) != null) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final Map<UUID, CompoundTag> all = new HashMap<>(machines);
        if (carried != null) {
            all.putAll(carried.apply(registries));
        }
        final ListTag list = new ListTag();
        for (final Map.Entry<UUID, CompoundTag> entry : all.entrySet()) {
            final CompoundTag one = new CompoundTag();
            one.putUUID("Id", entry.getKey());
            one.put("Machine", entry.getValue());
            list.add(one);
        }
        tag.put("Notebooks", list);
        return LAYOUT.stamp(tag);
    }

    private static NotebookSaves load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final NotebookSaves store = new NotebookSaves();
        final CompoundTag tag = LAYOUT.read(saved);
        for (final Tag element : tag.getList("Notebooks", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            if (one.hasUUID("Id")) {
                store.machines.put(one.getUUID("Id"), one.getCompound("Machine"));
            }
        }
        return store;
    }
}
