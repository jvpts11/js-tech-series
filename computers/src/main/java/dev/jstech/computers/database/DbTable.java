/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.program.iql.query.QueryTable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.Nullable;

/**
 * A table of a database (computers/docs/design/databases.md): a player's, with its columns and rows, held to its
 * types, its NOT NULL, its UNIQUE and its primary key; or a table of items, which holds real items, by kind, with the
 * items' columns and any columns of its own a kind's row carries (a shop's {@code price}). An item table's rows come
 * and go only by the item verbs, as a row written into it would invent items; an UPDATE writes its own columns.
 *
 * <p>Pure: no part of the game.
 */
public final class DbTable {

    private final String name;
    private final boolean items;
    private final List<DbColumn> columns = new ArrayList<>();
    /* Its primary key's columns, in order: a table made with none is given one by a column added as its key. */
    private List<String> primaryKey;
    private final List<List<IqlValue>> rows = new KeyedRows();
    /*
     * The keys the rows hold, a map for the primary key and one for each UNIQUE column, each key with how many rows
     * hold it: a row written is checked against them at once, not against every row. Built again when the rows
     * change in bulk or the columns change.
     */
    private final List<Map<String, Integer>> keys = new ArrayList<>();
    private final List<int[]> keyColumns = new ArrayList<>();
    private boolean keysStale = true;
    /* An item table's items, by kind, in the order they first came. */
    private final Map<String, Long> held = new LinkedHashMap<>();
    /* An item table's own columns' values, by kind. */
    private final Map<String, List<IqlValue>> extras = new LinkedHashMap<>();
    private TableSeal seal = TableSeal.NONE;

    /** The columns an item table has of the items, before any of its own. */
    public static final List<String> ITEM_COLUMNS = List.of("item", "qty");
    /* What a row weighs in the engine's memory and its data file, before its values: its header. */
    private static final long ROW_HEADER_BYTES = 26L;

    /** A table named {@code name}: of items when {@code items}; with its own columns and its primary key. */
    public DbTable(final String name, final boolean items, final List<DbColumn> columns,
                   final List<String> primaryKey) {
        this.name = name;
        this.items = items;
        this.columns.addAll(columns);
        this.primaryKey = List.copyOf(primaryKey);
    }

    public String name() {
        return name;
    }

    /** Whether it holds items. */
    public boolean items() {
        return items;
    }

    /** What it is closed to: a blockchain table's or a materialized view's rows, or nothing more than its keys. */
    public TableSeal seal() {
        return seal;
    }

    public void seal(final TableSeal value) {
        this.seal = value;
    }

    /** Its own columns: a player's table's all, an item table's beside the items' columns. */
    public List<DbColumn> columns() {
        return List.copyOf(columns);
    }

    public List<String> primaryKey() {
        return primaryKey;
    }

    /** A player's table's rows, as kept. */
    public List<List<IqlValue>> rows() {
        return rows;
    }

    /** An item table's items, by kind. */
    public Map<String, Long> held() {
        return held;
    }

    /** An item table's own columns' values, by kind. */
    public Map<String, List<IqlValue>> extras() {
        return extras;
    }

    /** How many items an item table holds, of every kind. */
    public long itemCount() {
        long total = 0L;
        for (final long qty : held.values()) {
            total += qty;
        }
        return total;
    }

    /** The table as a QUERY reads it: an item table's rows a kind each, with its items' count and its own columns. */
    public QueryTable asQuery() {
        final List<String> names = new ArrayList<>();
        final List<IqlType> types = new ArrayList<>();
        if (items) {
            names.addAll(ITEM_COLUMNS);
            types.add(IqlType.ITEM);
            types.add(IqlType.INT);
        }
        for (final DbColumn column : columns) {
            names.add(column.name());
            types.add(column.type());
        }
        if (!items) {
            return new QueryTable(names, types, rows);
        }
        final List<List<IqlValue>> out = new ArrayList<>();
        for (final Map.Entry<String, Long> kind : held.entrySet()) {
            out.add(itemRow(kind.getKey(), kind.getValue(), own(kind.getKey())));
        }
        return new QueryTable(names, types, out);
    }

    /**
     * What an item table's own columns hold for the kind {@code kind}, one value a column: what an UPDATE wrote, or
     * each column's default where none did.
     */
    public List<IqlValue> own(final String kind) {
        final List<IqlValue> written = extras.getOrDefault(kind, List.of());
        final List<IqlValue> own = new ArrayList<>(columns.size());
        for (int c = 0; c < columns.size(); c++) {
            // A table saved before anything wrote these may hold a value under the wrong column: it is passed over.
            final IqlValue typed = c < written.size() ? DbTypes.coerce(written.get(c), columns.get(c).type()) : null;
            own.add(typed == null ? defaultOf(columns.get(c)) : typed);
        }
        return own;
    }

