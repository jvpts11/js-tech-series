/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Which of the second item an anvil statement means, when the network holds more than one kind of it. */
class IqlCombineKindTest {

    @Test
    void parse_combineTakesTheKindInQuotesAfterItsItem() {
        final IqlUpdate update =
                IqlParser.parse("UPDATE iron_sword SET COMBINE WITH enchanted_book 'Sharpness V'").update();

        assertEquals("enchanted_book", update.with());
        assertEquals("Sharpness V", update.withKind());
    }

    @Test
    void parse_combineWithNoKindNamesNone() {
        assertEquals("", IqlParser.parse("UPDATE iron_sword SET COMBINE WITH enchanted_book").update().withKind());
    }
}
