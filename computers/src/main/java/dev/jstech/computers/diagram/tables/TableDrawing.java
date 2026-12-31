/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.tables;

import dev.jstech.computers.diagram.DataModel;
import dev.jstech.computers.diagram.DataModel.Column;
import dev.jstech.computers.diagram.DataModel.Table;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

/**
 * A drawing of a database: its tables with their columns, the ones that hold items, its views, the links that are rules
 * and the ones only drawn, compared with what a server has and written as what the server has to run to have it all
 * (computers/docs/design/programs.md). Pure.
 */
public final class TableDrawing {

    public static final String TABLE = "table";
    public static final String VIEW = "view";
    public static final String NOTE = "note";
    /** A part of the drawing with a name, drawn under its tables. */
    public static final String AREA = "area";
    public static final String NAME = "name";
    public static final String COLUMNS = "columns";
    /** Whether a table holds items rather than rows of anything. */
    public static final String ITEMS = "items";
    /** What a view reads. */
    public static final String BODY = "body";
    /** A line that is only drawn: no rule of the database's. */
    public static final String DRAWN = "drawn";
    /** The colour a table's head has, by its number. */
    public static final String HUE = "hue";
    /** The columns every table of items has by itself, which nobody writes. */
    private static final List<String> OF_ITEMS = List.of("item", "qty");
    /** The choice that keeps the database's name. */
    public static final String DATABASE = "database";

    private TableDrawing() {
    }

    /** How a table stands against the server's. */
    public enum State {
        /** The server has it so. */
        SAME,
        /** The server has none of that name. */
        NEW,
        /** It has more columns than the server's, or a column that references another and there does not. */
        CHANGED,
        /** A column of it is another than the server's, which nothing sent changes. */
        DIFFERS
    }

    // a table's columns

    public static List<Column> columns(final Shape table) {
        return table.list(COLUMNS).stream().map(DataModel::column).filter(one -> one != null).toList();
    }

    public static void columns(final Shape table, final List<Column> all) {
        table.list(COLUMNS, all.stream().map(Column::written).toList());
    }

    public static boolean holdsItems(final Shape table) {
        return !table.says(ITEMS).isEmpty();
    }

    /** Changes one column of a table, by its place. */
    public static void change(final Shape table, final int place, final Column now) {
        final List<Column> all = new ArrayList<>(columns(table));
        if (place >= 0 && place < all.size()) {
            all.set(place, now);
            columns(table, all);
        }
    }

    @Nullable
    public static Shape named(final Drawing drawing, final String name) {
        return drawing.of(TABLE).stream().filter(one -> one.says(NAME).equalsIgnoreCase(name)).findFirst()
                .orElse(null);
    }

    /** Calls a table otherwise, wherever another references it too. */
    public static void rename(final Drawing drawing, final Shape table, final String now) {
        final String was = table.says(NAME);
        table.say(NAME, now);
        for (final Shape other : drawing.of(TABLE)) {
            columns(other, columns(other).stream().map(one -> one.to().equalsIgnoreCase(was)
                    ? one.from(now + "(" + one.toColumn() + ")") : one).toList());
        }
    }

    // the server's

    /** Takes in what a server has, the tables drawn already kept where they stand. */
    public static void take(final Drawing drawing, final DataModel there, final List<String> ofItems) {
        for (final Table one : there.tables()) {
            Shape shape = named(drawing, one.name());
            if (shape == null) {
                shape = drawing.add(TABLE, 0, 0).say(NAME, one.name())
                        .say(HUE, Integer.toString(drawing.of(TABLE).size() - 1));
            }
            shape.say(ITEMS, ofItems.contains(one.name()) ? "1" : "");
            columns(shape, one.columns());
        }
    }

    public static State state(final Shape table, @Nullable final DataModel there) {
        final Table known = there == null ? null : there.table(table.says(NAME));
        if (known == null) {
            return State.NEW;
        }
        State out = State.SAME;
        for (final Column column : columns(table)) {
            final Column server = known.column(column.name());
            if (server == null || column.referencesMoreThan(server)) {
                out = out == State.DIFFERS ? out : State.CHANGED;
            } else if (server.type() != column.type() || server.key() != column.key()
                    || !server.references().equalsIgnoreCase(column.references())) {
                out = State.DIFFERS;
            }
        }
        return out;
    }

