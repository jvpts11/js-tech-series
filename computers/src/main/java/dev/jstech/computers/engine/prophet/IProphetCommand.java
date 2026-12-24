/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * A statement of the Prophet Database's own beyond its states (computers/docs/design/databases.md): its pluggable
 * catalogues, its queues, its materialized views, its partitions, the items it holds in memory, its tuning, its backup
 * sets, its copies to other networks, its standby, its plans and its blockchain tables.
 *
 * <pre>
 * CREATE PLUGGABLE DATABASE team_red FOR TEAM 'Red'
 * ALTER PLUGGABLE DATABASE team_red OPEN
 * ALTER SESSION SET CONTAINER = team_red
 * CREATE MATERIALIZED VIEW ores REFRESH EVERY 5 MINUTES AS QUERY * FROM items WHERE item LIKE '%ore%'
 * ENQUEUE orders 'craft 64 torches'
 * EXPLAIN PLAN FOR QUERY item, qty FROM shop.stock WHERE qty &gt; 1000
 * </pre>
 *
 * <p>Pure: no part of the game.
 */
public sealed interface IProphetCommand {

    /** Usage of a statement that starts as one of these and goes on wrong, by what it is about. */
    String BAD_PLUGGABLE = "pluggable";
    String BAD_QUEUE = "queue";
    String BAD_VIEW = "view";
    String BAD_INMEMORY = "inmemory";
    String BAD_BACKUP = "backup";
    String BAD_REPLICATION = "replication";

    /** Reads {@code input}: the command it is, a malformed one, or null when it is none of these. */
    @Nullable
    static IProphetCommand parse(final String input) {
        final String text = input.strip();
        final String upper = text.toUpperCase(Locale.ROOT);
        if (upper.startsWith("EXPLAIN PLAN FOR ")) {
            return new ExplainPlan(text.substring("EXPLAIN PLAN FOR ".length()).strip());
        }
        if (upper.startsWith("CREATE BLOCKCHAIN TABLE ")) {
            return new BlockchainTable(text.substring("CREATE BLOCKCHAIN ".length()).strip());
        }
        final IProphetCommand pluggable = Patterns.pluggable(text, upper);
        if (pluggable != null) {
            return pluggable;
        }
        final IProphetCommand queue = Patterns.queue(text, upper);
        if (queue != null) {
            return queue;
        }
        final IProphetCommand view = Patterns.view(text, upper);
        if (view != null) {
            return view;
        }
        return Patterns.rest(text, upper);
    }

    /** CREATE PLUGGABLE DATABASE, a new catalogue for a team (empty for everyone), or plugged in from a file. */
    record CreatePluggable(String name, String team, String file) implements IProphetCommand {
    }

    /** ALTER PLUGGABLE DATABASE: opened (read only or not), closed, or unplugged into a file. */
    record AlterPluggable(String name, Action action, String file) implements IProphetCommand {

        /** What is done to it. */
        public enum Action { OPEN, OPEN_READ_ONLY, CLOSE, UNPLUG }
    }

    /** DROP PLUGGABLE DATABASE, a closed catalogue let go with what is its own. */
    record DropPluggable(String name) implements IProphetCommand {
    }

    /** ALTER SESSION SET CONTAINER, the catalogue the session works in from now on. */
    record SetContainer(String name) implements IProphetCommand {
    }

    /** SHOW PDBS, the catalogues listed. */
    record ShowPluggables() implements IProphetCommand {
    }

    /** CREATE QUEUE or DROP QUEUE. */
    record Queue(String name, boolean create) implements IProphetCommand {
    }

    /** ENQUEUE name 'message'. */
    record Enqueue(String name, String message) implements IProphetCommand {
    }

    /** DEQUEUE name, the oldest message taken off it. */
    record Dequeue(String name) implements IProphetCommand {
    }

    /** SHOW QUEUES. */
    record ShowQueues() implements IProphetCommand {
    }

