/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The dialers' own files, read as the real tools read them: Linux's {@code /etc/wvdial.conf}, sections of
 * {@code Key = value} lines, {@code [Dialer Defaults]} under every other, and the BSDs' {@code /etc/ppp/ppp.conf},
 * labels at the start of a line ending in a colon with their indented {@code set} commands, {@code default} under
 * every other. Each gives the number to dial, the user name and the password.
 */
public final class DialerFiles {

    /** Where wvdial keeps its settings. */
    public static final String WVDIAL_CONF = "/etc/wvdial.conf";
    /** Where the BSDs' ppp keeps its settings. */
    public static final String PPP_CONF = "/etc/ppp/ppp.conf";
    /** The wvdial section every other one is read over. */
    public static final String DEFAULTS = "Defaults";
    /* The ppp label every other one is read over. */
    private static final String PPP_DEFAULT = "default";
    private static final String DIALER = "dialer ";

    private DialerFiles() {
    }

    /**
     * What wvdial dials with section {@code section} of {@code text} ({@code Defaults} for {@code wvdial} alone), read
     * over the defaults; empty when the file has no such section.
     */
    public static Optional<Dialer> wvdial(final String text, final String section) {
        final Map<String, Map<String, String>> sections = new LinkedHashMap<>();
        String current = null;
        for (final String raw : text.split("\n", -1)) {
            final String line = raw.strip();
            if (line.isEmpty() || line.startsWith(";") || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                final String name = line.substring(1, line.length() - 1).strip().toLowerCase(Locale.ROOT);
                current = name.startsWith(DIALER) ? name.substring(DIALER.length()).strip() : null;
                if (current != null) {
                    sections.putIfAbsent(current, new LinkedHashMap<>());
                }
                continue;
            }
            final int equals = line.indexOf('=');
            if (current != null && equals > 0) {
                sections.get(current).put(line.substring(0, equals).strip().toLowerCase(Locale.ROOT),
                        line.substring(equals + 1).strip());
            }
        }
        final String wanted = section.toLowerCase(Locale.ROOT);
        if (!sections.containsKey(wanted)) {
            return Optional.empty();
        }
        final Map<String, String> read = new LinkedHashMap<>(sections.getOrDefault(DEFAULTS.toLowerCase(Locale.ROOT),
                Map.of()));
        read.putAll(sections.get(wanted));
        return Optional.of(new Dialer(read.getOrDefault("phone", ""), read.getOrDefault("username", ""),
                read.getOrDefault("password", "")));
    }

    /**
     * What ppp dials with label {@code label} of {@code text}, read over the {@code default} label; empty when the file
     * has no such label.
     */
    public static Optional<Dialer> ppp(final String text, final String label) {
        final Map<String, Map<String, String>> labels = new LinkedHashMap<>();
        String current = null;
        for (final String raw : text.split("\n", -1)) {
            if (raw.isBlank() || raw.strip().startsWith("#")) {
                continue;
            }
            if (!Character.isWhitespace(raw.charAt(0)) && raw.strip().endsWith(":")) {
                current = raw.strip().substring(0, raw.strip().length() - 1).strip();
                labels.putIfAbsent(current, new LinkedHashMap<>());
                continue;
            }
            final String[] words = raw.strip().split("\\s+", 3);
            if (current != null && words.length == 3 && words[0].equals("set")) {
                labels.get(current).put(words[1].toLowerCase(Locale.ROOT), unquote(words[2]));
            }
        }
        if (!labels.containsKey(label)) {
            return Optional.empty();
        }
        final Map<String, String> read = new LinkedHashMap<>(labels.getOrDefault(PPP_DEFAULT, Map.of()));
        read.putAll(labels.get(label));
        return Optional.of(new Dialer(read.getOrDefault("phone", ""), read.getOrDefault("authname", ""),
                read.getOrDefault("authkey", "")));
    }

    private static String unquote(final String value) {
        final String stripped = value.strip();
        return stripped.length() >= 2 && stripped.startsWith("\"") && stripped.endsWith("\"")
                ? stripped.substring(1, stripped.length() - 1) : stripped;
    }

    /**
     * What a dialer dials with.
     *
     * @param phone    the number
     * @param user     the user name
     * @param password the password
     */
    public record Dialer(String phone, String user, String password) {
    }
}
