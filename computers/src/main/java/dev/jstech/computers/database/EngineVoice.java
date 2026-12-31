/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * What a statement that was done says, in the words of the engine that did it (computers/docs/design/databases.md):
 * the Midsoft IQL Server's {@code Commands completed successfully}, NextgreIQL's tag of the statement
 * ({@code CREATE TABLE}, {@code INSERT 0 3}), Prophet YourIQL's {@code Query OK} and the Prophet Database's
 * {@code Table created.}. The statement does the same whoever says so.
 */
@TextHolder
public final class EngineVoice {

    private static final TextKey FILES_ON = TextKey.of("jsc.database.voice.files_on", "%s, its files on %s");
    private static final TextKey FILE_ON = TextKey.of("jsc.database.voice.file_on", "%s, with a file on %s");
    private static final TextKey KEPT = TextKey.of("jsc.database.voice.kept",
            "%s; %s kept as they are, another row having taken their key");
    private static final TextKey NEXTGRE_CONNECTED = TextKey.of("jsc.database.voice.nextgre.connected",
            "You are now connected to database \"%s\".");
    private static final TextKey YOURIQL_NONE = TextKey.of("jsc.database.voice.youriql.none",
            "Query OK, 0 rows affected");
    private static final TextKey YOURIQL_ONE = TextKey.of("jsc.database.voice.youriql.one",
            "Query OK, 1 row affected");
    private static final TextKey YOURIQL_MANY = TextKey.of("jsc.database.voice.youriql.many",
            "Query OK, %s rows affected");
    private static final TextKey YOURIQL_CHANGED = TextKey.of("jsc.database.voice.youriql.changed",
            "Database changed");
    private static final TextKey PROPHET_DATABASE_CREATED = TextKey.of("jsc.database.voice.prophet.database_created",
            "Database created, its files on %s.");
    private static final TextKey PROPHET_DATABASE_ALTERED = TextKey.of("jsc.database.voice.prophet.database_altered",
            "Database altered, with a file on %s.");
    private static final TextKey PROPHET_DATABASE_DROPPED = TextKey.of("jsc.database.voice.prophet.database_dropped",
            "Database dropped.");
    private static final TextKey PROPHET_DATABASE_TRUNCATED = TextKey.of(
            "jsc.database.voice.prophet.database_truncated", "Database truncated, its %s tables kept.");
    private static final TextKey PROPHET_SESSION = TextKey.of("jsc.database.voice.prophet.session",
            "Session altered: its database is %s.");
    private static final TextKey PROPHET_TABLE_CREATED = TextKey.of("jsc.database.voice.prophet.table_created",
            "Table created.");
    private static final TextKey PROPHET_TABLE_DROPPED = TextKey.of("jsc.database.voice.prophet.table_dropped",
            "Table dropped.");
    private static final TextKey PROPHET_TABLE_TRUNCATED = TextKey.of("jsc.database.voice.prophet.table_truncated",
            "Table truncated.");
    private static final TextKey PROPHET_TABLE_ALTERED = TextKey.of("jsc.database.voice.prophet.table_altered",
            "Table altered.");
    private static final TextKey PROPHET_INDEX_CREATED = TextKey.of("jsc.database.voice.prophet.index_created",
            "Index created.");
    private static final TextKey PROPHET_INDEX_DROPPED = TextKey.of("jsc.database.voice.prophet.index_dropped",
            "Index dropped.");
    private static final TextKey PROPHET_INDEX_ALTERED = TextKey.of("jsc.database.voice.prophet.index_altered",
            "Index altered.");
    private static final TextKey PROPHET_TRIGGER_CREATED = TextKey.of("jsc.database.voice.prophet.trigger_created",
            "Trigger created.");
    private static final TextKey PROPHET_TRIGGER_DROPPED = TextKey.of("jsc.database.voice.prophet.trigger_dropped",
            "Trigger dropped.");
    private static final TextKey PROPHET_VIEW_CREATED = TextKey.of("jsc.database.voice.prophet.view_created",
            "View created.");
    private static final TextKey PROPHET_VIEW_DROPPED = TextKey.of("jsc.database.voice.prophet.view_dropped",
            "View dropped.");
    private static final TextKey PROPHET_PROCEDURE_CREATED = TextKey.of(
            "jsc.database.voice.prophet.procedure_created", "Procedure created.");
    private static final TextKey PROPHET_PROCEDURE_DROPPED = TextKey.of(
            "jsc.database.voice.prophet.procedure_dropped", "Procedure dropped.");
    private static final TextKey PROPHET_BEGUN = TextKey.of("jsc.database.voice.prophet.begun", "Transaction set.");
    private static final TextKey PROPHET_COMMITTED = TextKey.of("jsc.database.voice.prophet.committed",
            "Commit complete.");
    private static final TextKey PROPHET_ROLLED_BACK = TextKey.of("jsc.database.voice.prophet.rolled_back",
            "Rollback complete.");
    private static final TextKey PROPHET_ONE_CREATED = TextKey.of("jsc.database.voice.prophet.one_created",
            "1 row created.");
    private static final TextKey PROPHET_MANY_CREATED = TextKey.of("jsc.database.voice.prophet.many_created",
            "%s rows created.");
    private static final TextKey PROPHET_ONE_UPDATED = TextKey.of("jsc.database.voice.prophet.one_updated",
            "1 row updated.");
    private static final TextKey PROPHET_MANY_UPDATED = TextKey.of("jsc.database.voice.prophet.many_updated",
            "%s rows updated.");
    private static final TextKey PROPHET_ONE_DELETED = TextKey.of("jsc.database.voice.prophet.one_deleted",
            "1 row deleted.");
    private static final TextKey PROPHET_MANY_DELETED = TextKey.of("jsc.database.voice.prophet.many_deleted",
            "%s rows deleted.");
    /* NextgreIQL's tag of each statement by what the statement answers, the same in every language. */
    private static final Map<String, String> TAGS = new HashMap<>();
    /* The Prophet Database's words for each. */
    private static final Map<String, TextKey> PROPHET = new HashMap<>();
    /* The words for the rows a statement changed, by its verb: one of them, and many. */
    private static final Map<String, TextKey[]> PROPHET_ROWS = Map.of(
            "INSERT", new TextKey[] {PROPHET_ONE_CREATED, PROPHET_MANY_CREATED},
            "UPDATE", new TextKey[] {PROPHET_ONE_UPDATED, PROPHET_MANY_UPDATED},
            "DELETE", new TextKey[] {PROPHET_ONE_DELETED, PROPHET_MANY_DELETED});
    private static final Map<IqlDialect, BiFunction<Text.Translated, String, Text>> VOICES = Map.of(
            IqlDialect.NEXTGRE, EngineVoice::nextgre, IqlDialect.YOURIQL, EngineVoice::yourIql, IqlDialect.PROPHET,
            EngineVoice::prophet);

