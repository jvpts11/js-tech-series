/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IqlMigrateTest {

    @Test
    void parse_anItemGoesToTheTierNamed() {
        final IqlMigrate asked = migrate("MIGRATE 64 iron_ingot TO TIER hdd");
        assertEquals(IqlMigrate.Rank.ITEM, asked.rank());
        assertEquals("iron_ingot", asked.item());
        assertEquals(64L, asked.count());
        assertEquals("hdd", asked.tier());
    }

    @Test
    void parse_hotAndColdCountTheItemsMostAndLeastAskedFor() {
        final IqlMigrate hot = migrate("MIGRATE HOT 50 TO TIER nvme");
        assertEquals(IqlMigrate.Rank.HOT, hot.rank());
        assertEquals(50L, hot.count());
        assertEquals(IqlMigrate.Rank.COLD, migrate("migrate cold 200 to tier HDD").rank());
    }

    @Test
    void parse_refusesAnUnknownTier() {
        assertFalse(IqlParser.tryParse("MIGRATE HOT 50 TO TIER tape").ok());
    }

    private static IqlMigrate migrate(final String statement) {
        final IqlParseResult parsed = IqlParser.tryParse(statement);
        assertTrue(parsed.ok(), () -> String.valueOf(parsed.error()));
        return (IqlMigrate) parsed.request();
    }
}
