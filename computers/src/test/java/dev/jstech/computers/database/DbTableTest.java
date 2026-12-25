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

import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DbTableTest {

    private DbTable prices;

    @BeforeEach
    void setUp() {
        prices = new DbTable("prices", false, List.of(
                new DbColumn("item", IqlType.ITEM, false, false, null),
                new DbColumn("price", IqlType.REAL, true, false, null),
                new DbColumn("note", IqlType.TEXT, false, false, IqlValue.text("new")),
                new DbColumn("code", IqlType.INT, false, true, null)), List.of("item"));
    }

    @Test
    void rowOf_fillsTheColumnsLeftOutWithTheirDefaults() {
        final List<IqlValue> row = new ArrayList<>();
        assertNull(prices.rowOf(List.of("item", "price"), List.of(IqlValue.text("diamond"), IqlValue.of(8.5)), row));
        assertEquals(new IqlValue.Item("diamond"), row.get(0));
        assertEquals(IqlValue.of(8.5), row.get(1));
        assertEquals(IqlValue.text("new"), row.get(2));
        assertEquals(IqlValue.NULL, row.get(3));
    }

    @Test
    void rowOf_coercesAValueToItsColumnsType() {
        final List<IqlValue> row = new ArrayList<>();
        assertNull(prices.rowOf(List.of(), List.of(IqlValue.text("coal"), IqlValue.of(2L), IqlValue.of(5L),
                IqlValue.text("7")), row));
        assertEquals(IqlValue.of(2.0), row.get(1));
        assertEquals(IqlValue.text("5"), row.get(2));
        assertEquals(IqlValue.of(7L), row.get(3));
    }

    @Test
    void rowOf_refusesTheWrongNumberOfValues() {
        assertEquals(DbTable.Refusal.Why.COUNT,
                prices.rowOf(List.of(), List.of(IqlValue.text("coal")), new ArrayList<>()).why());
    }

    @Test
    void rowOf_refusesAColumnTheTableHasNot() {
        final DbTable.Refusal refusal = prices.rowOf(List.of("colour"), List.of(IqlValue.text("red")),
                new ArrayList<>());
        assertEquals(DbTable.Refusal.Why.NO_COLUMN, refusal.why());
        assertEquals("colour", refusal.what());
    }

    @Test
    void rowOf_refusesAValueOfTheWrongType() {
        final DbTable.Refusal refusal = prices.rowOf(List.of("item", "price"),
                List.of(IqlValue.text("coal"), IqlValue.text("cheap")), new ArrayList<>());
        assertEquals(DbTable.Refusal.Why.TYPE, refusal.why());
        assertEquals("price", refusal.what());
    }

    @Test
    void rowOf_refusesNoneInANotNullColumnOrTheKey() {
        assertEquals(DbTable.Refusal.Why.NULL, prices.rowOf(List.of("item"), List.of(IqlValue.text("coal")),
                new ArrayList<>()).why());
        assertEquals(DbTable.Refusal.Why.NULL, prices.rowOf(List.of("price"), List.of(IqlValue.of(1.0)),
                new ArrayList<>()).why());
    }

    @Test
    void clash_findsAPrimaryKeyAnotherRowHolds() {
        prices.rows().add(row("diamond", 8.5, 1L));
        final DbTable.Refusal refusal = prices.clash(row("DIAMOND", 9.0, 2L), -1);
        assertEquals(DbTable.Refusal.Why.PRIMARY_KEY, refusal.why());
        assertEquals("item", refusal.what());
    }

    @Test
    void clash_findsAUniqueValueAnotherRowHolds() {
        prices.rows().add(row("diamond", 8.5, 1L));
        final DbTable.Refusal refusal = prices.clash(row("coal", 0.1, 1L), -1);
        assertEquals(DbTable.Refusal.Why.UNIQUE, refusal.why());
        assertEquals("code", refusal.what());
    }

    @Test
    void clash_letsAnyNumberOfRowsLeaveAUniqueColumnEmpty() {
        prices.rows().add(new ArrayList<>(List.of(new IqlValue.Item("diamond"), IqlValue.of(8.5),
                IqlValue.text("new"), IqlValue.NULL)));
        assertNull(prices.clash(List.of(new IqlValue.Item("coal"), IqlValue.of(0.1), IqlValue.text("new"),
                IqlValue.NULL), -1));
    }

    @Test
    void clash_skipsTheRowBeingChanged() {
        prices.rows().add(row("diamond", 8.5, 1L));
        assertNull(prices.clash(row("diamond", 9.0, 1L), 0));
    }

    @Test
    void clash_keepsCountAsRowsComeAndGo() {
        prices.rows().add(row("diamond", 8.5, 1L));
        prices.clash(row("coal", 0.1, 2L), -1);
        prices.rows().remove(0);
        assertNull(prices.clash(row("diamond", 8.5, 1L), -1));
        prices.rows().add(row("diamond", 8.5, 1L));
        assertEquals(DbTable.Refusal.Why.PRIMARY_KEY, prices.clash(row("diamond", 1.0, 3L), -1).why());
    }

    @Test
    void addColumn_givesEveryRowItsDefault() {
        prices.rows().add(row("diamond", 8.5, 1L));
        prices.addColumn(new DbColumn("stock", IqlType.INT, false, false, IqlValue.of(0L)));
        assertEquals(IqlValue.of(0L), prices.rows().getFirst().get(4));
        assertEquals(4, prices.columnIndex("STOCK"));
    }

    @Test
    void dropColumn_takesItFromEveryRow() {
        prices.rows().add(row("diamond", 8.5, 1L));
        prices.dropColumn(prices.columnIndex("note"));
        assertEquals(3, prices.rows().getFirst().size());
        assertEquals(-1, prices.columnIndex("note"));
    }

    @Test
    void rowBytes_weighsEachRowsHeaderAndValues() {
        prices.rows().add(row("diamond", 8.5, 1L));
        // A header of 26, the item's 7 letters, a real's 8, a text's 3 letters and a whole number's 8.
        assertEquals(26L + 7L + 8L + 3L + 8L, prices.rowBytes());
    }

    @Test
    void fileBytes_weighsAFilePointersWholeFile() {
        final DbTable docs = new DbTable("docs", false, List.of(
                new DbColumn("doc", IqlType.FILEPOINTER, false, false, null)), List.of());
        docs.rows().add(new ArrayList<>(List.of(new IqlValue.File("/home/steve/manual.pdf", 5_000_000L))));
        assertEquals(5_000_000L, docs.fileBytes());
    }

    @Test
    void truncate_emptiesThePlayersRows() {
        prices.rows().add(row("diamond", 8.5, 1L));
        prices.truncate();
        assertEquals(0, prices.rowCount());
    }

    @Test
    void shownId_isTheKindsItemId() {
        assertEquals("minecraft:diamond", DbTable.shownId("item|minecraft:diamond"));
        assertEquals("minecraft:diamond_sword", DbTable.shownId("item|minecraft:diamond_sword|{damage:3}"));
    }

    private static List<IqlValue> row(final String item, final double price, final long code) {
        return new ArrayList<>(List.of(new IqlValue.Item(item), IqlValue.of(price), IqlValue.text("new"),
                IqlValue.of(code)));
    }
}
