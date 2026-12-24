/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** A quoted text as long as a statement may be is read, and never ends the stack of whoever reads it. */
class LongQuotedTextTest {

    private static final int LONG = 200_000;

    @Test
    void parse_readsAQuotedTextOfAnyLength() {
        final String message = "{\"n\":1}".repeat(LONG / 7);
        assertEquals(new IProphetCommand.Enqueue("orders", message),
                IProphetCommand.parse("ENQUEUE orders '" + message + "'"));
    }

    @Test
    void parse_readsEveryQuoteWrittenTwice() {
        final String quotes = "''".repeat(LONG / 2);
        assertEquals(new IProphetCommand.Enqueue("orders", "'".repeat(LONG / 2)),
                IProphetCommand.parse("ENQUEUE orders '" + quotes + "';"));
    }

    @Test
    void parse_aLongTextNeverClosedIsMalformed() {
        assertEquals(new IProphetCommand.Malformed(IProphetCommand.BAD_QUEUE),
                IProphetCommand.parse("ENQUEUE orders '" + "x".repeat(LONG)));
    }

    @Test
    void parse_readsAnEmptyText() {
        assertEquals(new IProphetCommand.Enqueue("orders", ""), IProphetCommand.parse("ENQUEUE orders ''"));
    }
}
