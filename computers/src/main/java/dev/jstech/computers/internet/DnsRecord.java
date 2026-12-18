/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * One name a network's DNS answers for in a domain of its own, as the Add name dialog makes it
 * (computers/docs/design/internet.md).
 *
 * @param name   the name under the domain ({@code www}), or {@code @} for the domain itself
 * @param type   what it answers with
 * @param target an address for A and AAAA, another name for CNAME (a hostname of the network, or a full name)
 */
public record DnsRecord(String name, Type type, String target) {

    /* An IPv6 address as written: groups of up to four hex digits, "::" standing for the zeros left out. */
    private static final Pattern IPV6 = Pattern.compile("[0-9a-fA-F]{0,4}(:[0-9a-fA-F]{0,4}){2,7}");

    /** What a record answers with: an IPv4 address, an IPv6 address, or another name to look up instead. */
    public enum Type {
        A("A", target -> Ipv4.parse(target).isPresent(), target -> new DnsResolver.Host(target, "")),
        AAAA("AAAA", target -> IPV6.matcher(target).matches(), target -> new DnsResolver.Host("", target)),
        CNAME("CNAME", target -> Hostnames.valid(target) || OwnDomain.valid(OwnDomain.plain(target)), target -> null);

        private final String id;
        private final Predicate<String> accepts;
        private final Function<String, DnsResolver.Host> answers;

        Type(final String id, final Predicate<String> accepts, final Function<String, DnsResolver.Host> answers) {
            this.id = id;
            this.accepts = accepts;
            this.answers = answers;
        }

        /** The record type as DNS writes it, which is also how it is kept. */
        public String id() {
            return id;
        }

        /** Whether a record of this type can point to {@code target}: an address of its kind, or a name. */
        public boolean accepts(final String target) {
            return accepts.test(target);
        }

        /** The addresses a record of this type pointing to {@code target} answers with; empty for a CNAME. */
        public Optional<DnsResolver.Host> answers(final String target) {
            return Optional.ofNullable(answers.apply(target));
        }

        /** The type DNS writes as {@code id}, if it is one of these. */
        public static Optional<Type> byId(final String id) {
            return Arrays.stream(values()).filter(type -> type.id.equals(id)).findFirst();
        }
    }
}