    static {
        tell(DatabaseTexts.CREATED, "CREATE DATABASE", PROPHET_DATABASE_CREATED);
        tell(DatabaseTexts.ADDED_FILE, "ALTER DATABASE", PROPHET_DATABASE_ALTERED);
        tell(DatabaseTexts.DROPPED, "DROP DATABASE", PROPHET_DATABASE_DROPPED);
        tell(DatabaseTexts.TRUNCATED, "TRUNCATE DATABASE", PROPHET_DATABASE_TRUNCATED);
        tell(DatabaseTexts.CHANGED_CONTEXT, "", PROPHET_SESSION);
        tell(DatabaseTexts.TABLE_CREATED, "CREATE TABLE", PROPHET_TABLE_CREATED);
        tell(DatabaseTexts.TABLE_DROPPED, "DROP TABLE", PROPHET_TABLE_DROPPED);
        tell(DatabaseTexts.TABLE_TRUNCATED, "TRUNCATE TABLE", PROPHET_TABLE_TRUNCATED);
        tell(DatabaseTexts.COLUMN_ADDED, "ALTER TABLE", PROPHET_TABLE_ALTERED);
        tell(DatabaseTexts.COLUMN_DROPPED, "ALTER TABLE", PROPHET_TABLE_ALTERED);
        tell(DatabaseTexts.REFERENCE_ADDED, "ALTER TABLE", PROPHET_TABLE_ALTERED);
        tell(DatabaseTexts.INDEX_CREATED, "CREATE INDEX", PROPHET_INDEX_CREATED);
        tell(DatabaseTexts.INDEX_DROPPED, "DROP INDEX", PROPHET_INDEX_DROPPED);
        tell(DatabaseTexts.INDEX_REBUILT, "REINDEX", PROPHET_INDEX_ALTERED);
        tell(DatabaseTexts.TRIGGER_CREATED, "CREATE TRIGGER", PROPHET_TRIGGER_CREATED);
        tell(DatabaseTexts.TRIGGER_DROPPED, "DROP TRIGGER", PROPHET_TRIGGER_DROPPED);
        tell(DatabaseTexts.BEGUN, "BEGIN", PROPHET_BEGUN);
        tell(DatabaseTexts.COMMITTED, "COMMIT", PROPHET_COMMITTED);
        tell(DatabaseTexts.ROLLED_BACK, "ROLLBACK", PROPHET_ROLLED_BACK);
        tell(DatabaseTexts.ROLLED_BACK_ONE, "ROLLBACK", PROPHET_ROLLED_BACK);
        tell(DatabaseTexts.ROLLED_BACK_KEPT, "ROLLBACK", PROPHET_ROLLED_BACK);
    }

