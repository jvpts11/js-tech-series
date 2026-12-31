/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.system.IPureContext;
import dev.jstech.computers.vm.system.IPureFunction;
import dev.jstech.computers.vm.system.IntrinsicRegistry;
import dev.jstech.computers.vm.system.IntrinsicTypes;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Locale;
import java.util.function.DoubleUnaryOperator;

/** What the language does with numbers: the arithmetic of Math, reading a value out of text, and counting ticks. */
@TextHolder
final class NumberFunctions {

    private static final String MATH = "Math";
    private static final String CONVERT = "Convert";
    private static final String TEXT = IntrinsicTypes.TEXT;
    private static final String WHOLE = "int";
    private static final String REAL = "double";
    private static final String FLAG = "bool";
    private static final TextKey NOT_A_NUMBER = TextKey.of("jsc.vm.number_functions.not_a_number",
            "'%s' is not a number");
    private static final TextKey NOT_A_TRUTH = TextKey.of("jsc.vm.number_functions.not_a_truth",
            "'%s' is not true or false");
    private static final TextKey NO_SUCH_BASE = TextKey.of("jsc.vm.number_functions.no_such_base",
            "there is no base %s; a number is written in a base from 2 to 36");

    private NumberFunctions() {
    }

    static void register(final IntrinsicRegistry.Builder registry) {
        /*
         * The whole-number form of each and its real-number form share one function, which answers by what it was
         * actually handed: a real value is answered as a real.
         */
        registry.onType(MATH, "Abs", WHOLE, NumberFunctions::abs, WHOLE);
        registry.onType(MATH, "Abs", REAL, NumberFunctions::abs, REAL);
        registry.onType(MATH, "Min", WHOLE, NumberFunctions::min, WHOLE, WHOLE);
        registry.onType(MATH, "Min", REAL, NumberFunctions::min, REAL, REAL);
        registry.onType(MATH, "Max", WHOLE, NumberFunctions::max, WHOLE, WHOLE);
        registry.onType(MATH, "Max", REAL, NumberFunctions::max, REAL, REAL);
        registry.onType(MATH, "Clamp", WHOLE, NumberFunctions::clamp, WHOLE, WHOLE, WHOLE);
        registry.onType(MATH, "Clamp", REAL, NumberFunctions::clamp, REAL, REAL, REAL);
        registry.onType(MATH, "Floor", REAL, (context, target, arguments, line) ->
                Math.floor(Numbers.toDouble(arguments[0])), REAL);
        registry.onType(MATH, "Ceil", REAL, (context, target, arguments, line) ->
                Math.ceil(Numbers.toDouble(arguments[0])), REAL);
        registry.onType(MATH, "Round", REAL, (context, target, arguments, line) ->
                (double) Math.round(Numbers.toDouble(arguments[0])), REAL);
        registry.onType(MATH, "Sqrt", REAL, (context, target, arguments, line) ->
                Math.sqrt(Numbers.toDouble(arguments[0])), REAL);
        registry.onType(MATH, "Pow", REAL, (context, target, arguments, line) ->
                Math.pow(Numbers.toDouble(arguments[0]), Numbers.toDouble(arguments[1])), REAL, REAL);
        of("Sin", Math::sin, registry);
        of("Cos", Math::cos, registry);
        of("Tan", Math::tan, registry);
        of("Asin", Math::asin, registry);
        of("Acos", Math::acos, registry);
        of("Atan", Math::atan, registry);
        of("Exp", Math::exp, registry);
        of("Log", Math::log, registry);
        of("Log10", Math::log10, registry);
        registry.onType(MATH, "Atan2", REAL, (context, target, arguments, line) ->
                Math.atan2(Numbers.toDouble(arguments[0]), Numbers.toDouble(arguments[1])), REAL, REAL);

        registry.onType(CONVERT, "ToInt", WHOLE, (context, target, arguments, line) ->
                number("ToInt", String.valueOf(arguments[0]), line), TEXT);
        registry.onType(CONVERT, "ToLong", "long", (context, target, arguments, line) ->
                number("ToLong", String.valueOf(arguments[0]), line), TEXT);
        registry.onType(CONVERT, "ToFloat", "float", (context, target, arguments, line) ->
                number("ToFloat", String.valueOf(arguments[0]), line), TEXT);
        registry.onType(CONVERT, "ToDouble", REAL, (context, target, arguments, line) ->
                number("ToDouble", String.valueOf(arguments[0]), line), TEXT);
        registry.onType(CONVERT, "ToBool", FLAG, (context, target, arguments, line) ->
                truth(String.valueOf(arguments[0]), line), TEXT);
        registry.onType(CONVERT, "ToString", TEXT, (context, target, arguments, line) ->
                context.text(String.valueOf(arguments[0]), line), "object");
        registry.onType(CONVERT, "ToString", TEXT, (context, target, arguments, line) ->
                context.text(inBase(Numbers.toInt(arguments[0]), Numbers.toInt(arguments[1]), line), line),
                WHOLE, WHOLE);
        // Text that is not a number gives the value handed to fall back on, rather than stopping the program.
        registry.onType(CONVERT, "ToInt", WHOLE, (context, target, arguments, line) -> {
            try {
                return Integer.parseInt(String.valueOf(arguments[0]).trim());
            } catch (final NumberFormatException notANumber) {
                return Numbers.toInt(arguments[1]);
            }
        }, TEXT, WHOLE);
        /*
         * The value goes out sideways and the answer says whether it is worth anything: a program asking again is a
         * program that never stopped on a mistyped line.
         */
        registry.onType(CONVERT, "TryInt", FLAG, attempt((text, line) -> Integer.parseInt(text.trim()), 0),
                TEXT, "out int");
        registry.onType(CONVERT, "TryLong", FLAG, attempt((text, line) -> Long.parseLong(text.trim()), 0L),
                TEXT, "out long");
        registry.onType(CONVERT, "TryDouble", FLAG, attempt((text, line) -> Double.parseDouble(text.trim()), 0.0d),
                TEXT, "out double");
        registry.onType(CONVERT, "TryBool", FLAG, attempt(NumberFunctions::truth, false), TEXT, "out bool");

        registry.onType("Time", "Ticks", "long", (context, target, arguments, line) ->
                Numbers.toLong(arguments[0]) * 20L, WHOLE);
    }

