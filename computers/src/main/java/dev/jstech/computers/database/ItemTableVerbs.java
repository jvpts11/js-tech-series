/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.machine.ItemNames;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.program.iql.query.RowStatement;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The item verbs when they name a table of items (computers/docs/design/databases.md): {@code MOVE 64 diamond FROM
 * items TO shop.ores} holds the diamonds for the table, {@code MOVE 64 diamond FROM shop.ores TO items} lets them
 * go, {@code SELECT 64 diamond FROM shop.ores} takes them out of the network from the table, and {@code MOVE * FROM
 * shop TO master} lets every item of a database go. {@code items} and {@code master.items} name what master holds
 * free. Inside a transaction no item moves, for a transaction holds rows only.
 */
public final class ItemTableVerbs {

    /* The verbs that move items, which a transaction refuses. */
    private static final Set<IqlVerb> MOVING = EnumSet.of(IqlVerb.SELECT, IqlVerb.INSERT, IqlVerb.DELETE,
            IqlVerb.MOVE, IqlVerb.DROP, IqlVerb.CRAFT, IqlVerb.UPDATE);
    /* The verbs that take items out of a table and then out of the network, as from anywhere in it. */
    private static final Set<IqlVerb> TAKING = EnumSet.of(IqlVerb.SELECT, IqlVerb.DELETE, IqlVerb.DROP);

    private ItemTableVerbs() {
    }

    /**
     * What {@code operation} did on the item tables of {@code mainframe}'s network for {@code actor}, the item verbs
     * and the tables' triggers run through {@code engine}; null when it names no table, for the engine to run it as
     * ever.
     */
    @Nullable
    public static RowRunner.Done run(final MainframeBlockEntity mainframe, final IqlOperation operation,
                                     final String actor, final RowRunner.IEngine engine) {
        final NetworkUuid network = mainframe.networkUuid();
        if (network == null || !(mainframe.getLevel() instanceof ServerLevel level)) {
            return null;
        }
        if (MOVING.contains(operation.verb()) && RowRunner.inTransaction(network, actor)) {
            return RowRunner.Done.refused(DatabaseTexts.ITEMS_IN_TRANSACTION.with(operation.verb().name()));
        }
        final DatabaseStore store = DatabaseStore.of(level.getServer());
        final Place from = placeOf(level, store, network, actor, operation.from());
        final Place to = placeOf(level, store, network, actor, operation.to());
        // SELECT stays the verb that takes items: a table of rows is read with QUERY.
        if (operation.verb() == IqlVerb.SELECT && from.kind() == Place.Kind.ROWS) {
            return RowRunner.Done.refused(DatabaseTexts.SELECT_TAKES_ITEMS.text());
        }
        if (from.kind() == Place.Kind.ROWS || to.kind() == Place.Kind.ROWS) {
            final String named = from.kind() == Place.Kind.ROWS ? operation.from() : operation.to();
            final DbTable rows = from.kind() == Place.Kind.ROWS ? from.dbTable() : to.dbTable();
            return RowRunner.Done.refused(DatabaseTexts.NOT_ITEM_TABLE.with(named, rows.name()));
        }
        if (from.refusal() != null) {
            return from.refusal();
        }
        if (to.refusal() != null) {
            return to.refusal();
        }
        if (!from.table() && !to.table() && from.kind() != Place.Kind.WHOLE) {
            // master's free stock named outright reads as the whole network, as a statement with no FROM.
            return from.kind() == Place.Kind.FREE ? done(engine.execute(operation.withFrom(""))) : null;
        }
        if (operation.verb() == IqlVerb.MOVE) {
            return move(mainframe, store, operation, from, to, engine);
        }
        if (TAKING.contains(operation.verb()) && from.table() && !to.table()) {
            return takeOut(mainframe, store, operation, from, engine);
        }
        return RowRunner.Done.refused(DatabaseTexts.NOT_ON_TABLES.with(operation.verb().name()));
    }

