/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.fs.SafeSnbt;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The items of the item tables, held where they lie (computers/docs/design/databases.md). An item moved into a table
 * stays on the servers' disks; the table keeps a hold on it in the network's index, so no Operation of anyone else,
 * no bus and no crafting job takes it: what the network's master holds free is what is left. A database given its own
 * servers holds its items on those alone. The holds are taken again when the index is read afresh, as the world
 * loads, for a hold lasts until a statement lets it go.
 */
public final class TableHolds {

    private TableHolds() {
    }

    /** What the hold of {@code table} in {@code database} keeps of {@code key}, as the network's index holds it. */
    public static long heldOf(final MainframeBlockEntity mainframe, final Database database, final DbTable table,
                              final String key) {
        final StorageKey storage = keyFrom(key, registries(mainframe));
        return storage == null ? 0L : mainframe.networkIndex().heldBy(holdOf(database, table, key), storage);
    }

    /**
     * Holds {@code more} more of {@code key} for {@code table} out of what the network holds free (on the database's
     * own servers, for one given servers); what it took, 0 when not that much was free and nothing changed.
     */
    public static long take(final MainframeBlockEntity mainframe, final Database database, final DbTable table,
                            final StorageKey key, final long more) {
        final NetworkIndex index = mainframe.networkIndex();
        final Set<NodeUuid> allowed = allowedOf(database);
        if (more <= 0L || index.available(key, allowed) < more) {
            return 0L;
        }
        final String text = keyOf(key, registries(mainframe));
        final long now = table.held().getOrDefault(text, 0L);
        final UUID hold = holdOf(database, table, text);
        index.unlock(hold);
        final long held = index.lock(hold, key, now + more, allowed).allocated();
        table.held().put(text, held);
        return Math.max(0L, held - now);
    }

    /** Lets {@code less} of {@code key} go from {@code table}'s hold back to the network's free stock. */
    public static void give(final MainframeBlockEntity mainframe, final Database database, final DbTable table,
                            final StorageKey key, final long less) {
        final String text = keyOf(key, registries(mainframe));
        final long now = table.held().getOrDefault(text, 0L);
        final long left = Math.max(0L, now - less);
        final NetworkIndex index = mainframe.networkIndex();
        final UUID hold = holdOf(database, table, text);
        index.unlock(hold);
        if (left > 0L) {
            index.lock(hold, key, left, allowedOf(database));
            table.held().put(text, left);
        } else {
            table.held().remove(text);
            table.extras().remove(text);
        }
    }

    /** Lets every item of {@code table} go back to the network's free stock, as dropping or emptying it does. */
    public static void giveAll(final MainframeBlockEntity mainframe, final Database database, final DbTable table) {
        for (final String text : table.held().keySet()) {
            mainframe.networkIndex().unlock(holdOf(database, table, text));
        }
        table.held().clear();
        table.extras().clear();
    }

    /**
     * Takes again every hold of {@code mainframe}'s network that the index no longer keeps in full: once the catalog
     * has been read afresh as the world loads, and whenever items held came back from a server that was away.
     */
    public static void keep(final MainframeBlockEntity mainframe) {
        if (mainframe.networkUuid() == null || !(mainframe.getLevel() instanceof ServerLevel level)) {
            return;
        }
        DatabaseFiles.attachFound(level, mainframe.networkUuid());
        final NetworkIndex index = mainframe.networkIndex();
        final HolderLookup.Provider registries = level.registryAccess();
        for (final Database database : DatabaseStore.of(level.getServer()).on(mainframe.networkUuid().value())) {
            for (final DbTable table : database.tables().values()) {
                for (final Map.Entry<String, Long> kind : table.held().entrySet()) {
                    final StorageKey key = keyFrom(kind.getKey(), registries);
                    final UUID hold = holdOf(database, table, kind.getKey());
                    if (key != null && index.heldBy(hold, key) < kind.getValue()) {
                        index.unlock(hold);
                        index.lock(hold, key, kind.getValue(), allowedOf(database));
                    }
                }
            }
        }
    }

    /**
     * What {@code master} holds of {@code stock}, what lies on {@code server} or on every server when that is null: the
     * same kinds without what the network's tables of items hold apart, and without a kind they hold all of.
     */
    public static Map<StorageKey, Long> ofMaster(final ServerLevel level, final NetworkUuid network,
                                                 final Map<StorageKey, Long> stock, @Nullable final NodeUuid server) {
        final List<Database> databases = DatabaseStore.of(level.getServer()).on(network.value());
        final MainframeBlockEntity mainframe = databases.isEmpty() ? null
                : NetworkLookup.resolveMainframe(level, network);
        if (mainframe == null) {
            return stock;
        }
        final Map<StorageKey, Long> free = new LinkedHashMap<>(stock);
        for (final Database database : databases) {
            for (final DbTable table : database.tables().values()) {
                for (final String kind : table.held().keySet()) {
                    final StorageKey key = keyFrom(kind, level.registryAccess());
                    if (key == null || !free.containsKey(key)) {
                        continue;
                    }
                    final UUID hold = holdOf(database, table, kind);
                    final long held = server == null ? mainframe.networkIndex().heldBy(hold, key)
                            : mainframe.networkIndex().heldOn(hold, key).getOrDefault(server, 0L);
                    free.computeIfPresent(key, (same, qty) -> qty > held ? qty - held : null);
                }
            }
        }
        return free;
    }

    /**
     * A kind of item as an item table keeps it: its id ({@code item|minecraft:diamond}), and after it the whole item
     * when it carries more than its id (an enchanted pickaxe is a kind of its own).
     */
    public static String keyOf(final StorageKey key, final HolderLookup.Provider registries) {
        final String id = key.id();
        if (key.equals(StorageKey.byId(id))) {
            return id;
        }
        final Tag whole = StorageKey.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registries), key)
                .result().orElse(null);
        return whole == null ? id : id + "|" + whole;
    }

    /** The kind of item an item table's key names, or null for one this world no longer knows. */
    @Nullable
    public static StorageKey keyFrom(final String text, final HolderLookup.Provider registries) {
        final int second = text.indexOf('|', text.indexOf('|') + 1);
        if (second < 0) {
            return StorageKey.byId(text);
        }
        return SafeSnbt.read(text.substring(second + 1))
                .flatMap(whole -> StorageKey.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, registries), whole)
                        .result()).orElse(null);
    }

    /** The hold of {@code key} in {@code table} of {@code database}, by which the network's index keeps it. */
    public static UUID holdId(final Database database, final DbTable table, final String key) {
        return holdOf(database, table, key);
    }

    /* The hold of one kind in one table: the same id each time, so a world loaded again finds it by the same name. */
    private static UUID holdOf(final Database database, final DbTable table, final String key) {
        return UUID.nameUUIDFromBytes((database.id() + "/" + table.name().toLowerCase(Locale.ROOT) + "/" + key)
                .getBytes(StandardCharsets.UTF_8));
    }

    /* The servers a database's items lie on: its own, or every server (null) for one that shares the disks. */
    @Nullable
    private static Set<NodeUuid> allowedOf(final Database database) {
        if (database.shared()) {
            return null;
        }
        final Set<NodeUuid> out = new LinkedHashSet<>();
        for (final UUID server : database.servers()) {
            out.add(new NodeUuid(server));
        }
        return out;
    }

    private static HolderLookup.Provider registries(final MainframeBlockEntity mainframe) {
        return mainframe.getLevel().registryAccess();
    }
}
