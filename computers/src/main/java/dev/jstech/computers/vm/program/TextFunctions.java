/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.system.IPureContext;
import dev.jstech.computers.vm.system.IntrinsicRegistry;
import dev.jstech.computers.vm.system.IntrinsicTypes;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Locale;

/** What the language does with text, joining it, cutting it, searching it and changing it, and with one character. */
@TextHolder
final class TextFunctions {

    private static final String TEXT = IntrinsicTypes.TEXT;
    /** A single character, whose type is only reached for what the language says about one. */
    private static final String CHAR = "char";
    private static final TextKey NO_START = TextKey.of("jsc.vm.text_functions.no_start",
            "there is no place %s to start from in a string of %s");
    private static final TextKey NO_RUN = TextKey.of("jsc.vm.text_functions.no_run",
            "there are no %s characters from place %s in a string of %s");
    private static final TextKey NOT_A_HOLE = TextKey.of("jsc.vm.text_functions.not_a_hole",
            "'%s' is no printf hole this machine writes");

    private TextFunctions() {
    }

    static void register(final IntrinsicRegistry.Builder registry) {
        // Joining is written by the compiler for "+" on text, with whatever the two sides are.
        registry.onType(TEXT, "Concat", TEXT, (context, target, arguments, line) ->
                context.text(String.valueOf(arguments[0]) + String.valueOf(arguments[1]), line), "T", "U");
        // Written by the compiler where a character is joined to text, since a character runs as its number.
        registry.onType(TEXT, "FromChar", TEXT, (context, target, arguments, line) ->
                context.text(String.valueOf((char) Numbers.toInt(arguments[0])), line), "char");
        // Written by the compiler for a printf hole with a width, a precision, flags or a base.
        registry.onType(TEXT, "Printf", TEXT, TextFunctions::printf, TEXT, "object");
        // Character by character, and only which way it goes: -1, 0 or 1, whatever the difference was.
        registry.onType(TEXT, "Compare", "int", (context, target, arguments, line) -> {
            final String one = String.valueOf(arguments[0]);
            final String other = String.valueOf(arguments[1]);
            context.worked(Math.min(one.length(), other.length()), line);
            return Integer.signum(one.compareTo(other));
        }, TEXT, TEXT);
        registry.onType(CHAR, "ToUpper", CHAR, (context, target, arguments, line) ->
                Character.toUpperCase(letter(arguments[0])), CHAR);
        registry.onType(CHAR, "ToLower", CHAR, (context, target, arguments, line) ->
                Character.toLowerCase(letter(arguments[0])), CHAR);
        registry.onType(CHAR, "IsDigit", "bool", (context, target, arguments, line) ->
                Character.isDigit(letter(arguments[0])), CHAR);
        registry.onType(CHAR, "IsLetter", "bool", (context, target, arguments, line) ->
                Character.isLetter(letter(arguments[0])), CHAR);
        registry.onType(CHAR, "IsWhiteSpace", "bool", (context, target, arguments, line) ->
                Character.isWhitespace(letter(arguments[0])), CHAR);
        registry.onType(TEXT, "Format", TEXT, TextFunctions::format, TEXT, "object");
        registry.onType(TEXT, "Format", TEXT, TextFunctions::format, TEXT, "object", "object");
        registry.onObject(TEXT, "Substring", TEXT, TextFunctions::substring, "int");
        registry.onObject(TEXT, "Substring", TEXT, TextFunctions::substring, "int", "int");
        registry.onObject(TEXT, "IndexOf", "int", TextFunctions::placeOf, TEXT);
        registry.onObject(TEXT, "Contains", "bool", (context, target, arguments, line) ->
                placeOf(context, target, arguments, line) >= 0, TEXT);
        registry.onObject(TEXT, "StartsWith", "bool", (context, target, arguments, line) -> {
            final String start = String.valueOf(arguments[0]);
            context.worked(start.length(), line);
            return String.valueOf(target).startsWith(start);
        }, TEXT);
        registry.onObject(TEXT, "EndsWith", "bool", (context, target, arguments, line) -> {
            final String end = String.valueOf(arguments[0]);
            context.worked(end.length(), line);
            return String.valueOf(target).endsWith(end);
        }, TEXT);
        registry.onObject(TEXT, "ToUpper", TEXT, (context, target, arguments, line) ->
                context.text(String.valueOf(target).toUpperCase(Locale.ROOT), line));
        registry.onObject(TEXT, "ToLower", TEXT, (context, target, arguments, line) ->
                context.text(String.valueOf(target).toLowerCase(Locale.ROOT), line));
        registry.onObject(TEXT, "Trim", TEXT, (context, target, arguments, line) ->
                context.text(String.valueOf(target).strip(), line));
        registry.onObject(TEXT, "Replace", TEXT, TextFunctions::replace, TEXT, TEXT);
        registry.onObject(TEXT, "Split", "List<string>", TextFunctions::split, "char");
    }