    private static RowRunner.Done move(final MainframeBlockEntity mainframe, final DatabaseStore store,
                                       final IqlOperation operation, final Place from, final Place to,
                                       final RowRunner.IEngine engine) {
        if (from.kind() == Place.Kind.WHOLE) {
            if (to.kind() != Place.Kind.FREE) {
                return RowRunner.Done.refused(DatabaseTexts.NOT_ON_TABLES.with(operation.verb().name()));
            }
            long items = 0L;
            for (final DbTable table : from.database().tables().values()) {
                items += table.itemCount();
                TableHolds.giveAll(mainframe, from.database(), table);
            }
            store.changed();
            return RowRunner.Done.ok(DatabaseTexts.MOVED_ALL_OUT.with(from.database().name(), items));
        }
        if (operation.isAnyItem() && from.table() && to.kind() == Place.Kind.FREE) {
            // Every kind the table holds goes back to master, as each would one by one.
            final long items = from.dbTable().itemCount();
            for (final String kind : List.copyOf(from.dbTable().held().keySet())) {
                final StorageKey key = TableHolds.keyFrom(kind, mainframe.getLevel().registryAccess());
                if (key != null) {
                    final long moved = from.dbTable().held().getOrDefault(kind, 0L);
                    final List<IqlValue> own = from.dbTable().own(kind);
                    TableHolds.give(mainframe, from.database(), from.dbTable(), key, moved);
                    fired(from, Place.NONE, kind, moved, own, engine);
                }
            }
            store.changed();
            return RowRunner.Done.ok(DatabaseTexts.MOVED_ALL_OUT.with(from.shown(), items));
        }
        if (operation.isAnyItem()) {
            return RowRunner.Done.refused(DatabaseTexts.NAME_THE_ITEM.with(from.table() ? from.shown()
                    : to.shown()));
        }
        final StorageKey key = keyOf(mainframe, operation.item());
        if (key == null) {
            return RowRunner.Done.refused(DatabaseTexts.NO_SUCH_ITEM.with(operation.item()));
        }
        final Text name = GameText.of(key.displayName());
        final long wanted;
        if (from.table()) {
            final long held = heldOf(mainframe, from, key);
            wanted = operation.quantity() == IqlOperation.ALL ? held : operation.quantity();
            if (held < wanted || wanted <= 0L) {
                return RowRunner.Done.refused(DatabaseTexts.NOT_ENOUGH_HELD.with(from.shown(), held, name));
            }
        } else {
            wanted = operation.quantity() == IqlOperation.ALL
                    ? mainframe.networkIndex().available(key, allowedOf(to.database())) : operation.quantity();
        }
        if (to.table()) {
            final long free = mainframe.networkIndex().available(key, allowedOf(to.database()));
            // What leaves a table is free again the moment it leaves, for a table whose servers it lies on.
            final long freed = from.table() && (to.database().shared() || from.database() == to.database())
                    ? wanted : 0L;
            if (free + freed < wanted || wanted <= 0L) {
                return RowRunner.Done.refused((to.database().shared() ? DatabaseTexts.NOT_ENOUGH_FREE
                        : DatabaseTexts.NOT_ON_ITS_SERVERS).with(free + freed, name, to.shown()));
            }
        }
        final String kind = TableHolds.keyOf(key, mainframe.getLevel().registryAccess());
        final List<IqlValue> own = from.table() ? from.dbTable().own(kind) : List.of();
        final List<IqlValue> written = from.table() ? from.dbTable().extras().get(kind) : null;
        if (from.table()) {
            TableHolds.give(mainframe, from.database(), from.dbTable(), key, wanted);
        }
        if (to.table()) {
            final long taken = TableHolds.take(mainframe, to.database(), to.dbTable(), key, wanted);
            if (taken < wanted && from.table()) {
                // Nothing is lost: what the table could not take goes back where it came from.
                takeBack(mainframe, from, key, kind, wanted - taken, written);
            }
        }
        store.changed();
        final RowRunner.Done stopped = fired(from, to, kind, wanted, own, engine);
        if (stopped != null) {
            return stopped;
        }
        return RowRunner.Done.ok(to.table() ? DatabaseTexts.MOVED_IN.with(wanted, name, to.shown())
                : DatabaseTexts.MOVED_OUT.with(wanted, name, from.shown(), RowRunner.MASTER));
    }

