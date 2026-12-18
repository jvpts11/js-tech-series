/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import java.util.Locale;

/**
 * The telephone numbers the world gives its modems (computers/docs/design/internet.md): an exchange and a line, as
 * 555-0142, handed out in order from 555-0100, the next exchange after 9999. Dialled with or without the hyphen, and
 * with spaces, a number is the same number.
 */
public final class TelephoneNumbers {

    /** The first line handed out, as the fictional numbers start. */
    public static final int FIRST = 100;
    /* The first exchange, and how many lines each has. */
    private static final int EXCHANGE = 555;
    private static final int LINES = 10_000;
    /* Digits in a number: three of the exchange, four of the line. */
    private static final int DIGITS = 7;

    private TelephoneNumbers() {
    }

    /** The number handed out {@code n}-th, counting from {@link #FIRST}: 555-0100 for 100, 556-0000 for 10,000. */
    public static String format(final int n) {
        final int exchange = EXCHANGE + n / LINES;
        return String.format(Locale.ROOT, "%03d-%04d", exchange, n % LINES);
    }

    /** {@code typed} as its digits only, the way two numbers are told apart; empty when it is no number. */
    public static String digits(final String typed) {
        if (typed == null) {
            return "";
        }
        final StringBuilder out = new StringBuilder();
        for (final char c : typed.toCharArray()) {
            if (c >= '0' && c <= '9') {
                out.append(c);
            } else if (c != '-' && c != ' ' && c != '(' && c != ')') {
                return "";
            }
        }
        return out.length() == DIGITS ? out.toString() : "";
    }

    /** Whether {@code typed} is a number a modem can dial. */
    public static boolean valid(final String typed) {
        return !digits(typed).isEmpty();
    }

    /** Whether {@code a} and {@code b} are the same number, however each was written. */
    public static boolean same(final String a, final String b) {
        final String first = digits(a);
        return !first.isEmpty() && first.equals(digits(b));
    }
}
