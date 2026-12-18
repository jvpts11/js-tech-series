/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.List;
import java.util.Map;

/**
 * Writes a program's value as JSON, for {@code Json.Stringify} (computers/docs/design/internet.md): text quoted,
 * numbers and truths as they are, a list or an array as a JSON array, a map as a JSON object by its keys, a value read
 * with {@code Json.Parse} as the JSON it was, and any other object as a JSON object of its fields.
 */
final class JsonWriter {

    /** How deep values may sit inside one another; past it the value holds itself, and writing it would never end. */
    static final int MOST_DEPTH = 64;
    /* A whole number as large as a real one holds exactly, beyond which a number is written as a real one. */
    private static final double EXACT = 1e15;
    private static final String HEX = "0123456789abcdef";

    private JsonWriter() {
    }

    /** Thrown when a value sits deeper than {@link #MOST_DEPTH}, as one that holds itself does. */
    static final class TooDeep extends RuntimeException {

        TooDeep() {
            super(null, null, false, false);
        }
    }

    /** The value written as JSON. */
    static String write(final Object value) {
        final StringBuilder out = new StringBuilder();
        write(out, value, 0);
        return out.toString();
    }

    private static void write(final StringBuilder out, final Object value, final int depth) {
        if (depth > MOST_DEPTH) {
            throw new TooDeep();
        }
        switch (value) {
            case null -> out.append("null");
            case String text -> quote(out, text);
            case Character letter -> quote(out, String.valueOf(letter));
            case Boolean truth -> out.append(truth);
            case Double real -> number(out, real);
            case Float real -> number(out, real.doubleValue());
            case Number whole -> out.append(whole.longValue());
            case Values.ListValue list -> items(out, list.items(), depth);
            case Values.Arr array -> array(out, array, depth);
            case Values.MapValue map -> entries(out, map.entries(), depth);
            case Values.Obj object -> object(out, object, depth);
            default -> quote(out, String.valueOf(value));
        }
    }

    private static void items(final StringBuilder out, final List<?> items, final int depth) {
        out.append('[');
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            write(out, items.get(i), depth + 1);
        }
        out.append(']');
    }

    private static void array(final StringBuilder out, final Values.Arr array, final int depth) {
        out.append('[');
        for (int i = 0; i < array.length(); i++) {
            if (i > 0) {
                out.append(',');
            }
            write(out, array.get(i, 0), depth + 1);
        }
        out.append(']');
    }

    /* An object of named values: a map's keys written as text, an object's fields by their names. */
    private static void entries(final StringBuilder out, final Map<?, ?> entries, final int depth) {
        out.append('{');
        boolean first = true;
        for (final Map.Entry<?, ?> entry : entries.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            quote(out, String.valueOf(entry.getKey()));
            out.append(':');
            write(out, entry.getValue(), depth + 1);
        }
        out.append('}');
    }

    /* A value read from JSON as what it was; any other object as the object of its fields. */
    private static void object(final StringBuilder out, final Values.Obj object, final int depth) {
        if (!JsonFunctions.TYPE.equals(object.type())) {
            entries(out, object.all(), depth);
            return;
        }
        final String held = object.get(JsonFunctions.KIND) instanceof String kind ? heldIn(kind) : null;
        if (held == null) {
            out.append("null");
        } else {
            write(out, object.get(held), depth + 1);
        }
    }

    /* The field a value read from JSON keeps what it is in, by its kind; null for JSON's null. */
    private static String heldIn(final String kind) {
        return switch (kind) {
            case JsonFunctions.OBJECT -> JsonFunctions.FIELDS;
            case JsonFunctions.ARRAY -> JsonFunctions.ITEMS;
            case JsonFunctions.STRING -> JsonFunctions.TEXT;
            case JsonFunctions.NUMBER -> JsonFunctions.VALUE;
            case JsonFunctions.BOOL -> JsonFunctions.TRUTH;
            default -> null;
        };
    }

    /* A real number as JSON writes it: a whole one without its point, one JSON cannot hold as null. */
    private static void number(final StringBuilder out, final double real) {
        if (Double.isNaN(real) || Double.isInfinite(real)) {
            out.append("null");
        } else if (real == Math.rint(real) && Math.abs(real) < EXACT) {
            out.append((long) real);
        } else {
            out.append(real);
        }
    }

    private static void quote(final StringBuilder out, final String text) {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                default -> {
                    if (c < 0x20) {
                        // A control character below space: its two hex digits, the first of them 0 or 1.
                        out.append("\\u00").append(HEX.charAt(c >> 4)).append(HEX.charAt(c & 0xF));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
    }
}
