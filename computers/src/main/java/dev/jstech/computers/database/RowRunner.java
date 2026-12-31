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
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlDefinitionParser;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.computers.program.iql.query.IVectorSearch;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.computers.program.iql.query.IqlExpr;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.program.iql.query.ITableSource;
import dev.jstech.computers.program.iql.query.QueryError;
import dev.jstech.computers.program.iql.query.QueryEvaluator;
import dev.jstech.computers.program.iql.query.QueryTable;
import dev.jstech.computers.program.iql.query.RowStatement;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextLists;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Runs the statements on a network's databases and the rows of their tables (computers/docs/design/databases.md):
 * makes, changes, empties and drops databases and tables, chooses the database in use, writes rows held to their
 * tables' types and rules, and keeps transactions over rows. master is the network's own: it cannot be dropped,
 * renamed or emptied, its system tables change only by the world, and the player may keep tables of their own in it.
 */
public final class RowRunner {

    private final MainframeBlockEntity mainframe;
    private final ServerLevel level;
    private final NetworkUuid network;
    private final String actor;
    private final IqlDialect dialect;
    private final ITableSource systemTables;
    private final int mostRows;
    private final IEngine engine;

    /** The database master names itself by in every engine. */
    public static final String MASTER = "master";
    /** The table of all the network holds, which every database reads. */
    private static final String ITEMS = "items";
    /** The rows a trigger's body reads as written by the statement that fired it. */
    public static final String INSERTED = "inserted";
    /** The rows a trigger's body reads as gone or changed by the statement that fired it. */
    public static final String DELETED = "deleted";
    private static final long TICKS_PER_DAY = 24_000L;
    /* The database each actor uses on each network, kept while the server runs, as a session's USE is. */
    private static final Map<String, String> USING = new HashMap<>();
    /*
     * Each actor's open transaction on each network: the row changes it made, in order, which its rollback undoes
     * one by one, last first. Only its own: what anyone else wrote meanwhile, and committed, stays.
     */
    private static final Map<String, List<Undo>> TRANSACTIONS = new HashMap<>();
    /* The inserted and deleted rows of each trigger running now, on the server's thread, the innermost last. */
    private static final ThreadLocal<Deque<Map<String, QueryTable>>> FIRING =
            ThreadLocal.withInitial(ArrayDeque::new);

    /**
     * Statements on the databases of {@code mainframe}'s network, which runs in {@code level}, by {@code actor}, in
     * {@code dialect}'s words: its system tables read from {@code systemTables}, a query's rows at most
     * {@code mostRows}, and the item verbs and the triggers' bodies a statement needs run through {@code engine}.
     */
    public RowRunner(final MainframeBlockEntity mainframe, final ServerLevel level, final String actor,
                     final IqlDialect dialect, final ITableSource systemTables, final int mostRows,
                     final IEngine engine) {
        this.mainframe = mainframe;
        this.level = level;
        this.network = mainframe.networkUuid();
        this.actor = actor;
        this.dialect = dialect;
        this.systemTables = systemTables;
        this.mostRows = mostRows;
        this.engine = engine;
    }

    /**
     * Runs the triggers of {@code table} in {@code database} that watch {@code event}, each body reading
     * {@code inserted} and {@code deleted}; null when every one ran, else what stopped the first that failed.
     */
    @Nullable
    public static Done fire(final Database database, final DbTable table, final RowStatement.TriggerEvent event,
                            final QueryTable inserted, final QueryTable deleted, final IEngine engine) {
        for (final Database.Trigger trigger : database.triggersOn(table.name(), event)) {
            FIRING.get().addLast(Map.of(INSERTED, inserted, DELETED, deleted));
            final Done ran;
            try {
                ran = engine.runBody(trigger.name(), IqlDefinitionParser.splitBody(trigger.body()));
            } finally {
                FIRING.get().removeLast();
            }
            if (!ran.ok()) {
                // Triggers firing triggers stop at the one that failed: it alone says why, not each of them in turn.
                final Text first = triggerStoppedWithin(ran.said());
                return first == null ? ran : Done.refused(first);
            }
        }
        return null;
    }

