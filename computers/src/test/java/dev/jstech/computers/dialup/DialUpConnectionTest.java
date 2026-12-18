/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DialUpConnectionTest {

    @Test
    void constructor_namesABlankConnectionAsANewOne() {
        final DialUpConnection blank = new DialUpConnection("  ", null, null, null);

        assertEquals(DialUpConnection.NEW_NAME, blank.name());
        assertTrue(blank.unnamed());
        assertEquals("", blank.number());
    }

    @Test
    void constructor_clipsWhatIsTooLong() {
        final DialUpConnection longOne = new DialUpConnection("x".repeat(80), "5".repeat(80), "", "");

        assertEquals(DialUpConnection.MOST_TEXT, longOne.name().length());
        assertEquals(DialUpConnection.MOST_TEXT, longOne.number().length());
    }

    @Test
    void named_takesTheFarNetworksName() {
        final DialUpConnection named = new DialUpConnection(DialUpConnection.NEW_NAME, "555-0142", "steve", "")
                .named("Ores Network");

        assertEquals("Ores Network", named.name());
        assertFalse(named.unnamed());
        assertEquals("555-0142", named.number());
    }
}
