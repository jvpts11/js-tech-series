/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * A portable's Calculator (computers/docs/design/wireless.md): the four operations with multiplying and dividing done
 * before adding and taking away, the sign, hundredths, a point, and Equals, which done again does the last operation
 * again, as a phone's does.
 *
 * <p>Pure: no part of the game.
 */
public final class Calculator implements IMobileTyping {

    /* What is being typed, empty after an operation; what is shown while it is; and what was put aside. */
    private String entry = "";
    private BigDecimal shown = BigDecimal.ZERO;
    private final Deque<BigDecimal> numbers = new ArrayDeque<>();
    private final Deque<Character> operations = new ArrayDeque<>();
    /* The operation just pressed, whose key is lit; and what Equals did last. */
    @Nullable
    private Character pressed;
    @Nullable
    private Character lastOperation;
    private BigDecimal lastNumber = BigDecimal.ZERO;
    private boolean broken;

    /** The four operations, as their keys are written. */
    public static final char PLUS = '+';
    public static final char MINUS = '-';
    public static final char TIMES = 'x';
    public static final char OVER = '/';
    /** The most digits typed. */
    public static final int MOST_DIGITS = 9;

    private static final MathContext PRECISION = new MathContext(16, RoundingMode.HALF_UP);
    /* A number this large, or this small and not nothing, is shown with a power of ten. */
    private static final BigDecimal LARGE = new BigDecimal("999999999");
    private static final BigDecimal SMALL = new BigDecimal("0.0000001");
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    /** What it shows: the number typed or the last result, its thousands parted, or empty for a division by nought. */
    public String display() {
        if (broken) {
            return "";
        }
        if (!entry.isEmpty()) {
            final int point = entry.indexOf('.');
            final String whole = point < 0 ? entry : entry.substring(0, point);
            return grouped(whole) + (point < 0 ? "" : entry.substring(point));
        }
        return written(shown);
    }

    /** Whether it divided by nought, and shows so. */
    public boolean broken() {
        return broken;
    }

    /** The operation whose key is lit, just pressed; or null. */
    @Nullable
    public Character pressed() {
        return entry.isEmpty() ? pressed : null;
    }

    /** Whether its clear key clears everything (AC) or only the number being typed (C). */
    public boolean clearsAll() {
        return entry.isEmpty();
    }

    /** Presses the key {@code key}: a digit, the point, an operation, '=', '%', 's' for the sign, 'c' to clear. */
    public void press(final char key) {
        switch (key) {
            case '.' -> point();
            case PLUS, MINUS, TIMES, OVER -> operation(key);
            case '=' -> equal();
            case '%' -> put(value().divide(HUNDRED, PRECISION));
            case 's' -> sign();
            case 'c' -> clear();
            default -> {
                if (Character.isDigit(key)) {
                    digit(key);
                }
            }
        }
    }

    @Override
    public boolean type(final char letter) {
        final char key = letter == '*' ? TIMES : letter == ',' ? '.' : Character.toLowerCase(letter);
        if (Character.isDigit(key) || ".+-x/=%c".indexOf(key) >= 0) {
            press(key);
            return true;
        }
        return false;
    }

    @Override
    public boolean erase() {
        if (entry.isEmpty()) {
            return false;
        }
        entry = entry.substring(0, entry.length() - 1);
        if ("-".equals(entry) || entry.isEmpty()) {
            entry = "";
            shown = BigDecimal.ZERO;
        }
        return true;
    }

    @Override
    public boolean enter() {
        equal();
        return true;
    }

    @Override
    public boolean back() {
        return false;
    }

    private void digit(final char key) {
        if (broken) {
            clearAll();
        }
        final int digits = (int) entry.chars().filter(Character::isDigit).count();
        if (digits >= MOST_DIGITS) {
            return;
        }
        entry = "0".equals(entry) ? String.valueOf(key) : "-0".equals(entry) ? "-" + key : entry + key;
    }

    private void point() {
        if (broken) {
            clearAll();
        }
        if (entry.isEmpty()) {
            entry = "0";
        }
        if (entry.indexOf('.') < 0) {
            entry += ".";
        }
    }

    private void sign() {
        if (entry.isEmpty()) {
            shown = shown.negate();
        } else {
            entry = entry.startsWith("-") ? entry.substring(1) : "-" + entry;
        }
    }