    /**
     * Writes {@code values}, one for each of an item table's own columns, for the kind {@code kind}; they go with the
     * last of that kind to leave the table.
     */
    public void writeOwn(final String kind, final List<IqlValue> values) {
        extras.put(kind, new ArrayList<>(values));
    }

    /**
     * Whether {@code values} would hold, for the kind {@code kind}, a value another kind's row of an item table holds
     * in a column whose values must each be a row's own; null when it would not. Kinds with no value there share that.
     */
    @Nullable
    public Refusal ownClash(final String kind, final List<IqlValue> values) {
        for (int c = 0; c < columns.size(); c++) {
            if (!columns.get(c).unique() || values.get(c).isNull()) {
                continue;
            }
            final int[] at = {c};
            final String key = keyOf(at, values);
            for (final String other : held.keySet()) {
                if (!other.equals(kind) && keyOf(at, own(other)).equals(key)) {
                    return new Refusal(Refusal.Why.UNIQUE, columns.get(c).name());
                }
            }
        }
        return null;
    }

    /** A row of an item table as it is read: the item of the kind {@code kind}, {@code qty} of it, its own columns. */
    public static List<IqlValue> itemRow(final String kind, final long qty, final List<IqlValue> own) {
        final List<IqlValue> row = new ArrayList<>(ITEM_COLUMNS.size() + own.size());
        row.add(IqlValue.item(shownId(kind)));
        row.add(IqlValue.of(qty));
        row.addAll(own);
        return row;
    }

    /**
     * Some rows shaped as this table's (a trigger's inserted and deleted): of a player's table, rows as it keeps
     * them; of a table of items, each row a kind with its count, then the table's own columns.
     */
    public QueryTable withRows(final List<List<IqlValue>> some) {
        final List<String> names = new ArrayList<>();
        final List<IqlType> types = new ArrayList<>();
        if (items) {
            names.addAll(ITEM_COLUMNS);
            types.add(IqlType.ITEM);
            types.add(IqlType.INT);
        }
        for (final DbColumn column : columns) {
            names.add(column.name());
            types.add(column.type());
        }
        return new QueryTable(names, types, some);
    }

    /** The place of the column {@code column} among its own, -1 for none. */
    public int columnIndex(final String column) {
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).name().equalsIgnoreCase(column)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * A row made of {@code values} for {@code named} columns (all, in order, when none are named), the rest given
     * their defaults; what is wrong with it as the table's types and rules read it, or null when nothing is.
     */
    @Nullable
    public Refusal rowOf(final List<String> named, final List<IqlValue> values, final List<IqlValue> into) {
        final List<String> order = named.isEmpty() ? columnNames() : named;
        if (order.size() != values.size()) {
            return new Refusal(Refusal.Why.COUNT, String.valueOf(order.size()));
        }
        final IqlValue[] row = new IqlValue[columns.size()];
        for (int i = 0; i < order.size(); i++) {
            final int at = columnIndex(order.get(i));
            if (at < 0) {
                return new Refusal(Refusal.Why.NO_COLUMN, order.get(i));
            }
            row[at] = values.get(i);
        }
        for (int c = 0; c < columns.size(); c++) {
            final DbColumn column = columns.get(c);
            final IqlValue given = row[c] == null
                    ? (column.defaultValue() == null ? IqlValue.NULL : column.defaultValue()) : row[c];
            final IqlValue typed = DbTypes.coerce(given, column.type());
            if (typed == null) {
                return new Refusal(Refusal.Why.TYPE, column.name());
            }
            if (typed.isNull() && (column.notNull() || primaryKey.contains(column.name()))) {
                return new Refusal(Refusal.Why.NULL, column.name());
            }
            into.add(typed);
        }
        return null;
    }

    /** Whether {@code row} would hold a value another row of the table holds where it must be its own, skipping one. */
    @Nullable
    public Refusal clash(final List<IqlValue> row, final int skipping) {
        freshKeys();
        for (int k = 0; k < keys.size(); k++) {
            final int[] at = keyColumns.get(k);
            final boolean primary = k == 0 && !primaryKey.isEmpty();
            // No value is nobody's own: any number of rows may leave a UNIQUE column empty.
            if (!primary && row.get(at[0]).isNull()) {
                continue;
            }
            final String key = keyOf(at, row);
            int holding = keys.get(k).getOrDefault(key, 0);
            if (skipping >= 0 && skipping < rows.size() && keyOf(at, rows.get(skipping)).equals(key)) {
                holding--;
            }
            if (holding > 0) {
                return primary ? new Refusal(Refusal.Why.PRIMARY_KEY, String.join(", ", primaryKey))
                        : new Refusal(Refusal.Why.UNIQUE, columns.get(at[0]).name());
            }
        }
        return null;
    }

