/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.Map;

/**
 * The reason phrase HTTP gives each status (computers/docs/design/internet.md), written after the number on a status
 * line as servers and tools write it: words of the protocol, the same in every language.
 *
 * <p>Pure: no part of the game.
 */
public final class HttpReasons {

    private static final Map<Integer, String> PHRASES = Map.ofEntries(Map.entry(200, "OK"),
            Map.entry(201, "Created"), Map.entry(204, "No Content"), Map.entry(301, "Moved Permanently"),
            Map.entry(302, "Found"), Map.entry(303, "See Other"), Map.entry(304, "Not Modified"),
            Map.entry(307, "Temporary Redirect"), Map.entry(308, "Permanent Redirect"),
            Map.entry(400, "Bad Request"), Map.entry(401, "Unauthorized"), Map.entry(403, "Forbidden"),
            Map.entry(404, "Not Found"), Map.entry(405, "Method Not Allowed"),
            Map.entry(500, "Internal Server Error"), Map.entry(502, "Bad Gateway"),
            Map.entry(503, "Service Unavailable"));

    private HttpReasons() {
    }

    /** The phrase of {@code status}; empty for a status it has none for. */
    public static String of(final int status) {
        return PHRASES.getOrDefault(status, "");
    }
}
