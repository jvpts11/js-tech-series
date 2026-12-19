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
import java.util.List;
import org.junit.jupiter.api.Test;

class DbTypesTest {

    @Test
    void coerce_keepsAValueOfTheTypeAndNone() {
        assertEquals(IqlValue.of(3L), DbTypes.coerce(IqlValue.of(3L), IqlType.INT));
        assertEquals(IqlValue.NULL, DbTypes.coerce(IqlValue.NULL, IqlType.ITEM));
    }

    @Test
    void coerce_readsNumbersOutOfText() {
        assertEquals(IqlValue.of(12L), DbTypes.coerce(IqlValue.text("12"), IqlType.INT));
        assertEquals(IqlValue.of(1.5), DbTypes.coerce(IqlValue.text("1.5"), IqlType.REAL));
        assertEquals(IqlValue.of(4.0), DbTypes.coerce(IqlValue.of(4L), IqlType.REAL));
    }

    @Test
    void coerce_refusesAFractionInAWholeColumn() {
        assertNull(DbTypes.coerce(IqlValue.of(1.5), IqlType.INT));
        assertNull(DbTypes.coerce(IqlValue.text("many"), IqlType.INT));
    }

    @Test
    void coerce_writesAnythingAsText() {
        assertEquals(IqlValue.text("8.5"), DbTypes.coerce(IqlValue.of(8.5), IqlType.TEXT));
    }

    @Test
    void coerce_readsTruthsAndTimes() {
        assertEquals(IqlValue.of(true), DbTypes.coerce(IqlValue.text("true"), IqlType.BOOL));
        assertEquals(IqlValue.of(false), DbTypes.coerce(IqlValue.of(0L), IqlType.BOOL));
        assertEquals(new IqlValue.Time(1200L), DbTypes.coerce(IqlValue.of(1200L), IqlType.TIME));
    }

    @Test
    void coerce_makesAnItemOfTextOnly() {
        assertEquals(new IqlValue.Item("diamond"), DbTypes.coerce(IqlValue.text("diamond"), IqlType.ITEM));
        assertNull(DbTypes.coerce(IqlValue.of(5L), IqlType.ITEM));
        assertNull(DbTypes.coerce(IqlValue.text("/a/file"), IqlType.FILEPOINTER));
    }

    @Test
    void bytesOf_weighsEachKindOfValue() {
        assertEquals(8L + 1L + 5L + 0L, DbTypes.bytesOf(List.of(IqlValue.of(3L), IqlValue.of(true),
                IqlValue.text("hello"), IqlValue.NULL)));
        assertEquals(2L, DbTypes.bytesOf(List.of(IqlValue.text("\u00e9"))));
        assertEquals(6L + 8L, DbTypes.bytesOf(List.of(new IqlValue.File("/a.txt", 99L))));
    }
}
