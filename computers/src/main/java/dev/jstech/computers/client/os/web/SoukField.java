/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

/** A field of an OpenSouk page that a player types in: its words, at most so many, shown as dots for a password. */
final class SoukField {

    private final StringBuilder text = new StringBuilder();
    private final int most;
    private final boolean masked;
    private boolean focused;

    SoukField(final int most, final boolean masked) {
        this.most = most;
        this.masked = masked;
    }

    String text() {
        return text.toString();
    }

    /** What the field shows: its words, or a star for each letter of a password. */
    String shown() {
        return masked ? "*".repeat(text.length()) : text.toString();
    }

    boolean focused() {
        return focused;
    }

    void focus(final boolean on) {
        focused = on;
    }

    /** Puts {@code words} in the field in place of what it held. */
    void set(final String words) {
        text.setLength(0);
        text.append(words.length() > most ? words.substring(0, most) : words);
    }

    /** A letter typed; whether the field took it. */
    boolean typed(final char c) {
        if (c < ' ' || text.length() >= most) {
            return false;
        }
        text.append(c);
        return true;
    }

    /** The last letter taken back; whether there was one. */
    boolean erased() {
        if (text.isEmpty()) {
            return false;
        }
        text.setLength(text.length() - 1);
        return true;
    }
}
