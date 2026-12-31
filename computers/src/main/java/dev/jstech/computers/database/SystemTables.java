/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.internet.DnsRecord;
import dev.jstech.computers.internet.DnsResolver;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.OwnDomain;
import dev.jstech.computers.machine.IqlStateTables;
import dev.jstech.computers.machine.IqlTables;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.wan.FederatedNetwork;
import dev.jstech.computers.wan.FederatedNetworks;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * master's system tables that describe the network as an IQL server (computers/docs/design/databases.md): its tables
 * and their columns, its views, procedures and jobs, its hosts and names, who holds a session on its databases, the
 * alerts of its event log and what it is crafting. Read only, like every system table: they change only by the world.
 */
@TextHolder
public final class SystemTables {

    /** Every table of the network's databases: its database, its name, its kind, its rows and what they weigh. */
    public static final List<String> TABLES = List.of("database", "table", "kind", "rows", "bytes");
    /** Every column of those tables: its table, its name, its type, whether it takes none and whether it keys. */
    public static final List<String> COLUMNS = List.of("database", "table", "column", "type", "nullable", "key");
    /** The views the engine keeps, and the query each reads by. */
    public static final List<String> VIEWS = List.of("database", "view", "query");
    /** The procedures the engine keeps, and what each runs. */
    public static final List<String> PROCEDURES = List.of("database", "procedure", "body");
    /** The jobs the engine's agent fires: when, whether paused, and what each runs. */
    public static final List<String> JOBS = List.of("job", "schedule", "state", "body");
    /** The table that lists the network's computers. */
    public static final String HOSTS_TABLE = "hosts";
    /** The computers of the network by their hostnames: their kind, their addresses and whether they run. */
    public static final List<String> HOSTS = List.of("hostname", "kind", "ipv4", "ipv6", "state");
    /** The names the network's DNS answers for: the name, its record's type and where it points. */
    public static final List<String> DNS = List.of("name", "type", "target");
    /** Who holds a session on the network's databases: the database each uses, and an open transaction. */
    public static final List<String> SESSIONS = List.of("who", "database", "transaction");
    /**
     * The warnings and errors of the network's event log, newest first; named apart from the machines' own alerts,
     * which a mod's state table answers as {@code alerts}.
     */
    public static final List<String> WARNINGS = List.of("level", "machine", "message", "minutes");
    /** What the network is crafting now: the Operation, the item, its state and how far it went. */
    public static final List<String> CRAFTING = List.of("id", "item", "state", "moved", "requested");
    /**
     * The networks federated with this one, the nearest first: the name an ON NETWORK takes, their domain and address,
     * how far they are, the items a tick the way carries, the milliseconds a call across it waits, how many computers
     * they have and what this network may do there.
     */
    public static final List<String> NETWORKS = List.of("name", "domain", "address", "hops", "speed", "lag",
            "computers", "rights");
    /** These tables' names, in the order the studio lists them after the others. */
    public static final List<String> NAMES = List.of("tables", "columns", "views", "procedures", "jobs", "hosts",
            "dns", "sessions", "warnings", "crafting", "networks");

    private static final TextKey SYSTEM = TextKey.of("jsc.iql.table.kind.system", "system");
    private static final TextKey ITEMS = TextKey.of("jsc.iql.table.kind.items", "items");
    private static final TextKey ROWS = TextKey.of("jsc.iql.table.kind.rows", "rows");
    private static final TextKey YES = IqlStateTables.YES;
    private static final TextKey NO = IqlStateTables.NO;
    private static final TextKey PAUSED = TextKey.of("jsc.iql.table.paused", "paused");
    private static final TextKey SCHEDULED = TextKey.of("jsc.iql.table.scheduled", "scheduled");
    private static final TextKey RUNNING = TextKey.of("jsc.iql.table.host_running", "running");
    private static final TextKey OFF = TextKey.of("jsc.iql.table.host_off", "off");
    private static final TextKey JOB = TextKey.of("jsc.iql.table.job_session", "job %s");
    /* The system tables' columns that hold numbers; every other one holds text. */
    private static final Set<String> NUMBER_COLUMNS = Set.of("qty", "used", "free", "size", "moved", "requested",
            "watts", "row", "starts", "ends", "slot", "rows", "bytes", "minutes", "day", "parameters", "window", "hops",
            "lag", "computers");
    /* The most warnings the table shows, newest first. */
    private static final int MOST_WARNINGS = 200;
    /* Ticks of the world's clock in one of its minutes, as the event log counts them. */
    private static final long TICKS_PER_MINUTE = 1_200L;

    private SystemTables() {
    }