    /** CREATE MATERIALIZED VIEW name [REFRESH EVERY n MINUTES] AS query; minutes 0 for only when asked. */
    record CreateView(String name, int minutes, String query) implements IProphetCommand {
    }

    /** DROP MATERIALIZED VIEW or REFRESH MATERIALIZED VIEW. */
    record View(String name, boolean drop) implements IProphetCommand {
    }

    /** PARTITION ITEMS BY MOD, or UNPARTITION ITEMS. */
    record Partition(boolean on) implements IProphetCommand {
    }

    /** ALTER ITEM name INMEMORY, or NO INMEMORY. */
    record InMemory(String item, boolean on) implements IProphetCommand {
    }

    /** SHOW INMEMORY. */
    record ShowInMemory() implements IProphetCommand {
    }

    /** ALTER SYSTEM SET AUTONOMOUS = ON or OFF. */
    record Autonomous(boolean on) implements IProphetCommand {
    }

    /** BACKUP DATABASE name, or RESTORE DATABASE name. */
    record Backup(String database, boolean restore) implements IProphetCommand {
    }

    /** LIST BACKUP. */
    record ListBackups() implements IProphetCommand {
    }

    /** START REPLICATION TO 'network', or STOP. */
    record Replication(String network, boolean start) implements IProphetCommand {
    }

    /** SWITCHOVER, FAILOVER, VALIDATE STANDBY or SHOW DATA GUARD. */
    record DataGuard(Kind kind) implements IProphetCommand {

        /** What is asked of the standby. */
        public enum Kind { SWITCHOVER, FAILOVER, VALIDATE, SHOW }
    }

    /** SHOW FEATURES, what this version of the engine has. */
    record ShowFeatures() implements IProphetCommand {
    }

    /** EXPLAIN PLAN FOR query. */
    record ExplainPlan(String query) implements IProphetCommand {
    }

    /** CREATE BLOCKCHAIN TABLE: the CREATE TABLE that follows, as written. */
    record BlockchainTable(String createTable) implements IProphetCommand {
    }

    /** One of these written wrong: {@code what} is one of the {@code BAD_} words. */
    record Malformed(String what) implements IProphetCommand {
    }

    /** The shapes the commands are read by. */
    final class Patterns {

