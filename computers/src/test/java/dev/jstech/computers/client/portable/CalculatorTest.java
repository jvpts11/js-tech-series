/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CalculatorTest {

    @Test
    void equals_multipliesBeforeItAdds() {
        assertEquals("14", pressed("2+3x4="));
        assertEquals("10", pressed("2x3+4="));
        assertEquals("2.5", pressed("5/2="));
    }

    @Test
    void equals_againDoesTheLastOperationAgain() {
        assertEquals("8", pressed("2+3=="));
    }

    @Test
    void operation_pressedAfterAnother_takesItsPlace() {
        assertEquals("6", pressed("2+x3="));
    }

    @Test
    void display_partsTheThousandsAndKeepsTheTypedPoint() {
        assertEquals("1,234,567", pressed("1234567"));
        assertEquals("0.50", pressed(".50"));
        assertEquals("123,456,789", pressed("1234567891"), "nine digits at most");
    }

    @Test
    void divideByNought_isBrokenUntilANumberIsTyped() {
        final Calculator calculator = new Calculator();
        press(calculator, "5/0=");

        assertTrue(calculator.broken());
        assertEquals("", calculator.display());
        press(calculator, "7");
        assertFalse(calculator.broken());
        assertEquals("7", calculator.display());
    }

    @Test
    void signPercentAndClear_doAsTheKeysSay() {
        assertEquals("-5", pressed("5s"));
        assertEquals("0.25", pressed("25%"));
        assertEquals("0", pressed("25c"));
    }

    @Test
    void type_takesTheKeyboardsLetters() {
        final Calculator calculator = new Calculator();
        for (final char letter : "6*7".toCharArray()) {
            assertTrue(calculator.type(letter));
        }
        calculator.enter();

        assertEquals("42", calculator.display());
        assertFalse(calculator.type('q'));
    }

    private static String pressed(final String keys) {
        final Calculator calculator = new Calculator();
        press(calculator, keys);
        return calculator.display();
    }

    private static void press(final Calculator calculator, final String keys) {
        for (final char key : keys.toCharArray()) {
            calculator.press(key);
        }
    }
}