    /*
     * The triggers of the tables the items left and came into: DELETE on the one they left, INSERT on the one they
     * came into, each reading the kind, how many and the table's own columns, {@code own} what those held as the items
     * left; null when every one ran.
     */
    @Nullable
    private static RowRunner.Done fired(final Place from, final Place to, final String kind, final long moved,
                                        final List<IqlValue> own, final RowRunner.IEngine engine) {
        if (from.table()) {
            final RowRunner.Done stopped = RowRunner.fire(from.database(), from.dbTable(),
                    RowStatement.TriggerEvent.DELETE, from.dbTable().withRows(List.of()),
                    from.dbTable().withRows(List.of(DbTable.itemRow(kind, moved, own))), engine);
            if (stopped != null) {
                return RowRunner.Done.refused(DatabaseTexts.TRIGGER_AFTER_ITEMS.with(stopped.said()));
            }
        }
        if (to.table()) {
            final RowRunner.Done stopped = RowRunner.fire(to.database(), to.dbTable(),
                    RowStatement.TriggerEvent.INSERT,
                    to.dbTable().withRows(List.of(DbTable.itemRow(kind, moved, to.dbTable().own(kind)))),
                    to.dbTable().withRows(List.of()), engine);
            if (stopped != null) {
                return RowRunner.Done.refused(DatabaseTexts.TRIGGER_AFTER_ITEMS.with(stopped.said()));
            }
        }
        return null;
    }

    /* {@code amount} of {@code key} held for the table it was let go of again, with what its own columns said of it. */
    private static void takeBack(final MainframeBlockEntity mainframe, final Place from, final StorageKey key,
                                 final String kind, final long amount, @Nullable final List<IqlValue> written) {
        if (TableHolds.take(mainframe, from.database(), from.dbTable(), key, amount) > 0L && written != null) {
            from.dbTable().extras().put(kind, written);
        }
    }

    /* SELECT, DELETE or DROP from a table: the table lets the items go, and the verb takes them from the network. */
    private static RowRunner.Done takeOut(final MainframeBlockEntity mainframe, final DatabaseStore store,
                                          final IqlOperation operation, final Place from,
                                          final RowRunner.IEngine engine) {
        if (operation.isAnyItem()) {
            return RowRunner.Done.refused(DatabaseTexts.NAME_THE_ITEM.with(from.database().name()));
        }
        final StorageKey key = keyOf(mainframe, operation.item());
        if (key == null) {
            return RowRunner.Done.refused(DatabaseTexts.NO_SUCH_ITEM.with(operation.item()));
        }
        final long held = heldOf(mainframe, from, key);
        final long wanted = operation.quantity() == IqlOperation.ALL ? held : operation.quantity();
        if (held < wanted || wanted <= 0L) {
            return RowRunner.Done.refused(DatabaseTexts.NOT_ENOUGH_HELD.with(from.shown(), held,
                    GameText.of(key.displayName())));
        }
        final String kind = TableHolds.keyOf(key, mainframe.getLevel().registryAccess());
        final List<IqlValue> own = from.dbTable().own(kind);
        final List<IqlValue> written = from.dbTable().extras().get(kind);
        TableHolds.give(mainframe, from.database(), from.dbTable(), key, wanted);
        final ICliComputer.OpResult result = engine.execute(operation.withFrom("").withQuantity(wanted));
        if (!result.ok()) {
            // Refused before anything moved: the items stay in the table.
            takeBack(mainframe, from, key, kind, wanted, written);
            store.changed();
            return done(result);
        }
        store.changed();
        final RowRunner.Done stopped = fired(from, Place.NONE, kind, wanted, own, engine);
        return stopped != null ? stopped : done(result);
    }

