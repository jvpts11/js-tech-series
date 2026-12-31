/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class TeracoinAddressTest {

    @Test
    void create_writesAnAddressThatReadsAsOne() {
        final String address = TeracoinAddress.create(new Random(7));

        assertTrue(address.startsWith("trc1q"));
        assertEquals(TeracoinAddress.LENGTH, address.length());
        assertTrue(TeracoinAddress.valid(address));
    }

    @Test
    void checks_tellsEveryLetterMistypedOfANewAddress() {
        final String address = Coin.ETA.create(new Random(11), true);
        assertTrue(TeracoinAddress.checks(address));

        for (int i = Coin.ETA.prefix().length(); i < address.length(); i++) {
            final char wrong = address.charAt(i) == 'q' ? 'p' : 'q';
            assertFalse(TeracoinAddress.checks(address.substring(0, i) + wrong + address.substring(i + 1)));
        }
    }

    /* The first of bech32's own test vectors with a body, its six last letters worked out from the rest. */
    @Test
    void checks_isBech32s() {
        assertTrue(TeracoinAddress.checks("abcdef1qpzry9x8gf2tvdw0s3jn54khce6mua7lmqqqxw"));
        assertFalse(TeracoinAddress.checks("abcdef1qpzry9x8gf2tvdw0s3jn54khce6mua7lmqqqxq"));
    }

    @Test
    void valid_refusesLettersOutsideTheAlphabet() {
        assertTrue(TeracoinAddress.valid("trc1q8f3k2w9xv7m4d0s6l2c8hz5r3n7h4x"));
        assertFalse(TeracoinAddress.valid("trc1q8f3k2w9xv7m4d0s6l2c8hz5r3n7h4b"));
        assertFalse(TeracoinAddress.valid("btc1q8f3k2w9xv7m4d0s6l2c8hz5r3n7h4x"));
        assertFalse(TeracoinAddress.valid("trc1q8f3k"));
    }

    @Test
    void key_isNeverAnAddress() {
        final String key = TeracoinAddress.key(new Random(3));

        assertTrue(TeracoinAddress.validKey(key));
        assertFalse(TeracoinAddress.valid(key));
    }

    @Test
    void shortForm_keepsTheFirstEightAndTheLastFour() {
        assertEquals("trc1q8f3...7h4x", TeracoinAddress.shortForm("trc1q8f3k2w9xv7m4d0s6l2c8hz5r3n7h4x"));
    }
}
