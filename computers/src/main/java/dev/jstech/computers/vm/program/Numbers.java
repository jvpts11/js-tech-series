/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.listing.Opcode;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * Arithmetic on the values a running program holds.
 *
 * <p>The compiler already put a conversion wherever one was needed, so the two sides of an operation
 * arrive as the same kind of number and nothing here has to widen anything. What it does have to do
 * is give back the same kind it was given, so an int divided by an int stays an int, whole and
 * rounded towards zero, as the language says.
 */
@TextHolder
public final class Numbers {

    private static final TextKey NOT_FOR_REALS = TextKey.of("jsc.vm.numbers.not_for_reals",
            "%s does not apply to a real number");
    private static final TextKey DIVIDED_BY_ZERO = TextKey.of("jsc.vm.numbers.divided_by_zero", "divided by zero");
    private static final TextKey REMAINDER_BY_ZERO = TextKey.of("jsc.vm.numbers.remainder_by_zero",
            "took the remainder of a division by zero");

    private Numbers() {
    }

    /** Applies a two-sided operation. */
    public static Object apply(final Opcode opcode, final Object left, final Object right, final int line) {
        if (opcode == Opcode.SHL || opcode == Opcode.SHR) {
            return shift(opcode, left, right);
        }
        if (left instanceof Boolean first && right instanceof Boolean second) {
            return switch (opcode) {
                case AND -> first && second;
                case OR -> first || second;
                default -> first ^ second;
            };
        }
        if (left instanceof Double || right instanceof Double) {
            return real(opcode, toDouble(left), toDouble(right), line);
        }
        if (left instanceof Float || right instanceof Float) {
            return (float) real(opcode, toDouble(left), toDouble(right), line);
        }
        if (left instanceof Long || right instanceof Long) {
            return whole(opcode, toLong(left), toLong(right), line);
        }
        return (int) whole(opcode, toLong(left), toLong(right), line);
    }

    private static double real(final Opcode opcode, final double left, final double right, final int line) {
        return switch (opcode) {
            case ADD -> left + right;
            case SUB -> left - right;
            case MUL -> left * right;
            case DIV -> divide(left, right, line);
            case REM -> remainder(left, right, line);
            default -> throw new Halt(Halt.Reason.NO_SUCH_MEMBER, line, NOT_FOR_REALS.with(opcode.text()));
        };
    }

    private static long whole(final Opcode opcode, final long left, final long right, final int line) {
        return switch (opcode) {
            case ADD -> left + right;
            case SUB -> left - right;
            case MUL -> left * right;
            case DIV -> divideWhole(left, right, line);
            case REM -> remainderWhole(left, right, line);
            case AND -> left & right;
            case OR -> left | right;
            case XOR -> left ^ right;
            case SHL -> left << right;
            default -> left >> right;
        };
    }

    /*
     * A shift is of the kind of its left side alone, whatever kind of number says how far, and it takes only the low
     * bits of that count, as C# does: five of them for an int, six for a long. So 1 << 32 is 1 rather than 0, and an
     * int shifted by a long is still an int.
     */
    private static Object shift(final Opcode opcode, final Object left, final Object right) {
        final long by = toLong(right);
        if (left instanceof Long value) {
            final int count = (int) (by & 63);
            return opcode == Opcode.SHL ? value << count : value >> count;
        }
        final int value = (int) toLong(left);
        final int count = (int) (by & 31);
        return opcode == Opcode.SHL ? value << count : value >> count;
    }

    private static double divide(final double left, final double right, final int line) {
        if (right == 0) {
            throw new Halt(Halt.Reason.DIVIDE_BY_ZERO, line, DIVIDED_BY_ZERO.text());
        }
        return left / right;
    }

    private static double remainder(final double left, final double right, final int line) {
        if (right == 0) {
            throw new Halt(Halt.Reason.DIVIDE_BY_ZERO, line, REMAINDER_BY_ZERO.text());
        }
        return left % right;
    }

    private static long divideWhole(final long left, final long right, final int line) {
        if (right == 0) {
            throw new Halt(Halt.Reason.DIVIDE_BY_ZERO, line, DIVIDED_BY_ZERO.text());
        }
        return left / right;
    }

    private static long remainderWhole(final long left, final long right, final int line) {
        if (right == 0) {
            throw new Halt(Halt.Reason.DIVIDE_BY_ZERO, line, REMAINDER_BY_ZERO.text());
        }
        return left % right;
    }

    /** Which of two numbers is the greater, as a comparison gives back. */
    public static int compare(final Object left, final Object right) {
        if (floating(left, right)) {
            return Double.compare(toDouble(left), toDouble(right));
        }
        return Long.compare(toLong(left), toLong(right));
    }

    /*
     * The comparisons a program writes, as IEEE 754 has them for floating numbers: each is false when either
     * side is NaN, and -0.0 is 0.0. The total order above puts NaN past everything, which no comparison may.
     */

    /** Whether {@code left} is {@code right}. */
    public static boolean equal(final Object left, final Object right) {
        return floating(left, right) ? toDouble(left) == toDouble(right) : toLong(left) == toLong(right);
    }

    /** Whether {@code left} is below {@code right}. */
    public static boolean less(final Object left, final Object right) {
        return floating(left, right) ? toDouble(left) < toDouble(right) : toLong(left) < toLong(right);
    }

    /** Whether {@code left} is above {@code right}. */
    public static boolean greater(final Object left, final Object right) {
        return floating(left, right) ? toDouble(left) > toDouble(right) : toLong(left) > toLong(right);
    }

    /** Whether {@code left} is below or at {@code right}. */
    public static boolean atMost(final Object left, final Object right) {
        return floating(left, right) ? toDouble(left) <= toDouble(right) : toLong(left) <= toLong(right);
    }

    /** Whether {@code left} is above or at {@code right}. */
    public static boolean atLeast(final Object left, final Object right) {
        return floating(left, right) ? toDouble(left) >= toDouble(right) : toLong(left) >= toLong(right);
    }

    /** The same number with its sign turned round. */
    public static Object negate(final Object value) {
        if (value instanceof Double real) {
            return -real;
        }
        if (value instanceof Float real) {
            return -real;
        }
        if (value instanceof Long whole) {
            return -whole;
        }
        return -toInt(value);
    }

    /** Every bit of a whole number turned round. */
    public static Object complement(final Object value) {
        if (value instanceof Long whole) {
            return ~whole;
        }
        return ~toInt(value);
    }

    /** The value as a whole number that fits in four bytes. */
    public static int toInt(final Object value) {
        if (value instanceof Character letter) {
            return letter;
        }
        return value instanceof Number number ? number.intValue() : 0;
    }

    /** The value as a whole number that fits in eight. */
    public static long toLong(final Object value) {
        if (value instanceof Character letter) {
            return letter;
        }
        return value instanceof Number number ? number.longValue() : 0;
    }

    /** The value as a four-byte real. */
    public static float toFloat(final Object value) {
        if (value instanceof Character letter) {
            return letter;
        }
        return value instanceof Number number ? number.floatValue() : 0;
    }

    /** The value as an eight-byte real. */
    public static double toDouble(final Object value) {
        if (value instanceof Character letter) {
            return letter;
        }
        return value instanceof Number number ? number.doubleValue() : 0;
    }

    /* Whether either side is a floating number, which compares as IEEE 754 has it. */
    private static boolean floating(final Object left, final Object right) {
        return left instanceof Double || right instanceof Double || left instanceof Float || right instanceof Float;
    }
}
