/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A domain a network gave itself in its Network Manager (Addressing, DNS, Add domain): any name and any ending, with
 * no registry, answered by the network's DNS on its Mainframe for the network and its federated networks
 * (computers/docs/design/internet.md).
 *
 * @param name          the domain, as {@code oresnetwork.com}
 * @param everyComputer whether every computer of the network is named under it too, by its hostname
 * @param records       the names set in it
 */
public record OwnDomain(String name, boolean everyComputer, List<DnsRecord> records) {

    /** The most names one domain holds. */
    public static final int MOST_RECORDS = 64;
    /** The longest domain name, as DNS takes them. */
    public static final int MOST = 253;

    private static final Pattern VALID = Pattern.compile(
            "([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]([a-z0-9-]{0,61}[a-z0-9])?");

    public OwnDomain {
        records = List.copyOf(records);
    }

    /** Whether {@code name} is a domain one can be given: labels of letters, digits and hyphens, with an ending. */
    public static boolean valid(final String name) {
        return name.length() <= MOST && VALID.matcher(name).matches();
    }

    /** {@code name} as domains are kept: lower case, with no dot at the end. */
    public static String plain(final String name) {
        final String lower = name.strip().toLowerCase(Locale.ROOT);
        return lower.endsWith(".") ? lower.substring(0, lower.length() - 1) : lower;
    }
}
