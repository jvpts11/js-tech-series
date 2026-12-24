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
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The columns a table of items has of its own: what its rows read there, and what is kept for each kind. */
class DbTableOwnColumnsTest {

    private static final String COAL = "minecraft:coal";
    private static final String TORCH = "minecraft:torch";

    private DbTable shop;

    @BeforeEach
    void setUp() {
        shop = new DbTable("shop", true, List.of(
                new DbColumn("price", IqlType.REAL, false, false, IqlValue.of(1.5)),
                new DbColumn("shelf", IqlType.INT, false, true, null)), List.of());
        shop.held().put(COAL, 64L);
        shop.held().put(TORCH, 8L);
    }

    @Test
    void own_readsEachDefaultUntilAValueIsWritten() {
        assertEquals(List.of(IqlValue.of(1.5), IqlValue.NULL), shop.own(COAL));
        shop.writeOwn(COAL, List.of(IqlValue.of(9.0), IqlValue.of(3L)));
        assertEquals(List.of(IqlValue.of(9.0), IqlValue.of(3L)), shop.own(COAL));
        assertEquals(List.of(IqlValue.of(1.5), IqlValue.NULL), shop.own(TORCH));
    }

    @Test
    void asQuery_showsWhatWasWrittenBesideTheItem() {
        shop.writeOwn(TORCH, List.of(IqlValue.of(2.0), IqlValue.of(4L)));
        final List<List<IqlValue>> rows = shop.asQuery().rows();
        assertTrue(rows.contains(List.of(new IqlValue.Item(TORCH), IqlValue.of(8L), IqlValue.of(2.0),
                IqlValue.of(4L))), () -> rows.toString());
        assertTrue(rows.contains(List.of(new IqlValue.Item(COAL), IqlValue.of(64L), IqlValue.of(1.5),
                IqlValue.NULL)), () -> rows.toString());
    }

    @Test
    void ownClash_refusesAValueOfAnotherKindInAUniqueColumn() {
        shop.writeOwn(COAL, List.of(IqlValue.of(9.0), IqlValue.of(3L)));
        final DbTable.Refusal refusal = shop.ownClash(TORCH, List.of(IqlValue.of(9.0), IqlValue.of(3L)));
        assertEquals(DbTable.Refusal.Why.UNIQUE, refusal.why());
        assertEquals("shelf", refusal.what());
        assertNull(shop.ownClash(COAL, List.of(IqlValue.of(9.0), IqlValue.of(3L))));
        assertNull(shop.ownClash(TORCH, List.of(IqlValue.of(9.0), IqlValue.NULL)));
    }

    @Test
    void addColumn_leavesWhatWasWrittenUnderItsOwnColumn() {
        shop.writeOwn(COAL, List.of(IqlValue.of(9.0), IqlValue.of(3L)));
        assertNull(shop.addColumn(new DbColumn("note", IqlType.TEXT, false, false, IqlValue.text("new")), false));
        assertEquals(List.of(IqlValue.of(9.0), IqlValue.of(3L), IqlValue.text("new")), shop.own(COAL));
        assertEquals(List.of(IqlValue.of(1.5), IqlValue.NULL, IqlValue.text("new")), shop.own(TORCH));
    }

    @Test
    void dropColumn_takesItsValuesAndNoOthers() {
        shop.writeOwn(COAL, List.of(IqlValue.of(9.0), IqlValue.of(3L)));
        shop.dropColumn(0);
        assertEquals(List.of(IqlValue.of(3L)), shop.own(COAL));
        shop.dropColumn(0);
        assertTrue(shop.extras().isEmpty());
    }
}
