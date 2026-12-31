/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.machine.IqlTables;
import dev.jstech.computers.operation.index.IndexHealth;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableCodecs;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Server to client: the network as the IQL Server Management Studio's Object Explorer shows it: the network and the
 * computer the studio runs on, the Midsoft IQL Server with its version and state (or, when the network runs another
 * engine, which), how many rows each table holds, the saved views, procedures and jobs, the servers, the index's
 * health and the items held by hand.
 *
 * @param window    the studio window that asked
 * @param network   the network's name
 * @param host      the name of the computer the studio runs on
 * @param tableRows   how many rows each table holds, in the order of the language's tables
 * @param views       the saved views, each with the query it runs, so the studio can script it again
 * @param otherTables the state tables of other mods' machines the network has rows in
 */
@TextHolder
public record IsmsSchemaPayload(int window, Text network, String host, Engine engine, List<Integer> tableRows,
                                List<Saved> views, List<Saved> procedures, List<Job> jobs, List<String> servers,
                                @Nullable Index index, List<Lock> locks, List<OtherTable> otherTables,
                                List<Db> databases, List<FileHome> homes)
        implements CustomPacketPayload {

    public static final int MAX_SERVERS = 128;
    public static final int MAX_OBJECTS = 256;
    public static final int MAX_LOCKS = 64;
    public static final int MAX_OTHER_TABLES = 64;
    public static final int MAX_COLUMNS = 32;
    public static final int MAX_DATABASES = 32;
    public static final int MAX_DB_TABLES = 64;
    public static final int MAX_DB_OBJECTS = 32;
    private static final int MAX_NAME = 64;
    /* A count for each of the language's own tables, so a table added there is counted with no number to change. */
    private static final int MAX_TABLES = IqlTables.TABLES.size();
    /** A saved object's body, which a statement of the language holds whole. */
    private static final int MAX_BODY = RunIqlPayload.MAX_LEN;

    /* A network the studio's machine is not on, by the name it would have. */
    public static final TextKey OFFLINE = TextKey.of("jsc.isms.offline", "%s (offline)");

    public static final CustomPacketPayload.Type<IsmsSchemaPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "isms_schema"));

    public static final StreamCodec<RegistryFriendlyByteBuf, IsmsSchemaPayload> STREAM_CODEC =
            StreamCodec.of((buf, schema) -> schema.write(buf), IsmsSchemaPayload::read);

    /* Copied and cut on the way in, so what the client is handed cannot change under it and always fits. */
    public IsmsSchemaPayload {
        host = clip(host);
        tableRows = List.copyOf(tableRows.subList(0, Math.min(MAX_TABLES, tableRows.size())));
        views = List.copyOf(views.subList(0, Math.min(MAX_OBJECTS, views.size())));
        procedures = List.copyOf(procedures.subList(0, Math.min(MAX_OBJECTS, procedures.size())));
        jobs = List.copyOf(jobs.subList(0, Math.min(MAX_OBJECTS, jobs.size())));
        servers = servers.stream().limit(MAX_SERVERS).map(IsmsSchemaPayload::clip).toList();
        locks = List.copyOf(locks.subList(0, Math.min(MAX_LOCKS, locks.size())));
        otherTables = List.copyOf(otherTables.subList(0, Math.min(MAX_OTHER_TABLES, otherTables.size())));
        databases = List.copyOf(databases.subList(0, Math.min(MAX_DATABASES, databases.size())));
        homes = List.copyOf(homes.subList(0, Math.min(MAX_SERVERS, homes.size())));
    }

    /** A schema with none of the player's databases: master's alone. */
    public IsmsSchemaPayload(final int window, final Text network, final String host, final Engine engine,
                             final List<Integer> tableRows, final List<Saved> views, final List<Saved> procedures,
                             final List<Job> jobs, final List<String> servers, @Nullable final Index index,
                             final List<Lock> locks, final List<OtherTable> otherTables) {
        this(window, network, host, engine, tableRows, views, procedures, jobs, servers, index, locks, otherTables,
                List.of(), List.of());
    }

    /**
     * One of the network's databases: its name, whether it is Recovery Pending for a server of its files away, what
     * its files weigh in MB, and its tables. master's own tables (the player's, beside the system tables) come as a
     * database named master.
     */
    public record Db(String name, boolean pending, long sizeMb, List<DbTable> tables, List<String> servers,
                     String away) {

        public Db {
            tables = List.copyOf(tables.subList(0, Math.min(MAX_DB_TABLES, tables.size())));
            servers = List.copyOf(servers.subList(0, Math.min(MAX_DB_OBJECTS, servers.size())));
            away = away == null ? "" : away;
        }

        /** A database that shares the network's disks with master. */
        public boolean shared() {
            return servers.isEmpty();
        }
    }

    /**
     * Where a database's files go on one of the network's computers, as its engine writes them there: its hostname
     * and the engine's data folder on its system.
     */
    public record FileHome(String host, String folder, boolean mainframe) {
    }

    /**
     * A table of a database: its name, whether it holds items, its columns with their types, its triggers, its
     * indexes and how many rows it keeps.
     */
    public record DbTable(String name, boolean items, List<String> columns, List<String> types,
                          List<String> triggers, List<String> indexes, int rows, List<String> flags,
                          List<String> references, List<String> defaults) {

        /** A column's flag: part of the primary key. */
        public static final String KEY = "K";
        /** A column's flag: takes no null. */
        public static final String NOT_NULL = "N";
        /** A column's flag: unique. */
        public static final String UNIQUE = "U";

        public DbTable {
            columns = List.copyOf(columns.subList(0, Math.min(MAX_COLUMNS, columns.size())));
            types = List.copyOf(types.subList(0, Math.min(MAX_COLUMNS, types.size())));
            flags = List.copyOf(flags.subList(0, Math.min(MAX_COLUMNS, flags.size())));
            triggers = List.copyOf(triggers.subList(0, Math.min(MAX_DB_OBJECTS, triggers.size())));
            indexes = List.copyOf(indexes.subList(0, Math.min(MAX_DB_OBJECTS, indexes.size())));
            references = List.copyOf(references.subList(0, Math.min(MAX_COLUMNS, references.size())));
            defaults = List.copyOf(defaults.subList(0, Math.min(MAX_COLUMNS, defaults.size())));
        }

        /** A table whose columns reference no other and have no default. */
        public DbTable(final String name, final boolean items, final List<String> columns, final List<String> types,
                       final List<String> triggers, final List<String> indexes, final int rows,
                       final List<String> flags) {
            this(name, items, columns, types, triggers, indexes, rows, flags, List.of(), List.of());
        }

        /** What the column in place {@code index} references, as {@code table(column)}, or empty. */
        public String referenceOf(final int index) {
            return index < this.references.size() ? this.references.get(index) : "";
        }

        /** What a row given nothing for the column in place {@code index} holds, as IQL writes it, or empty. */
        public String defaultOf(final int index) {
            return index < this.defaults.size() ? this.defaults.get(index) : "";
        }

        /** Whether the column in place {@code index} is {@code flag}. */
        public boolean is(final int index, final String flag) {
            return index < this.flags.size() && this.flags.get(index).contains(flag);
        }
    }

    /** How the network's Midsoft IQL Server stands, and the word the studio shows for it. */
    @TextHolder
    public enum EngineState implements IStableId {
        NOT_INSTALLED(0, TextKey.of("jsc.isms.engine.not_installed", "not installed")),
        RUNNING(1, TextKey.of("jsc.isms.engine.running", "Running")),
        STOPPED(2, TextKey.of("jsc.isms.engine.stopped", "Stopped"));

        private final int id;
        private final TextKey word;

        EngineState(final int id, final TextKey word) {
            this.id = id;
            this.word = word;
        }

        @Override
        public int id() {
            return this.id;
        }

        /** What the studio calls it. */
        public Text word() {
            return this.word.text();
        }
    }

    /**
     * The Midsoft IQL Server on the network's Mainframe.
     *
     * @param name       its name
     * @param version    the version the Mainframe's age runs, as its banner says it
     * @param compatible whether it is the engine the network runs, which the studio needs
     * @param running    when it is not, the engine that is, with its version; empty with none running
     */
    public record Engine(EngineState state, String name, String version, boolean compatible, String running) {

        public static Engine offline() {
            return new Engine(EngineState.NOT_INSTALLED, "", "", false, "");
        }
    }

    /**
     * A saved view or procedure: its name, what it runs, and a procedure's parameters, empty for none, each as its
     * statement wrote it.
     */
    public record Saved(String name, String body, String params) {

        /** A view, or a procedure that takes nothing. */
        public Saved(final String name, final String body) {
            this(name, body, "");
        }
    }

    /** A saved job: its name, whether it is paused, what fires it and what it runs, as its statement wrote them. */
    public record Job(String name, boolean paused, String trigger, String body) {
    }

    /** The index: how far it is to be trusted, how many item kinds it knows and on how many servers. */
    public record Index(IndexHealth.State state, int catalog, int servers) {
    }

    /** An item held by hand: its id, its name and how many are held. */
    public record Lock(String item, Text name, long qty) {
    }

    /**
     * Another mod's state table: its id, which a QUERY names it by, its columns with the unit of each (empty for none),
     * and how many rows the network has in it.
     */
    public record OtherTable(String id, List<String> columns, List<String> units, int rows) {

        public OtherTable {
            columns = List.copyOf(columns.subList(0, Math.min(MAX_COLUMNS, columns.size())));
            units = List.copyOf(units.subList(0, Math.min(MAX_COLUMNS, units.size())));
        }
    }

    @Override
    public CustomPacketPayload.Type<IsmsSchemaPayload> type() {
        return TYPE;
    }

    private static String clip(final String text) {
        return TextBounds.clip(text, MAX_NAME);
    }

    private void write(final RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(window);
        TextCodecs.STREAM_CODEC.encode(buf, network);
        string(buf, host);
        StableCodecs.byId(EngineState.class, EngineState.NOT_INSTALLED).encode(buf, engine.state());
        string(buf, engine.name());
        string(buf, engine.version());
        buf.writeBoolean(engine.compatible());
        string(buf, engine.running());
        buf.writeVarInt(tableRows.size());
        tableRows.forEach(buf::writeVarInt);
        saved(buf, views);
        saved(buf, procedures);
        buf.writeVarInt(jobs.size());
        for (final Job job : jobs) {
            string(buf, job.name());
            buf.writeBoolean(job.paused());
            string(buf, job.trigger());
            body(buf, job.body());
        }
        strings(buf, servers);
        buf.writeBoolean(index != null);
        if (index != null) {
            buf.writeVarInt(index.state().id());
            buf.writeVarInt(index.catalog());
            buf.writeVarInt(index.servers());
        }
        buf.writeVarInt(locks.size());
        for (final Lock lock : locks) {
            string(buf, lock.item());
            TextCodecs.STREAM_CODEC.encode(buf, lock.name());
            buf.writeVarLong(lock.qty());
        }
        buf.writeVarInt(otherTables.size());
        for (final OtherTable table : otherTables) {
            string(buf, table.id());
            strings(buf, table.columns());
            strings(buf, table.units());
            buf.writeVarInt(table.rows());
        }
        buf.writeVarInt(homes.size());
        for (final FileHome home : homes) {
            string(buf, home.host());
            body(buf, home.folder());
            buf.writeBoolean(home.mainframe());
        }
        buf.writeVarInt(databases.size());
        for (final Db database : databases) {
            string(buf, database.name());
            buf.writeBoolean(database.pending());
            buf.writeVarLong(database.sizeMb());
            strings(buf, database.servers());
            string(buf, database.away());
            buf.writeVarInt(database.tables().size());
            for (final DbTable table : database.tables()) {
                string(buf, table.name());
                buf.writeBoolean(table.items());
                strings(buf, table.columns());
                strings(buf, table.types());
                strings(buf, table.triggers());
                strings(buf, table.indexes());
                buf.writeVarInt(table.rows());
                strings(buf, table.flags());
                strings(buf, table.references());
                strings(buf, table.defaults());
            }
        }
    }

    private static IsmsSchemaPayload read(final RegistryFriendlyByteBuf buf) {
        final int window = buf.readVarInt();
        final Text network = TextCodecs.STREAM_CODEC.decode(buf);
        final String host = string(buf);
        final EngineState state = StableCodecs.byId(EngineState.class, EngineState.NOT_INSTALLED).decode(buf);
        final Engine engine = new Engine(state, string(buf), string(buf), buf.readBoolean(), string(buf));
        final int tables = Math.min(buf.readVarInt(), MAX_TABLES);
        final List<Integer> tableRows = new ArrayList<>(tables);
        for (int i = 0; i < tables; i++) {
            tableRows.add(buf.readVarInt());
        }
        final List<Saved> views = saved(buf);
        final List<Saved> procedures = saved(buf);
        final int jobCount = Math.min(buf.readVarInt(), MAX_OBJECTS);
        final List<Job> jobs = new ArrayList<>(jobCount);
        for (int i = 0; i < jobCount; i++) {
            jobs.add(new Job(string(buf), buf.readBoolean(), string(buf), body(buf)));
        }
        final List<String> servers = strings(buf, MAX_SERVERS);
        final Index index = buf.readBoolean()
                ? new Index(IndexHealth.State.byId(buf.readVarInt()), buf.readVarInt(), buf.readVarInt()) : null;
        final int lockCount = Math.min(buf.readVarInt(), MAX_LOCKS);
        final List<Lock> locks = new ArrayList<>(lockCount);
        for (int i = 0; i < lockCount; i++) {
            locks.add(new Lock(string(buf), TextCodecs.STREAM_CODEC.decode(buf), buf.readVarLong()));
        }
        final int otherCount = Math.min(buf.readVarInt(), MAX_OTHER_TABLES);
        final List<OtherTable> otherTables = new ArrayList<>(otherCount);
        for (int i = 0; i < otherCount; i++) {
            otherTables.add(new OtherTable(string(buf), strings(buf, MAX_COLUMNS), strings(buf, MAX_COLUMNS),
                    buf.readVarInt()));
        }
        final int homeCount = Math.min(buf.readVarInt(), MAX_SERVERS);
        final List<FileHome> homes = new ArrayList<>(homeCount);
        for (int i = 0; i < homeCount; i++) {
            homes.add(new FileHome(string(buf), body(buf), buf.readBoolean()));
        }
        final int databaseCount = Math.min(buf.readVarInt(), MAX_DATABASES);
        final List<Db> databases = new ArrayList<>(databaseCount);
        for (int i = 0; i < databaseCount; i++) {
            final String name = string(buf);
            final boolean pending = buf.readBoolean();
            final long sizeMb = buf.readVarLong();
            final List<String> itsServers = strings(buf, MAX_DB_OBJECTS);
            final String away = string(buf);
            final int tableCount = Math.min(buf.readVarInt(), MAX_DB_TABLES);
            final List<DbTable> itsTables = new ArrayList<>(tableCount);
            for (int t = 0; t < tableCount; t++) {
                itsTables.add(new DbTable(string(buf), buf.readBoolean(), strings(buf, MAX_COLUMNS),
                        strings(buf, MAX_COLUMNS), strings(buf, MAX_DB_OBJECTS), strings(buf, MAX_DB_OBJECTS),
                        buf.readVarInt(), strings(buf, MAX_COLUMNS), strings(buf, MAX_COLUMNS),
                        strings(buf, MAX_COLUMNS)));
            }
            databases.add(new Db(name, pending, sizeMb, itsTables, itsServers, away));
        }
        return new IsmsSchemaPayload(window, network, host, engine, tableRows, views, procedures, jobs, servers,
                index, locks, otherTables, databases, homes);
    }

    private static void string(final RegistryFriendlyByteBuf buf, final String text) {
        ByteBufCodecs.stringUtf8(MAX_NAME).encode(buf, clip(text));
    }

    private static String string(final RegistryFriendlyByteBuf buf) {
        return ByteBufCodecs.stringUtf8(MAX_NAME).decode(buf);
    }

    private static void body(final RegistryFriendlyByteBuf buf, final String text) {
        final String body = TextBounds.clip(text, MAX_BODY);
        ByteBufCodecs.stringUtf8(MAX_BODY).encode(buf, body);
    }

    private static String body(final RegistryFriendlyByteBuf buf) {
        return ByteBufCodecs.stringUtf8(MAX_BODY).decode(buf);
    }

    private static void saved(final RegistryFriendlyByteBuf buf, final List<Saved> objects) {
        buf.writeVarInt(objects.size());
        for (final Saved object : objects) {
            string(buf, object.name());
            body(buf, object.body());
            body(buf, object.params());
        }
    }

    private static List<Saved> saved(final RegistryFriendlyByteBuf buf) {
        final int count = Math.min(buf.readVarInt(), MAX_OBJECTS);
        final List<Saved> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(new Saved(string(buf), body(buf), body(buf)));
        }
        return out;
    }

    private static void strings(final RegistryFriendlyByteBuf buf, final List<String> texts) {
        buf.writeVarInt(texts.size());
        for (final String text : texts) {
            string(buf, text);
        }
    }

    private static List<String> strings(final RegistryFriendlyByteBuf buf, final int most) {
        final int count = Math.min(buf.readVarInt(), most);
        final List<String> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(string(buf));
        }
        return out;
    }
}
