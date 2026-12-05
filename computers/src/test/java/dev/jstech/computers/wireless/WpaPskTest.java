/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wireless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import org.junit.jupiter.api.Test;

class WpaPskTest {

    @Test
    void of_givesTheKeyOfTheStandardsTestVector() {
        // IEEE 802.11i, annex H.4: passphrase "password", network "IEEE".
        assertEquals("f42c6fc52df0ebef9ebb4b90b38a5f902e83fe1b135a70e23aed762e9710a12e",
                WpaPsk.of("password", "IEEE"));
    }

    @Test
    void of_givesSixtyFourHexadecimalDigits() {
        assertTrue(WpaPsk.of("tin-roof-7", "Workshop").matches("[0-9a-f]{64}"));
    }

    @Test
    void matches_takesOnlyTheKeyOfThatPassphraseAndName() {
        final String key = WpaPsk.of("tin-roof-7", "Workshop");
        assertTrue(WpaPsk.matches(key.toUpperCase(Locale.ROOT), "tin-roof-7", "Workshop"));
        assertFalse(WpaPsk.matches(key, "tin-roof-8", "Workshop"));
        assertFalse(WpaPsk.matches(key, "tin-roof-7", "Library"));
    }
}
