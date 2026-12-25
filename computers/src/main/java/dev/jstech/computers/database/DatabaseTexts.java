/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What a statement on a network's databases says, in the words of the engines it parodies; a refusal is numbered as
 * the running engine numbers it ({@link EngineMessages}).
 */
@TextHolder
public final class DatabaseTexts {

    public static final TextKey CREATED = TextKey.of("jsc.database.created",
            "Commands completed successfully: database %s, its files on %s.");
    public static final TextKey EXISTS = TextKey.of("jsc.database.exists",
            "Database '%s' already exists. Choose a different database name.");
    public static final TextKey NO_DATABASE = TextKey.of("jsc.database.no_database",
            "Database '%s' does not exist. Make sure that the name is entered correctly.");
    public static final TextKey NO_SERVER = TextKey.of("jsc.database.no_server",
            "%s is no running server of this network.");
    public static final TextKey LAST_MASTER_SERVER = TextKey.of("jsc.database.last_master_server",
            "%s is the last server master writes on: it cannot be given to a database.");
    public static final TextKey ADDED_FILE = TextKey.of("jsc.database.added_file",
            "Commands completed successfully: database %s now has a file on %s.");
    public static final TextKey FILES_UNWRITTEN = TextKey.of("jsc.database.files_unwritten",
            "Database '%s' could not write its files on %s: check that each server is running and has room.");
    public static final TextKey MASTER_DROP = TextKey.of("jsc.database.master_drop",
            "Cannot drop the database 'master' because it is a system database.");
    public static final TextKey MASTER_TRUNCATE = TextKey.of("jsc.database.master_truncate",
            "master is the server's system database and cannot be truncated.");
    public static final TextKey MASTER_ALTER = TextKey.of("jsc.database.master_alter",
            "master is the server's system database and cannot be altered.");
    public static final TextKey HOLDS_ITEMS = TextKey.of("jsc.database.holds_items",
            "%s holds %s items in %s. Move them out first (MOVE * FROM %s TO master.items), or add WITH ITEMS "
                    + "to destroy them.");
    public static final TextKey TABLE_HOLDS_ITEMS = TextKey.of("jsc.database.table_holds_items",
            "%s holds %s items. Move them out first (MOVE * FROM %s TO master.items).");
    public static final TextKey DROPPED = TextKey.of("jsc.database.dropped",
            "Commands completed successfully: database %s dropped.");
    public static final TextKey TRUNCATED = TextKey.of("jsc.database.truncated",
            "Commands completed successfully: database %s emptied, its %s tables kept.");
    public static final TextKey CHANGED_CONTEXT = TextKey.of("jsc.database.changed_context",
            "Changed database context to '%s'.");
    public static final TextKey TABLE_CREATED = TextKey.of("jsc.database.table_created",
            "Commands completed successfully: table %s created.");
    public static final TextKey TABLE_EXISTS = TextKey.of("jsc.database.table_exists",
            "There is already an object named '%s' in the database.");
    public static final TextKey NO_TABLE = TextKey.of("jsc.database.no_table", "Invalid object name '%s'.");
    public static final TextKey SYSTEM_TABLE = TextKey.of("jsc.database.system_table",
            "%s is a system table: it changes only by the world.");
    public static final TextKey ITEM_TABLE_ROWS = TextKey.of("jsc.database.item_table_rows",
            "%s holds items: its rows come and go only by MOVE, SELECT, DELETE and DROP of items, and an UPDATE writes "
                    + "only the columns of its own.");
    public static final TextKey TABLE_DROPPED = TextKey.of("jsc.database.table_dropped",
            "Commands completed successfully: table %s dropped.");
    public static final TextKey TABLE_TRUNCATED = TextKey.of("jsc.database.table_truncated",
            "Commands completed successfully: table %s emptied.");
    public static final TextKey COLUMN_ADDED = TextKey.of("jsc.database.column_added",
            "Commands completed successfully: column %s added to %s.");
    public static final TextKey COLUMN_DROPPED = TextKey.of("jsc.database.column_dropped",
            "Commands completed successfully: column %s dropped from %s.");
    public static final TextKey NO_COLUMN = TextKey.of("jsc.database.no_column", "Invalid column name '%s'.");
    public static final TextKey KEY_COLUMN = TextKey.of("jsc.database.key_column",
            "%s is part of the primary key and cannot be dropped.");
    public static final TextKey INDEX_CREATED = TextKey.of("jsc.database.index_created",
            "Commands completed successfully: index %s on %s.");
    public static final TextKey ROWS_AFFECTED = TextKey.of("jsc.database.rows_affected", "(%s rows affected)");
    public static final TextKey ROW_AFFECTED = TextKey.of("jsc.database.row_affected", "(1 row affected)");
    public static final TextKey WRONG_COUNT = TextKey.of("jsc.database.wrong_count",
            "Column name or number of supplied values does not match the table's %s columns.");
    public static final TextKey WRONG_TYPE = TextKey.of("jsc.database.wrong_type",
            "Conversion failed for a value given for column %s.");
    public static final TextKey NOT_NULL = TextKey.of("jsc.database.not_null",
            "Cannot insert the value NULL into column '%s'; column does not allow nulls.");
    public static final TextKey PRIMARY_KEY = TextKey.of("jsc.database.primary_key",
            "Violation of PRIMARY KEY constraint (%s). Cannot insert duplicate key.");
    public static final TextKey UNIQUE = TextKey.of("jsc.database.unique",
            "Violation of UNIQUE KEY constraint (%s). Cannot insert duplicate key.");
    public static final TextKey BEGUN = TextKey.of("jsc.database.begun", "Commands completed successfully.");
    public static final TextKey COMMITTED = TextKey.of("jsc.database.committed", "Commands completed successfully.");
    public static final TextKey ROLLED_BACK = TextKey.of("jsc.database.rolled_back",
            "(%s rows affected), then rolled back.");
    public static final TextKey ROLLED_BACK_ONE = TextKey.of("jsc.database.rolled_back_one",
            "(1 row affected), then rolled back.");
    public static final TextKey ROLLED_BACK_KEPT = TextKey.of("jsc.database.rolled_back_kept",
            "(%s rows affected), then rolled back; %s kept as they are, another row having taken their key.");
    public static final TextKey NO_TRANSACTION = TextKey.of("jsc.database.no_transaction",
            "The request has no corresponding BEGIN TRANSACTION.");
    public static final TextKey ALREADY_IN_TRANSACTION = TextKey.of("jsc.database.already_in_transaction",
            "A transaction is open already: COMMIT or ROLLBACK it first.");
    public static final TextKey ITEMS_IN_TRANSACTION = TextKey.of("jsc.database.items_in_transaction",
            "%s moves items for real and cannot be rolled back: no item verb inside a transaction.");
    public static final TextKey NOT_IN_TRANSACTION = TextKey.of("jsc.database.not_in_transaction",
            "%s statement not allowed within a transaction: COMMIT or ROLLBACK it first.");
    public static final TextKey HAS_KEY = TextKey.of("jsc.database.has_key",
            "Table '%s' already has a primary key defined on it.");
    public static final TextKey MOVED_IN = TextKey.of("jsc.database.moved_in", "%s %s moved into %s.");
    public static final TextKey MOVED_OUT = TextKey.of("jsc.database.moved_out", "%s %s moved out of %s, into %s.");
    public static final TextKey MOVED_ALL_OUT = TextKey.of("jsc.database.moved_all_out",
            "Every item of %s moved into master: %s items.");
    public static final TextKey NOT_ENOUGH_FREE = TextKey.of("jsc.database.not_enough_free",
            "Only %s %s are free to move into %s.");
    public static final TextKey NOT_ON_ITS_SERVERS = TextKey.of("jsc.database.not_on_its_servers",
            "Only %s %s lie free on the servers of %s: MOVE them to one of its servers first.");
    public static final TextKey NOT_ENOUGH_HELD = TextKey.of("jsc.database.not_enough_held", "%s holds only %s %s.");
    public static final TextKey NOT_ITEM_TABLE = TextKey.of("jsc.database.not_item_table",
            "%s holds no items: CREATE TABLE %s AS ITEMS makes a table that does.");
    public static final TextKey NAME_THE_ITEM = TextKey.of("jsc.database.name_the_item",
            "Name the item to move, or move every item of a table or a database with MOVE * FROM %s TO master.items.");
    public static final TextKey NO_SUCH_ITEM = TextKey.of("jsc.database.no_such_item", "No item is named %s.");
    public static final TextKey SELECT_TAKES_ITEMS = TextKey.of("jsc.database.select_takes_items",
            "SELECT takes items out of the network; to read rows, use QUERY.");
    public static final TextKey NOT_ON_TABLES = TextKey.of("jsc.database.not_on_tables",
            "%s does not take a table of items: MOVE its items out of the table first.");
    public static final TextKey TRIGGER_CREATED = TextKey.of("jsc.database.trigger_created",
            "Commands completed successfully: the trigger %s is on dbo.%s.");
    public static final TextKey TRIGGER_DROPPED = TextKey.of("jsc.database.trigger_dropped",
            "Commands completed successfully: trigger %s dropped.");
    public static final TextKey NO_TRIGGER = TextKey.of("jsc.database.no_trigger",
            "Cannot drop the trigger '%s', because it does not exist.");
    // Indexes dropped and rebuilt, and the Prophet Database's vector index (computers/docs/design/ai.md).
    public static final TextKey INDEX_DROPPED = TextKey.of("jsc.database.index_dropped",
            "Commands completed successfully: index %s dropped.");
    public static final TextKey INDEX_REBUILT = TextKey.of("jsc.database.index_rebuilt",
            "Index %s altered: rebuilt, its items read afresh.");
    public static final TextKey NO_INDEX = TextKey.of("jsc.database.no_index", "There is no index %s.");
    public static final TextKey VECTOR_PROPHET_ONLY = TextKey.of("jsc.database.vector_prophet_only",
            "Only the Prophet Database searches by vector.");
    public static final TextKey VECTOR_ITEMS_ONLY = TextKey.of("jsc.database.vector_items_only",
            "A vector index reads a table's item column: ON table (item).");
    /** A trigger that stopped: its name, the statement of its body, and why. */
    public static final TextKey TRIGGER_STOPPED = TextKey.of("jsc.database.trigger_stopped",
            "the trigger %s stopped at statement %s: %s");
    public static final TextKey STATEMENT_UNDONE = TextKey.of("jsc.database.statement_undone",
            "The statement was undone, as %s");
    public static final TextKey TRIGGER_AFTER_ITEMS = TextKey.of("jsc.database.trigger_after_items",
            "The items moved, but %s");
    public static final TextKey RECOVERY_PENDING = TextKey.of("jsc.database.recovery_pending",
            "Database '%s' cannot be opened: its file on %s is away, and it is Recovery Pending until that is back.");
    public static final TextKey NO_ENGINE = TextKey.of("jsc.database.no_engine",
            "This network's engine is not running: its databases cannot be reached.");
    public static final TextKey MATERIALIZED = TextKey.of("jsc.database.materialized",
            "ORA-01732: data manipulation operation not legal on the materialized view %s");
    public static final TextKey BLOCKCHAIN_LOCKED = TextKey.of("jsc.database.blockchain_locked",
            "ORA-05715: operation not allowed on the blockchain table %s: its rows are only ever added");
    public static final TextKey BLOCKCHAIN_YOUNG = TextKey.of("jsc.database.blockchain_young",
            "ORA-05723: drop of the blockchain table %s not allowed: its newest row is %s days old, %s are needed");

    private DatabaseTexts() {
    }
}