    private EngineVoice() {
    }

    /** {@code said}, what {@code statement} answered once done, as the engine of {@code dialect} says it. */
    public static Text done(final IqlDialect dialect, final Text said, final String statement) {
        final BiFunction<Text.Translated, String, Text> voice = VOICES.get(dialect);
        final Text own = voice == null || !(said instanceof Text.Translated translated) ? null
                : voice.apply(translated, verbOf(statement));
        return own == null ? said : own;
    }

    /**
     * What the engine of {@code dialect} answers once it kept ({@code made}) or dropped a view or a procedure, or
     * {@code plain} for one that says it as the network does.
     */
    public static Text object(final IqlDialect dialect, final boolean view, final boolean made, final Text plain) {
        return switch (dialect) {
            case MIDSOFT -> plain;
            case NEXTGRE -> Text.literal((made ? "CREATE " : "DROP ") + (view ? "VIEW" : "PROCEDURE"));
            case YOURIQL -> YOURIQL_NONE.text();
            case PROPHET -> (view ? made ? PROPHET_VIEW_CREATED : PROPHET_VIEW_DROPPED
                    : made ? PROPHET_PROCEDURE_CREATED : PROPHET_PROCEDURE_DROPPED).text();
        };
    }

    private static Text nextgre(final Text.Translated said, final String verb) {
        final String key = said.key().key();
        if (key.equals(DatabaseTexts.CHANGED_CONTEXT.key())) {
            return NEXTGRE_CONNECTED.with(said.args().getFirst());
        }
        final String rows = rows(said);
        if (rows != null) {
            // An INSERT's tag carries the number of a row's object, which is always nothing, before how many.
            return Text.literal(verb + (verb.equals("INSERT") ? " 0 " : " ") + rows);
        }
        final String tag = TAGS.get(key);
        return tag == null ? null : withMore(Text.literal(tag), said);
    }

    private static Text yourIql(final Text.Translated said, final String verb) {
        if (said.key().key().equals(DatabaseTexts.CHANGED_CONTEXT.key())) {
            return YOURIQL_CHANGED.text();
        }
        final String rows = rows(said);
        if (rows != null) {
            return rows.equals("1") ? YOURIQL_ONE.text() : YOURIQL_MANY.with(rows);
        }
        return TAGS.containsKey(said.key().key()) ? withMore((said.key().key().equals(DatabaseTexts.CREATED.key())
                ? YOURIQL_ONE : YOURIQL_NONE).text(), said) : null;
    }

    private static Text prophet(final Text.Translated said, final String verb) {
        final String rows = rows(said);
        if (rows != null) {
            final TextKey[] words = PROPHET_ROWS.get(verb);
            return words == null ? null : rows.equals("1") ? words[0].text() : words[1].with(rows);
        }
        final TextKey words = PROPHET.get(said.key().key());
        if (words == null) {
            return null;
        }
        // The last thing each says of what it was done to is what these words say too: the servers, the tables left.
        return said.args().isEmpty() ? words.text() : said.key().key().equals(DatabaseTexts.ROLLED_BACK_KEPT.key())
                ? KEPT.with(words.text(), said.args().getLast()) : words.with(said.args().getLast());
    }

    /* What a tag leaves out and the player still wants: the servers the files are on, the rows a rollback kept. */
    private static Text withMore(final Text tag, final Text.Translated said) {
        final String key = said.key().key();
        final Text last = said.args().isEmpty() ? Text.EMPTY : said.args().getLast();
        return key.equals(DatabaseTexts.CREATED.key()) ? FILES_ON.with(tag, last)
                : key.equals(DatabaseTexts.ADDED_FILE.key()) ? FILE_ON.with(tag, last)
                : key.equals(DatabaseTexts.ROLLED_BACK_KEPT.key()) ? KEPT.with(tag, last) : tag;
    }

    /* How many rows an answer says were changed, or null for one that says something else. */
    private static String rows(final Text.Translated said) {
        return said.key().key().equals(DatabaseTexts.ROW_AFFECTED.key()) ? "1"
                : said.key().key().equals(DatabaseTexts.ROWS_AFFECTED.key()) ? said.args().getFirst().english() : null;
    }

    private static String verbOf(final String statement) {
        final List<String> words = List.of(statement.strip().split("\\s+", 2));
        return words.getFirst().toUpperCase(Locale.ROOT);
    }

    private static void tell(final TextKey key, final String tag, final TextKey prophet) {
        TAGS.put(key.key(), tag);
        PROPHET.put(key.key(), prophet);
    }
}
