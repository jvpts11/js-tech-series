/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * How people are named on the Messenger. A service knows its own by a short address, {@code kai}; somebody of another
 * network's service has where they live after it, by that network's id, so a network that changes its name or domain
 * keeps every friendship. What a player sees and types has the domain there instead: {@code kai@iron-works.com}.
 */
public final class MessengerAddress {

    /** The longest short address. */
    public static final int MOST = 32;
    /** The longest password. */
    public static final int MOST_PASSWORD = 32;
    private static final char AT = '@';
    private static final Pattern SHORT = Pattern.compile("[a-z0-9_][a-z0-9_.-]{0," + (MOST - 1) + "}");

    private MessengerAddress() {
    }

    /** Whether {@code typed} is a short address somebody may take: small letters, digits, dots, hyphens. */
    public static boolean valid(final String typed) {
        return SHORT.matcher(typed).matches();
    }

    /** The short address a name suggests: its letters made small, and an underscore for what no address takes. */
    public static String of(final String name) {
        final String plain = name.strip().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_")
                .replaceAll("^[.-]+", "");
        return plain.length() > MOST ? plain.substring(0, MOST) : plain;
    }

    /** Whether {@code address} is somebody of another network's service. */
    public static boolean far(final String address) {
        return address.indexOf(AT) >= 0;
    }

    /** The short part of any address. */
    public static String bare(final String address) {
        final int at = address.indexOf(AT);
        return at < 0 ? address : address.substring(0, at);
    }

    /** Where somebody far lives: what stands after the at sign, empty for a short address. */
    public static String homeOf(final String address) {
        final int at = address.indexOf(AT);
        return at < 0 ? "" : address.substring(at + 1);
    }

    /** {@code bare} with where it lives after it: a network's id between services, its domain before a player. */
    public static String at(final String bare, final String home) {
        return bare + AT + home;
    }

    /** What a password is kept and sent as: never itself, but this of it and the address it is for. */
    public static String lock(final String address, final String password) {
        if (password.isEmpty()) {
            return "";
        }
        return sha256("messenger:" + bare(address.strip()).toLowerCase(Locale.ROOT) + ":" + password);
    }

    /** What a picture's own text is known by, short enough to be sent with every list it is in. */
    static String mark(final String content) {
        return sha256(content).substring(0, 16);
    }

    private static String sha256(final String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (final NoSuchAlgorithmException none) {
            throw new IllegalStateException("SHA-256 is missing from the Java runtime", none);
        }
    }
}