        private static final String NAME = "([A-Za-z_][A-Za-z0-9_$#]*)";
        /*
         * A quoted text, a quote in it written twice. Its repeats give nothing back, which the matcher runs in a loop:
         * a plain repeat over a choice it runs by calling itself for each letter, and a long text ends its stack.
         */
        private static final String QUOTED = "'((?:[^']++|'')*+)'";
        private static final Pattern CREATE_PDB = Pattern.compile("(?is)CREATE\\s+PLUGGABLE\\s+DATABASE\\s+" + NAME
                + "(?:\\s+FOR\\s+TEAM\\s+" + QUOTED + ")?(?:\\s+USING\\s+" + QUOTED + ")?\\s*;?");
        private static final Pattern ALTER_PDB = Pattern.compile("(?is)ALTER\\s+PLUGGABLE\\s+DATABASE\\s+" + NAME
                + "\\s+(OPEN(?:\\s+READ\\s+ONLY|\\s+READ\\s+WRITE)?|CLOSE|UNPLUG\\s+INTO\\s+" + QUOTED + ")\\s*;?");
        private static final Pattern DROP_PDB = Pattern.compile("(?is)DROP\\s+PLUGGABLE\\s+DATABASE\\s+" + NAME
                + "(?:\\s+INCLUDING\\s+DATAFILES)?\\s*;?");
        private static final Pattern CONTAINER = Pattern.compile(
                "(?is)ALTER\\s+SESSION\\s+SET\\s+CONTAINER\\s*=\\s*([A-Za-z_][A-Za-z0-9_$#]*)\\s*;?");
        private static final Pattern QUEUE = Pattern.compile("(?is)(CREATE|DROP)\\s+QUEUE\\s+" + NAME + "\\s*;?");
        private static final Pattern ENQUEUE = Pattern.compile("(?is)ENQUEUE\\s+" + NAME + "\\s+" + QUOTED + "\\s*;?");
        private static final Pattern DEQUEUE = Pattern.compile("(?is)DEQUEUE\\s+" + NAME + "\\s*;?");
        private static final Pattern CREATE_VIEW = Pattern.compile("(?is)CREATE\\s+MATERIALIZED\\s+VIEW\\s+" + NAME
                + "(?:\\s+REFRESH\\s+EVERY\\s+(\\d{1,4})\\s+MINUTES?)?\\s+AS\\s+(.+?)\\s*;?");
        private static final Pattern VIEW = Pattern.compile("(?is)(DROP|REFRESH)\\s+MATERIALIZED\\s+VIEW\\s+" + NAME
                + "\\s*;?");
        private static final Pattern IN_MEMORY = Pattern.compile(
                "(?is)ALTER\\s+ITEM\\s+(.+?)\\s+(NO\\s+)?INMEMORY\\s*;?");
        private static final Pattern AUTONOMOUS = Pattern.compile(
                "(?is)ALTER\\s+SYSTEM\\s+SET\\s+AUTONOMOUS\\s*=\\s*(ON|OFF|TRUE|FALSE)\\s*;?");
        private static final Pattern BACKUP = Pattern.compile("(?is)(BACKUP|RESTORE)\\s+DATABASE\\s+" + NAME
                + "\\s*;?");
        private static final Pattern REPLICATION = Pattern.compile("(?is)(START|STOP)\\s+REPLICATION\\s+TO\\s+"
                + QUOTED + "\\s*;?");

        private Patterns() {
        }

        @Nullable
        static IProphetCommand pluggable(final String text, final String upper) {
            Matcher found = CREATE_PDB.matcher(text);
            if (found.matches()) {
                return new CreatePluggable(found.group(1), unquoted(found.group(2)), unquoted(found.group(3)));
            }
            found = ALTER_PDB.matcher(text);
            if (found.matches()) {
                final String said = found.group(2).toUpperCase(Locale.ROOT);
                final AlterPluggable.Action action = said.startsWith("CLOSE") ? AlterPluggable.Action.CLOSE
                        : said.startsWith("UNPLUG") ? AlterPluggable.Action.UNPLUG
                        : said.contains("ONLY") ? AlterPluggable.Action.OPEN_READ_ONLY : AlterPluggable.Action.OPEN;
                return new AlterPluggable(found.group(1), action, unquoted(found.group(3)));
            }
            found = DROP_PDB.matcher(text);
            if (found.matches()) {
                return new DropPluggable(found.group(1));
            }
            found = CONTAINER.matcher(text);
            if (found.matches()) {
                return new SetContainer(found.group(1));
            }
            if (upper.matches("SHOW\\s+PDBS\\s*;?")) {
                return new ShowPluggables();
            }
            return upper.matches("(CREATE|ALTER|DROP)\\s+PLUGGABLE\\b.*|ALTER\\s+SESSION\\s+SET\\s+CONTAINER\\b.*")
                    ? new Malformed(BAD_PLUGGABLE) : null;
        }

        @Nullable
        static IProphetCommand queue(final String text, final String upper) {
            Matcher found = QUEUE.matcher(text);
            if (found.matches()) {
                return new Queue(found.group(2), found.group(1).equalsIgnoreCase("CREATE"));
            }
            found = ENQUEUE.matcher(text);
            if (found.matches()) {
                return new Enqueue(found.group(1), unquoted(found.group(2)));
            }
            found = DEQUEUE.matcher(text);
            if (found.matches()) {
                return new Dequeue(found.group(1));
            }
            if (upper.matches("SHOW\\s+QUEUES\\s*;?")) {
                return new ShowQueues();
            }
            return upper.matches("((CREATE|DROP)\\s+QUEUE|ENQUEUE|DEQUEUE)\\b.*") ? new Malformed(BAD_QUEUE) : null;
        }