    private static Object format(final IPureContext context, final Object target, final Object[] arguments,
                                 final int line) {
        final String pattern = String.valueOf(arguments[0]);
        final StringBuilder result = new StringBuilder(pattern.length());
        int at = 0;
        while (at < pattern.length()) {
            final int end = placeholderEnd(pattern, at, arguments.length - 1);
            if (end < 0) {
                result.append(pattern.charAt(at++));
                continue;
            }
            // What is inserted is never read again, so an argument that contains "{1}" keeps it as written.
            final int index = Integer.parseInt(pattern.substring(at + 1, end));
            final String inserted = String.valueOf(arguments[index + 1]);
            // Asked before each insert, so a pattern repeating a long argument stops the program, not the server.
            context.fitsText((long) result.length() + inserted.length(), line);
            result.append(inserted);
            at = end + 1;
        }
        return context.text(result.toString(), line);
    }

    /* Every {@code found} in the text made the other, once the program is sure it has room for what that makes. */
    private static Object replace(final IPureContext context, final Object target, final Object[] arguments,
                                  final int line) {
        final String text = String.valueOf(target);
        final String found = String.valueOf(arguments[0]);
        final String with = String.valueOf(arguments[1]);
        context.worked(2L * text.length() + found.length(), line);
        context.fitsText(replacedLength(text, found, with), line);
        return context.text(TextSearch.replace(text, found, with), line);
    }

    /* Where the text asked for first is in it, or -1. */
    private static int placeOf(final IPureContext context, final Object target, final Object[] arguments,
                               final int line) {
        final String text = String.valueOf(target);
        final String found = String.valueOf(arguments[0]);
        context.worked((long) text.length() + found.length(), line);
        return TextSearch.indexOf(text, found, 0);
    }

    /*
     * How long {@code text} comes out with every {@code found} made {@code with}, as Java replaces them: an empty one
     * is found before every letter and after the last.
     */
    private static long replacedLength(final String text, final String found, final String with) {
        final long count = found.isEmpty() ? text.length() + 1L : TextSearch.count(text, found);
        return text.length() + count * ((long) with.length() - found.length());
    }

    /* Where the closing brace is when a {n} naming one of the arguments starts at that place, otherwise -1. */
    private static int placeholderEnd(final String pattern, final int start, final int count) {
        if (pattern.charAt(start) != '{') {
            return -1;
        }
        int end = start + 1;
        while (end < pattern.length() && pattern.charAt(end) >= '0' && pattern.charAt(end) <= '9') {
            end++;
        }
        if (end == start + 1 || end >= pattern.length() || pattern.charAt(end) != '}' || end - start > 10) {
            return -1;
        }
        return Long.parseLong(pattern.substring(start + 1, end)) < count ? end : -1;
    }

    /** A character as it runs, which is its number, as the character it is. */
    private static char letter(final Object value) {
        return (char) Numbers.toInt(value);
    }

    /**
     * A value put in a printf hole the way C puts one. The hole was read when the program was compiled, so one that
     * does not read here was written by hand into a listing, and stops the program saying so.
     */
    private static Object printf(final IPureContext context, final Object target, final Object[] arguments,
                                 final int line) {
        final HoleFormat hole = HoleFormat.read(String.valueOf(arguments[0]));
        if (hole == null) {
            throw new Halt(Halt.Reason.REFUSED, line, NOT_A_HOLE.with(String.valueOf(arguments[0])),
                    Halt.Thrown.FORMAT);
        }
        return context.text(hole.apply(arguments[1]), line);
    }

    /**
     * The piece of a string a Substring asks for: from a place to the end, or so many characters from it.
     *
     * <p>The place and the count are checked against the string first, so a program asking for more than is there
     * stops with a message saying what it asked for, and never hands the runtime a range it cannot take.
     */
    private static Object substring(final IPureContext context, final Object target, final Object[] arguments,
                                    final int line) {
        final String value = String.valueOf(target);
        final int start = Numbers.toInt(arguments[0]);
        final boolean toEnd = arguments.length == 1;
        final long length = toEnd ? (long) value.length() - start : Numbers.toInt(arguments[1]);
        if (start < 0 || start > value.length() || length < 0 || start + length > value.length()) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, toEnd
                    ? NO_START.with(start, value.length())
                    : NO_RUN.with(length, start, value.length()));
        }
        return context.text(value.substring(start, (int) (start + length)), line);
    }

    private static Object split(final IPureContext context, final Object target, final Object[] arguments,
                                final int line) {
        final Values.ListValue made = new Values.ListValue();
        context.allocate(made, made.bytes(), line);
        // A char runs as its number: Split(' ') splits on the space, never on "32".
        final String on = arguments[0] instanceof CharSequence text ? text.toString()
                : String.valueOf(letter(arguments[0]));
        final String whole = String.valueOf(target);
        context.worked(whole.length(), line);
        // Each part is put on the heap as it is cut, so a text of nothing but breaks stops the program in time.
        int from = 0;
        for (int at = placeAfter(whole, on, from); at >= 0; at = placeAfter(whole, on, from)) {
            made.items().add(context.text(whole.substring(from, at), line));
            from = at + on.length();
        }
        made.items().add(context.text(whole.substring(from), line));
        context.resize(made, made.bytes(), line);
        return made;
    }

    /* Where the next break is; a break of no letters at all, which only a listing written by hand asks for, is none. */
    private static int placeAfter(final String text, final String on, final int from) {
        return on.isEmpty() ? -1 : TextSearch.indexOf(text, on, from);
    }
}
