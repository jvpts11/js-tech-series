/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SumReaderTest {

    @Test
    void of_worksOutASumInTheOrderSumsGo() {
        assertEquals(14.0, SumReader.of("2 + 3 * 4").orElseThrow());
        assertEquals(20.0, SumReader.of("(2 + 3) * 4").orElseThrow());
        assertEquals(512.0, SumReader.of("2^3^2").orElseThrow(), "a power of a power goes from the right");
        assertEquals(-1.0, SumReader.of("2 - 6 / 2").orElseThrow());
        assertEquals(0.3, SumReader.of("10% * 3").orElseThrow(), 1.0e-9);
        assertEquals(3.0, SumReader.of("1,5 * 2").orElseThrow(), "a comma is a decimal point too");
    }

    @Test
    void of_isNothingForWhatIsNoSum() {
        assertTrue(SumReader.of("1995").isEmpty(), "a number alone is what was typed");
        assertTrue(SumReader.of("virtual studio").isEmpty());
        assertTrue(SumReader.of("2 +").isEmpty());
        assertTrue(SumReader.of("(2 + 3").isEmpty());
        assertTrue(SumReader.of("4 / 0").isEmpty(), "and one with no answer has none");
        assertTrue(SumReader.of("(".repeat(500) + "1+1" + ")".repeat(500)).isEmpty(), "however deep it goes");
    }

    @Test
    void written_hasOnlyTheDecimalsThatSaySomething() {
        assertEquals("14", SumReader.written(14.0));
        assertEquals("0.25", SumReader.written(0.25));
        assertEquals("3.33333333", SumReader.written(10.0 / 3.0));
    }
}