        @Nullable
        static IProphetCommand view(final String text, final String upper) {
            Matcher found = CREATE_VIEW.matcher(text);
            if (found.matches()) {
                final int minutes = found.group(2) == null ? 0 : Integer.parseInt(found.group(2));
                return new CreateView(found.group(1), minutes, found.group(3).strip());
            }
            found = VIEW.matcher(text);
            if (found.matches()) {
                return new View(found.group(2), found.group(1).equalsIgnoreCase("DROP"));
            }
            return upper.matches("(CREATE|DROP|REFRESH)\\s+MATERIALIZED\\b.*") ? new Malformed(BAD_VIEW) : null;
        }

        @Nullable
        static IProphetCommand rest(final String text, final String upper) {
            if (upper.matches("PARTITION\\s+ITEMS\\s+BY\\s+MOD\\s*;?")) {
                return new Partition(true);
            }
            if (upper.matches("UNPARTITION\\s+ITEMS\\s*;?")) {
                return new Partition(false);
            }
            Matcher found = IN_MEMORY.matcher(text);
            if (found.matches()) {
                return new InMemory(found.group(1).strip(), found.group(2) == null);
            }
            if (upper.matches("SHOW\\s+INMEMORY\\s*;?")) {
                return new ShowInMemory();
            }
            found = AUTONOMOUS.matcher(text);
            if (found.matches()) {
                final String said = found.group(1).toUpperCase(Locale.ROOT);
                return new Autonomous(said.equals("ON") || said.equals("TRUE"));
            }
            found = BACKUP.matcher(text);
            if (found.matches()) {
                return new Backup(found.group(2), found.group(1).equalsIgnoreCase("RESTORE"));
            }
            if (upper.matches("LIST\\s+BACKUPS?\\s*;?")) {
                return new ListBackups();
            }
            found = REPLICATION.matcher(text);
            if (found.matches()) {
                return new Replication(unquoted(found.group(2)), found.group(1).equalsIgnoreCase("START"));
            }
            final IProphetCommand guard = dataGuard(upper);
            if (guard != null) {
                return guard;
            }
            if (upper.matches("SHOW\\s+FEATURES\\s*;?")) {
                return new ShowFeatures();
            }
            if (upper.matches("ALTER\\s+ITEM\\b.*")) {
                return new Malformed(BAD_INMEMORY);
            }
            if (upper.matches("(BACKUP|RESTORE)\\s+DATABASE\\b.*")) {
                return new Malformed(BAD_BACKUP);
            }
            return upper.matches("(START|STOP)\\s+REPLICATION\\b.*") ? new Malformed(BAD_REPLICATION) : null;
        }

        @Nullable
        private static IProphetCommand dataGuard(final String upper) {
            if (upper.matches("SWITCHOVER(\\s+TO\\s+STANDBY)?\\s*;?")) {
                return new DataGuard(DataGuard.Kind.SWITCHOVER);
            }
            if (upper.matches("FAILOVER(\\s+TO\\s+STANDBY)?\\s*;?")) {
                return new DataGuard(DataGuard.Kind.FAILOVER);
            }
            if (upper.matches("VALIDATE\\s+STANDBY\\s*;?")) {
                return new DataGuard(DataGuard.Kind.VALIDATE);
            }
            return upper.matches("SHOW\\s+(DATA\\s+GUARD|CONFIGURATION)\\s*;?")
                    ? new DataGuard(DataGuard.Kind.SHOW) : null;
        }

        private static String unquoted(@Nullable final String quoted) {
            return quoted == null ? "" : quoted.replace("''", "'");
        }
    }
}