    /** Whether the server's table has that column. */
    public static boolean known(final Shape table, final Column column, @Nullable final DataModel there) {
        final Table known = there == null ? null : there.table(table.says(NAME));
        return known != null && known.column(column.name()) != null;
    }

    /** The columns of a table the server's lacks. */
    public static List<Column> added(final Shape table, @Nullable final DataModel there) {
        return columns(table).stream().filter(one -> !known(table, one, there)).toList();
    }

    /** The columns the server's table has too, which here take their values from another's and there do not. */
    public static List<Column> ruled(final Shape table, @Nullable final DataModel there) {
        final Table known = there == null ? null : there.table(table.says(NAME));
        return known == null ? List.of() : columns(table).stream().filter(one ->
                one.referencesMoreThan(known.column(one.name()))).toList();
    }

    /** Every statement a server runs to have all that is drawn; what it has is neither changed nor dropped. */
    public static List<String> statements(final Drawing drawing, final String database,
                                          @Nullable final DataModel there) {
        final DataModel plain = new DataModel(database);
        final List<Shape> items = new ArrayList<>();
        for (final Shape table : drawing.of(TABLE)) {
            if (holdsItems(table)) {
                items.add(table);
            } else {
                final Table made = plain.add(new Table(table.says(NAME), 0, 0, 0));
                made.columns().addAll(columns(table));
            }
        }
        final List<String> out = new ArrayList<>(plain.statements(there));
        for (final Shape table : items) {
            final String full = database + "." + table.says(NAME);
            final List<Column> own = columns(table).stream().filter(one -> !OF_ITEMS.contains(one.name())).toList();
            if (state(table, there) == State.NEW) {
                out.add("CREATE TABLE " + full + " AS ITEMS" + (own.isEmpty() ? "" : " (" + own.stream()
                        .map(Column::written).collect(Collectors.joining(", ")) + ")") + ";");
            } else {
                added(table, there).stream().filter(own::contains).forEach(one ->
                        out.add("ALTER TABLE " + full + " ADD " + one.written() + ";"));
                ruled(table, there).stream().filter(own::contains).forEach(one -> out.add(one.reference(full)));
            }
        }
        for (final Shape view : drawing.of(VIEW)) {
            if (!view.says(BODY).isBlank()) {
                out.add("CREATE VIEW " + view.says(NAME) + " AS " + view.says(BODY).strip().replaceAll(";\\s*$", "")
                        + ";");
            }
        }
        return out;
    }

    /** Those statements as a script reads them, the database chosen first. */
    public static List<String> script(final Drawing drawing, final String database,
                                      @Nullable final DataModel there) {
        final List<String> out = new ArrayList<>();
        final List<String> statements = statements(drawing, database, there);
        if (!statements.isEmpty() && !statements.getFirst().startsWith("CREATE DATABASE")) {
            out.add("USE " + database + ";");
        }
        for (final String one : statements) {
            out.addAll(one.replace(database + ".", "").lines().toList());
            if (one.startsWith("CREATE DATABASE")) {
                out.add("USE " + database + ";");
            }
        }
        return out;
    }

    /** Lays the tables out: the ones nothing is taken from first, each after those it references. */
    public static void arrange(final Drawing drawing) {
        final List<Shape> all = drawing.of(TABLE);
        final int[] rows = new int[all.size() + 1];
        for (final Shape table : all) {
            final int column = deep(drawing, table, 0);
            table.move(12 + column * 132, 40 + rows[column]);
            rows[column] += table.h() + 26;
        }
    }

    private static int deep(final Drawing drawing, final Shape table, final int from) {
        int out = 0;
        for (final Column column : columns(table)) {
            final Shape to = column.to().isEmpty() ? null : named(drawing, column.to());
            if (to != null && to != table && from < drawing.of(TABLE).size() - 1) {
                out = Math.max(out, 1 + deep(drawing, to, from + 1));
            }
        }
        return Math.min(out, drawing.of(TABLE).size());
    }
}