    /* Declares a function of one real number that gives another. */
    private static void of(final String name, final DoubleUnaryOperator function,
                           final IntrinsicRegistry.Builder registry) {
        registry.onType(MATH, name, REAL, (context, target, arguments, line) ->
                function.applyAsDouble(Numbers.toDouble(arguments[0])), REAL);
    }

    /** The number {@code text} says, read the way {@code name} (ToInt, ToLong, ToFloat, ToDouble) asks, or a halt. */
    static Object number(final String name, final String text, final int line) {
        try {
            return switch (name) {
                case "ToInt" -> Integer.parseInt(text.trim());
                case "ToLong" -> Long.parseLong(text.trim());
                case "ToFloat" -> Float.parseFloat(text.trim());
                case "ToDouble" -> Double.parseDouble(text.trim());
                default -> throw new Halt(Halt.Reason.NO_SUCH_MEMBER, line, FieldAccess.HAS_NO.with(CONVERT, name));
            };
        } catch (final NumberFormatException notANumber) {
            throw new Halt(Halt.Reason.BAD_CAST, line, NOT_A_NUMBER.with(text), Halt.Thrown.FORMAT);
        }
    }

    /**
     * A whole number written in {@code base}, from 2 to 36 with the letters after the digits, as C's itoa writes it:
     * signed in base ten, and in every other base the number's own 32 bits read as never below zero, so -1 in
     * hexadecimal is ffffffff.
     */
    private static String inBase(final int value, final int base, final int line) {
        if (base < Character.MIN_RADIX || base > Character.MAX_RADIX) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NO_SUCH_BASE.with(base));
        }
        return base == 10 ? Integer.toString(value) : Long.toString(Integer.toUnsignedLong(value), base);
    }

    /** What a line says when it is asked for yes or no: the usual spellings of either, or a halt. */
    static boolean truth(final String text, final int line) {
        return switch (text.trim().toLowerCase(Locale.ROOT)) {
            case "true", "yes", "y", "on", "1" -> true;
            case "false", "no", "n", "off", "0" -> false;
            default -> throw new Halt(Halt.Reason.BAD_CAST, line, NOT_A_TRUTH.with(text), Halt.Thrown.FORMAT);
        };
    }

    private static IPureFunction attempt(final IReading reading, final Object none) {
        return (context, target, arguments, line) -> {
            try {
                arguments[1] = reading.read(String.valueOf(arguments[0]), line);
                return true;
            } catch (final NumberFormatException | Halt notAValue) {
                arguments[1] = none;
                return false;
            }
        };
    }

    private static Object abs(final IPureContext context, final Object target, final Object[] arguments,
                              final int line) {
        final Object first = arguments[0];
        return isReal(first) ? (Object) Math.abs(Numbers.toDouble(first)) : (Object) Math.abs(Numbers.toInt(first));
    }

    private static Object min(final IPureContext context, final Object target, final Object[] arguments,
                              final int line) {
        return isReal(arguments[0])
                ? (Object) Math.min(Numbers.toDouble(arguments[0]), Numbers.toDouble(arguments[1]))
                : (Object) Math.min(Numbers.toInt(arguments[0]), Numbers.toInt(arguments[1]));
    }

    private static Object max(final IPureContext context, final Object target, final Object[] arguments,
                              final int line) {
        return isReal(arguments[0])
                ? (Object) Math.max(Numbers.toDouble(arguments[0]), Numbers.toDouble(arguments[1]))
                : (Object) Math.max(Numbers.toInt(arguments[0]), Numbers.toInt(arguments[1]));
    }

    private static Object clamp(final IPureContext context, final Object target, final Object[] arguments,
                                final int line) {
        return isReal(arguments[0])
                ? (Object) Math.min(Math.max(Numbers.toDouble(arguments[0]), Numbers.toDouble(arguments[1])),
                        Numbers.toDouble(arguments[2]))
                : (Object) Math.min(Math.max(Numbers.toInt(arguments[0]), Numbers.toInt(arguments[1])),
                        Numbers.toInt(arguments[2]));
    }

    private static boolean isReal(final Object value) {
        return value instanceof Double || value instanceof Float;
    }

    @FunctionalInterface
    private interface IReading {
        Object read(String text, int line);
    }
}
