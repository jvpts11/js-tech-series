/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.portable.MobileLock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LockEntryTest {

    private LockEntry entry;

    @BeforeEach
    void setUp() {
        entry = new LockEntry();
    }

    @Test
    void digit_givesTheSecretOnceItIsWhole() {
        entry.start(MobileLock.DIGITS_4);

        assertEquals("", entry.digit('1'));
        assertEquals("", entry.digit('x'));
        assertEquals("", entry.digit('2'));
        assertTrue(entry.rub());
        assertEquals("", entry.digit('3'));
        assertEquals("", entry.digit('4'));
        assertEquals("1345", entry.digit('5'));
        assertEquals("", entry.digit('6'), "a whole secret takes no more");
    }

    @Test
    void draw_goesThroughTheDotItPassesOver() {
        entry.start(MobileLock.PATTERN);
        entry.draw(0.0F, 0.0F);
        entry.draw(1.0F, 0.0F);
        entry.draw(1.0F, 1.0F);

        assertEquals("12369", entry.lift());
    }

    @Test
    void lift_aPatternTooShort_startsAgain() {
        entry.start(MobileLock.PATTERN);
        entry.draw(0.0F, 0.0F);
        entry.draw(0.5F, 0.5F);

        assertEquals("", entry.lift());
        assertEquals("", entry.typed());
    }

    @Test
    void wrong_shakesThenStandsStill() {
        entry.start(MobileLock.DIGITS_4);
        entry.digit('9');
        entry.wrong(1_000.0);

        assertEquals("", entry.typed());
        assertTrue(Math.abs(entry.shake(1_030.0)) > 0.1F);
        assertEquals(0.0F, entry.shake(1_000.0 + LockEntry.SHAKES));
    }

    @Test
    void takes_isADigitsLengthOrADistinctPattern() {
        assertTrue(MobileLock.DIGITS_6.takes("001122"));
        assertTrue(!MobileLock.DIGITS_6.takes("00112"));
        assertTrue(MobileLock.PATTERN.takes("1478"));
        assertTrue(!MobileLock.PATTERN.takes("1471"), "a dot is gone through once");
        assertTrue(!MobileLock.PATTERN.takes("1470"), "there is no dot nought");
    }
}
