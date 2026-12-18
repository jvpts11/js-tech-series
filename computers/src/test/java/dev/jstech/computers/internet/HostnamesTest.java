/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class HostnamesTest {

    @Test
    void valid_takesLettersDigitsAndInnerHyphens() {
        assertTrue(Hostnames.valid("srv-web"));
        assertTrue(Hostnames.valid("pc-3ee932"));
        assertTrue(Hostnames.valid("a"));
    }

    @Test
    void valid_refusesCapitalsSpacesAndEndHyphens() {
        assertFalse(Hostnames.valid("Srv-web"));
        assertFalse(Hostnames.valid("srv web"));
        assertFalse(Hostnames.valid("-srv"));
        assertFalse(Hostnames.valid("srv-"));
        assertFalse(Hostnames.valid(""));
        assertFalse(Hostnames.valid("a".repeat(Hostnames.MOST + 1)));
    }

    @Test
    void normalize_makesADescriptionAHostname() {
        assertEquals("steve-s-desk", Hostnames.normalize("Steve's desk"));
    }

    @Test
    void normalize_cutsToTheLongestLabelWithNoHyphenAtTheEnd() {
        final String made = Hostnames.normalize("a".repeat(62) + " b");
        assertTrue(made.length() <= Hostnames.MOST);
        assertTrue(Hostnames.valid(made));
    }

    @Test
    void auto_namesTheKindAndSixCharactersOfTheId() {
        final UUID node = UUID.fromString("3ee932aa-0000-4000-8000-000000000000");
        assertEquals("pc-3ee932", Hostnames.auto("personal_computer", node));
        assertEquals("srv-3ee932", Hostnames.auto("server", node));
        assertEquals("mainframe-3ee932", Hostnames.auto("mainframe", node));
        assertEquals("wan-3ee932", Hostnames.auto("wan_gateway_computer", node));
    }

    @Test
    void auto_setsTheScopesNamespaceAside() {
        final UUID node = UUID.fromString("3ee932aa-0000-4000-8000-000000000000");
        assertEquals("mainframe-3ee932", Hostnames.auto("jsc:mainframe", node));
    }
}
