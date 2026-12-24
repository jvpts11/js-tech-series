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
import org.junit.jupiter.api.Test;

/** Whole columns at the end of what a whole number holds. */
class DbTypesRangeTest {

    @Test
    void coerce_refusesARealPastAWholeNumbersRange() {
        assertNull(DbTypes.coerce(IqlValue.of(1e30), IqlType.INT));
        assertNull(DbTypes.coerce(IqlValue.of(-1e30), IqlType.INT));
        assertNull(DbTypes.coerce(IqlValue.text("1e30"), IqlType.INT));
        assertNull(DbTypes.coerce(IqlValue.of(0x1p63), IqlType.INT));
        assertNull(DbTypes.coerce(IqlValue.of(Double.POSITIVE_INFINITY), IqlType.INT));
    }

    @Test
    void coerce_takesTheSmallestWholeNumber() {
        assertEquals(IqlValue.of(Long.MIN_VALUE), DbTypes.coerce(IqlValue.of(-0x1p63), IqlType.INT));
    }

    @Test
    void coerce_keepsEveryDigitOfALargeWholeNumberInText() {
        assertEquals(IqlValue.of(9_007_199_254_740_993L),
                DbTypes.coerce(IqlValue.text("9007199254740993"), IqlType.INT));
        assertEquals(IqlValue.of(Long.MAX_VALUE),
                DbTypes.coerce(IqlValue.text("9223372036854775807"), IqlType.INT));
    }
}
