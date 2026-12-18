/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

/**
 * A network authority's root certificate as a file (computers/docs/design/internet.md): the text the Certificates page
 * exports and a system's trust store takes in, PEM's lines around what names the authority. Pure text both ways.
 */
public final class RootCertificates {

    /** What a root certificate's file is called after the authority's name, with this ending. */
    public static final String SUFFIX = ".crt";
    private static final String BEGIN = "-----BEGIN CERTIFICATE-----";
    private static final String END = "-----END CERTIFICATE-----";
    private static final String MARK = "jsc-root-ca";
    private static final int LINE = 64;

    private RootCertificates() {
    }

    /** A root certificate as read from its file: the network whose authority it is, and the authority's name. */
    public record Root(String network, String name) {
    }

    /** The file's text for the authority {@code name} of the network {@code network}. */
    public static String text(final String network, final String name) {
        final String inside = Base64.getEncoder().encodeToString((MARK + "\n" + network + "\n" + name)
                .getBytes(StandardCharsets.UTF_8));
        final StringBuilder out = new StringBuilder(BEGIN).append('\n');
        for (int i = 0; i < inside.length(); i += LINE) {
            out.append(inside, i, Math.min(inside.length(), i + LINE)).append('\n');
        }
        return out.append(END).append('\n').toString();
    }

    /** The root certificate a file holds, or empty when it holds none: no PEM block, or one of something else. */
    public static Optional<Root> read(final String text) {
        if (text == null) {
            return Optional.empty();
        }
        final int begin = text.indexOf(BEGIN);
        final int end = text.indexOf(END);
        if (begin < 0 || end < begin) {
            return Optional.empty();
        }
        final String inside = text.substring(begin + BEGIN.length(), end).replaceAll("\\s", "");
        final String decoded;
        try {
            decoded = new String(Base64.getDecoder().decode(inside), StandardCharsets.UTF_8);
        } catch (final IllegalArgumentException notBase64) {
            return Optional.empty();
        }
        final String[] parts = decoded.split("\n", 3);
        if (parts.length != 3 || !MARK.equals(parts[0]) || parts[1].isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new Root(parts[1], parts[2]));
    }

    /** The file a root certificate of {@code name} is exported as: its name with spaces as dashes, in lower case. */
    public static String fileName(final String name) {
        final StringBuilder out = new StringBuilder();
        for (final char c : name.toLowerCase(Locale.ROOT).toCharArray()) {
            out.append(Character.isLetterOrDigit(c) ? c : '-');
        }
        return out.toString().replaceAll("-+", "-").replaceAll("^-|-$", "") + SUFFIX;
    }
}
