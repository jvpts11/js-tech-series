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
import dev.jstech.computers.program.iql.query.RowStatement;
import dev.jstech.core.text.LongText;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/** A database written into a tag and read back: its placement, its tables with their rows, and its indexes. */
final class DatabaseNbt {

    private static final String ID = "Id";
    private static final String NAME = "Name";
    private static final String SERVERS = "Servers";
    private static final String FILES = "Files";
    private static final String LOG = "Log";
    private static final String NETWORK = "Network";
    private static final String TABLES = "Tables";
    private static final String INDEXES = "Indexes";
    private static final String TRIGGERS = "Triggers";
    private static final String EVENT = "Event";
    private static final String BODY = "Body";
    private static final String ITEMS = "Items";
    private static final String COLUMNS = "Columns";
    /* A vector index's embedding model, and when it was built. */
    private static final String MODEL = "Model";
    private static final String BUILT = "Built";
    private static final String KEY = "Key";
    private static final String ROWS = "Rows";
    private static final String HELD = "Held";
    private static final String TYPE = "Type";
    private static final String VALUE = "V";
    private static final String NOT_NULL = "NotNull";
    private static final String UNIQUE = "Unique";
    private static final String DEFAULT = "Default";
    private static final String REFERENCES = "References";
    private static final String REFERENCES_COLUMN = "ReferencesColumn";
    private static final String TABLE = "Table";
    private static final String QTY = "Qty";
    private static final String EXTRA = "Extra";
    private static final String SEAL = "Seal";
    /* A value's type id when it is none. */
    private static final int NULL_TYPE = 0;

    private DatabaseNbt() {
    }

    static CompoundTag save(final Database database) {
        final CompoundTag tag = new CompoundTag();
        tag.putUUID(ID, database.id());
        tag.putString(NAME, database.name());
        final ListTag servers = new ListTag();
        for (final UUID server : database.servers()) {
            servers.add(StringTag.valueOf(server.toString()));
        }
        tag.put(SERVERS, servers);
        final ListTag files = new ListTag();
        for (final UUID server : database.fileServers()) {
            files.add(StringTag.valueOf(server.toString()));
        }
        tag.put(FILES, files);
        if (database.logServer() != null) {
            tag.putUUID(LOG, database.logServer());
        }
        if (database.network() != null) {
            tag.putUUID(NETWORK, database.network());
        }
        final ListTag tables = new ListTag();
        for (final DbTable table : database.tables().values()) {
            tables.add(saveTable(table));
        }
        tag.put(TABLES, tables);
        final ListTag indexes = new ListTag();
        for (final Map.Entry<String, Database.Index> index : database.indexes().entrySet()) {
            final CompoundTag one = new CompoundTag();
            one.putString(NAME, index.getKey());
            one.putString(TABLE, index.getValue().table());
            one.put(COLUMNS, strings(index.getValue().columns()));
            if (index.getValue().vector()) {
                one.putString(MODEL, index.getValue().model());
                one.putLong(BUILT, index.getValue().builtAt());
            }
            indexes.add(one);
        }
        tag.put(INDEXES, indexes);
        final ListTag triggers = new ListTag();
        for (final Database.Trigger trigger : database.triggers().values()) {
            final CompoundTag one = new CompoundTag();
            one.putString(NAME, trigger.name());
            one.putString(TABLE, trigger.table());
            one.putString(EVENT, trigger.event().serializedName());
            LongText.put(one, BODY, trigger.body());
            triggers.add(one);
        }
        tag.put(TRIGGERS, triggers);
        return tag;
    }

    /** {@code tag}, a database's, saying it is the database {@code id}. */
    static CompoundTag named(final CompoundTag tag, final UUID id) {
        final CompoundTag out = tag.copy();
        out.putUUID(ID, id);
        return out;
    }

