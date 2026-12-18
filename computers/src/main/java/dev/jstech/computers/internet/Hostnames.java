/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.core.persistence.NetworkNameKey;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Hostnames, the short names a network knows its computers by (computers/docs/design/internet.md): letters, digits
 * and hyphens, never a hyphen at either end, at most 63 characters, as DNS takes them. A computer whose system was
 * never given one has an automatic one, its kind and six characters of its id ({@code pc-3ee932}), so two computers
 * are never born with the same name. The free name a player gives a machine is its description, not this.
 */
public final class Hostnames {

    /** The longest hostname, in characters, as one label of a DNS name. */
    public static final int MOST = 63;

    private static final Pattern VALID = Pattern.compile("[a-z0-9]([a-z0-9-]*[a-z0-9])?");
    private static final int ID_CHARACTERS = 6;
    /* The automatic name's first word by the kind of machine, by its scope's id; every other machine is a pc. */
    private static final Map<String, String> PREFIXES = Map.of("mainframe", "mainframe", "server", "srv",
            "wan_gateway_computer", "wan");
    private static final String PC = "pc";

    private Hostnames() {
    }

    /** Whether {@code name} is a hostname as it stands: lower case letters, digits and hyphens, none at the ends. */
    public static boolean valid(final String name) {
        return name.length() <= MOST && VALID.matcher(name).matches();
    }

    /**
     * {@code name} made a hostname: lower case, accents dropped, every run of anything else one hyphen, cut to
     * {@link #MOST}. Empty when nothing of it can be kept.
     */
    public static String normalize(final String name) {
        final String plain = NetworkNameKey.of(name);
        if (plain.length() <= MOST) {
            return plain;
        }
        String cut = plain.substring(0, MOST);
        while (cut.endsWith("-")) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut;
    }

    /**
     * The automatic hostname of a machine of the scope {@code scopeId} (its namespace, if it has one, set aside) whose
     * node is {@code node}.
     */
    public static String auto(final String scopeId, final UUID node) {
        final String hex = node.toString().replace("-", "").substring(0, ID_CHARACTERS).toLowerCase(Locale.ROOT);
        final String kind = scopeId.substring(scopeId.indexOf(':') + 1);
        return PREFIXES.getOrDefault(kind, PC) + "-" + hex;
    }
}
