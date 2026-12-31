/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Columns that take their values from another table's: what may be written, what may go, and what may be referenced. */
class DbReferencesTest {

    private Database shop;
    private DbTable people;
    private DbTable orders;

    @BeforeEach
    void setUp() {
        this.shop = new Database(UUID.randomUUID(), "shop");
        this.people = new DbTable("people", false, List.of(column("who", IqlType.TEXT, null),
                column("since", IqlType.INT, null)), List.of("who"));
        this.orders = new DbTable("orders", false, List.of(column("id", IqlType.INT, null),
                column("who", IqlType.TEXT, new DbColumn.Reference("people", "who"))), List.of("id"));
        this.shop.putTable(this.people);
        this.shop.putTable(this.orders);
        this.people.rows().add(List.of(new IqlValue.Text("mira"), IqlValue.of(3L)));
    }

    @Test
    void missing_namesAValueTheOtherTableHasNot() {
        assertNotNull(DbReferences.missing(this.shop, this.orders, List.of(order(1L, "kai"))));
    }

    @Test
    void missing_takesOneThatIsThereWhateverItsCase() {
        assertNull(DbReferences.missing(this.shop, this.orders, List.of(order(1L, "Mira"))));
    }

    @Test
    void missing_takesNoValue() {
        assertNull(DbReferences.missing(this.shop, this.orders, List.of(List.of(IqlValue.of(1L), IqlValue.NULL))));
    }

    @Test
    void held_namesAValueSomethingStillNeeds() {
        this.orders.rows().add(order(1L, "mira"));
        final List<IqlValue> gone = this.people.rows().removeFirst();
        assertNotNull(DbReferences.held(this.shop, this.people, List.of(gone)));
    }

    @Test
    void held_letsGoWhatNothingNeeds() {
        final List<IqlValue> gone = this.people.rows().removeFirst();
        assertNull(DbReferences.held(this.shop, this.people, List.of(gone)));
    }

    @Test
    void wrong_refusesAColumnTwoRowsMayShare() {
        final DbColumn column = column("since", IqlType.INT, new DbColumn.Reference("people", "since"));
        assertNotNull(DbReferences.wrong(this.shop, "visits", List.of(column), List.of(), column));
    }

    @Test
    void wrong_refusesAnotherType() {
        final DbColumn column = column("who", IqlType.INT, new DbColumn.Reference("people", "who"));
        assertNotNull(DbReferences.wrong(this.shop, "visits", List.of(column), List.of(), column));
    }

    @Test
    void wrong_takesTheTablesOwnKey() {
        final DbColumn id = column("id", IqlType.INT, null);
        final DbColumn parent = column("parent", IqlType.INT, new DbColumn.Reference("tree", "id"));
        assertNull(DbReferences.wrong(this.shop, "tree", List.of(id, parent), List.of("id"), parent));
    }

    @Test
    void by_findsWhoReferencesATable() {
        assertSame(this.orders, DbReferences.by(this.shop, this.people));
        assertNull(DbReferences.by(this.shop, this.orders));
    }

    @Test
    void shown_isAsIqlWritesIt() {
        assertEquals("people(who)", new DbColumn.Reference("people", "who").shown());
    }

    private static DbColumn column(final String name, final IqlType type, final DbColumn.Reference to) {
        return new DbColumn(name, type, false, false, null, to);
    }

    private static List<IqlValue> order(final long id, final String who) {
        return List.of(IqlValue.of(id), new IqlValue.Text(who));
    }
}
