/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram;

import dev.jstech.computers.program.iql.query.IqlType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * A database drawn as its tables and what each references (computers/docs/design/databases.md): what the diagram
 * programs draw and keep in a file, made from a server's tables, and made on a server in turn.
 *
 * <p>Pure: no part of the game.
 */
public final class DataModel {

    private String database;
    private final List<Table> tables = new ArrayList<>();
    private static final String HEAD = "model ";
    private static final int COLUMNS_ACROSS = 3;
    private static final int APART_X = 140;
    private static final int APART_Y = 110;
    private static final int EDGE = 12;

    /**
     * A column.
     *
     * @param fallback   what a row given nothing for it holds, as IQL writes it, or empty
     * @param references the column it takes its values from, as {@code table(column)}, or empty
     */
    public record Column(String name, IqlType type, boolean key, boolean notNull, boolean unique, String fallback,
                         String references) {

        /** A plain column of a type. */
        public Column(final String name, final IqlType type) {
            this(name, type, false, false, false, "", "");
        }

        /** The table it references, or empty. */
        public String to() {
            final int open = this.references.indexOf('(');
            return open < 0 ? "" : this.references.substring(0, open);
        }

        /** The column of that table, or empty. */
        public String toColumn() {
            final int open = this.references.indexOf('(');
            return open < 0 ? "" : this.references.substring(open + 1, this.references.length() - 1);
        }

        public Column named(final String now) {
            return new Column(now, this.type, this.key, this.notNull, this.unique, this.fallback, this.references);
        }

        public Column typed(final IqlType now) {
            return new Column(this.name, now, this.key, this.notNull, this.unique, this.fallback, this.references);
        }

        public Column keyed(final boolean now) {
            return new Column(this.name, this.type, now, now || this.notNull, this.unique, this.fallback,
                    this.references);
        }

        public Column needed(final boolean now) {
            return new Column(this.name, this.type, this.key, now || this.key, this.unique, this.fallback,
                    this.references);
        }

        public Column alone(final boolean now) {
            return new Column(this.name, this.type, this.key, this.notNull, now, this.fallback, this.references);
        }

        public Column or(final String now) {
            return new Column(this.name, this.type, this.key, this.notNull, this.unique, now, this.references);
        }

        public Column from(final String now) {
            return new Column(this.name, this.type, this.key, this.notNull, this.unique, this.fallback, now);
        }

        /** Whether this column takes its values from another's and {@code server}, the same one there, does not. */
        public boolean referencesMoreThan(@Nullable final Column server) {
            return server != null && server.references.isEmpty() && !this.references.isEmpty();
        }

        /** The statement that has this column of {@code table}, which is there, take its values from the other's. */
        public String reference(final String table) {
            return "ALTER TABLE " + table + " ADD FOREIGN KEY (" + this.name + ") REFERENCES " + this.references + ";";
        }

        /** As a CREATE TABLE writes it. */
        public String written() {
            return this.name + " " + this.type.serializedName().toUpperCase(Locale.ROOT)
                    + (this.key ? " PRIMARY KEY" : (this.unique ? " UNIQUE" : "") + (this.notNull ? " NOT NULL" : ""))
                    + (this.fallback.isEmpty() ? "" : " DEFAULT " + this.fallback)
                    + (this.references.isEmpty() ? "" : " REFERENCES " + this.references);
        }
    }

    /** A table, where it stands on the drawing, the colour of its head, and the rows it begins with. */
    public static final class Table {

        private String name;
        private int x;
        private int y;
        private int hue;
        private final List<Column> columns = new ArrayList<>();
        private final List<String> rows = new ArrayList<>();

        public Table(final String name, final int x, final int y, final int hue) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.hue = hue;
        }

        public String name() {
            return this.name;
        }

        public int x() {
            return this.x;
        }

        public int y() {
            return this.y;
        }

        public int hue() {
            return this.hue;
        }

        public void hue(final int now) {
            this.hue = now;
        }

        public void move(final int toX, final int toY) {
            this.x = Math.max(0, toX);
            this.y = Math.max(0, toY);
        }

        /** Its columns, to be changed in place. */
        public List<Column> columns() {
            return this.columns;
        }