    /** Adds a column, every row given its default. */
    public void addColumn(final DbColumn column) {
        addColumn(column, column.defaultValue() == null ? IqlValue.NULL : column.defaultValue());
    }

    /**
     * Adds a column to a table that may hold rows already, and makes it the table's key when {@code primary}: every
     * row is given the column's default, as long as the rows still keep the table's rules with it. What they would
     * break, the table left as it was, or null when the column was added.
     */
    @Nullable
    public Refusal addColumn(final DbColumn column, final boolean primary) {
        final IqlValue fallback = column.defaultValue() == null ? IqlValue.NULL
                : DbTypes.coerce(column.defaultValue(), column.type());
        if (fallback == null) {
            return new Refusal(Refusal.Why.TYPE, column.name());
        }
        if (!rows.isEmpty() && fallback.isNull() && (column.notNull() || primary)) {
            return new Refusal(Refusal.Why.NULL, column.name());
        }
        // Every row is given the same value, so two rows are enough to share one that must be each row's own.
        if (rows.size() > 1 && (column.unique() && !fallback.isNull() || primary)) {
            return new Refusal(primary ? Refusal.Why.PRIMARY_KEY : Refusal.Why.UNIQUE, column.name());
        }
        addColumn(column, fallback);
        if (primary) {
            primaryKey = List.of(column.name());
        }
        return null;
    }

    /** The column at {@code at} by other rules, its name and its type the same, so every row keeps what it holds. */
    public void column(final int at, final DbColumn now) {
        columns.set(at, now);
    }

    /** Drops the column at {@code at}, from every row. */
    public void dropColumn(final int at) {
        keysStale = true;
        columns.remove(at);
        for (final List<IqlValue> row : rows) {
            row.remove(at);
        }
        for (final List<IqlValue> own : extras.values()) {
            if (at < own.size()) {
                own.remove(at);
            }
        }
        // What was written for a kind and now holds nothing is as never written.
        extras.values().removeIf(List::isEmpty);
    }

    /** Empties a player's table of its rows; an item table keeps its items, which only the item verbs move. */
    public void truncate() {
        rows.clear();
    }

    /** What its rows weigh, in bytes: each row's header and values. */
    public long rowBytes() {
        long total = 0L;
        for (final List<IqlValue> row : rows) {
            total += ROW_HEADER_BYTES + DbTypes.bytesOf(row);
        }
        for (final List<IqlValue> own : extras.values()) {
            total += ROW_HEADER_BYTES + DbTypes.bytesOf(own);
        }
        return total;
    }

    /** What the files its rows keep weigh, in bytes: a FILEPOINTER's whole file. */
    public long fileBytes() {
        long total = 0L;
        for (final List<IqlValue> row : rows) {
            for (final IqlValue value : row) {
                if (value instanceof IqlValue.File file) {
                    total += file.bytes();
                }
            }
        }
        return total;
    }

    /** How many rows it keeps in the engine's index: a player's rows, or a row each kind of item. */
    public int rowCount() {
        return items ? held.size() : rows.size();
    }

    /**
     * The item an item table's kind is of, as its rows show it ({@code minecraft:diamond}): a kind is kept as its
     * key's id ({@code item|minecraft:diamond}), and after it the whole item when it carries more than its id.
     */
    public static String shownId(final String kind) {
        final int first = kind.indexOf('|');
        final int second = kind.indexOf('|', first + 1);
        return kind.substring(first + 1, second < 0 ? kind.length() : second);
    }

    /* The column put last, and {@code given} its value in every row there is. */
    private void addColumn(final DbColumn column, final IqlValue given) {
        keysStale = true;
        columns.add(column);
        for (final List<IqlValue> row : rows) {
            row.add(given);
        }
        // A kind no statement wrote for has no values of its own, and goes on reading each column's default.
        for (final List<IqlValue> own : extras.values()) {
            if (own.size() == columns.size() - 1) {
                own.add(given);
            }
        }
    }

    /* What a column holds until a value is written in it: its default as its type reads it, or nothing. */
    private static IqlValue defaultOf(final DbColumn column) {
        final IqlValue typed = column.defaultValue() == null ? null
                : DbTypes.coerce(column.defaultValue(), column.type());
        return typed == null ? IqlValue.NULL : typed;
    }

