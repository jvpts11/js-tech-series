/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Who is signed in to OpenSouk where (computers/docs/design/teracoin.md, "OpenSouk"): signing in gives the browser a
 * session, kept as a site's cookie is, which every page sends back. Sessions live as long as the world is open: a
 * player signs in again after it was left. Passwords are kept as hashes only, salted by the site and the name.
 */
public final class SoukSessions {

    private static final Map<String, Session> SESSIONS = new HashMap<>();

    private SoukSessions() {
    }

    /** Signs {@code account} in to the site {@code site}: the session the browser keeps. */
    public static String open(final String site, final String account) {
        final String token = UUID.randomUUID().toString();
        SESSIONS.put(token, new Session(site, account));
        return token;
    }

    /** The account the session {@code token} is signed in as on the site {@code site}, or empty. */
    public static String account(final String token, final String site) {
        final Session session = SESSIONS.get(token);
        return session == null || !session.site().equals(site) ? "" : session.account();
    }

    /** Signs the session {@code token} out. */
    public static void close(final String token) {
        SESSIONS.remove(token);
    }

    /** Forgets every session, as the world closes. */
    public static void clear() {
        SESSIONS.clear();
    }

    /** The hash a password is kept as: of the site, the name and the password together. */
    public static String hash(final String site, final String name, final String password) {
        return sha256(site + ":" + name.trim().toLowerCase(Locale.ROOT) + ":" + password);
    }

    /** The hash a wallet's PIN is kept as in its file: of its address and the PIN together. */
    public static String pinHash(final String address, final String pin) {
        return sha256(address + ":" + pin);
    }

    private static String sha256(final String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (final NoSuchAlgorithmException none) {
            throw new IllegalStateException("SHA-256 is missing from the Java runtime", none);
        }
    }

    /* A session: the site it is on and the account signed in. */
    private record Session(String site, String account) {
    }
}