    /* An item named by its id, or as the game shows it ("Oak Planks"), the network's own of that name first. */
    @Nullable
    private static StorageKey keyOf(final MainframeBlockEntity mainframe, final String item) {
        final StorageKey byId = StorageKey.byName(item);
        return byId != null ? byId : ItemNames.exactly(item, mainframe.networkIndex().snapshot());
    }

    private static long heldOf(final MainframeBlockEntity mainframe, final Place place, final StorageKey key) {
        return place.dbTable().held().getOrDefault(TableHolds.keyOf(key, mainframe.getLevel().registryAccess()),
                0L);
    }

    /*
     * The place a FROM or a TO names: master's free stock ("items", "master.items", "master"), a database's table of
     * items ("shop.ores", or a table of the database in use by its name), a whole database (MOVE * FROM shop), or
     * nothing of the databases (a server, a bus, none), which the engine reads as ever.
     */
    private static Place placeOf(final ServerLevel level, final DatabaseStore store, final NetworkUuid network,
                                 final String actor, final String named) {
        if (named.isEmpty()) {
            return Place.NONE;
        }
        final String lower = named.toLowerCase(Locale.ROOT);
        if (lower.equals("items") || lower.equals("master.items") || lower.equals(RowRunner.MASTER)) {
            return Place.FREE;
        }
        final int dot = named.indexOf('.');
        if (dot < 0) {
            final Database whole = store.named(network.value(), named);
            if (whole != null && !RowRunner.MASTER.equalsIgnoreCase(whole.name())) {
                final String away = DatabaseFiles.awayFileServer(level, network, whole);
                return away != null ? Place.refused(DatabaseTexts.RECOVERY_PENDING.with(whole.name(), away))
                        : new Place(Place.Kind.WHOLE, whole, null, null);
            }
            final Database using = store.named(network.value(), RowRunner.using(network, actor));
            final DbTable table = using == null ? null : using.table(named);
            return table == null ? Place.NONE : tablePlace(level, network, using, table);
        }
        final String databaseName = named.substring(0, dot);
        final String tableName = named.substring(dot + 1);
        final Database database = store.named(network.value(), databaseName);
        if (database == null) {
            // A name with a dot that no database begins is a server's or a bus's, read as ever.
            return RowRunner.MASTER.equalsIgnoreCase(databaseName)
                    ? Place.refused(DatabaseTexts.NO_TABLE.with(named)) : Place.NONE;
        }
        final DbTable table = database.table(tableName);
        return table == null ? Place.refused(DatabaseTexts.NO_TABLE.with(named))
                : tablePlace(level, network, database, table);
    }

    /* A table of a database, unless the database is Recovery Pending: a server of its files is away. */
    private static Place tablePlace(final ServerLevel level, final NetworkUuid network, final Database database,
                                    final DbTable table) {
        final String away = DatabaseFiles.awayFileServer(level, network, database);
        if (away != null) {
            return Place.refused(DatabaseTexts.RECOVERY_PENDING.with(database.name(), away));
        }
        return new Place(table.items() ? Place.Kind.TABLE : Place.Kind.ROWS, database, table, null);
    }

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

    private static RowRunner.Done done(final ICliComputer.OpResult result) {
        return result.ok() ? RowRunner.Done.ok(result.message()) : RowRunner.Done.refused(result.message());
    }

    /* A place a statement names, among the databases. */
    private record Place(Kind kind, @Nullable Database database, @Nullable DbTable dbTable,
                         @Nullable RowRunner.Done refusal) {

        static final Place NONE = new Place(Kind.NONE, null, null, null);
        static final Place FREE = new Place(Kind.FREE, null, null, null);

        static Place refused(final Text said) {
            return new Place(Kind.NONE, null, null, RowRunner.Done.refused(said));
        }

        boolean table() {
            return kind == Kind.TABLE;
        }

        String shown() {
            return database == null || dbTable == null ? RowRunner.MASTER : database.name() + "." + dbTable.name();
        }

        enum Kind {
            NONE, FREE, TABLE, ROWS, WHOLE
        }
    }
}
