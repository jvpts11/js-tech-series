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
import java.util.function.LongConsumer;

/**
 * Writes a program's value as JSON, for {@code Json.Stringify} (computers/docs/design/internet.md): text quoted,
 * numbers and truths as they are, a list or an array as a JSON array, a map as a JSON object by its keys, a value read
 * with {@code Json.Parse} as the JSON it was, and any other object as a JSON object of its fields.
 */
final class JsonWriter {

    private final StringBuilder out = new StringBuilder();
    /* Told how many letters are written as they grow, to stop a value the program has no room for in time. */
    private final LongConsumer room;
    private int asked;

    /** How deep values may sit inside one another; past it the value holds itself, and writing it would never end. */
    static final int MOST_DEPTH = 64;
    /* A whole number as large as a real one holds exactly, beyond which a number is written as a real one. */
    private static final double EXACT = 1e15;
    private static final String HEX = "0123456789abcdef";
    /* How many letters are written between one asking of the room there is and the next. */
    private static final int ASKED_EVERY = 4_096;

    private JsonWriter(final LongConsumer room) {
        this.room = room;
    }

    /** Thrown when a value sits deeper than {@link #MOST_DEPTH}, as one that holds itself does. */
    static final class TooDeep extends RuntimeException {

        TooDeep() {
            super(null, null, false, false);
        }
    }

    /**
     * The value written as JSON; {@code room} is told how many letters there are as they are written, and stops the
     * writing by throwing. A list that holds another twice, which holds a third twice, and so on, is a short program
     * and an endless text.
     */
    static String write(final Object value, final LongConsumer room) {
        final JsonWriter writer = new JsonWriter(room);
        writer.write(value, 0);
        return writer.out.toString();
    }

    private void write(final Object value, final int depth) {
        if (depth > MOST_DEPTH) {
            throw new TooDeep();
        }
        if (this.out.length() - this.asked >= ASKED_EVERY) {
            this.asked = this.out.length();
            this.room.accept(this.asked);
        }
        switch (value) {
            case null -> this.out.append("null");
            case String text -> this.quote(text);
            case Character letter -> this.quote(String.valueOf(letter));
            case Boolean truth -> this.out.append(truth);
            case Double real -> this.number(real);
            case Float real -> this.number(real.doubleValue());
            case Number whole -> this.out.append(whole.longValue());
            case Values.ListValue list -> this.items(list.items(), depth);
            case Values.Arr array -> this.array(array, depth);
            case Values.MapValue map -> this.entries(map.entries(), depth);
            case Values.Obj object -> this.object(object, depth);
            default -> this.quote(String.valueOf(value));
        }
    }

    private void items(final List<?> items, final int depth) {
        this.out.append('[');
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                this.out.append(',');
            }
            this.write(items.get(i), depth + 1);
        }
        this.out.append(']');
    }

    private void array(final Values.Arr array, final int depth) {
        this.out.append('[');
        for (int i = 0; i < array.length(); i++) {
            if (i > 0) {
                this.out.append(',');
            }
            this.write(array.get(i, 0), depth + 1);
        }
        this.out.append(']');
    }

    /* An object of named values: a map's keys written as text, an object's fields by their names. */
    private void entries(final Map<?, ?> entries, final int depth) {
        this.out.append('{');
        boolean first = true;
        for (final Map.Entry<?, ?> entry : entries.entrySet()) {
            if (!first) {
                this.out.append(',');
            }
            first = false;
            this.quote(String.valueOf(entry.getKey()));
            this.out.append(':');
            this.write(entry.getValue(), depth + 1);
        }
        this.out.append('}');
    }

    /* A value read from JSON as what it was; any other object as the object of its fields. */
    private void object(final Values.Obj object, final int depth) {
        if (!JsonFunctions.TYPE.equals(object.type())) {
            this.entries(object.all(), depth);
            return;
        }
        final String held = object.get(JsonFunctions.KIND) instanceof String kind ? heldIn(kind) : null;
        if (held == null) {
            this.out.append("null");
        } else {
            this.write(object.get(held), depth + 1);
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
    private void number(final double real) {
        if (Double.isNaN(real) || Double.isInfinite(real)) {
            this.out.append("null");
        } else if (real == Math.rint(real) && Math.abs(real) < EXACT) {
            this.out.append((long) real);
        } else {
            this.out.append(real);
        }
    }

    private void quote(final String text) {
        this.out.append('"');
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            switch (c) {
                case '"' -> this.out.append("\\\"");
                case '\\' -> this.out.append("\\\\");
                case '\n' -> this.out.append("\\n");
                case '\r' -> this.out.append("\\r");
                case '\t' -> this.out.append("\\t");
                case '\b' -> this.out.append("\\b");
                case '\f' -> this.out.append("\\f");
                default -> {
                    if (c < 0x20) {
                        // A control character below space: its two hex digits, the first of them 0 or 1.
                        this.out.append("\\u00").append(HEX.charAt(c >> 4)).append(HEX.charAt(c & 0xF));
                    } else {
                        this.out.append(c);
                    }
                }
            }
        }
        this.out.append('"');
    }
}
