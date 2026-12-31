/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * A statement on a network's databases and the rows of their tables (computers/docs/design/databases.md): making,
 * changing, emptying and dropping a database or a table, choosing the database in use, and writing rows. The verbs on
 * rows go by their shape, so they never read as the item verbs: {@code INSERT INTO t} against {@code INSERT <item>},
 * {@code UPDATE t SET} against {@code UPDATE <item> WITH}, {@code DELETE FROM t} against {@code DELETE ... TO}.
 *
 * <p>Pure: no part of the game.
 */
public sealed interface RowStatement permits RowStatement.CreateDatabase, RowStatement.AlterDatabase,
        RowStatement.DropDatabase, RowStatement.TruncateDatabase, RowStatement.Use, RowStatement.CreateTable,
        RowStatement.AlterTable, RowStatement.AddReference, RowStatement.DropTable, RowStatement.TruncateTable,
        RowStatement.CreateIndex,
        RowStatement.DropIndex, RowStatement.RebuildIndex,
        RowStatement.Insert, RowStatement.Update, RowStatement.Delete, RowStatement.Transaction,
        RowStatement.CreateTrigger, RowStatement.DropTrigger {

    /** A table by its database's name (null for the one in use) and its own. */
    record TableName(@Nullable String database, String table) {

        /** As IQL writes it. */
        public String shown() {
            return database == null ? table : database + "." + table;
        }
    }

    /** A column of a table being made: its name, its type, and what it holds to. */
    record ColumnSpec(String name, IqlType type, boolean primaryKey, boolean notNull, boolean unique,
                      @Nullable IqlValue defaultValue, @Nullable TableName references,
                      @Nullable String referencedColumn) {
    }

    /**
     * CREATE DATABASE: the network's disks shared, or only the servers {@code on} named, with its log on the server
     * {@code logOn} (null for the Mainframe).
     */
    record CreateDatabase(String name, List<String> on, @Nullable String logOn) implements RowStatement {
    }

    /** ALTER DATABASE ... ADD FILE ON: a database given one more server. */
    record AlterDatabase(String name, String addFileOn) implements RowStatement {
    }

    /** DROP DATABASE, refused while it holds items unless {@code withItems}. */
    record DropDatabase(String name, boolean withItems) implements RowStatement {
    }

    /** TRUNCATE DATABASE: every table emptied, its structure kept; refused while it holds items unless asked. */
    record TruncateDatabase(String name, boolean withItems) implements RowStatement {
    }

    /** USE: the database a session's statements name tables in when they name no database. */
    record Use(String name) implements RowStatement {
    }

    /**
     * CREATE TABLE: a player's table with its columns and its primary key, or a table of items ({@code items}) with
     * the items' columns and any of its own.
     */
    record CreateTable(TableName name, boolean items, List<ColumnSpec> columns, List<String> primaryKey)
            implements RowStatement {
    }

    /** ALTER TABLE: a column added, or one dropped (when {@code add} is null). */
    record AlterTable(TableName name, @Nullable ColumnSpec add, @Nullable String drop) implements RowStatement {
    }

    /**
     * ALTER TABLE ... ADD FOREIGN KEY: a column the table has already made to take its values from another's, that
     * table's key when {@code referenced} is null.
     */
    record AddReference(TableName name, String column, TableName references, @Nullable String referenced)
            implements RowStatement {
    }

    /** DROP TABLE, refused while an item table holds items. */
    record DropTable(TableName name) implements RowStatement {
    }

    /** TRUNCATE TABLE: its rows gone, its structure kept. */
    record TruncateTable(TableName name) implements RowStatement {
    }

    /** CREATE INDEX: rows found by these columns at once. */
    record CreateIndex(String name, TableName table, List<String> columns, String model) implements RowStatement {

        /** Whether it is the Prophet Database's vector index, made by the embedding model {@link #model}. */
        public boolean vector() {
            return !model.isEmpty();
        }
    }

    /** DROP INDEX: an index forgotten. */
    record DropIndex(String name) implements RowStatement {
    }

    /** ALTER INDEX ... REBUILD: a vector index made again, its items read afresh. */
    record RebuildIndex(String name) implements RowStatement {
    }

    /** INSERT INTO: rows written, as values or as a query answers them, into the columns named (all when none). */
    record Insert(TableName table, List<String> columns, List<List<IqlExpr>> values, @Nullable IqlSelect query)
            implements RowStatement {
    }

    /** UPDATE ... SET: the rows WHERE keeps given new values. */
    record Update(TableName table, List<Assignment> set, @Nullable IqlExpr where) implements RowStatement {
    }

    /** One column set by an UPDATE. */
    record Assignment(String column, IqlExpr value) {
    }

    /** DELETE FROM: the rows WHERE keeps gone. */
    record Delete(TableName table, @Nullable IqlExpr where) implements RowStatement {
    }

    /**
     * CREATE TRIGGER: {@code body} run after each {@code event} on {@code table}, its rows read as {@code inserted}
     * and {@code deleted}.
     */
    record CreateTrigger(String name, TriggerEvent event, TableName table, String body) implements RowStatement {
    }

    /** DROP TRIGGER, of the database in use or the one its name begins with. */
    record DropTrigger(TableName name) implements RowStatement {
    }

    /** What a trigger runs after. */
    enum TriggerEvent implements IStableName {
        /** Rows written, or items coming into a table of items. */
        INSERT("insert"),
        /** Rows changed. */
        UPDATE("update"),
        /** Rows gone, or items going out of a table of items. */
        DELETE("delete");

        private final String name;

        private static final StableNames<TriggerEvent> NAMES = StableNames.of(TriggerEvent.class);

        TriggerEvent(final String name) {
            this.name = name;
        }

        @Override
        public String serializedName() {
            return name;
        }

        /** The event a statement names by its word ({@code INSERT}, {@code update}...); INSERT for no event. */
        public static TriggerEvent valueOfWord(final String word) {
            final TriggerEvent found = NAMES.find(word.toLowerCase(Locale.ROOT));
            return found == null ? INSERT : found;
        }
    }

    /** BEGIN, COMMIT or ROLLBACK, over table rows only. */
    record Transaction(Kind kind) implements RowStatement {

        /** What it does to the transaction. */
        public enum Kind {
            /** Begins one. */
            BEGIN,
            /** Keeps what it wrote. */
            COMMIT,
            /** Undoes what it wrote. */
            ROLLBACK
        }
    }
}