    /**
     * Lets every session go when the server stops: a USE and a transaction last as long as the server runs. A player
     * who leaves ends their transactions, as a real server undoes one whose client is gone.
     */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            USING.clear();
            TRANSACTIONS.clear();
        });
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            if (event.getEntity().getServer() != null) {
                rollBackAll(event.getEntity().getServer(), event.getEntity().getUUID());
            }
        });
    }

    /** The database {@code actor} uses on {@code network}: the one USE chose, or master. */
    public static String using(final NetworkUuid network, final String actor) {
        return USING.getOrDefault(network.value() + "/" + actor, MASTER);
    }

    /**
     * Runs {@code work} with {@code database} as the one {@code actor} uses on {@code network}, and then the one they
     * used before again: a view's statement names the tables of the database it was made in, whoever reads it.
     */
    public static <T> T inDatabase(final NetworkUuid network, final String actor, final String database,
                                   final Supplier<T> work) {
        final String session = network.value() + "/" + actor;
        final String before = USING.put(session, database);
        try {
            return work.get();
        } finally {
            if (before == null) {
                USING.remove(session);
            } else {
                USING.put(session, before);
            }
        }
    }

    /**
     * The database {@code name} on {@code network}, or null when there is none; master's own player tables live in a
     * database of master's name, made the first time one is asked for.
     */
    @Nullable
    public static Database orMaster(final DatabaseStore store, final UUID network, final String name) {
        final Database found = store.named(network, name);
        if (found != null || !MASTER.equalsIgnoreCase(name)) {
            return found;
        }
        final Database master = new Database(UUID.randomUUID(), MASTER);
        master.attach(network);
        store.put(master);
        return master;
    }

    /** Whether {@code actor} has a transaction open on {@code network}, inside which no item moves. */
    public static boolean inTransaction(final NetworkUuid network, final String actor) {
        return TRANSACTIONS.containsKey(network.value() + "/" + actor);
    }

    /**
     * Ends {@code actor}'s session on {@code network}: what a transaction it left open changed is undone, as when a
     * real server loses who had it, and the database it used is let go.
     */
    public static void leave(final MinecraftServer server, final NetworkUuid network, final String actor) {
        USING.remove(network.value() + "/" + actor);
        rollBack(server, network, actor);
    }

    /**
     * Undoes what {@code actor}'s transaction on {@code network} changed and closes it, when one is open; the
     * database it uses stays chosen. What a job left open when its run ended, which nobody is there to commit.
     */
    public static void rollBack(final MinecraftServer server, final NetworkUuid network, final String actor) {
        final List<Undo> undos = TRANSACTIONS.remove(network.value() + "/" + actor);
        if (undos == null) {
            return;
        }
        for (int i = undos.size() - 1; i >= 0; i--) {
            undo(undos.get(i));
        }
        if (!undos.isEmpty()) {
            DatabaseStore.of(server).changed();
        }
    }

    /**
     * The same on every network, for the player {@code player}. A program's session is the machine's: it runs on
     * without its player, and ends when the program does.
     */
    public static void rollBackAll(final MinecraftServer server, final UUID player) {
        final String actor = player.toString();
        for (final String key : List.copyOf(TRANSACTIONS.keySet())) {
            final int slash = key.indexOf('/');
            if (key.substring(slash + 1).equals(actor)) {
                rollBack(server, new NetworkUuid(UUID.fromString(key.substring(0, slash))), actor);
            }
        }
    }

    /** Everyone with a session on {@code network}'s databases: a database chosen by USE, or a transaction open. */
    public static List<Session> sessionsOn(final NetworkUuid network) {
        final String prefix = network.value() + "/";
        final List<String> actors = new ArrayList<>();
        for (final String key : USING.keySet()) {
            if (key.startsWith(prefix)) {
                actors.add(key.substring(prefix.length()));
            }
        }
        for (final String key : TRANSACTIONS.keySet()) {
            if (key.startsWith(prefix) && !actors.contains(key.substring(prefix.length()))) {
                actors.add(key.substring(prefix.length()));
            }
        }
        final List<Session> out = new ArrayList<>(actors.size());
        for (final String actor : actors) {
            out.add(new Session(actor, using(network, actor), inTransaction(network, actor)));
        }
        return out;
    }

    /** What {@code statement} did, or why it was refused. */
    public Done run(final RowStatement statement) {
        return switch (statement) {
            case RowStatement.CreateDatabase create -> createDatabase(create);
            case RowStatement.AlterDatabase alter -> alterDatabase(alter);
            case RowStatement.DropDatabase drop -> dropDatabase(drop.name(), drop.withItems());
            case RowStatement.TruncateDatabase truncate -> truncateDatabase(truncate.name(), truncate.withItems());
            case RowStatement.Use use -> use(use.name());
            case RowStatement.CreateTable create -> createTable(create);
            case RowStatement.AlterTable alter -> alterTable(alter);
            case RowStatement.AddReference add -> addReference(add);
            case RowStatement.DropTable drop -> dropTable(drop.name());
            case RowStatement.TruncateTable truncate -> truncateTable(truncate.name());
            case RowStatement.CreateIndex index -> createIndex(index);
            case RowStatement.DropIndex drop -> dropIndex(drop.name());
            case RowStatement.RebuildIndex rebuild -> rebuildIndex(rebuild.name());
            case RowStatement.Insert insert -> insert(insert);
            case RowStatement.Update update -> update(update);
            case RowStatement.Delete delete -> delete(delete);
            case RowStatement.Transaction transaction -> transaction(transaction.kind());
            case RowStatement.CreateTrigger create -> createTrigger(create);
            case RowStatement.DropTrigger drop -> dropTrigger(drop.name());
        };
    }

    /**
     * The table {@code name} of {@code database} (the one in use when null) as a QUERY reads it: a player's table of a
     * database or of master, or master's system tables; null for none.
     */
    @Nullable
    public QueryTable table(@Nullable final String database, final String name) {
        // Inside a trigger's body, inserted and deleted are the rows of the statement that fired it.
        final Map<String, QueryTable> firing = FIRING.get().peekLast();
        if (database == null && firing != null && firing.containsKey(name.toLowerCase(Locale.ROOT))) {
            return firing.get(name.toLowerCase(Locale.ROOT));
        }
        final String in = database == null ? using(network, actor) : database;
        final Database found = store().named(network.value(), in);
        final Done away = found == null ? null : pending(found);
        if (away != null) {
            throw new QueryError(away.said());
        }
        final DbTable table = found == null ? null : found.table(name);
        if (table != null) {
            return table.asQuery();
        }
        // The system tables are read from every database, as each engine's system views are.
        return found != null || MASTER.equalsIgnoreCase(in) ? systemTables.table(null, name) : null;
    }

    private Done createDatabase(final RowStatement.CreateDatabase create) {
        if (MASTER.equalsIgnoreCase(create.name()) || store().named(network.value(), create.name()) != null) {
            return Done.refused(DatabaseTexts.EXISTS.with(create.name()));
        }
        final List<NetworkHosts.Host> servers = new ArrayList<>();
        for (final String server : create.on()) {
            final Optional<NetworkHosts.Host> host = serverNamed(server);
            if (host.isEmpty()) {
                return Done.refused(DatabaseTexts.NO_SERVER.with(server));
            }
            if (host.get().os() == null) {
                return Done.refused(DatabaseTexts.NO_SYSTEM_SERVER.with(host.get().hostname()));
            }
            servers.add(host.get());
        }
        if (!create.on().isEmpty() && takesLastMasterServer(servers)) {
            return Done.refused(DatabaseTexts.LAST_MASTER_SERVER.with(servers.getLast().hostname()));
        }
        NetworkHosts.Host log = null;
        if (create.logOn() != null) {
            log = serverNamed(create.logOn()).orElse(null);
            if (log == null) {
                return Done.refused(DatabaseTexts.NO_SERVER.with(create.logOn()));
            }
        }
        final Database database = new Database(UUID.randomUUID(), create.name());
        for (final NetworkHosts.Host server : servers) {
            database.servers().add(server.node().value());
        }
        /*
         * Chosen for it, its files go on the servers that can keep files: a storage server with no system holds the
         * network's items and nothing else, and one such server no longer refuses the whole database.
         */
        final List<NetworkHosts.Host> masters = servers.isEmpty() ? masterServers() : List.of();
        final List<NetworkHosts.Host> on = servers.isEmpty() ? withSystem(masters) : servers;
        // The log lies where it was asked, else on the Mainframe, else (a Mainframe whose system keeps no folders has
        // nowhere to put it) on the first of the database's servers, which is then its log's server for ALTER and DROP.
        final Optional<NetworkHosts.Host> onMainframe = mainframeHost();
        final NetworkHosts.Host logHost = log != null ? log
                : onMainframe.orElse(on.isEmpty() ? null : on.getFirst());
        if (logHost == null && !masters.isEmpty()) {
            // Servers there are, and none that keeps files: a database with its files nowhere would be found by nobody.
            return Done.refused(DatabaseTexts.NO_FILE_SERVER.text());
        }
        database.setLogServer(logHost == null || (log == null && onMainframe.isPresent()) ? null
                : logHost.node().value());
        database.attach(network.value());
        store().put(database);
        final List<String> names = new ArrayList<>();
        for (final NetworkHosts.Host server : on) {
            names.add(server.hostname());
        }
        // A database whose files did not all land is not made: it says so, of each server that failed and why.
        final List<NetworkHosts.Host> failed = logHost == null ? List.of()
                : DatabaseFiles.unwritten(level, database, dialect, on, logHost);
        if (!failed.isEmpty()) {
            store().remove(database.id());
            return unwritten(database, failed);
        }
        if (names.isEmpty() && logHost != null) {
            // With no server to keep its data, its log on the Mainframe is all of it there is on a disk.
            names.add(logHost.hostname());
        }
        return Done.ok(DatabaseTexts.CREATED.with(database.name(), String.join(", ", names)));
    }

    /* Why {@code database} could not write its files: each of the servers that failed, and what it lacked. */
    private static Done unwritten(final Database database, final List<NetworkHosts.Host> failed) {
        final List<Text> whys = new ArrayList<>();
        for (final NetworkHosts.Host host : failed) {
            whys.add(DatabaseTexts.SERVER_WHY.with(host.hostname(), (host.os() == null
                    ? DatabaseTexts.WHY_NO_SYSTEM : DatabaseTexts.WHY_NOT_WRITTEN).text()));
        }
        return Done.refused(DatabaseTexts.FILES_UNWRITTEN_WHY.with(database.name(), TextLists.join(", ", whys)));
    }

    /* Those of {@code hosts} with a system installed, which is what keeps files. */
    private static List<NetworkHosts.Host> withSystem(final List<NetworkHosts.Host> hosts) {
        final List<NetworkHosts.Host> out = new ArrayList<>(hosts.size());
        for (final NetworkHosts.Host host : hosts) {
            if (host.os() != null) {
                out.add(host);
            }
        }
        return out;
    }

    private Done alterDatabase(final RowStatement.AlterDatabase alter) {
        final Database database = store().named(network.value(), alter.name());
        if (database == null) {
            return MASTER.equalsIgnoreCase(alter.name()) ? Done.refused(DatabaseTexts.MASTER_ALTER.text())
                    : Done.refused(DatabaseTexts.NO_DATABASE.with(alter.name()));
        }
        final Optional<NetworkHosts.Host> host = serverNamed(alter.addFileOn());
        if (host.isEmpty()) {
            return Done.refused(DatabaseTexts.NO_SERVER.with(alter.addFileOn()));
        }
        if (host.get().os() == null) {
            return Done.refused(DatabaseTexts.NO_SYSTEM_SERVER.with(host.get().hostname()));
        }
        /*
         * One that shares the network's disks goes on sharing them, with a file on that server too: given servers of
         * its own, it would hold its items on those alone, and what it holds on the others would be let go.
         */
        final boolean alone = !database.shared();
        if (alone && takesLastMasterServer(List.of(host.get()))) {
            return Done.refused(DatabaseTexts.LAST_MASTER_SERVER.with(host.get().hostname()));
        }
        final boolean added = alone && !database.servers().contains(host.get().node().value());
        if (added) {
            database.servers().add(host.get().node().value());
            store().changed();
        }
        // Only those with a system keep a file of it: one that shares the network's disks has others among them.
        final List<NetworkHosts.Host> on = withSystem(serversOf(database));
        if (on.stream().noneMatch(server -> server.node().equals(host.get().node()))) {
            on.add(host.get());
        }
        final NetworkHosts.Host log = logOf(database);
        // A file that did not land is not added: the database keeps the servers it had.
        final List<NetworkHosts.Host> failed = log == null ? List.of()
                : DatabaseFiles.unwritten(level, database, dialect, on, log);
        if (!failed.isEmpty()) {
            if (added) {
                database.servers().remove(host.get().node().value());
                store().changed();
            }
            return unwritten(database, failed);
        }
        return Done.ok(DatabaseTexts.ADDED_FILE.with(database.name(), host.get().hostname()));
    }

    private Done dropDatabase(final String name, final boolean withItems) {
        if (MASTER.equalsIgnoreCase(name)) {
            return Done.refused(DatabaseTexts.MASTER_DROP.text());
        }
        final Database database = store().named(network.value(), name);
        if (database == null) {
            return Done.refused(DatabaseTexts.NO_DATABASE.with(name));
        }
        // Its files and its items are gone for good, so no rollback could bring it back.
        if (inTransaction(network, actor)) {
            return Done.refused(DatabaseTexts.NOT_IN_TRANSACTION.with("DROP DATABASE"));
        }
        for (final DbTable table : database.tables().values()) {
            final Done young = tooYoung(table, database.name() + "." + table.name());
            if (young != null) {
                return young;
            }
        }
        if (database.itemCount() > 0 && !withItems) {
            return holdsItems(database);
        }
        destroyItems(database);
        final NetworkHosts.Host log = logOf(database);
        if (log != null) {
            // Named by their places among the servers that keep files, as they were written.
            DatabaseFiles.delete(level, database, dialect, withSystem(serversOf(database)), log);
        }
        store().remove(database.id());
        dropItsViews(name);
        // Another network's database of the same name is another database, and stays in use there.
        USING.entrySet().removeIf(used -> used.getKey().startsWith(network.value() + "/")
                && used.getValue().equalsIgnoreCase(name));
        return Done.ok(DatabaseTexts.DROPPED.with(name));
    }

    /* The views made in the database {@code name}, as {@code scores.best} is, go with it, as its tables do. */
    private void dropItsViews(final String name) {
        final String prefix = name.toLowerCase(Locale.ROOT) + ".";
        boolean any = false;
        for (final IqlSavedObject view : mainframe.iqlCatalog().ofType(IqlDefinition.ObjectType.VIEW)) {
            if (view.name().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                any |= mainframe.iqlCatalog().remove(IqlDefinition.ObjectType.VIEW, view.name());
            }
        }
        if (any) {
            mainframe.markIqlCatalogChanged();
        }
    }

    private Done truncateDatabase(final String name, final boolean withItems) {
        if (MASTER.equalsIgnoreCase(name)) {
            return Done.refused(DatabaseTexts.MASTER_TRUNCATE.text());
        }
        final Database database = store().named(network.value(), name);
        if (database == null) {
            return Done.refused(DatabaseTexts.NO_DATABASE.with(name));
        }
        if (inTransaction(network, actor)) {
            return Done.refused(DatabaseTexts.NOT_IN_TRANSACTION.with("TRUNCATE DATABASE"));
        }
        // A record nobody may change is not emptied with the rest: the whole statement is refused, nothing done.
        for (final DbTable table : database.tables().values()) {
            if (table.seal() == TableSeal.BLOCKCHAIN) {
                return Done.refused(DatabaseTexts.BLOCKCHAIN_LOCKED.with(database.name() + "." + table.name()));
            }
        }
        if (database.itemCount() > 0 && !withItems) {
            return holdsItems(database);
        }
        destroyItems(database);
        for (final DbTable table : database.tables().values()) {
            // A materialized view's rows are its query's, and only its refresh writes them.
            if (table.seal() != TableSeal.MATERIALIZED) {
                table.truncate();
            }
        }
        store().changed();
        return Done.ok(DatabaseTexts.TRUNCATED.with(name, database.tables().size()));
    }

    private Done use(final String name) {
        final Database chosen = store().named(network.value(), name);
        if (!MASTER.equalsIgnoreCase(name) && chosen == null) {
            return Done.refused(DatabaseTexts.NO_DATABASE.with(name));
        }
        final Done away = chosen == null ? null : pending(chosen);
        if (away != null) {
            return away;
        }
        final String key = network.value() + "/" + actor;
        // Whoever chose master is in it all the same, and is listed among who is on the engine.
        USING.put(key, chosen == null ? MASTER : chosen.name());
        return Done.ok(DatabaseTexts.CHANGED_CONTEXT.with(MASTER.equalsIgnoreCase(name) ? MASTER : name));
    }

    private Done createTable(final RowStatement.CreateTable create) {
        final Database database = databaseOf(create.name().database(), true);
        if (database == null) {
            return Done.refused(DatabaseTexts.NO_DATABASE.with(create.name().database()));
        }
        final Done away = pending(database);
        if (away != null) {
            return away;
        }
        if (database.table(create.name().table()) != null || isSystem(database, create.name().table())) {
            return Done.refused(DatabaseTexts.TABLE_EXISTS.with(create.name().table()));
        }
        final List<DbColumn> columns = new ArrayList<>();
        for (final RowStatement.ColumnSpec column : create.columns()) {
            if (column.references() != null && !inside(database, column.references())) {
                return Done.refused(DatabaseTexts.REFERENCES_ELSEWHERE.with(column.name()));
            }
            columns.add(columnOf(database, create.name().table(), create.primaryKey(), column));
        }
        for (final DbColumn column : columns) {
            final Text wrong = DbReferences.wrong(database, create.name().table(), columns, create.primaryKey(),
                    column);
            if (wrong != null) {
                return Done.refused(wrong);
            }
        }
        final DbTable table = new DbTable(create.name().table(), create.items(), columns, create.primaryKey());
        database.putTable(table);
        store().changed();
        note(new Created(database, table));
        return Done.ok(DatabaseTexts.TABLE_CREATED.with(create.name().shown()));
    }

    private Done alterTable(final RowStatement.AlterTable alter) {
        final Found found = find(alter.name());
        if (found.refusal() != null) {
            return found.refusal();
        }
        final DbTable table = found.table();
        if (table.seal() != TableSeal.NONE) {
            return Done.refused((table.seal() == TableSeal.BLOCKCHAIN ? DatabaseTexts.BLOCKCHAIN_LOCKED
                    : DatabaseTexts.MATERIALIZED).with(alter.name().shown()));
        }
        // A column changes every row in its place, the rows a rollback would put back among them.
        if (inTransaction(network, actor)) {
            return Done.refused(DatabaseTexts.NOT_IN_TRANSACTION.with("ALTER TABLE"));
        }
        if (alter.add() != null) {
            if (table.columnIndex(alter.add().name()) >= 0) {
                return Done.refused(DatabaseTexts.TABLE_EXISTS.with(alter.add().name()));
            }
            if (alter.add().primaryKey() && !table.primaryKey().isEmpty()) {
                return Done.refused(DatabaseTexts.HAS_KEY.with(alter.name().shown()));
            }
            if (alter.add().references() != null && !inside(found.database(), alter.add().references())) {
                return Done.refused(DatabaseTexts.REFERENCES_ELSEWHERE.with(alter.add().name()));
            }
            final DbColumn added = columnOf(found.database(), table.name(), table.primaryKey(), alter.add());
            final Text wrong = DbReferences.wrong(found.database(), table.name(), table.columns(), table.primaryKey(),
                    added);
            if (wrong != null) {
                return Done.refused(wrong);
            }
            // The rows there are take the column by its rules, as a row written would, or it is not added.
            final DbTable.Refusal broken = table.addColumn(added, alter.add().primaryKey());
            if (broken != null) {
                return Done.refused(refusalText(broken, 0));
            }
            final Text missing = DbReferences.missing(found.database(), table, table.rows());
            if (missing != null) {
                table.dropColumn(table.columnIndex(added.name()));
                return Done.refused(missing);
            }
            store().changed();
            return Done.ok(DatabaseTexts.COLUMN_ADDED.with(alter.add().name(), alter.name().shown()));
        }
        final int at = table.columnIndex(alter.drop());
        if (at < 0) {
            return Done.refused(DatabaseTexts.NO_COLUMN.with(alter.drop()));
        }
        if (table.primaryKey().stream().anyMatch(key -> key.equalsIgnoreCase(alter.drop()))) {
            return Done.refused(DatabaseTexts.KEY_COLUMN.with(alter.drop()));
        }
        final DbTable by = DbReferences.by(found.database(), table);
        if (by != null && by.columns().stream().anyMatch(column -> column.references() != null
                && column.references().table().equalsIgnoreCase(table.name())
                && column.references().column().equalsIgnoreCase(alter.drop()))) {
            return Done.refused(DatabaseTexts.TABLE_REFERENCED.with(alter.drop(), by.name()));
        }
        table.dropColumn(at);
        store().changed();
        return Done.ok(DatabaseTexts.COLUMN_DROPPED.with(alter.drop(), alter.name().shown()));
    }

    /* A rule on a column that is there: every row has to keep it already, or the column stays as it was. */
    private Done addReference(final RowStatement.AddReference add) {
        final Found found = find(add.name());
        if (found.refusal() != null) {
            return found.refusal();
        }
        final DbTable table = found.table();
        if (table.seal() != TableSeal.NONE) {
            return Done.refused((table.seal() == TableSeal.BLOCKCHAIN ? DatabaseTexts.BLOCKCHAIN_LOCKED
                    : DatabaseTexts.MATERIALIZED).with(add.name().shown()));
        }
        if (inTransaction(network, actor)) {
            return Done.refused(DatabaseTexts.NOT_IN_TRANSACTION.with("ALTER TABLE"));
        }
        final int at = table.columnIndex(add.column());
        if (at < 0) {
            return Done.refused(DatabaseTexts.NO_COLUMN.with(add.column()));
        }
        if (!inside(found.database(), add.references())) {
            return Done.refused(DatabaseTexts.REFERENCES_ELSEWHERE.with(add.column()));
        }
        final DbColumn was = table.columns().get(at);
        final DbColumn now = new DbColumn(was.name(), was.type(), was.notNull(), was.unique(), was.defaultValue(),
                reference(found.database(), table.name(), table.primaryKey(), add.references(), add.referenced()));
        final Text wrong = DbReferences.wrong(found.database(), table.name(), table.columns(), table.primaryKey(),
                now);
        if (wrong != null) {
            return Done.refused(wrong);
        }
        table.column(at, now);
        final Text missing = DbReferences.missing(found.database(), table, table.rows());
        if (missing != null) {
            table.column(at, was);
            return Done.refused(missing);
        }
        store().changed();
        return Done.ok(DatabaseTexts.REFERENCE_ADDED.with(now.name(), now.references().shown()));
    }

    /* A column of a table called {@code own}, whose key is {@code ownKey}, as it was asked for. */
    private static DbColumn columnOf(final Database database, final String own, final List<String> ownKey,
                                     final RowStatement.ColumnSpec column) {
        return new DbColumn(column.name(), column.type(), column.notNull(), column.unique(), column.defaultValue(),
                column.references() == null ? null : reference(database, own, ownKey, column.references(),
                        column.referencedColumn()));
    }

    /* What a column references: the column named after the table, or that table's key where none is. */
    private static DbColumn.Reference reference(final Database database, final String own, final List<String> ownKey,
                                                final RowStatement.TableName to, @Nullable final String column) {
        if (column != null) {
            return new DbColumn.Reference(to.table(), column);
        }
        final DbTable table = to.table().equalsIgnoreCase(own) ? null : database.table(to.table());
        final List<String> key = table == null ? ownKey : table.primaryKey();
        return new DbColumn.Reference(to.table(), key.size() == 1 ? key.getFirst() : "");
    }

    /* Whether a table named in a reference is one of {@code database}: a reference does not leave it. */
    private static boolean inside(final Database database, final RowStatement.TableName name) {
        return name.database() == null || name.database().equalsIgnoreCase(database.name());
    }

    private Done dropTable(final RowStatement.TableName name) {
        final Found found = find(name);
        if (found.refusal() != null) {
            return found.refusal();
        }
        if (found.table().itemCount() > 0) {
            return Done.refused(DatabaseTexts.TABLE_HOLDS_ITEMS.with(name.shown(), found.table().itemCount(),
                    name.shown()));
        }
        final Done young = tooYoung(found.table(), name.shown());
        if (young != null) {
            return young;
        }
        final DbTable by = DbReferences.by(found.database(), found.table());
        if (by != null) {
            return Done.refused(DatabaseTexts.TABLE_REFERENCED.with(name.shown(), by.name()));
        }
        final Dropped dropped = Dropped.of(found.database(), found.table());
        found.database().removeTable(found.table().name());
        store().changed();
        note(dropped);
        return Done.ok(DatabaseTexts.TABLE_DROPPED.with(name.shown()));
    }

    /*
     * Why {@code table}, called {@code shown}, may not go yet, or null when it may: a blockchain table goes only once
     * its newest row is old enough, by itself or with its database, so nobody wipes a record that is fresh.
     */
    @Nullable
    private Done tooYoung(final DbTable table, final String shown) {
        if (table.seal() != TableSeal.BLOCKCHAIN) {
            return null;
        }
        final long newest = BlockchainRows.newestDay(table);
        final long age = newest < 0 ? BlockchainRows.RETENTION_DAYS : level.getDayTime() / TICKS_PER_DAY - newest;
        return age >= BlockchainRows.RETENTION_DAYS ? null
                : Done.refused(DatabaseTexts.BLOCKCHAIN_YOUNG.with(shown, age, BlockchainRows.RETENTION_DAYS));
    }

    private Done truncateTable(final RowStatement.TableName name) {
        final Found found = find(name);
        if (found.refusal() != null) {
            return found.refusal();
        }
        if (found.table().itemCount() > 0) {
            return Done.refused(DatabaseTexts.TABLE_HOLDS_ITEMS.with(name.shown(), found.table().itemCount(),
                    name.shown()));
        }
        if (found.table().seal() != TableSeal.NONE) {
            return Done.refused((found.table().seal() == TableSeal.BLOCKCHAIN ? DatabaseTexts.BLOCKCHAIN_LOCKED
                    : DatabaseTexts.MATERIALIZED).with(name.shown()));
        }
        final DbTable by = DbReferences.by(found.database(), found.table());
        if (by != null && !by.rows().isEmpty()) {
            return Done.refused(DatabaseTexts.TABLE_REFERENCED.with(name.shown(), by.name()));
        }
        // Emptying a table takes out each of its rows: noted from the last, a rollback puts them back in their order.
        final List<List<IqlValue>> rows = found.table().rows();
        for (int i = rows.size() - 1; i >= 0; i--) {
            note(new Deleted(found.table(), rows.get(i)));
        }
        found.table().truncate();
        store().changed();
        return Done.ok(DatabaseTexts.TABLE_TRUNCATED.with(name.shown()));
    }

    private Done createIndex(final RowStatement.CreateIndex index) {
        if (index.vector() && dialect == IqlDialect.PROPHET && ITEMS.equalsIgnoreCase(index.table().table())) {
            return indexTheItems(index);
        }
        final Found found = find(index.table());
        if (found.refusal() != null) {
            return found.refusal();
        }
        for (final String column : index.columns()) {
            if (found.table().columnIndex(column) < 0 && !DbTable.ITEM_COLUMNS.contains(column.toLowerCase(
                    Locale.ROOT))) {
                return Done.refused(DatabaseTexts.NO_COLUMN.with(column));
            }
        }
        // A vector index is the Prophet Database's, over a table's item column (computers/docs/design/ai.md).
        if (index.vector()) {
            if (dialect != IqlDialect.PROPHET) {
                return Done.refused(DatabaseTexts.VECTOR_PROPHET_ONLY.text());
            }
            if (!isItemColumn(index)) {
                return Done.refused(DatabaseTexts.VECTOR_ITEMS_ONLY.text());
            }
            found.database().indexes().put(index.name(), new Database.Index(found.table().name(), index.columns(),
                    index.model(), level.getGameTime()));
        } else {
            found.database().indexes().put(index.name(), new Database.Index(found.table().name(), index.columns()));
        }
        store().changed();
        return Done.ok(DatabaseTexts.INDEX_CREATED.with(index.name(), index.table().shown()));
    }

    /*
     * A vector index over what the network itself holds: it reads what an item is and writes nothing, so the system
     * table takes one as a table of the player's does. The database in use keeps it, master when none is.
     */
    private Done indexTheItems(final RowStatement.CreateIndex index) {
        final Database database = databaseOf(index.table().database(), true);
        if (database == null) {
            return Done.refused(DatabaseTexts.NO_DATABASE.with(index.table().database()));
        }
        final Done away = pending(database);
        if (away != null) {
            return away;
        }
        if (!isItemColumn(index)) {
            return Done.refused(DatabaseTexts.VECTOR_ITEMS_ONLY.text());
        }
        database.indexes().put(index.name(),
                new Database.Index(ITEMS, index.columns(), index.model(), level.getGameTime()));
        store().changed();
        return Done.ok(DatabaseTexts.INDEX_CREATED.with(index.name(), index.table().shown()));
    }

    /* Whether an index is over the item column and no other, which is all a vector index reads. */
    private static boolean isItemColumn(final RowStatement.CreateIndex index) {
        return index.columns().size() == 1
                && DbTable.ITEM_COLUMNS.getFirst().equalsIgnoreCase(index.columns().getFirst());
    }

    /**
     * What a statement's VECTOR_DISTANCE reads: the vector indexes of the database in use, while their models are
     * loaded on the network (computers/docs/design/ai.md).
     */
    public IVectorSearch vectors() {
        return VectorIndexes.of(level, network, databaseOf(null, false));
    }

    private Done dropIndex(final String name) {
        final Database database = databaseOf(null, false);
        final Database.Index gone = database == null ? null : database.indexes().remove(name);
        if (gone == null) {
            return Done.refused(DatabaseTexts.NO_INDEX.with(name));
        }
        store().changed();
        return Done.ok(DatabaseTexts.INDEX_DROPPED.with(name));
    }

    /* A vector index built again: every item of its table read afresh through its model. */
    private Done rebuildIndex(final String name) {
        final Database database = databaseOf(null, false);
        final Database.Index index = database == null ? null : database.indexes().get(name);
        if (index == null) {
            return Done.refused(DatabaseTexts.NO_INDEX.with(name));
        }
        database.indexes().put(name, index.rebuilt(level.getGameTime()));
        VectorIndexes.forget();
        store().changed();
        return Done.ok(DatabaseTexts.INDEX_REBUILT.with(name));
    }

    private Done insert(final RowStatement.Insert insert) {
        final Found found = writable(insert.table());
        if (found.refusal() != null) {
            return found.refusal();
        }
        final QueryEvaluator evaluator = evaluator();
        final List<List<IqlValue>> given = new ArrayList<>();
        if (insert.query() != null) {
            given.addAll(evaluator.run(insert.query()).rows());
        } else {
            for (final List<IqlExpr> row : insert.values()) {
                final List<IqlValue> values = new ArrayList<>(row.size());
                for (final IqlExpr value : row) {
                    values.add(evaluator.value(value));
                }
                given.add(values);
            }
        }
        final DbTable table = found.table();
        // A blockchain table's rows are written by its own columns: the chain's are the engine's to fill.
        final boolean chained = table.seal() == TableSeal.BLOCKCHAIN;
        final List<String> named = chained && insert.columns().isEmpty() ? BlockchainRows.ownColumns(table)
                : insert.columns();
        // A statement writes all its rows or none: what it wrote before a refusal is undone.
        final List<List<IqlValue>> before = new ArrayList<>(table.rows());
        final List<List<IqlValue>> made = new ArrayList<>(given.size());
        for (final List<IqlValue> values : given) {
            final List<IqlValue> row = new ArrayList<>();
            final DbTable.Refusal wrong = table.rowOf(named, values, row);
            if (wrong != null) {
                return undone(table, before, refusalText(wrong, named.isEmpty()
                        ? table.columns().size() : named.size()));
            }
            if (chained) {
                BlockchainRows.chain(table, row, level.getDayTime() / TICKS_PER_DAY,
                        TeracoinState.of(level.getServer()).chain().height());
            }
            final DbTable.Refusal clash = table.clash(row, -1);
            if (clash != null) {
                return undone(table, before, refusalText(clash, 0));
            }
            table.rows().add(row);
            made.add(row);
        }
        final Text missing = DbReferences.missing(found.database(), table, made);
        if (missing != null) {
            return undone(table, before, missing);
        }
        final Done stopped = fire(found.database(), table, RowStatement.TriggerEvent.INSERT, table.withRows(made),
                table.withRows(List.of()), engine);
        if (stopped != null) {
            return undone(table, before, DatabaseTexts.STATEMENT_UNDONE.with(stopped.said()));
        }
        store().changed();
        for (final List<IqlValue> row : made) {
            note(new Inserted(table, row));
        }
        return Done.ok(affected(made.size()));
    }

    /* Why {@code database} cannot go while it holds items: how many, in which tables, and how to move them all out. */
    private Done holdsItems(final Database database) {
        final List<String> tables = new ArrayList<>();
        for (final DbTable table : database.tables().values()) {
            if (table.itemCount() > 0) {
                tables.add(table.name());
            }
        }
        return Done.refused(DatabaseTexts.HOLDS_ITEMS.with(database.name(),
                String.format(Locale.ROOT, "%,d", database.itemCount()), String.join(", ", tables),
                database.name()));
    }

    /* {@code table}'s rows put back as they were, and what refused the statement that changed them. */
    private Done undone(final DbTable table, final List<List<IqlValue>> before, final Text why) {
        table.rows().clear();
        table.rows().addAll(before);
        return Done.refused(why);
    }

    /*
     * An UPDATE of a table of items: its own columns written for the kinds its WHERE keeps, held to their types and
     * rules as a row's are. What it holds, the item and how many, is the item verbs' to change.
     */
    private Done updateItems(final RowStatement.Update update, final Database database, final DbTable table) {
        final int[] at = new int[update.set().size()];
        final List<IqlExpr> values = new ArrayList<>(at.length);
        for (int i = 0; i < at.length; i++) {
            final String column = update.set().get(i).column();
            at[i] = table.columnIndex(column);
            if (at[i] < 0) {
                return Done.refused(DbTable.ITEM_COLUMNS.contains(column.toLowerCase(Locale.ROOT))
                        ? DatabaseTexts.ITEM_TABLE_ROWS.with(table.name()) : DatabaseTexts.NO_COLUMN.with(column));
            }
            values.add(update.set().get(i).value());
        }
        final List<String> kinds = List.copyOf(table.held().keySet());
        final Map<String, List<IqlValue>> before = new LinkedHashMap<>(table.extras());
        final List<OwnUpdated> made = new ArrayList<>();
        final List<List<IqlValue>> was = new ArrayList<>();
        final List<List<IqlValue>> changed = new ArrayList<>();
        for (final QueryEvaluator.Matched one : evaluator().rowsWhere(table.asQuery(), update.table().table(),
                update.where(), values)) {
            final String kind = kinds.get(one.row());
            final List<IqlValue> old = table.own(kind);
            final List<IqlValue> own = new ArrayList<>(old);
            for (int i = 0; i < at.length; i++) {
                final DbColumn column = table.columns().get(at[i]);
                final IqlValue typed = DbTypes.coerce(one.values().get(i), column.type());
                if (typed == null || typed.isNull() && column.notNull()) {
                    return undone(table, before, (typed == null ? DatabaseTexts.WRONG_TYPE
                            : DatabaseTexts.NOT_NULL).with(column.name()));
                }
                own.set(at[i], typed);
            }
            final DbTable.Refusal clash = table.ownClash(kind, own);
            if (clash != null) {
                return undone(table, before, refusalText(clash, 0));
            }
            // What the kind had written for it, the very list, so undoing this change leaves the one before it found.
            final List<IqlValue> kept = table.extras().get(kind);
            table.writeOwn(kind, own);
            made.add(new OwnUpdated(table, kind, kept != null && fits(table, kept) ? kept : old,
                    table.extras().get(kind)));
            final long qty = table.held().get(kind);
            was.add(DbTable.itemRow(kind, qty, old));
            changed.add(DbTable.itemRow(kind, qty, own));
        }
        final Done stopped = fire(database, table, RowStatement.TriggerEvent.UPDATE, table.withRows(changed),
                table.withRows(was), engine);
        if (stopped != null) {
            return undone(table, before, DatabaseTexts.STATEMENT_UNDONE.with(stopped.said()));
        }
        store().changed();
        made.forEach(this::note);
        return Done.ok(affected(made.size()));
    }

    /* The own columns of the item table {@code table} put back as they were, and what refused the statement. */
    private static Done undone(final DbTable table, final Map<String, List<IqlValue>> before, final Text why) {
        table.extras().clear();
        table.extras().putAll(before);
        return Done.refused(why);
    }

    private Done update(final RowStatement.Update update) {
        final Found named = find(update.table());
        if (named.refusal() == null && named.table().items()) {
            return updateItems(update, named.database(), named.table());
        }
        final Found found = changeable(update.table());
        if (found.refusal() != null) {
            return found.refusal();
        }
        final DbTable table = found.table();
        final List<IqlExpr> values = new ArrayList<>();
        final int[] at = new int[update.set().size()];
        for (int i = 0; i < update.set().size(); i++) {
            at[i] = table.columnIndex(update.set().get(i).column());
            if (at[i] < 0) {
                return Done.refused(DatabaseTexts.NO_COLUMN.with(update.set().get(i).column()));
            }
            values.add(update.set().get(i).value());
        }
        final List<QueryEvaluator.Matched> matched = evaluator().rowsWhere(table.asQuery(), update.table().table(),
                update.where(), values);
        final List<List<IqlValue>> before = new ArrayList<>(table.rows());
        final List<List<IqlValue>> changed = new ArrayList<>(matched.size());
        final List<List<IqlValue>> was = new ArrayList<>(matched.size());
        for (final QueryEvaluator.Matched one : matched) {
            final List<IqlValue> row = new ArrayList<>(table.rows().get(one.row()));
            for (int i = 0; i < at.length; i++) {
                final DbColumn column = table.columns().get(at[i]);
                final IqlValue typed = DbTypes.coerce(one.values().get(i), column.type());
                if (typed == null) {
                    return undone(table, before, DatabaseTexts.WRONG_TYPE.with(column.name()));
                }
                if (typed.isNull() && (column.notNull() || table.primaryKey().contains(column.name()))) {
                    return undone(table, before, DatabaseTexts.NOT_NULL.with(column.name()));
                }
                row.set(at[i], typed);
            }
            final DbTable.Refusal clash = table.clash(row, one.row());
            if (clash != null) {
                return undone(table, before, refusalText(clash, 0));
            }
            was.add(table.rows().get(one.row()));
            table.rows().set(one.row(), row);
            changed.add(row);
        }
        final Text missing = DbReferences.missing(found.database(), table, changed);
        final Text held = missing != null ? missing : DbReferences.held(found.database(), table, was);
        if (held != null) {
            return undone(table, before, held);
        }
        final Done stopped = fire(found.database(), table, RowStatement.TriggerEvent.UPDATE,
                table.withRows(changed), table.withRows(was), engine);
        if (stopped != null) {
            return undone(table, before, DatabaseTexts.STATEMENT_UNDONE.with(stopped.said()));
        }
        store().changed();
        for (int i = 0; i < changed.size(); i++) {
            note(new Updated(table, was.get(i), changed.get(i)));
        }
        return Done.ok(affected(matched.size()));
    }

    private Done delete(final RowStatement.Delete delete) {
        final Found found = changeable(delete.table());
        if (found.refusal() != null) {
            return found.refusal();
        }
        final DbTable table = found.table();
        final List<QueryEvaluator.Matched> matched = evaluator().rowsWhere(table.asQuery(), delete.table().table(),
                delete.where(), List.of());
        final List<List<IqlValue>> before = new ArrayList<>(table.rows());
        // One pass keeps the rows WHERE did not take: removing them one by one would move the rest each time.
        final boolean[] gone = new boolean[before.size()];
        final List<List<IqlValue>> removed = new ArrayList<>(matched.size());
        for (final QueryEvaluator.Matched one : matched) {
            gone[one.row()] = true;
            removed.add(before.get(one.row()));
        }
        table.rows().clear();
        for (int r = 0; r < before.size(); r++) {
            if (!gone[r]) {
                table.rows().add(before.get(r));
            }
        }
        final Text held = DbReferences.held(found.database(), table, removed);
        if (held != null) {
            return undone(table, before, held);
        }
        final Done stopped = fire(found.database(), table, RowStatement.TriggerEvent.DELETE,
                table.withRows(List.of()), table.withRows(removed), engine);
        if (stopped != null) {
            return undone(table, before, DatabaseTexts.STATEMENT_UNDONE.with(stopped.said()));
        }
        store().changed();
        for (final List<IqlValue> row : removed) {
            note(new Deleted(table, row));
        }
        return Done.ok(affected(matched.size()));
    }

    private Done createTrigger(final RowStatement.CreateTrigger create) {
        final Database database = databaseOf(create.table().database(), true);
        if (database == null) {
            return Done.refused(DatabaseTexts.NO_DATABASE.with(create.table().database()));
        }
        final DbTable table = database.table(create.table().table());
        if (table == null) {
            return Done.refused(isSystem(database, create.table().table())
                    ? DatabaseTexts.SYSTEM_TABLE.with(create.table().table())
                    : DatabaseTexts.NO_TABLE.with(create.table().shown()));
        }
        final String key = create.name().toLowerCase(Locale.ROOT);
        if (database.triggers().containsKey(key)) {
            return Done.refused(DatabaseTexts.TABLE_EXISTS.with(create.name()));
        }
        database.triggers().put(key, new Database.Trigger(create.name(), table.name(), create.event(),
                create.body()));
        store().changed();
        return Done.ok(DatabaseTexts.TRIGGER_CREATED.with(create.name(), table.name()));
    }

    private Done dropTrigger(final RowStatement.TableName name) {
        final Database database = databaseOf(name.database(), false);
        final Database.Trigger gone = database == null ? null
                : database.triggers().remove(name.table().toLowerCase(Locale.ROOT));
        if (gone == null) {
            return Done.refused(DatabaseTexts.NO_TRIGGER.with(name.shown()));
        }
        store().changed();
        return Done.ok(DatabaseTexts.TRIGGER_DROPPED.with(gone.name()));
    }

    private Done transaction(final RowStatement.Transaction.Kind kind) {
        final String key = network.value() + "/" + actor;
        switch (kind) {
            case BEGIN -> {
                if (TRANSACTIONS.containsKey(key)) {
                    return Done.refused(DatabaseTexts.ALREADY_IN_TRANSACTION.text());
                }
                TRANSACTIONS.put(key, new ArrayList<>());
                return Done.ok(DatabaseTexts.BEGUN.text());
            }
            case COMMIT -> {
                return TRANSACTIONS.remove(key) == null ? Done.refused(DatabaseTexts.NO_TRANSACTION.text())
                        : Done.ok(DatabaseTexts.COMMITTED.text());
            }
            default -> {
                final List<Undo> undos = TRANSACTIONS.remove(key);
                if (undos == null) {
                    return Done.refused(DatabaseTexts.NO_TRANSACTION.text());
                }
                int kept = 0;
                int rows = 0;
                for (int i = undos.size() - 1; i >= 0; i--) {
                    final int changed = undos.get(i).rows();
                    if (undo(undos.get(i))) {
                        rows += changed;
                    } else {
                        kept += changed;
                    }
                }
                store().changed();
                if (kept > 0) {
                    return Done.ok(DatabaseTexts.ROLLED_BACK_KEPT.with(rows, kept));
                }
                return Done.ok(rows == 1 ? DatabaseTexts.ROLLED_BACK_ONE.text()
                        : DatabaseTexts.ROLLED_BACK.with(rows));
            }
        }
    }

    /* Notes a row change made inside the actor's open transaction, for its rollback to undo; none outside one. */
    private void note(final Undo change) {
        final List<Undo> undos = TRANSACTIONS.get(network.value() + "/" + actor);
        if (undos != null) {
            undos.add(change);
        }
    }

    /*
     * Undoes one change of a rolled-back transaction, on the row it made, found as that very row: a row someone else
     * changed or removed since is theirs now, and stays as they left it, and a row whose key another row took since is
     * not put back over it, so no two rows ever share a key; nor is a row put back in a table whose columns someone
     * else changed since. Whether the change was undone.
     */
    private static boolean undo(final Undo change) {
        return switch (change) {
            case Inserted inserted -> {
                removeSame(inserted.table().rows(), inserted.row());
                yield true;
            }
            case Updated updated -> {
                final int at = indexOfSame(updated.table().rows(), updated.now());
                if (at < 0 || !fits(updated.table(), updated.was())
                        || updated.table().clash(updated.was(), at) != null) {
                    yield false;
                }
                updated.table().rows().set(at, updated.was());
                yield true;
            }
            case OwnUpdated own -> {
                // Written again by somebody else since, or gone with the last of its kind: theirs, and left as it is.
                final boolean same = own.table().extras().get(own.kind()) == own.now()
                        && fits(own.table(), own.was()) && own.table().ownClash(own.kind(), own.was()) == null;
                if (same) {
                    own.table().extras().put(own.kind(), own.was());
                }
                yield same;
            }
            case Deleted deleted -> {
                if (!fits(deleted.table(), deleted.row()) || deleted.table().clash(deleted.row(), -1) != null) {
                    yield false;
                }
                deleted.table().rows().add(deleted.row());
                yield true;
            }
            case Created created -> {
                final String name = created.table().name();
                // One somebody else wrote rows in or moved items to since is theirs too, and stays.
                final boolean empty = created.table().rowCount() == 0;
                if (empty && created.database().table(name) == created.table()) {
                    created.database().removeTable(name);
                }
                yield empty;
            }
            case Dropped dropped -> {
                if (dropped.database().table(dropped.table().name()) != null) {
                    yield false;
                }
                dropped.database().putTable(dropped.table());
                dropped.indexes().forEach(dropped.database().indexes()::putIfAbsent);
                dropped.triggers().forEach(dropped.database().triggers()::putIfAbsent);
                yield true;
            }
        };
    }

    /* Whether {@code row} still has a value for each of {@code table}'s columns, no more and no fewer. */
    private static boolean fits(final DbTable table, final List<IqlValue> row) {
        return row.size() == table.columns().size();
    }

    private static int indexOfSame(final List<List<IqlValue>> rows, final List<IqlValue> row) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i) == row) {
                return i;
            }
        }
        return -1;
    }

    private static void removeSame(final List<List<IqlValue>> rows, final List<IqlValue> row) {
        final int at = indexOfSame(rows, row);
        if (at >= 0) {
            rows.remove(at);
        }
    }

    /* A table that takes rows: a player's table, never a system table or an item table. */
    private Found writable(final RowStatement.TableName name) {
        final Found found = find(name);
        if (found.refusal() == null && found.table().items()) {
            return new Found(null, null, Done.refused(DatabaseTexts.ITEM_TABLE_ROWS.with(name.table())));
        }
        if (found.refusal() == null && found.table().seal() == TableSeal.MATERIALIZED) {
            return new Found(null, null, Done.refused(DatabaseTexts.MATERIALIZED.with(name.shown())));
        }
        return found;
    }

    /* A table whose rows a statement changes or takes, which a blockchain table refuses: the table, or why not. */
    private Found changeable(final RowStatement.TableName name) {
        final Found found = writable(name);
        if (found.refusal() == null && found.table().seal() == TableSeal.BLOCKCHAIN) {
            return new Found(null, null, Done.refused(DatabaseTexts.BLOCKCHAIN_LOCKED.with(name.shown())));
        }
        return found;
    }

    private Found find(final RowStatement.TableName name) {
        final Database database = databaseOf(name.database(), false);
        if (database == null) {
            final String in = name.database() == null ? using(network, actor) : name.database();
            if (MASTER.equalsIgnoreCase(in) && systemTables.table(null, name.table()) != null) {
                return new Found(null, null, Done.refused(DatabaseTexts.SYSTEM_TABLE.with(name.table())));
            }
            return new Found(null, null, MASTER.equalsIgnoreCase(in)
                    ? Done.refused(DatabaseTexts.NO_TABLE.with(name.shown()))
                    : Done.refused(DatabaseTexts.NO_DATABASE.with(in)));
        }
        final Done away = pending(database);
        if (away != null) {
            return new Found(null, null, away);
        }
        final DbTable table = database.table(name.table());
        if (table == null) {
            return new Found(null, null, isSystem(database, name.table())
                    ? Done.refused(DatabaseTexts.SYSTEM_TABLE.with(name.table()))
                    : Done.refused(DatabaseTexts.NO_TABLE.with(name.shown())));
        }
        return new Found(database, table, null);
    }

    /* Why {@code database} cannot be opened now: a server of its files is away; null when it can. */
    @Nullable
    private Done pending(final Database database) {
        final String away = DatabaseFiles.awayFileServer(level, network, database);
        return away == null ? null : Done.refused(DatabaseTexts.RECOVERY_PENDING.with(database.name(), away));
    }

    /*
     * The database a statement names, or the one in use; master's own player tables live in a database of master's
     * name, made when the first is made ({@code make}).
     */
    @Nullable
    private Database databaseOf(@Nullable final String named, final boolean make) {
        final String in = named == null ? using(network, actor) : named;
        return make ? orMaster(store(), network.value(), in) : store().named(network.value(), in);
    }

    /* Whether {@code table} names a system table, which every database reads and none may write or shadow. */
    private boolean isSystem(final Database database, final String table) {
        return systemTables.table(null, table) != null;
    }

    private Optional<NetworkHosts.Host> serverNamed(final String name) {
        return HostIndex.hostnameOf(level, network, name).filter(host -> host.running() && host.guest() == null
                && host.osHost().isPresent());
    }

    /* The network's storage servers master writes on, as its index lists them. */
    private List<NetworkHosts.Host> masterServers() {
        final List<UUID> dedicated = new ArrayList<>();
        for (final Database database : store().on(network.value())) {
            dedicated.addAll(database.servers());
        }
        final List<NetworkHosts.Host> out = new ArrayList<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (host.storageServer() && host.running() && !dedicated.contains(host.node().value())) {
                out.add(host);
            }
        }
        return out;
    }

    /* Whether giving {@code servers} to a database would leave master writing nowhere. */
    private boolean takesLastMasterServer(final List<NetworkHosts.Host> servers) {
        final List<NetworkHosts.Host> left = new ArrayList<>(masterServers());
        left.removeIf(host -> servers.stream().anyMatch(server -> server.node().equals(host.node())));
        return left.isEmpty();
    }

    private List<NetworkHosts.Host> serversOf(final Database database) {
        if (database.shared()) {
            return masterServers();
        }
        final List<NetworkHosts.Host> out = new ArrayList<>();
        for (final UUID server : database.servers()) {
            HostIndex.nodeOf(level, network, new NodeUuid(server)).ifPresent(out::add);
        }
        return out;
    }

    /* Where {@code database}'s log lies: on its own log server, else on the Mainframe; null when neither holds it. */
    @Nullable
    private NetworkHosts.Host logOf(final Database database) {
        final NetworkHosts.Host onMainframe = mainframeHost().orElse(null);
        return database.logServer() == null ? onMainframe
                : HostIndex.nodeOf(level, network, new NodeUuid(database.logServer())).orElse(onMainframe);
    }

    /*
     * Destroys every item {@code database}'s tables hold, as WITH ITEMS asks: each table lets its items go, and the
     * engine drops them from the network at once, before anyone else can take them.
     */
    private void destroyItems(final Database database) {
        for (final DbTable table : database.tables().values()) {
            for (final Map.Entry<String, Long> kind : Map.copyOf(table.held()).entrySet()) {
                final StorageKey key = TableHolds.keyFrom(kind.getKey(), level.registryAccess());
                if (key == null) {
                    continue;
                }
                TableHolds.give(mainframe, database, table, key, kind.getValue());
                engine.execute(IqlOperation.action(IqlVerb.DROP, kind.getValue(), DbTable.shownId(kind.getKey())));
            }
            TableHolds.giveAll(mainframe, database, table);
        }
    }

    /*
     * The network's Mainframe as a computer of it, where master's log and a database's by default lie; none while its
     * system keeps no folders (none at all, or a flat disk such as MC-NET's), as the log's folder has nowhere to go.
     */
    private Optional<NetworkHosts.Host> mainframeHost() {
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (host.guest() == null && host.block() instanceof MainframeBlockEntity && keepsFolders(host)) {
                return Optional.of(host);
            }
        }
        return Optional.empty();
    }

    /* Whether {@code host}'s system keeps a tree of folders, where an engine's data folder can be made. */
    private static boolean keepsFolders(final NetworkHosts.Host host) {
        final OsDef system = host.osHost().map(IOsHost::installedOs).orElse(null);
        final KernelDef kernel = system == null ? null : OsRegistry.kernelOf(system);
        return kernel != null && kernel.filesystem() == FilesystemKind.HIERARCHICAL;
    }

    private QueryEvaluator evaluator() {
        return new QueryEvaluator(this::table, Map.of(), mostRows);
    }

    private DatabaseStore store() {
        return DatabaseStore.of(level.getServer());
    }

    /* What a trigger that stopped says of itself somewhere in {@code said}, or null when none there did. */
    @Nullable
    private static Text triggerStoppedWithin(final Text said) {
        if (!(said instanceof Text.Translated translated)) {
            return null;
        }
        for (final Text part : translated.args()) {
            if (part instanceof Text.Translated inner
                    && inner.key().key().equals(DatabaseTexts.TRIGGER_STOPPED.key())) {
                return part;
            }
            final Text deeper = triggerStoppedWithin(part);
            if (deeper != null) {
                return deeper;
            }
        }
        return null;
    }

    private static Text affected(final int rows) {
        return rows == 1 ? DatabaseTexts.ROW_AFFECTED.text() : DatabaseTexts.ROWS_AFFECTED.with(rows);
    }

    private static Text refusalText(final DbTable.Refusal refusal, final int columns) {
        return switch (refusal.why()) {
            case COUNT -> DatabaseTexts.WRONG_COUNT.with(columns);
            case NO_COLUMN -> DatabaseTexts.NO_COLUMN.with(refusal.what());
            case TYPE -> DatabaseTexts.WRONG_TYPE.with(refusal.what());
            case NULL -> DatabaseTexts.NOT_NULL.with(refusal.what());
            case PRIMARY_KEY -> DatabaseTexts.PRIMARY_KEY.with(refusal.what());
            case UNIQUE -> DatabaseTexts.UNIQUE.with(refusal.what());
        };
    }

    /**
     * What a statement did: whether it was done, and what it says.
     *
     * @param ok   whether it was done
     * @param said what it says
     */
    public record Done(boolean ok, Text said) {

        public static Done ok(final Text said) {
            return new Done(true, said);
        }

        public static Done refused(final Text said) {
            return new Done(false, said);
        }
    }

    /** What the databases need of the network's engine: the item verbs, and the bodies of their triggers. */
    public interface IEngine {

        /** Runs an item verb, as the network's engine runs one typed. */
        ICliComputer.OpResult execute(IqlOperation operation);

        /** Runs a trigger's body, {@code name}'s statements one after another, a WAIT among them as anywhere. */
        Done runBody(String name, List<String> statements);
    }

    /**
     * A session on a network's databases.
     *
     * @param actor       who holds it: "job:" and a job's name, or a player's id
     * @param database    the database it uses
     * @param transaction whether it has a transaction open
     */
    public record Session(String actor, String database, boolean transaction) {
    }

    /* A table a statement names: its database and itself, or why it cannot be had. */
    private record Found(@Nullable Database database, @Nullable DbTable table, @Nullable Done refusal) {
    }

    /* A change a transaction made, kept to undo it: the very row and table objects, found again by identity. */
    private sealed interface Undo permits Inserted, Updated, OwnUpdated, Deleted, Created, Dropped {

        /** How many rows it changed. */
        default int rows() {
            return 1;
        }
    }

    /* A row the transaction put in. */
    private record Inserted(DbTable table, List<IqlValue> row) implements Undo {
    }

    /* A row the transaction changed from {@code was} to {@code now}. */
    private record Updated(DbTable table, List<IqlValue> was, List<IqlValue> now) implements Undo {
    }

    /* The own columns of the kind {@code kind} in a table of items, which the transaction changed. */
    private record OwnUpdated(DbTable table, String kind, List<IqlValue> was, List<IqlValue> now) implements Undo {
    }

    /* A row the transaction took out. */
    private record Deleted(DbTable table, List<IqlValue> row) implements Undo {
    }

    /* A table the transaction made. */
    private record Created(Database database, DbTable table) implements Undo {

        @Override
        public int rows() {
            return 0;
        }
    }

    /* A table the transaction dropped, with the indexes and the triggers that went with it. */
    private record Dropped(Database database, DbTable table, Map<String, Database.Index> indexes,
                           Map<String, Database.Trigger> triggers) implements Undo {

        /* {@code table} as it is in {@code database}, taken before it is dropped. */
        static Dropped of(final Database database, final DbTable table) {
            final Map<String, Database.Index> indexes = new LinkedHashMap<>(database.indexes());
            indexes.values().removeIf(index -> !index.table().equalsIgnoreCase(table.name()));
            final Map<String, Database.Trigger> triggers = new LinkedHashMap<>(database.triggers());
            triggers.values().removeIf(trigger -> !trigger.table().equalsIgnoreCase(table.name()));
            return new Dropped(database, table, indexes, triggers);
        }

        @Override
        public int rows() {
            return table.rowCount();
        }
    }
}
