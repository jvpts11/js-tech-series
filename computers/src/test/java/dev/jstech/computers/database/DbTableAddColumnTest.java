/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A column added to a table that holds rows already: the rows keep the table's rules with it, or it is not added. */
class DbTableAddColumnTest {

    private DbTable orders;

    @BeforeEach
    void setUp() {
        orders = new DbTable("orders", false, List.of(new DbColumn("item", IqlType.TEXT, false, false, null)),
                List.of());
    }

    @Test
    void addColumn_refusesNotNullWithNoDefaultOverRows() {
        orders.rows().add(row("coal"));
        final DbTable.Refusal refusal = orders.addColumn(
                new DbColumn("code", IqlType.INT, true, false, null), false);
        assertEquals(DbTable.Refusal.Why.NULL, refusal.why());
        assertEquals(1, orders.columns().size());
        assertEquals(1, orders.rows().getFirst().size());
    }

    @Test
    void addColumn_takesNotNullWithADefault() {
        orders.rows().add(row("coal"));
        assertNull(orders.addColumn(new DbColumn("code", IqlType.INT, true, false, IqlValue.of(3L)), false));
        assertEquals(IqlValue.of(3L), orders.rows().getFirst().get(1));
    }

    @Test
    void addColumn_takesNotNullOnAnEmptyTable() {
        assertNull(orders.addColumn(new DbColumn("code", IqlType.INT, true, false, null), false));
        assertEquals(2, orders.columns().size());
    }

    @Test
    void addColumn_refusesUniqueWhenTwoRowsWouldShareTheDefault() {
        orders.rows().add(row("coal"));
        orders.rows().add(row("iron"));
        final DbTable.Refusal refusal = orders.addColumn(
                new DbColumn("n", IqlType.INT, false, true, IqlValue.of(1L)), false);
        assertEquals(DbTable.Refusal.Why.UNIQUE, refusal.why());
        assertEquals("n", refusal.what());
    }

    @Test
    void addColumn_refusesAKeyTwoRowsWouldShare() {
        orders.rows().add(row("coal"));
        orders.rows().add(row("iron"));
        final DbTable.Refusal refusal = orders.addColumn(
                new DbColumn("id", IqlType.INT, true, false, IqlValue.of(1L)), true);
        assertEquals(DbTable.Refusal.Why.PRIMARY_KEY, refusal.why());
        assertTrue(orders.primaryKey().isEmpty());
    }

    @Test
    void addColumn_makesItTheKeyThatRowsAreHeldToAfter() {
        assertNull(orders.addColumn(new DbColumn("id", IqlType.INT, true, false, null), true));
        assertEquals(List.of("id"), orders.primaryKey());
        final List<IqlValue> first = row("coal");
        first.add(IqlValue.of(7L));
        orders.rows().add(first);
        final List<IqlValue> second = row("iron");
        second.add(IqlValue.of(7L));
        assertEquals(DbTable.Refusal.Why.PRIMARY_KEY, orders.clash(second, -1).why());
    }

    @Test
    void addColumn_refusesADefaultOfAnotherType() {
        final DbTable.Refusal refusal = orders.addColumn(
                new DbColumn("n", IqlType.INT, false, false, IqlValue.text("many")), false);
        assertEquals(DbTable.Refusal.Why.TYPE, refusal.why());
    }

    private static List<IqlValue> row(final String item) {
        final List<IqlValue> row = new ArrayList<>();
        row.add(IqlValue.text(item));
        return row;
    }
}