    /* An operation: whatever was put aside that comes before it is done; pressed after another, it takes its place. */
    private void operation(final char key) {
        if (broken) {
            return;
        }
        if (entry.isEmpty() && pressed != null) {
            operations.pop();
            numbers.pop();
        }
        numbers.push(value());
        while (!operations.isEmpty() && !broken && rank(operations.peek()) >= rank(key)) {
            reduce();
        }
        if (broken) {
            return;
        }
        shown = numbers.peek() == null ? BigDecimal.ZERO : numbers.peek();
        operations.push(key);
        pressed = key;
        entry = "";
        lastOperation = null;
    }

    private void equal() {
        if (broken) {
            return;
        }
        if (operations.isEmpty()) {
            if (lastOperation != null) {
                put(done(value(), lastNumber, lastOperation));
            }
            return;
        }
        lastOperation = operations.peek();
        lastNumber = value();
        numbers.push(lastNumber);
        while (!operations.isEmpty() && !broken) {
            reduce();
        }
        final BigDecimal result = numbers.isEmpty() ? BigDecimal.ZERO : numbers.pop();
        numbers.clear();
        put(result);
    }

    /* C takes the number typed away; AC everything. */
    private void clear() {
        if (!entry.isEmpty() && !broken) {
            entry = "";
            shown = BigDecimal.ZERO;
            return;
        }
        clearAll();
    }

    private void clearAll() {
        entry = "";
        shown = BigDecimal.ZERO;
        numbers.clear();
        operations.clear();
        pressed = null;
        lastOperation = null;
        broken = false;
    }

    /* Does the operation put aside last on the two numbers put aside last. */
    private void reduce() {
        final BigDecimal right = numbers.pop();
        final BigDecimal left = numbers.pop();
        numbers.push(done(left, right, operations.pop()));
    }

    private BigDecimal done(final BigDecimal left, final BigDecimal right, final char operation) {
        return switch (operation) {
            case PLUS -> left.add(right, PRECISION);
            case MINUS -> left.subtract(right, PRECISION);
            case TIMES -> left.multiply(right, PRECISION);
            default -> {
                if (right.signum() == 0) {
                    broken = true;
                    yield BigDecimal.ZERO;
                }
                yield left.divide(right, PRECISION);
            }
        };
    }

    /* Shows {@code result}, which the next operation starts from. */
    private void put(final BigDecimal result) {
        shown = result;
        entry = "";
        pressed = null;
    }

    private BigDecimal value() {
        return entry.isEmpty() ? shown : new BigDecimal(entry.endsWith(".") ? entry + "0" : entry);
    }

    private static int rank(final char operation) {
        return operation == TIMES || operation == OVER ? 1 : 0;
    }

    /* A result as it is shown: nine digits of it, its thousands parted, or with a power of ten where it has none. */
    private static String written(final BigDecimal number) {
        final BigDecimal size = number.abs();
        if (size.signum() != 0 && (size.compareTo(LARGE) > 0 || size.compareTo(SMALL) < 0)) {
            return String.format(Locale.ROOT, "%.5e", number).replaceAll("0+e", "e").replace(".e", "e")
                    .replace("e+0", "e").replace("e+", "e").replace("e-0", "e-");
        }
        final int whole = Math.max(1, size.precision() - size.scale());
        final BigDecimal cut = number.setScale(Math.max(0, MOST_DIGITS - whole), RoundingMode.HALF_UP)
                .stripTrailingZeros();
        final String plain = cut.signum() == 0 ? "0" : cut.toPlainString();
        final int point = plain.indexOf('.');
        return point < 0 ? grouped(plain) : grouped(plain.substring(0, point)) + plain.substring(point);
    }

    /* The thousands of a whole number parted by commas, its sign kept. */
    private static String grouped(final String whole) {
        final boolean negative = whole.startsWith("-");
        final String digits = negative ? whole.substring(1) : whole;
        final StringBuilder out = new StringBuilder();
        for (int n = 0; n < digits.length(); n++) {
            if (n > 0 && (digits.length() - n) % 3 == 0) {
                out.append(',');
            }
            out.append(digits.charAt(n));
        }
        return negative ? "-" + out : out.toString();
    }
}
