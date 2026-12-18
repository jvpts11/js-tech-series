/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * How an HTTP server's routes match a request (computers/docs/design/internet.md): a route's path is matched segment by
 * segment, a {@code {name}} segment taking whatever one segment holds as its parameter, and a request's query read off
 * after its {@code ?}. Pure text in, matches out.
 */
public final class HttpRoutes {

    /** The methods a route may answer, as HTTP writes them. */
    public static final Set<String> METHODS = Set.of("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS");

    private HttpRoutes() {
    }

    /** The parameters a path takes from a route's pattern, or null when the path is not the route's. */
    public static Map<String, String> match(final String pattern, final String path) {
        return match(segments(pattern), segments(path));
    }

    /**
     * The same, from a route's pattern and a path each already broken into segments: a server breaks each route's once
     * and each request's once, however many routes it matches the request against.
     */
    public static Map<String, String> match(final List<String> want, final List<String> got) {
        if (want.size() != got.size()) {
            return null;
        }
        final Map<String, String> params = new LinkedHashMap<>();
        for (int i = 0; i < want.size(); i++) {
            final String segment = want.get(i);
            if (segment.length() > 2 && segment.startsWith("{") && segment.endsWith("}")) {
                params.put(segment.substring(1, segment.length() - 1), decode(got.get(i)));
            } else if (!segment.equals(got.get(i))) {
                return null;
            }
        }
        return params;
    }

    /** The path of a request target, without its query. */
    public static String pathOf(final String target) {
        final int mark = target.indexOf('?');
        final String path = mark < 0 ? target : target.substring(0, mark);
        return path.isEmpty() ? "/" : path;
    }

    /** The query of a request target, after its {@code ?}; empty when it has none. */
    public static String queryOf(final String target) {
        final int mark = target.indexOf('?');
        return mark < 0 ? "" : target.substring(mark + 1);
    }

    /** The value a query gives {@code name}, decoded; empty when it gives none. */
    public static String queryValue(final String query, final String name) {
        for (final String pair : query.split("&", -1)) {
            final int eq = pair.indexOf('=');
            final String key = eq < 0 ? pair : pair.substring(0, eq);
            if (decode(key).equals(name)) {
                return eq < 0 ? "" : decode(pair.substring(eq + 1));
            }
        }
        return "";
    }

    /** The value of header {@code name} among {@code Name: value} lines, its name read in any case; empty if none. */
    public static String headerValue(final List<String> headers, final String name) {
        for (final String header : headers) {
            final int colon = header.indexOf(':');
            if (colon > 0 && header.substring(0, colon).strip().equalsIgnoreCase(name)) {
                return header.substring(colon + 1).strip();
            }
        }
        return "";
    }

    /** The method as HTTP writes it, in capitals. */
    public static String method(final String typed) {
        return typed == null ? "" : typed.strip().toUpperCase(Locale.ROOT);
    }

    /** The segments of a path, or of a route's pattern, between its slashes; its query left out. */
    public static List<String> segments(final String path) {
        final List<String> out = new ArrayList<>();
        for (final String segment : pathOf(path).split("/", -1)) {
            if (!segment.isEmpty()) {
                out.add(segment);
            }
        }
        return List.copyOf(out);
    }

    /* Percent escapes and pluses as a URL writes them. */
    private static String decode(final String text) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (c == '+') {
                out.append(' ');
            } else if (c == '%' && i + 2 < text.length() && hex(text.charAt(i + 1)) >= 0
                    && hex(text.charAt(i + 2)) >= 0) {
                out.append((char) (hex(text.charAt(i + 1)) * 16 + hex(text.charAt(i + 2))));
                i += 2;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static int hex(final char c) {
        return Character.digit(c, 16);
    }
}
