/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * A tag of a page: its name in lower case, whether it closes one, whether it is written closed ({@code <br/>}), and its
 * attributes by their names in lower case, their character references written out.
 */
record HtmlTag(String name, boolean closing, boolean empty, Map<String, String> attributes) {

    HtmlTag {
        // Kept in the order they were written: of two that say the same thing, the later counts.
        attributes = Collections.unmodifiableMap(new LinkedHashMap<>(attributes));
    }

    /** The tag whose text between its angle brackets is {@code inside}. */
    static HtmlTag parse(final String inside) {
        String body = inside.strip();
        final boolean closing = body.startsWith("/");
        if (closing) {
            body = body.substring(1).strip();
        }
        final boolean empty = body.endsWith("/");
        if (empty) {
            body = body.substring(0, body.length() - 1);
        }
        int i = 0;
        while (i < body.length() && !Character.isWhitespace(body.charAt(i))) {
            i++;
        }
        return new HtmlTag(body.substring(0, i).toLowerCase(Locale.ROOT), closing, empty,
                attributes(body.substring(i)));
    }

    String attribute(final String key) {
        return attributes.getOrDefault(key, "");
    }

    boolean has(final String key) {
        return attributes.containsKey(key);
    }

    /* key="value", key='value', key=value, or a key alone. */
    private static Map<String, String> attributes(final String rest) {
        final Map<String, String> out = new LinkedHashMap<>();
        int i = 0;
        final int n = rest.length();
        while (i < n) {
            while (i < n && Character.isWhitespace(rest.charAt(i))) {
                i++;
            }
            final int keyStart = i;
            while (i < n && rest.charAt(i) != '=' && !Character.isWhitespace(rest.charAt(i))) {
                i++;
            }
            final String key = rest.substring(keyStart, i).toLowerCase(Locale.ROOT);
            while (i < n && Character.isWhitespace(rest.charAt(i))) {
                i++;
            }
            String value = "";
            if (i < n && rest.charAt(i) == '=') {
                i++;
                while (i < n && Character.isWhitespace(rest.charAt(i))) {
                    i++;
                }
                final char quote = i < n ? rest.charAt(i) : ' ';
                if (quote == '"' || quote == '\'') {
                    final int close = rest.indexOf(quote, i + 1);
                    final int end = close < 0 ? n : close;
                    value = rest.substring(i + 1, end);
                    i = Math.min(n, end + 1);
                } else {
                    final int start = i;
                    while (i < n && !Character.isWhitespace(rest.charAt(i))) {
                        i++;
                    }
                    value = rest.substring(start, i);
                }
            }
            if (!key.isEmpty()) {
                out.put(key, HtmlReader.decode(value));
            }
        }
        return out;
    }
}
