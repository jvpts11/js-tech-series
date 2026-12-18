/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * The headers HTTP adds by itself (computers/docs/design/internet.md): a request names the computer it is for in
 * {@code Host}, and a request or an answer with a body says how long it is in {@code Content-Length}, unless whoever
 * wrote it said so already. Headers are {@code Name: value} lines.
 */
public final class HttpHeaders {

    /** The most headers one request or answer carries. */
    public static final int MOST_HEADERS = 32;

    private HttpHeaders() {
    }

    /** A request's headers with its {@code Host} and the length of its body added, unless they are there. */
    public static List<String> withHost(final List<String> headers, final String host, final String body) {
        final List<String> out = new ArrayList<>();
        if (!has(headers, "Host")) {
            out.add("Host: " + host);
        }
        out.addAll(headers);
        return withLength(out, body);
    }

    /** Headers with the length of {@code body} added, unless it is there or there is no body. */
    public static List<String> withLength(final List<String> headers, final String body) {
        final List<String> out = new ArrayList<>(headers);
        if (body != null && !body.isEmpty() && !has(headers, "Content-Length")) {
            out.add("Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length);
        }
        return out.size() > MOST_HEADERS ? List.copyOf(out.subList(0, MOST_HEADERS)) : List.copyOf(out);
    }

    /** Whether the headers have one named {@code name}, in any case. */
    public static boolean has(final List<String> headers, final String name) {
        for (final String header : headers) {
            final int colon = header.indexOf(':');
            if (colon > 0 && header.substring(0, colon).strip().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}
