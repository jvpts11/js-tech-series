/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * Where a kind of item lies on a network (computers/docs/design/databases.md), as the Network Interactor's detail shows
 * it: by database, table and server, with how many on each; a database Recovery Pending tells what waits for its
 * server to come back.
 */
public final class WhereItems {

    /** The most rows the detail lists. */
    public static final int MOST = 12;

    private WhereItems() {
    }

    /** Where {@code key} lies on {@code mainframe}'s network: master's rows first, then each table holding some. */
    public static List<Where> of(final ServerLevel level, final MainframeBlockEntity mainframe, final StorageKey key) {
        final NetworkUuid network = mainframe.networkUuid();
        if (network == null) {
            return List.of();
        }
        final NetworkIndex index = mainframe.networkIndex();
        final Map<NodeUuid, Long> free = new LinkedHashMap<>();
        for (final ItemLocation place : index.grossLocations(key)) {
            free.merge(place.server(), place.quantity(), Long::sum);
        }
        final List<Where> tables = new ArrayList<>();
        final String text = TableHolds.keyOf(key, level.registryAccess());
        for (final Database database : DatabaseStore.of(level.getServer()).on(network.value())) {
            final String away = DatabaseFiles.awayFileServer(level, network, database);
            for (final DbTable table : database.tables().values()) {
                final long held = table.held().getOrDefault(text, 0L);
                if (held <= 0L) {
                    continue;
                }
                final String name = database.name() + "." + table.name();
                if (away != null) {
                    tables.add(new Where(name, away, held, true));
                    continue;
                }
                final Map<NodeUuid, Long> on = index.heldOn(TableHolds.holdId(database, table, text), key);
                for (final Map.Entry<NodeUuid, Long> server : on.entrySet()) {
                    free.computeIfPresent(server.getKey(), (node, left) -> Math.max(0L, left - server.getValue()));
                    tables.add(new Where(name, hostname(level, network, server.getKey()), server.getValue(), false));
                }
            }
        }
        final List<Where> out = new ArrayList<>();
        free.forEach((server, qty) -> {
            if (qty > 0L) {
                out.add(new Where(RowRunner.MASTER + ".items", hostname(level, network, server), qty, false));
            }
        });
        out.addAll(tables);
        return out.size() > MOST ? List.copyOf(out.subList(0, MOST)) : out;
    }

    private static String hostname(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        final Optional<NetworkHosts.Host> host = HostIndex.nodeOf(level, network, node);
        return host.map(NetworkHosts.Host::hostname).orElse("?");
    }

    /**
     * A row of where an item lies.
     *
     * @param table  the database and table ({@code master.items}, {@code shop.ores})
     * @param server the server it lies on
     * @param qty    how many
     * @param away   whether its database is Recovery Pending, the server away
     */
    public record Where(String table, String server, long qty, boolean away) {
    }
}