    private List<String> columnNames() {
        final List<String> names = new ArrayList<>(columns.size());
        for (final DbColumn column : columns) {
            names.add(column.name());
        }
        return names;
    }

    private int[] keyIndexes(final List<String> names) {
        final int[] at = new int[names.size()];
        for (int i = 0; i < names.size(); i++) {
            at[i] = columnIndex(names.get(i));
        }
        return at;
    }

    /* The keys built again from every row, when they went stale. */
    private void freshKeys() {
        if (!keysStale) {
            return;
        }
        keys.clear();
        keyColumns.clear();
        if (!primaryKey.isEmpty()) {
            keyColumns.add(keyIndexes(primaryKey));
        }
        for (int c = 0; c < columns.size(); c++) {
            if (columns.get(c).unique()) {
                keyColumns.add(new int[] {c});
            }
        }
        for (int k = 0; k < keyColumns.size(); k++) {
            keys.add(new HashMap<>());
        }
        keysStale = false;
        for (final List<IqlValue> row : rows) {
            count(row, 1);
        }
    }

    /* Counts {@code row}'s keys up ({@code by} 1) or down (-1), when the keys are kept. */
    private void count(final List<IqlValue> row, final int by) {
        if (keysStale) {
            return;
        }
        for (int k = 0; k < keys.size(); k++) {
            final String key = keyOf(keyColumns.get(k), row);
            keys.get(k).merge(key, by, (was, change) -> was + change <= 0 ? null : was + change);
        }
    }

    private static String keyOf(final int[] at, final List<IqlValue> row) {
        final StringBuilder key = new StringBuilder();
        for (final int c : at) {
            final IqlValue value = c >= 0 && c < row.size() ? row.get(c) : IqlValue.NULL;
            key.append(value.isNull() ? "\u0000" : value.shown().toLowerCase(Locale.ROOT)).append('\u0001');
        }
        return key.toString();
    }

    /**
     * What a row refused says: why, and of what.
     *
     * @param why  why it is refused
     * @param what the column, or how many values it wanted
     */
    public record Refusal(Why why, String what) {

        /** Why a row is refused. */
        public enum Why {
            /** It gave a different number of values than columns. */
            COUNT,
            /** It named a column the table has not. */
            NO_COLUMN,
            /** A value is not of its column's type. */
            TYPE,
            /** It gave none where none is refused. */
            NULL,
            /** Its primary key is another row's. */
            PRIMARY_KEY,
            /** A unique column's value is another row's. */
            UNIQUE
        }
    }

    /*
     * The rows, keeping the keys counted as they change: a row added or put in another's place counts at once, and
     * a change in bulk leaves the keys to be counted again when next asked.
     */
    private final class KeyedRows extends ArrayList<List<IqlValue>> {

        private static final long serialVersionUID = 1L;

        @Override
        public boolean add(final List<IqlValue> row) {
            count(row, 1);
            return super.add(row);
        }

        @Override
        public void add(final int at, final List<IqlValue> row) {
            count(row, 1);
            super.add(at, row);
        }

        @Override
        public List<IqlValue> set(final int at, final List<IqlValue> row) {
            final List<IqlValue> was = super.set(at, row);
            count(was, -1);
            count(row, 1);
            return was;
        }

        @Override
        public List<IqlValue> remove(final int at) {
            final List<IqlValue> was = super.remove(at);
            count(was, -1);
            return was;
        }

        @Override
        public boolean remove(final Object row) {
            keysStale = true;
            return super.remove(row);
        }

        @Override
        public void clear() {
            super.clear();
            for (final Map<String, Integer> held : keys) {
                held.clear();
            }
        }

        @Override
        public boolean addAll(final Collection<? extends List<IqlValue>> more) {
            keysStale = true;
            return super.addAll(more);
        }

        @Override
        public boolean addAll(final int at, final Collection<? extends List<IqlValue>> more) {
            keysStale = true;
            return super.addAll(at, more);
        }

        @Override
        public boolean removeAll(final Collection<?> gone) {
            keysStale = true;
            return super.removeAll(gone);
        }

        @Override
        public boolean retainAll(final Collection<?> kept) {
            keysStale = true;
            return super.retainAll(kept);
        }

        @Override
        public boolean removeIf(final Predicate<? super List<IqlValue>> gone) {
            keysStale = true;
            return super.removeIf(gone);
        }

        @Override
        public void replaceAll(final UnaryOperator<List<IqlValue>> change) {
            keysStale = true;
            super.replaceAll(change);
        }

        @Override
        protected void removeRange(final int from, final int to) {
            keysStale = true;
            super.removeRange(from, to);
        }
    }
}
