/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.Locale;
import java.util.Optional;

/**
 * A URL a program calls (computers/docs/design/internet.md): {@code http} or {@code https}, the computer it names by
 * its name or its address, its port (80 and 443 when it names none), and the path and query asked of it.
 *
 * @param secure whether it is HTTPS
 * @param host   the computer, as written
 * @param port   the port
 * @param target the path and query, starting with {@code /}
 */
public record HttpUrl(boolean secure, String host, int port, String target) {

    /** HTTP's port when a URL names none. */
    public static final int HTTP_PORT = 80;
    /** HTTPS's port when a URL names none. */
    public static final int HTTPS_PORT = 443;

    /** The URL that text writes, or empty when it writes none: a scheme other than HTTP's, no computer, a bad port. */
    public static Optional<HttpUrl> parse(final String typed) {
        final String text = typed == null ? "" : typed.strip();
        final int scheme = text.indexOf("://");
        boolean secure = false;
        String rest = text;
        if (scheme >= 0) {
            final String name = text.substring(0, scheme).toLowerCase(Locale.ROOT);
            if (!name.equals("http") && !name.equals("https")) {
                return Optional.empty();
            }
            secure = name.equals("https");
            rest = text.substring(scheme + 3);
        }
        final int slash = indexOfAny(rest);
        final String authority = slash < 0 ? rest : rest.substring(0, slash);
        String target = slash < 0 ? "/" : rest.substring(slash);
        if (target.startsWith("?")) {
            target = "/" + target;
        }
        String host = authority;
        int port = secure ? HTTPS_PORT : HTTP_PORT;
        // An IPv6 address is written in brackets, its own colons apart from the port's.
        if (authority.startsWith("[")) {
            final int close = authority.indexOf(']');
            if (close < 0) {
                return Optional.empty();
            }
            host = authority.substring(1, close);
            final String after = authority.substring(close + 1);
            if (after.startsWith(":")) {
                final Optional<Integer> given = port(after.substring(1));
                if (given.isEmpty()) {
                    return Optional.empty();
                }
                port = given.get();
            } else if (!after.isEmpty()) {
                return Optional.empty();
            }
        } else {
            final int colon = authority.lastIndexOf(':');
            if (colon >= 0) {
                final Optional<Integer> given = port(authority.substring(colon + 1));
                if (given.isEmpty()) {
                    return Optional.empty();
                }
                host = authority.substring(0, colon);
                port = given.get();
            }
        }
        if (host.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new HttpUrl(secure, host.toLowerCase(Locale.ROOT), port, target));
    }

    /** The {@code Host} header a request for this URL carries: the computer, and its port when it is not the usual. */
    public String hostHeader() {
        final boolean usual = this.port == (this.secure ? HTTPS_PORT : HTTP_PORT);
        final String shown = this.host.contains(":") ? "[" + this.host + "]" : this.host;
        return usual ? shown : shown + ":" + this.port;
    }

    private static int indexOfAny(final String text) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '/' || text.charAt(i) == '?') {
                return i;
            }
        }
        return -1;
    }

    private static Optional<Integer> port(final String digits) {
        if (digits.isEmpty() || digits.length() > 5 || !digits.chars().allMatch(Character::isDigit)) {
            return Optional.empty();
        }
        final int port = Integer.parseInt(digits);
        return port >= 1 && port <= 65535 ? Optional.of(port) : Optional.empty();
    }
}