    static Database load(final CompoundTag tag) {
        final Database database = new Database(tag.getUUID(ID), tag.getString(NAME));
        for (final Tag server : tag.getList(SERVERS, Tag.TAG_STRING)) {
            database.servers().add(UUID.fromString(server.getAsString()));
        }
        for (final Tag server : tag.getList(FILES, Tag.TAG_STRING)) {
            database.fileServers().add(UUID.fromString(server.getAsString()));
        }
        database.setLogServer(tag.hasUUID(LOG) ? tag.getUUID(LOG) : null);
        database.attach(tag.hasUUID(NETWORK) ? tag.getUUID(NETWORK) : null);
        for (final Tag table : tag.getList(TABLES, Tag.TAG_COMPOUND)) {
            database.putTable(loadTable((CompoundTag) table));
        }
        for (final Tag entry : tag.getList(INDEXES, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            database.indexes().put(one.getString(NAME), new Database.Index(one.getString(TABLE),
                    readStrings(one.getList(COLUMNS, Tag.TAG_STRING)), one.getString(MODEL), one.getLong(BUILT)));
        }
        for (final Tag entry : tag.getList(TRIGGERS, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            final String name = one.getString(NAME);
            database.triggers().put(name.toLowerCase(Locale.ROOT), new Database.Trigger(name, one.getString(TABLE),
                    RowStatement.TriggerEvent.valueOfWord(one.getString(EVENT)), LongText.get(one, BODY)));
        }
        return database;
    }

    private static CompoundTag saveTable(final DbTable table) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(NAME, table.name());
        tag.putBoolean(ITEMS, table.items());
        if (table.seal() != TableSeal.NONE) {
            tag.putString(SEAL, table.seal().serializedName());
        }
        final ListTag columns = new ListTag();
        for (final DbColumn column : table.columns()) {
            final CompoundTag one = new CompoundTag();
            one.putString(NAME, column.name());
            one.putInt(TYPE, column.type().id());
            one.putBoolean(NOT_NULL, column.notNull());
            one.putBoolean(UNIQUE, column.unique());
            if (column.defaultValue() != null) {
                one.put(DEFAULT, value(column.defaultValue()));
            }
            if (column.references() != null) {
                one.putString(REFERENCES, column.references().table());
                one.putString(REFERENCES_COLUMN, column.references().column());
            }
            columns.add(one);
        }
        tag.put(COLUMNS, columns);
        tag.put(KEY, strings(table.primaryKey()));
        final ListTag rows = new ListTag();
        for (final List<IqlValue> row : table.rows()) {
            rows.add(values(row));
        }
        tag.put(ROWS, rows);
        final ListTag held = new ListTag();
        for (final Map.Entry<String, Long> kind : table.held().entrySet()) {
            final CompoundTag one = new CompoundTag();
            one.putString(NAME, kind.getKey());
            one.putLong(QTY, kind.getValue());
            one.put(EXTRA, values(table.extras().getOrDefault(kind.getKey(), List.of())));
            held.add(one);
        }
        tag.put(HELD, held);
        return tag;
    }

    private static DbTable loadTable(final CompoundTag tag) {
        final List<DbColumn> columns = new ArrayList<>();
        for (final Tag entry : tag.getList(COLUMNS, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            columns.add(new DbColumn(one.getString(NAME), IqlType.byId(one.getInt(TYPE), IqlType.TEXT),
                    one.getBoolean(NOT_NULL), one.getBoolean(UNIQUE),
                    one.contains(DEFAULT) ? value(one.getCompound(DEFAULT)) : null,
                    one.contains(REFERENCES) ? new DbColumn.Reference(one.getString(REFERENCES),
                            one.getString(REFERENCES_COLUMN)) : null));
        }
        final DbTable table = new DbTable(tag.getString(NAME), tag.getBoolean(ITEMS), columns,
                readStrings(tag.getList(KEY, Tag.TAG_STRING)));
        table.seal(TableSeal.byName(tag.getString(SEAL)));
        for (final Tag row : tag.getList(ROWS, Tag.TAG_LIST)) {
            table.rows().add(readValues((ListTag) row));
        }
        for (final Tag entry : tag.getList(HELD, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            table.held().put(one.getString(NAME), one.getLong(QTY));
            table.extras().put(one.getString(NAME), readValues(one.getList(EXTRA, Tag.TAG_COMPOUND)));
        }
        return table;
    }

    private static ListTag values(final List<IqlValue> row) {
        final ListTag list = new ListTag();
        for (final IqlValue value : row) {
            list.add(value(value));
        }
        return list;
    }

    private static List<IqlValue> readValues(final ListTag list) {
        final List<IqlValue> row = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            row.add(value(list.getCompound(i)));
        }
        return row;
    }

    private static CompoundTag value(final IqlValue value) {
        final CompoundTag tag = new CompoundTag();
        tag.putInt(TYPE, value.type() == null ? NULL_TYPE : value.type().id());
        switch (value) {
            case IqlValue.Null nothing -> {
                // None carries nothing but its type.
            }
            case IqlValue.Int whole -> tag.putLong(VALUE, whole.value());
            case IqlValue.Real real -> tag.putDouble(VALUE, real.value());
            case IqlValue.Text text -> LongText.put(tag, VALUE, text.value());
            case IqlValue.Bool truth -> tag.putBoolean(VALUE, truth.value());
            case IqlValue.Time time -> tag.putLong(VALUE, time.ticks());
            case IqlValue.Item item -> tag.putString(VALUE, item.id());
            case IqlValue.File file -> {
                LongText.put(tag, VALUE, file.path());
                tag.putLong(QTY, file.bytes());
            }
            case IqlValue.Vector vector -> {
                final int[] bits = new int[vector.size()];
                for (int i = 0; i < bits.length; i++) {
                    bits[i] = Float.floatToIntBits(vector.at(i));
                }
                tag.putIntArray(VALUE, bits);
            }
        }
        return tag;
    }

    private static IqlValue value(final CompoundTag tag) {
        final int type = tag.getInt(TYPE);
        if (type == NULL_TYPE) {
            return IqlValue.NULL;
        }
        return switch (IqlType.byId(type, IqlType.TEXT)) {
            case INT -> IqlValue.of(tag.getLong(VALUE));
            case REAL -> IqlValue.of(tag.getDouble(VALUE));
            case TEXT -> IqlValue.text(LongText.get(tag, VALUE));
            case BOOL -> IqlValue.of(tag.getBoolean(VALUE));
            case TIME -> new IqlValue.Time(tag.getLong(VALUE));
            case ITEM -> new IqlValue.Item(tag.getString(VALUE));
            case FILEPOINTER -> new IqlValue.File(LongText.get(tag, VALUE), tag.getLong(QTY));
            case VECTOR -> {
                final int[] bits = tag.getIntArray(VALUE);
                final float[] values = new float[bits.length];
                for (int i = 0; i < bits.length; i++) {
                    values[i] = Float.intBitsToFloat(bits[i]);
                }
                yield new IqlValue.Vector(values);
            }
        };
    }

    private static ListTag strings(final List<String> values) {
        final ListTag list = new ListTag();
        for (final String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    private static List<String> readStrings(final ListTag list) {
        final List<String> out = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            out.add(list.getString(i));
        }
        return out;
    }
}