        /** The rows it begins with, each the values between an INSERT's parentheses, to be changed in place. */
        public List<String> rows() {
            return this.rows;
        }

        @Nullable
        public Column column(final String named) {
            return this.columns.stream().filter(one -> one.name().equalsIgnoreCase(named)).findFirst().orElse(null);
        }

        public Table with(final Column... all) {
            this.columns.addAll(Arrays.asList(all));
            return this;
        }
    }

    public DataModel(final String database) {
        this.database = database;
    }

    public String database() {
        return this.database;
    }

    public void database(final String now) {
        this.database = now;
    }

    public List<Table> tables() {
        return this.tables;
    }

    @Nullable
    public Table table(final String named) {
        return this.tables.stream().filter(one -> one.name().equalsIgnoreCase(named)).findFirst().orElse(null);
    }

    /** Adds a table; one with no place of its own goes to the first free one. */
    public Table add(final Table table) {
        this.tables.add(table);
        return table;
    }

    /** Where the next table goes, beside and under the ones there are. */
    public int[] free() {
        for (int i = 0; ; i++) {
            final int x = EDGE + i % COLUMNS_ACROSS * APART_X;
            final int y = EDGE + i / COLUMNS_ACROSS * APART_Y;
            if (this.tables.stream().noneMatch(one -> Math.abs(one.x() - x) < APART_X - 20
                    && Math.abs(one.y() - y) < APART_Y - 20)) {
                return new int[] {x, y};
            }
        }
    }

    /** A name for a new table that no other has. */
    public String freeName() {
        for (int i = this.tables.size() + 1; ; i++) {
            if (this.table("table" + i) == null) {
                return "table" + i;
            }
        }
    }

    /** Gives a table another name; what references it follows. */
    public void rename(final Table table, final String now) {
        final String was = table.name;
        table.name = now;
        for (final Table one : this.tables) {
            one.columns.replaceAll(column -> column.to().equalsIgnoreCase(was)
                    ? column.from(now + "(" + column.toColumn() + ")") : column);
        }
    }

    /** Gives a column another name; what references it follows. */
    public void rename(final Table table, final int index, final String now) {
        final String was = table.name + "(" + table.columns.get(index).name() + ")";
        table.columns.set(index, table.columns.get(index).named(now));
        for (final Table one : this.tables) {
            one.columns.replaceAll(column -> column.references().equalsIgnoreCase(was)
                    ? column.from(table.name + "(" + now + ")") : column);
        }
    }

    /** Takes a table out, and every reference to it. */
    public void remove(final Table table) {
        this.tables.remove(table);
        for (final Table one : this.tables) {
            one.columns.replaceAll(column -> column.to().equalsIgnoreCase(table.name) ? column.from("") : column);
        }
    }

    // its file

    /** The words of its file, which {@link #read} takes back. */
    public String write() {
        final StringBuilder out = new StringBuilder(HEAD).append(this.database).append('\n');
        for (final Table table : this.tables) {
            out.append("\ntable ").append(table.name).append(' ').append(table.x).append(' ').append(table.y)
                    .append(' ').append(table.hue).append('\n');
            table.columns.forEach(column -> out.append("  ").append(column.written()).append('\n'));
            table.rows.forEach(row -> out.append("  row ").append(row).append('\n'));
        }
        return out.toString();
    }

    /** The model a file has, or null for a file with none. A line nobody understands is left out. */
    @Nullable
    public static DataModel read(final String text) {
        final List<String> lines = text.lines().toList();
        if (lines.isEmpty() || !lines.getFirst().startsWith(HEAD)) {
            return null;
        }
        final DataModel out = new DataModel(lines.getFirst().substring(HEAD.length()).strip());
        Table table = null;
        for (final String line : lines.subList(1, lines.size())) {
            final String bare = line.strip();
            final String[] words = bare.split("\\s+");
            if (line.startsWith("table ") && words.length >= 5) {
                table = out.add(new Table(words[1], number(words[2]), number(words[3]), number(words[4])));
            } else if (table != null && bare.startsWith("row ")) {
                table.rows.add(bare.substring("row ".length()));
            } else if (table != null && words.length >= 2) {
                final Column column = column(bare);
                if (column != null) {
                    table.columns.add(column);
                }
            }
        }
        return out;
    }

    /** A column as {@link Column#written} writes it, or null for words that are none. */
    @Nullable
    public static Column column(final String written) {
        final String[] words = written.strip().split("\\s+", 3);
        final IqlType type = words.length < 2 ? null : IqlType.named(words[1]).orElse(null);
        if (type == null) {
            return null;
        }
        String rest = words.length < 3 ? "" : words[2];
        final int refers = rest.toUpperCase(Locale.ROOT).lastIndexOf("REFERENCES ");
        final String references = refers < 0 ? "" : rest.substring(refers + "REFERENCES ".length()).strip();
        rest = refers < 0 ? rest : rest.substring(0, refers).strip();
        final int falls = rest.toUpperCase(Locale.ROOT).indexOf("DEFAULT ");
        final String fallback = falls < 0 ? "" : rest.substring(falls + "DEFAULT ".length()).strip();
        final String rules = (falls < 0 ? rest : rest.substring(0, falls)).toUpperCase(Locale.ROOT);
        final boolean key = rules.contains("PRIMARY KEY");
        return new Column(words[0], type, key, key || rules.contains("NOT NULL"), rules.contains("UNIQUE"), fallback,
                references);
    }

    private static int number(final String word) {
        try {
            return Integer.parseInt(word);
        } catch (final NumberFormatException none) {
            return 0;
        }
    }

    // a server's

    /**
     * What has to run for a server to have everything drawn here: the tables it lacks, each after those it
     * references, and the columns lacking in the ones it has. Nothing it has is changed or dropped.
     *
     * @param there what the server has of the database, or null for a server without it
     */
    public List<String> statements(@Nullable final DataModel there) {
        final List<String> out = new ArrayList<>();
        if (there == null) {
            out.add("CREATE DATABASE " + this.database + ";");
        }
        for (final Table table : this.inOrder()) {
            final String full = this.database + "." + table.name;
            final Table known = there == null ? null : there.table(table.name);
            if (known == null) {
                if (!table.columns.isEmpty()) {
                    out.add(this.create(table, full));
                    table.rows.forEach(row -> out.add("INSERT INTO " + full + " VALUES (" + row + ");"));
                }
                continue;
            }
            table.columns.stream().filter(column -> known.column(column.name()) == null)
                    .forEach(column -> out.add("ALTER TABLE " + full + " ADD " + column.written() + ";"));
            table.columns.stream().filter(column -> column.referencesMoreThan(known.column(column.name())))
                    .forEach(column -> out.add(column.reference(full)));
        }
        return out;
    }

    private String create(final Table table, final String full) {
        final List<String> keys = table.columns.stream().filter(Column::key).map(Column::name).toList();
        // A key of more than one column is the table's to say, not each column's.
        final List<String> lines = new ArrayList<>(table.columns.stream().map(column -> "  " + (keys.size() > 1
                && column.key() ? column.keyed(false).needed(true) : column).written()).toList());
        if (keys.size() > 1) {
            lines.add("  PRIMARY KEY (" + String.join(", ", keys) + ")");
        }
        return "CREATE TABLE " + full + " (\n" + String.join(",\n", lines) + "\n);";
    }

    /* The tables, each after the ones it references; two that reference each other as they were drawn. */
    private List<Table> inOrder() {
        final List<Table> out = new ArrayList<>();
        this.tables.forEach(table -> this.place(table, out, new ArrayList<>()));
        return out;
    }

    private void place(final Table table, final List<Table> out, final Collection<Table> above) {
        if (out.contains(table) || above.contains(table)) {
            return;
        }
        above.add(table);
        for (final Column column : table.columns) {
            final Table to = column.to().isEmpty() ? null : this.table(column.to());
            if (to != null) {
                this.place(to, out, above);
            }
        }
        out.add(table);
    }

    /** Takes in what a server has: tables it lacks here are added, the ones drawn take the server's columns. */
    public void take(final DataModel there) {
        for (final Table one : there.tables) {
            final Table known = this.table(one.name);
            if (known != null) {
                known.columns.clear();
                known.columns.addAll(one.columns);
            } else {
                final int[] at = this.free();
                final Table made = this.add(new Table(one.name, at[0], at[1], this.tables.size() % 3));
                made.columns.addAll(one.columns);
            }
        }
    }
}
