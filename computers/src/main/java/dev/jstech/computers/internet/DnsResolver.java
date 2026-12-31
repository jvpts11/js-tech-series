/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * How a name is resolved, as real DNS does it (computers/docs/design/internet.md).
 *
 * <p>A short name is a hostname of the asking network. A full name ends in a network's own {@code <name>.com},
 * which names every computer of it by its hostname, or in a domain a network gave itself, which answers with the
 * names set in it (a CNAME followed to where it points) and, when it says so, with every computer's hostname too.
 * Only the networks the asking one reaches (federated, or by dial-up) are looked in: an isolated network sees only
 * its own names. Two reached networks with the same own domain conflict: it stops resolving between them while each
 * keeps it inside. Two computers of one network with one hostname are DNS's real conflict: the name flips between
 * them.
 */
public final class DnsResolver {

    /** The most CNAMEs followed for one name, past which it is a loop. */
    public static final int MOST_HOPS = 8;

    private DnsResolver() {
    }

    /**
     * One network as the resolver sees it.
     *
     * @param network its id
     * @param zone    its own {@code <name>.com}
     * @param own     the domains it gave itself
     * @param hosts   its computers by hostname, each the addresses of every computer holding that name (more than one
     *                is a conflict)
     * @param bare    what its bare {@code <name>.com} answers with: its public address, else its Mainframe's
     * @param former  the domains it had by the names it went by before, which answer while no other network has them
     */
    public record View(UUID network, String zone, List<OwnDomain> own, Map<String, List<Host>> hosts, Host bare,
                       List<String> former) {

        public View {
            own = List.copyOf(own);
            hosts = Map.copyOf(hosts);
            former = List.copyOf(former);
        }

        /** A network that has always gone by the name it has. */
        public View(final UUID network, final String zone, final List<OwnDomain> own,
                    final Map<String, List<Host>> hosts, final Host bare) {
            this(network, zone, own, hosts, bare, List.of());
        }
    }

    /**
     * A computer's addresses.
     *
     * @param ipv4 its IPv4 address
     * @param ipv6 its IPv6 address, empty when its system has none
     */
    public record Host(String ipv4, String ipv6) {
    }

    /**
     * What a name resolved to.
     *
     * @param name    the name the addresses belong to, after any CNAME
     * @param host    its addresses
     * @param network the network that answered
     * @param chain   every CNAME followed on the way, in order
     */
    public record Answer(String name, Host host, UUID network, List<String> chain) {

        public Answer {
            chain = List.copyOf(chain);
        }
    }

    /**
     * Resolves {@code query} for the network {@code asking}, looking in it and in {@code reached} (the networks it
     * reaches); {@code flip} picks which of two computers sharing a hostname answers this time.
     */
    public static Optional<Answer> resolve(final String query, final View asking, final List<View> reached,
                                           final boolean flip) {
        final String asked = OwnDomain.plain(query);
        if (!asked.contains(".")) {
            return host(asking, asked, flip)
                    .map(h -> new Answer(asked + "." + asking.zone(), h, asking.network(), List.of()));
        }
        String name = asked;
        final List<String> chain = new ArrayList<>();
        for (int hop = 0; hop <= MOST_HOPS; hop++) {
            final Step step = step(name, asking, reached, flip);
            if (step == null) {
                return Optional.empty();
            }
            if (step.host() != null) {
                return Optional.of(new Answer(name, step.host(), step.view().network(), List.copyOf(chain)));
            }
            chain.add(step.next());
            name = step.next();
        }
        return Optional.empty();
    }

    /* What one full name leads to: a host, or the next name to look up and the network it was found in. */
    private record Step(View view, Host host, String next) {
    }

    private static Step step(final String name, final View asking, final List<View> reached, final boolean flip) {
        final List<View> all = new ArrayList<>(reached.size() + 1);
        all.add(asking);
        all.addAll(reached);
        for (final View view : all) {
            final String label = under(name, view.zone());
            if (label != null) {
                if (label.isEmpty()) {
                    return new Step(view, view.bare(), null);
                }
                return host(view, label, flip).map(h -> new Step(view, h, null)).orElse(null);
            }
        }
        for (final View view : all) {
            for (final OwnDomain domain : view.own()) {
                final String label = under(name, domain.name());
                if (label == null || view != asking && conflicted(domain.name(), view, all)) {
                    continue;
                }
                return inDomain(view, domain, label, flip);
            }
        }
        // Last, a name a network went by before: whatever still points at it is taken on to the one it has now.
        for (final View view : all) {
            for (final String former : view.former()) {
                final String label = under(name, former);
                if (label != null) {
                    return new Step(view, null, label.isEmpty() ? view.zone() : label + "." + view.zone());
                }
            }
        }
        return null;
    }

    private static Step inDomain(final View view, final OwnDomain domain, final String label, final boolean flip) {
        final String wanted = label.isEmpty() ? "@" : label;
        for (final DnsRecord record : domain.records()) {
            if (!record.name().equals(wanted)) {
                continue;
            }
            final Optional<Host> answered = record.type().answers(record.target());
            if (answered.isPresent()) {
                return new Step(view, answered.get(), null);
            }
            // A CNAME: a short target is a hostname of the network the domain belongs to.
            return new Step(view, null, record.target().contains(".") ? OwnDomain.plain(record.target())
                    : record.target() + "." + view.zone());
        }
        if (label.isEmpty()) {
            // The bare domain answers as the network's own <name>.com until its owner points it elsewhere.
            return new Step(view, null, view.zone());
        }
        if (domain.everyComputer()) {
            return host(view, label, flip).map(h -> new Step(view, h, null)).orElse(null);
        }
        return null;
    }

    /* Whether another network {@code view} is seen beside holds {@code domain} too. */
    private static boolean conflicted(final String domain, final View view, final List<View> all) {
        for (final View other : all) {
            if (other != view && other.own().stream().anyMatch(d -> d.name().equals(domain))) {
                return true;
            }
        }
        return false;
    }

    private static Optional<Host> host(final View view, final String hostname, final boolean flip) {
        final List<Host> holders = view.hosts().get(hostname);
        if (holders == null || holders.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(holders.get(flip && holders.size() > 1 ? 1 : 0));
    }

    /* The label {@code name} has under {@code domain}: empty for the domain itself, null when not under it. */
    private static String under(final String name, final String domain) {
        if (name.equals(domain)) {
            return "";
        }
        if (name.endsWith("." + domain)) {
            final String label = name.substring(0, name.length() - domain.length() - 1);
            return label.contains(".") ? null : label;
        }
        return null;
    }
}
