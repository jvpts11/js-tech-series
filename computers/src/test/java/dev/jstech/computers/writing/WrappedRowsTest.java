/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class WrappedRowsTest {

    /** Every letter one wide. */
    private static final WrappedRows.IMeasure EVEN = (line, from, to) -> to - from;

    private static List<String> rows(final String text, final float room) {
        return WrappedRows.of(0, text, room, EVEN).stream().map(row -> text.substring(row.from(), row.to())).toList();
    }

    @Test
    void of_breaksAtTheLastBlankThatFits() {
        assertEquals(List.of("North ", "shaft ", "goes down"), rows("North shaft goes down", 9));
    }

    @Test
    void of_breaksAWordTooLongForARow() {
        assertEquals(List.of("abcd", "efgh", "ij"), rows("abcdefghij", 4));
    }

    @Test
    void of_leavesALineWholeWhereNothingIsBroken() {
        assertEquals(List.of("North shaft goes down"), rows("North shaft goes down", 0));
        assertEquals(List.of("fits"), rows("fits", 4));
    }

    @Test
    void of_anEmptyLineIsARow() {
        assertEquals(List.of(""), rows("", 10));
    }

    @Test
    void at_findsTheRowOfALetter() {
        final List<WrappedRows.Row> rows = WrappedRows.of(0, "North shaft goes down", 9, EVEN);
        assertEquals(0, WrappedRows.at(rows, 0, 5));
        assertEquals(1, WrappedRows.at(rows, 0, 6));
        assertEquals(2, WrappedRows.at(rows, 0, 21));
    }
}
