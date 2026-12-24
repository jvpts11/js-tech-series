/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Every player's database of the world (computers/docs/design/databases.md), by its id: what the engines keep in the
 * files they write on the servers' disks. A database belongs to the network it is attached to; when that network is
 * gone, a network whose servers hold its files attaches it again, items and definitions whole.
 */
public final class DatabaseStore extends SavedData {

    private final Map<UUID, Database> databases = new LinkedHashMap<>();

    private static final String NAME = "jsc_databases";
    private static final String DATABASES = "Databases";

    /** The world's databases. */
    public static DatabaseStore of(final MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), NAME);
    }

    public static SavedData.Factory<DatabaseStore> factory() {
        return new SavedData.Factory<>(DatabaseStore::new, DatabaseStore::load);
    }

    /** The databases attached to {@code network}, in the order they were made. */
    public List<Database> on(final UUID network) {
        final List<Database> out = new ArrayList<>();
        for (final Database database : databases.values()) {
            if (network.equals(database.network())) {
                out.add(database);
            }
        }
        return out;
    }

    /** The database of {@code network} named {@code name}, whatever its case; null for none. */
    @Nullable
    public Database named(final UUID network, final String name) {
        for (final Database database : databases.values()) {
            if (network.equals(database.network()) && database.name().equalsIgnoreCase(name)) {
                return database;
            }
        }
        return null;
    }

    /** Every database of the world, attached or not. */
    public List<Database> all() {
        return List.copyOf(databases.values());
    }

    /** The database {@code id}, attached or not; null for none. */
    @Nullable
    public Database byId(final UUID id) {
        return databases.get(id);
    }

    /** Keeps {@code database}, a new one or one changed. */
    public void put(final Database database) {
        databases.put(database.id(), database);
        setDirty();
    }

    /** Lets {@code id} go, its files gone with it. */
    public void remove(final UUID id) {
        databases.remove(id);
        setDirty();
    }

    /** Says the databases changed, so the world saves them. */
    public void changed() {
        setDirty();
    }

    /** {@code database} written whole into a tag, as a backup set keeps it. */
    public static CompoundTag written(final Database database) {
        return DatabaseNbt.save(database);
    }

    /** A database read back from what {@link #written} made. */
    public static Database read(final CompoundTag tag) {
        return DatabaseNbt.load(tag);
    }

    /** The same database read back as another: all it holds, under the id {@code id}. */
    public static Database readAs(final CompoundTag tag, final UUID id) {
        return DatabaseNbt.load(DatabaseNbt.named(tag, id));
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final ListTag list = new ListTag();
        for (final Database database : databases.values()) {
            list.add(DatabaseNbt.save(database));
        }
        tag.put(DATABASES, list);
        return tag;
    }

    private static DatabaseStore load(final CompoundTag tag, final HolderLookup.Provider registries) {
        final DatabaseStore store = new DatabaseStore();
        for (final Tag entry : tag.getList(DATABASES, Tag.TAG_COMPOUND)) {
            final Database database = DatabaseNbt.load((CompoundTag) entry);
            store.databases.put(database.id(), database);
        }
        return store;
    }
}
