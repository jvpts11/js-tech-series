/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.tables;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.diagram.DataModel;
import dev.jstech.computers.diagram.DataModel.Column;
import dev.jstech.computers.diagram.DataModel.Table;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.tables.TableDrawing.State;
import dev.jstech.computers.program.iql.query.IqlType;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TableDrawingTest {

    private Drawing shop;
    private Shape clients;
    private Shape orders;
    private Shape ores;

    @BeforeEach
    void draw() {
        this.shop = new Drawing(Drawing.Kind.TABLES, "shop");
        this.orders = this.table("orders", new Column("id", IqlType.INT).keyed(true),
                new Column("client", IqlType.INT).from("clients(id)"));
        this.clients = this.table("clients", new Column("id", IqlType.INT).keyed(true),
                new Column("name", IqlType.TEXT).needed(true));
        this.ores = this.table("ores", new Column("item", IqlType.ITEM).keyed(true),
                new Column("qty", IqlType.INT), new Column("price", IqlType.REAL));
        this.ores.say(TableDrawing.ITEMS, "1");
    }

    @Test
    void statements_makeEveryKindOfTable_andTheViewsLast() {
        this.shop.add(TableDrawing.VIEW, 0, 0).say(TableDrawing.NAME, "open_orders")
                .say(TableDrawing.BODY, "QUERY id FROM orders;");

        final List<String> all = TableDrawing.statements(this.shop, "shop", null);

        assertEquals(5, all.size());
        assertEquals("CREATE DATABASE shop;", all.getFirst());
        assertTrue(all.get(1).startsWith("CREATE TABLE shop.clients"));
        assertTrue(all.get(2).startsWith("CREATE TABLE shop.orders"));
        assertEquals("CREATE TABLE shop.ores AS ITEMS (price REAL);", all.get(3));
        assertEquals("CREATE VIEW open_orders AS QUERY id FROM orders;", all.get(4));
        assertEquals("USE shop;", TableDrawing.script(this.shop, "shop", null).get(1));
    }

    @Test
    void statements_onlyAddWhatTheServerLacks() {
        final DataModel there = this.server();

        final List<String> all = TableDrawing.statements(this.shop, "shop", there);

        assertEquals(List.of("ALTER TABLE shop.clients ADD name TEXT NOT NULL;",
                "ALTER TABLE shop.ores ADD price REAL;"), all);
    }

    @Test
    void statements_sendAReferenceDrawnOnAColumnThatIsThere() {
        final DataModel there = this.server();
        there.table("orders").columns().set(1, new Column("client", IqlType.INT));

        assertEquals(State.CHANGED, TableDrawing.state(this.orders, there));
        assertEquals(List.of("client"), TableDrawing.ruled(this.orders, there).stream().map(Column::name).toList());
        assertTrue(TableDrawing.statements(this.shop, "shop", there).contains(
                "ALTER TABLE shop.orders ADD FOREIGN KEY (client) REFERENCES clients(id);"));
    }

    @Test
    void state_differsWhereTheServersColumnReferencesAnother() {
        TableDrawing.change(this.orders, 1, new Column("client", IqlType.INT));

        assertEquals(State.DIFFERS, TableDrawing.state(this.orders, this.server()));
    }

    @Test
    void state_tellsWhatIsNewAndWhatDiffers() {
        final DataModel there = this.server();

        assertEquals(State.SAME, TableDrawing.state(this.orders, there));
        assertEquals(State.CHANGED, TableDrawing.state(this.clients, there));
        assertEquals(State.NEW, TableDrawing.state(this.table("log", new Column("id", IqlType.INT)), there));
        assertEquals(State.NEW, TableDrawing.state(this.orders, null));
        TableDrawing.change(this.orders, 1, new Column("client", IqlType.TEXT));
        assertEquals(State.DIFFERS, TableDrawing.state(this.orders, there));
    }

    @Test
    void rename_takesItsReferencesAlong() {
        TableDrawing.rename(this.shop, this.clients, "people");

        assertEquals("people", TableDrawing.columns(this.orders).get(1).to());
        assertEquals("id", TableDrawing.columns(this.orders).get(1).toColumn());
    }

    @Test
    void take_bringsWhatIsThere_andKeepsWhatIsDrawn() {
        final DataModel there = this.server();
        there.add(new Table("log", 0, 0, 0)).with(new Column("id", IqlType.INT));

        TableDrawing.take(this.shop, there, List.of("ores"));

        assertEquals(4, this.shop.of(TableDrawing.TABLE).size());
        assertEquals(1, TableDrawing.columns(this.clients).size());
        assertTrue(TableDrawing.holdsItems(this.ores));
    }

    @Test
    void arrange_putsNoTableOnAnother() {
        this.shop.of(TableDrawing.TABLE).forEach(one -> one.size(108, 54));

        TableDrawing.arrange(this.shop);

        for (final Shape one : this.shop.shapes()) {
            for (final Shape other : this.shop.shapes()) {
                assertTrue(one == other || one.x() + one.w() <= other.x() || other.x() + other.w() <= one.x()
                        || one.y() + one.h() <= other.y() || other.y() + other.h() <= one.y());
            }
        }
        assertTrue(this.orders.x() > this.clients.x());
    }

    private DataModel server() {
        final DataModel out = new DataModel("shop");
        out.add(new Table("clients", 0, 0, 0)).with(new Column("id", IqlType.INT).keyed(true));
        out.add(new Table("orders", 0, 0, 0)).with(new Column("id", IqlType.INT).keyed(true),
                new Column("client", IqlType.INT).from("clients(id)"));
        out.add(new Table("ores", 0, 0, 0)).with(new Column("item", IqlType.ITEM).keyed(true),
                new Column("qty", IqlType.INT));
        return out;
    }

    private Shape table(final String name, final Column... all) {
        final Shape out = this.shop.add(TableDrawing.TABLE, 0, 0).say(TableDrawing.NAME, name);
        TableDrawing.columns(out, List.of(all));
        return out;
    }
}
