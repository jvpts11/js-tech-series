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

class TelephoneNumbersTest {

    @Test
    void format_handsOutLinesOfTheExchangeThenTheNext() {
        assertEquals("555-0100", TelephoneNumbers.format(TelephoneNumbers.FIRST));
        assertEquals("555-9999", TelephoneNumbers.format(9_999));
        assertEquals("556-0000", TelephoneNumbers.format(10_000));
    }

    @Test
    void digits_readsANumberWrittenAnyWay() {
        assertEquals("5550142", TelephoneNumbers.digits("555-0142"));
        assertEquals("5550142", TelephoneNumbers.digits("555 0142"));
        assertEquals("5550142", TelephoneNumbers.digits("(555) 0142"));
    }

    @Test
    void digits_refusesWordsAndTheWrongLength() {
        assertEquals("", TelephoneNumbers.digits("555-01422"));
        assertEquals("", TelephoneNumbers.digits("555-O142"));
        assertEquals("", TelephoneNumbers.digits(""));
        assertEquals("", TelephoneNumbers.digits(null));
    }

    @Test
    void same_tellsOneNumberHoweverWritten() {
        assertTrue(TelephoneNumbers.same("555-0142", "5550142"));
        assertFalse(TelephoneNumbers.same("555-0142", "555-0143"));
        assertFalse(TelephoneNumbers.same("", ""));
    }
}
