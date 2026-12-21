/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.program.iql.query.RowStatement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * A player's database on a network (computers/docs/design/databases.md): its tables, its indexes, and where its files
 * lie: on every server of the network beside master, or on the servers it was given alone, with its log on the
 * Mainframe or on the server given for it. Its own definitions travel with its files, so a new Mainframe attaches it
 * again when it finds them on its servers.
 *
 * <p>Pure: no part of the game.
 */
public final class Database {

    private final UUID id;
    private final String name;
    /* The servers it was given alone, by their nodes; empty for one that shares the network's disks. */
    private final List<UUID> servers = new ArrayList<>();
    /* Every server its files were written on, by their nodes: where a new Mainframe finds it again. */
    private final List<UUID> fileServers = new ArrayList<>();
    private final Map<String, DbTable> tables = new LinkedHashMap<>();
    /* Each index by its name: its table and its columns. */
    private final Map<String, Index> indexes = new LinkedHashMap<>();
    /* Each trigger by its name, lowercased. */
    private final Map<String, Trigger> triggers = new LinkedHashMap<>();
    /* The server its log lies on, by its node; null for the Mainframe. */
    @Nullable
    private UUID logServer;
    /* The network it is attached to; null while none is. */
    @Nullable
    private UUID network;

    /** A database named {@code name}, with its own id. */
    public Database(final UUID id, final String name) {
        this.id = id;
        this.name = name;
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    /** The servers it was given alone, by their nodes; empty for one that shares the network's disks. */
    public List<UUID> servers() {
        return servers;
    }

    /** Every server its files were written on, by their nodes: where a new Mainframe finds it again. */
    public List<UUID> fileServers() {
        return fileServers;
    }

    /** Whether it shares the network's disks with master, and so takes each new server too. */
    public boolean shared() {
        return servers.isEmpty();
    }

    @Nullable
    public UUID logServer() {
        return logServer;
    }

    public void setLogServer(@Nullable final UUID server) {
        this.logServer = server;
    }

    @Nullable
    public UUID network() {
        return network;
    }

    public void attach(@Nullable final UUID network) {
        this.network = network;
    }

    /** Its tables, in the order they were made. */
    public Map<String, DbTable> tables() {
        return tables;
    }

    /** The table {@code table}, whatever its case; null for none. */
    @Nullable
    public DbTable table(final String table) {
        return tables.get(table.toLowerCase(Locale.ROOT));
    }

    public void putTable(final DbTable table) {
        tables.put(table.name().toLowerCase(Locale.ROOT), table);
    }

    public void removeTable(final String table) {
        tables.remove(table.toLowerCase(Locale.ROOT));
        indexes.values().removeIf(index -> index.table().equalsIgnoreCase(table));
        triggers.values().removeIf(trigger -> trigger.table().equalsIgnoreCase(table));
    }

    public Map<String, Index> indexes() {
        return indexes;
    }

    /** Its triggers, by their names lowercased, in the order they were made. */
    public Map<String, Trigger> triggers() {
        return triggers;
    }

    /** The triggers that run after {@code event} on {@code table}, in the order they were made. */
    public List<Trigger> triggersOn(final String table, final RowStatement.TriggerEvent event) {
        final List<Trigger> out = new ArrayList<>();
        for (final Trigger trigger : triggers.values()) {
            if (trigger.event() == event && trigger.table().equalsIgnoreCase(table)) {
                out.add(trigger);
            }
        }
        return out;
    }

    /** How many items its item tables hold, of every kind. */
    public long itemCount() {
        long total = 0L;
        for (final DbTable table : tables.values()) {
            total += table.itemCount();
        }
        return total;
    }

    /** How many rows its tables keep in the engine's index. */
    public long rowCount() {
        long total = 0L;
        for (final DbTable table : tables.values()) {
            total += table.rowCount();
        }
        return total;
    }

    /** What its rows weigh, in bytes. */
    public long rowBytes() {
        long total = 0L;
        for (final DbTable table : tables.values()) {
            total += table.rowBytes();
        }
        return total;
    }

    /** What the files its rows keep weigh, in bytes. */
    public long fileBytes() {
        long total = 0L;
        for (final DbTable table : tables.values()) {
            total += table.fileBytes();
        }
        return total;
    }

    /**
     * An index of a table.
     *
     * @param table   the table it finds rows of
     * @param columns the columns it finds them by
     * @param model   for the Prophet Database's vector index, the embedding model that turns its items into vectors
     *                (computers/docs/design/ai.md); empty for any other index
     * @param builtAt when a vector index was built or last rebuilt, in game ticks
     */
    public record Index(String table, List<String> columns, String model, long builtAt) {

        /** An index of rows by their columns, no vector index. */
        public Index(final String table, final List<String> columns) {
            this(table, columns, "", 0L);
        }

        /** Whether it is a vector index. */
        public boolean vector() {
            return !model.isEmpty();
        }

        /** The same index, built again at {@code now}. */
        public Index rebuilt(final long now) {
            return new Index(table, columns, model, now);
        }
    }

    /**
     * A trigger of a table.
     *
     * @param name  its name
     * @param table the table it watches
     * @param event what it runs after
     * @param body  what it runs, as written
     */
    public record Trigger(String name, String table, RowStatement.TriggerEvent event, String body) {
    }
}
