/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import java.util.Locale;
import java.util.OptionalDouble;

/**
 * Works out a sum typed as words, as a system's search box answers one: numbers, {@code + - * / ^}, brackets and a
 * percentage, with the usual order between them. Anything else is no sum, and so is a lone number. Pure.
 */
public final class SumReader {

    private final String words;
    private int at;
    /* Whether anything was worked out, rather than a number read. */
    private boolean worked;

    private static final int DEEPEST = 32;

    private SumReader(final String words) {
        this.words = words;
    }

    /** What {@code words} come to, or nothing when they are no sum, or one with no answer. */
    public static OptionalDouble of(final String words) {
        final SumReader reader = new SumReader(words.replace(" ", "").replace(',', '.'));
        try {
            final double answer = reader.sum(0);
            return reader.worked && reader.at == reader.words.length() && Double.isFinite(answer)
                    ? OptionalDouble.of(answer) : OptionalDouble.empty();
        } catch (final NumberFormatException noSum) {
            return OptionalDouble.empty();
        }
    }

    /** An answer as it is read: with no decimals where it has none, else with as many as say something. */
    public static String written(final double answer) {
        if (answer == Math.rint(answer) && Math.abs(answer) < 1.0e15) {
            return String.format(Locale.ROOT, "%.0f", answer);
        }
        final String many = String.format(Locale.ROOT, "%.8f", answer);
        return many.replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private double sum(final int deep) {
        double left = this.product(deep);
        while (this.next('+') || this.next('-')) {
            final boolean more = this.words.charAt(this.at++) == '+';
            final double right = this.product(deep);
            left = more ? left + right : left - right;
            this.worked = true;
        }
        return left;
    }

    private double product(final int deep) {
        double left = this.power(deep);
        while (this.next('*') || this.next('/')) {
            final boolean more = this.words.charAt(this.at++) == '*';
            final double right = this.power(deep);
            left = more ? left * right : left / right;
            this.worked = true;
        }
        return left;
    }

    private double power(final int deep) {
        final double base = this.one(deep);
        if (!this.next('^')) {
            return base;
        }
        this.at++;
        this.worked = true;
        return Math.pow(base, this.power(this.deeper(deep)));
    }

    private double one(final int deep) {
        if (this.next('-')) {
            this.at++;
            return -this.one(this.deeper(deep));
        }
        final double value;
        if (this.next('(')) {
            this.at++;
            value = this.sum(this.deeper(deep));
            if (!this.next(')')) {
                throw new NumberFormatException("an open bracket");
            }
            this.at++;
        } else {
            final int from = this.at;
            while (this.at < this.words.length() && (Character.isDigit(this.words.charAt(this.at))
                    || this.words.charAt(this.at) == '.')) {
                this.at++;
            }
            value = Double.parseDouble(this.words.substring(from, this.at));
        }
        if (this.next('%')) {
            this.at++;
            this.worked = true;
            return value / 100.0;
        }
        return value;
    }

    private int deeper(final int deep) {
        if (deep >= DEEPEST) {
            throw new NumberFormatException("too deep");
        }
        return deep + 1;
    }

    private boolean next(final char sign) {
        return this.at < this.words.length() && this.words.charAt(this.at) == sign;
    }
}
