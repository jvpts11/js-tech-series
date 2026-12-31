/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * What a program's window holds, field by field, as it tells the machine: a drawing and the file it is of, a request
 * half written, a game half played. Each field goes under its name with how long it is before it, so what is in one
 * may be anything, line breaks among it.
 *
 * <p>There is room for so many letters. The fields are written in the order they were put, and one that does not fit
 * is left out while the shorter ones after it still go: a program puts first what it cannot do without.
 */
public final class KeptFields {

    private final Map<String, String> fields = new LinkedHashMap<>();
    private static final char BREAK = '\n';
    private static final char MARK = '\t';
    /* The name what a program writes in words of its own goes by. */
    private static final String WHOLE = "";

    /** Keeps {@code value} under {@code name}, which has neither tab nor line break in it. */
    public KeptFields put(final String name, final String value) {
        if (name.indexOf(BREAK) >= 0 || name.indexOf(MARK) >= 0) {
            throw new IllegalArgumentException("a field's name is one word: " + name);
        }
        this.fields.put(name, value == null ? "" : value);
        return this;
    }

    public KeptFields put(final String name, final int value) {
        return this.put(name, Integer.toString(value));
    }

    public KeptFields put(final String name, final boolean value) {
        return this.put(name, value ? 1 : 0);
    }

    public boolean has(final String name) {
        return this.fields.containsKey(name);
    }

    /** What is under {@code name}, or nothing. */
    public String get(final String name) {
        return this.fields.getOrDefault(name, "");
    }

    /** The number under {@code name}, or {@code otherwise} where there is none. */
    public int number(final String name, final int otherwise) {
        try {
            return Integer.parseInt(this.get(name));
        } catch (final NumberFormatException none) {
            return otherwise;
        }
    }

    public boolean on(final String name) {
        return this.number(name, 0) != 0;
    }

    /** Every name there is something under, in the order they were put. */
    public Set<String> names() {
        return Collections.unmodifiableSet(this.fields.keySet());
    }

    /** How many letters {@code value} takes written down under {@code name}. */
    public static int lettersOf(final String name, final String value) {
        return name.length() + 2 + Integer.toString(value.length()).length() + value.length();
    }

    /** The fields in as many letters as a machine keeps of one window. */
    public String write() {
        return this.write(OpenWindow.STATE_MAX);
    }

    /** The fields in at most {@code most} letters. */
    public String write(final int most) {
        final StringBuilder out = new StringBuilder();
        this.fields.forEach((name, value) -> {
            final String head = name + MARK + value.length() + BREAK;
            if (out.length() + head.length() + value.length() <= most) {
                out.append(head).append(value);
            }
        });
        return out.toString();
    }

    /**
     * What a window's state tells of, by name: its fields, or the whole of it under the empty name for a program that
     * writes its state in words of its own.
     */
    public static Map<String, String> of(final String state) {
        if (state.isEmpty()) {
            return Map.of();
        }
        final KeptFields read = read(state);
        return read.write(state.length()).equals(state) ? read.fields : Map.of(WHOLE, state);
    }

    /** Whether {@code state} is in words of the program's own rather than fields by name. */
    public static boolean inOwnWords(final String state) {
        return of(state).containsKey(WHOLE);
    }

    /** The state that tells of {@code fields}, as {@link #of} reads it. */
    public static String stateOf(final Map<String, String> fields) {
        final String whole = fields.get(WHOLE);
        if (whole != null) {
            return whole;
        }
        final KeptFields out = new KeptFields();
        fields.forEach(out::put);
        return out.write();
    }

    /** The fields {@code written} tells of, up to the first that is not whole; none for what nobody wrote. */
    public static KeptFields read(final String written) {
        final KeptFields out = new KeptFields();
        int at = 0;
        while (at < written.length()) {
            final int end = written.indexOf(BREAK, at);
            final int mark = written.indexOf(MARK, at);
            if (end < 0 || mark < 0 || mark > end) {
                break;
            }
            final int length;
            try {
                length = Integer.parseInt(written.substring(mark + 1, end));
            } catch (final NumberFormatException unreadable) {
                break;
            }
            if (length < 0 || length > written.length() - end - 1) {
                break;
            }
            out.fields.put(written.substring(at, mark), written.substring(end + 1, end + 1 + length));
            at = end + 1 + length;
        }
        return out;
    }
}