    /** The columns of the system table {@code table} names, or null when it names none of these. */
    @Nullable
    public static List<String> columnsOf(final String table) {
        return switch (table.toLowerCase(Locale.ROOT)) {
            case "tables" -> TABLES;
            case "columns" -> COLUMNS;
            case "views" -> VIEWS;
            case "procedures" -> PROCEDURES;
            case "jobs" -> JOBS;
            case "hosts" -> HOSTS;
            case "dns" -> DNS;
            case "sessions" -> SESSIONS;
            case "warnings" -> WARNINGS;
            case "crafting" -> CRAFTING;
            case "networks" -> NETWORKS;
            default -> null;
        };
    }

    /** The rows of the system table {@code table} names on {@code network}; empty for one it does not name. */
    public static List<Map<String, Text>> rows(final ServerLevel level, final NetworkUuid network,
                                               final String table) {
        return switch (table.toLowerCase(Locale.ROOT)) {
            case "tables" -> tables(level, network);
            case "columns" -> columns(level, network);
            case "views" -> catalog(level, network, IqlDefinition.ObjectType.VIEW, "view", "query");
            case "procedures" -> catalog(level, network, IqlDefinition.ObjectType.PROCEDURE, "procedure", "body");
            case "jobs" -> jobs(level, network);
            case "hosts" -> hosts(level, network);
            case "dns" -> dns(level, network);
            case "sessions" -> sessions(level, network);
            case "warnings" -> warnings(level, network);
            case "crafting" -> crafting(level, network);
            case "networks" -> networks(level, network);
            default -> List.of();
        };
    }

    /** Whom a statement is run for: a job by its name, a player by theirs while on the server, else by their id. */
    public static Text whoIs(final ServerLevel level, final String actor) {
        if (actor.startsWith("job:")) {
            return JOB.with(actor.substring("job:".length()));
        }
        final ServerPlayer player = IqlEngine.playerOf(actor).map(level.getServer().getPlayerList()::getPlayer)
                .orElse(null);
        return Text.literal(player != null ? player.getGameProfile().getName() : actor);
    }

    private static List<Map<String, Text>> tables(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        final List<Database> databases = DatabaseStore.of(level.getServer()).on(network.value());
        for (final String table : IqlTables.TABLES) {
            // Counted by what it lists, not by being read, which would count it again.
            final int count = table.equals("tables")
                    ? IqlTables.TABLES.size() + databases.stream().mapToInt(each -> each.tables().size()).sum()
                    : IqlTables.count(level, network, table);
            rows.add(row(TABLES, RowRunner.MASTER, table, SYSTEM.text(), Integer.toString(count), "0"));
        }
        for (final Database database : databases) {
            for (final DbTable table : database.tables().values()) {
                rows.add(row(TABLES, database.name(), table.name(), table.items() ? ITEMS.text() : ROWS.text(),
                        Integer.toString(table.rowCount()), Long.toString(table.rowBytes() + table.fileBytes())));
            }
        }
        return rows;
    }

