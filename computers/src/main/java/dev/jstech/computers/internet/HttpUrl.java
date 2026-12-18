/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.ArrayDeque;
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

    /** The URL written out, as an address bar shows it. */
    public String text() {
        return (this.secure ? "https://" : "http://") + hostHeader() + this.target;
    }

    /**
     * Where a link on this page leads, as a browser resolves its {@code href}: a whole URL, one without its scheme, a
     * path from the root, a query on this path, or a path beside this page's; its fragment dropped, since a page is
     * fetched whole. Empty when the link leads nowhere a browser fetches (another scheme, a bad port).
     */
    public Optional<HttpUrl> resolve(final String href) {
        final String link = withoutFragment(href == null ? "" : href.strip());
        if (link.contains("://")) {
            return parse(link);
        }
        if (link.startsWith("//")) {
            return parse((this.secure ? "https:" : "http:") + link);
        }
        if (link.isEmpty()) {
            return Optional.of(this);
        }
        final String path = pathOf(this.target);
        final String target;
        if (link.startsWith("/")) {
            target = link;
        } else if (link.startsWith("?")) {
            target = path + link;
        } else {
            target = normalized(path.substring(0, path.lastIndexOf('/') + 1) + link);
        }
        return Optional.of(new HttpUrl(this.secure, this.host, this.port, target));
    }

    private static String withoutFragment(final String link) {
        final int hash = link.indexOf('#');
        return hash < 0 ? link : link.substring(0, hash);
    }

    private static String pathOf(final String target) {
        final int query = target.indexOf('?');
        return query < 0 ? target : target.substring(0, query);
    }

    /* A path with its "." and ".." steps walked, as the browser does before it asks; its query kept as it is. */
    private static String normalized(final String target) {
        final int query = target.indexOf('?');
        final String path = query < 0 ? target : target.substring(0, query);
        final ArrayDeque<String> steps = new ArrayDeque<>();
        final String[] parts = path.split("/", -1);
        for (int i = 1; i < parts.length; i++) {
            final String part = parts[i];
            if ("..".equals(part)) {
                steps.pollLast();
            } else if (!".".equals(part)) {
                steps.addLast(part);
            }
        }
        final boolean folder = path.endsWith("/.") || path.endsWith("/..");
        final String walked = "/" + String.join("/", steps) + (folder && !steps.isEmpty() ? "/" : "");
        return query < 0 ? walked : walked + target.substring(query);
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
