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
 * destroyed is let go. Those carried now are written as they are each time the world is saved. A notebook that left
 * the store for a desk, or whose item was destroyed, is kept aside a while as it was then: its item may have been
 * copied, and the copy, or the notebook it was copied from, may turn up with nothing else kept of it.
 */
public final class NotebookSaves extends SavedData {

    private final Map<UUID, CompoundTag> machines = new HashMap<>();
    private final Map<UUID, Aside> aside = new HashMap<>();
    /* Who writes the machines carried now, each as it stands, when the world is saved. */
    @Nullable
    private Function<HolderLookup.Provider, Map<UUID, CompoundTag>> carried;

    public static final String DATA_NAME = "jsc_notebooks";
    /** The layout the file is saved in. */
    public static final SaveLayout LAYOUT = SaveLayout.of(JsComputers.MODID + ":notebooks");
    /** How long a notebook is kept aside, in ticks: thirty of the world's days. */
    public static final long KEPT_ASIDE = 30L * 24_000L;
    private static final String KEPT = "Notebooks";
    /* Not in a file an earlier version saved, which reads as nothing kept aside. */
    private static final String PUT_ASIDE = "Aside";
    private static final String ID = "Id";
    private static final String MACHINE = "Machine";
    private static final String SINCE = "Since";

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
        aside.remove(id);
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

    /** Lets the machine of notebook {@code id} go at {@code now}, its item destroyed: it is kept aside a while. */
    public void letGo(final UUID id, final long now) {
        final CompoundTag machine = machines.get(id);
        if (machine != null) {
            setAside(id, machine, now);
        }
    }

    /**
     * Keeps the machine of notebook {@code id} aside as it is in {@code machine}, from {@code now}: its item was
     * destroyed, or it went on a desk, whose block saves it from then on.
     */
    public void setAside(final UUID id, final CompoundTag machine, final long now) {
        machines.remove(id);
        aside.values().removeIf(old -> now - old.since() > KEPT_ASIDE);
        aside.put(id, new Aside(machine, now));
        setDirty();
    }

    /** The machine of notebook {@code id} as it was put aside, a copy of it; null when none is. */
    @Nullable
    public CompoundTag asideOf(final UUID id) {
        final Aside kept = aside.get(id);
        return kept == null ? null : kept.machine().copy();
    }

    /** Takes the machine of notebook {@code id} back from aside, its item having turned up; null when none is there. */
    @Nullable
    public CompoundTag takeBack(final UUID id) {
        final Aside kept = aside.remove(id);
        if (kept == null) {
            return null;
        }
        setDirty();
        return kept.machine();
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final Map<UUID, CompoundTag> all = new HashMap<>(machines);
        if (carried != null) {
            all.putAll(carried.apply(registries));
        }
        final ListTag list = new ListTag();
        for (final Map.Entry<UUID, CompoundTag> entry : all.entrySet()) {
            list.add(written(entry.getKey(), entry.getValue()));
        }
        tag.put(KEPT, list);
        final ListTag gone = new ListTag();
        for (final Map.Entry<UUID, Aside> entry : aside.entrySet()) {
            final CompoundTag one = written(entry.getKey(), entry.getValue().machine());
            one.putLong(SINCE, entry.getValue().since());
            gone.add(one);
        }
        tag.put(PUT_ASIDE, gone);
        return LAYOUT.stamp(tag);
    }

    private static NotebookSaves load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final NotebookSaves store = new NotebookSaves();
        final CompoundTag tag = LAYOUT.read(saved);
        for (final Tag element : tag.getList(KEPT, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            if (one.hasUUID(ID)) {
                store.machines.put(one.getUUID(ID), one.getCompound(MACHINE));
            }
        }
        for (final Tag element : tag.getList(PUT_ASIDE, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            if (one.hasUUID(ID)) {
                store.aside.put(one.getUUID(ID), new Aside(one.getCompound(MACHINE), one.getLong(SINCE)));
            }
        }
        return store;
    }

    /* One notebook as a list of the file has it. */
    private static CompoundTag written(final UUID id, final CompoundTag machine) {
        final CompoundTag one = new CompoundTag();
        one.putUUID(ID, id);
        one.put(MACHINE, machine);
        return one;
    }

    /* A notebook kept aside: its machine as it was, and the game time since when. */
    private record Aside(CompoundTag machine, long since) {
    }
}