    private static List<Map<String, Text>> columns(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final String table : IqlTables.TABLES) {
            final List<String> columns = IqlTables.columnsOf(table);
            for (final String column : columns == null ? List.<String>of() : columns) {
                rows.add(row(COLUMNS, RowRunner.MASTER, table, column,
                        NUMBER_COLUMNS.contains(column) ? "INT" : "TEXT", YES.text(), ""));
            }
        }
        for (final Database database : DatabaseStore.of(level.getServer()).on(network.value())) {
            for (final DbTable table : database.tables().values()) {
                if (table.items()) {
                    rows.add(row(COLUMNS, database.name(), table.name(), "item", "ITEM", NO.text(), "PRIMARY KEY"));
                    rows.add(row(COLUMNS, database.name(), table.name(), "qty", "INT", NO.text(), ""));
                }
                for (final DbColumn column : table.columns()) {
                    final boolean key = table.primaryKey().stream().anyMatch(column.name()::equalsIgnoreCase);
                    rows.add(row(COLUMNS, database.name(), table.name(), column.name(),
                            column.type().serializedName().toUpperCase(Locale.ROOT),
                            column.notNull() || key ? NO.text() : YES.text(),
                            key ? "PRIMARY KEY" : column.references() != null ? "REFERENCES "
                                    + column.references().shown() : column.unique() ? "UNIQUE" : ""));
                }
            }
        }
        return rows;
    }

    private static List<Map<String, Text>> catalog(final ServerLevel level, final NetworkUuid network,
                                                   final IqlDefinition.ObjectType type, final String nameColumn,
                                                   final String bodyColumn) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        if (mainframe == null) {
            return rows;
        }
        for (final IqlSavedObject object : mainframe.iqlCatalog().ofType(type)) {
            // One made as scores.best is the database scores', and is listed there as best.
            final int dot = object.name().indexOf('.');
            final boolean own = dot > 0 && DatabaseStore.of(level.getServer()).named(network.value(),
                    object.name().substring(0, dot)) != null;
            final Map<String, Text> row = new LinkedHashMap<>();
            row.put("database", Text.literal(own ? object.name().substring(0, dot) : RowRunner.MASTER));
            row.put(nameColumn, Text.literal(own ? object.name().substring(dot + 1) : object.name()));
            row.put(bodyColumn, Text.literal(object.body()));
            rows.add(row);
        }
        return rows;
    }

    private static List<Map<String, Text>> jobs(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        if (mainframe == null) {
            return rows;
        }
        for (final IqlSavedObject job : mainframe.iqlCatalog().ofType(IqlDefinition.ObjectType.JOB)) {
            final String schedule = job.triggerKind() == IqlDefinition.TriggerKind.NONE ? ""
                    : job.triggerKind().name() + " " + job.triggerSpec();
            rows.add(row(JOBS, job.name(), schedule.toLowerCase(Locale.ROOT),
                    (mainframe.isJobPaused(job.name()) ? PAUSED : SCHEDULED).text(), job.body()));
        }
        return rows;
    }

    private static List<Map<String, Text>> hosts(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        final Map<String, List<DnsResolver.Host>> named = NetworkDns.view(level, network).hosts();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            final List<DnsResolver.Host> addresses = named.getOrDefault(host.hostname(), List.of());
            final DnsResolver.Host first = addresses.isEmpty() ? new DnsResolver.Host("", "") : addresses.getFirst();
            rows.add(row(HOSTS, host.hostname(), IqlTables.kindOf(level, host), first.ipv4(),
                    first.ipv6(), (host.running() ? RUNNING : OFF).text()));
        }
        return rows;
    }

    private static List<Map<String, Text>> dns(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        final DnsResolver.View view = NetworkDns.view(level, network);
        for (final Map.Entry<String, List<DnsResolver.Host>> name : view.hosts().entrySet()) {
            final String full = name.getKey() + "." + view.zone();
            for (final DnsResolver.Host host : name.getValue()) {
                if (!host.ipv4().isEmpty()) {
                    rows.add(row(DNS, full, "A", host.ipv4()));
                }
                if (!host.ipv6().isEmpty()) {
                    rows.add(row(DNS, full, "AAAA", host.ipv6()));
                }
            }
        }
        for (final OwnDomain domain : view.own()) {
            for (final DnsRecord record : domain.records()) {
                rows.add(row(DNS, record.name().isEmpty() ? domain.name() : record.name() + "." + domain.name(),
                        record.type().name(), record.target()));
            }
        }
        return rows;
    }

    private static List<Map<String, Text>> sessions(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final RowRunner.Session session : RowRunner.sessionsOn(network)) {
            rows.add(row(SESSIONS, whoIs(level, session.actor()), session.database(),
                    (session.transaction() ? YES : NO).text()));
        }
        return rows;
    }

    private static List<Map<String, Text>> warnings(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        final long now = level.getGameTime();
        for (final NetworkEvent event : NetworkEventLog.of(level).newest(network, now,
                one -> one.level() != EventLevel.INFO, MOST_WARNINGS)) {
            final Map<String, Text> row = new LinkedHashMap<>();
            row.put("level", event.level().label().text());
            row.put("machine", Text.literal(event.machineName()));
            row.put("message", event.message());
            row.put("minutes", Text.literal(Long.toString(Math.max(0L, now - event.time()) / TICKS_PER_MINUTE)));
            rows.add(row);
        }
        return rows;
    }

    private static List<Map<String, Text>> crafting(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        if (mainframe == null) {
            return rows;
        }
        for (final INetworkOperation operation : mainframe.liveOperations()) {
            final OperationRecord record = operation.liveRecord();
            if (record.type() != OperationRecord.TYPE_CRAFT || operation.isDone()) {
                continue;
            }
            final Map<String, Text> row = new LinkedHashMap<>();
            row.put("id", Text.literal(ShortId.of(record.id().toString())));
            row.put("item", GameText.of(record.name()));
            row.put("state", Text.literal(OperationRecord.statusName(record.status())));
            row.put("moved", Text.literal(Long.toString(record.moved())));
            row.put("requested", Text.literal(Long.toString(record.requested())));
            rows.add(row);
        }
        return rows;
    }

    private static List<Map<String, Text>> networks(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final FederatedNetwork far : FederatedNetworks.of(level, network)) {
            rows.add(row(NETWORKS, far.name(), far.domain(), far.address(), far.hops(), far.speed(), far.lagMs(),
                    far.computers() == FederatedNetwork.UNSEEN ? "" : far.computers(), String.join(", ", far.may())));
        }
        return rows;
    }

    /* A row of {@code columns}, each cell given in order: a text as it is, anything else as its words. */
    private static Map<String, Text> row(final List<String> columns, final Object... cells) {
        final Map<String, Text> row = new LinkedHashMap<>();
        for (int i = 0; i < columns.size(); i++) {
            final Object cell = cells[i];
            row.put(columns.get(i), cell instanceof Text text ? text : Text.literal(String.valueOf(cell)));
        }
        return row;
    }
}
