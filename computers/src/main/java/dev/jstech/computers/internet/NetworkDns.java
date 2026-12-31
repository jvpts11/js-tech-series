/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.persistence.NetworkNameKey;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * Each network's DNS, answered by its Mainframe, as the world stands (computers/docs/design/internet.md): its own
 * {@code <name>.com} naming every computer by its hostname, registered by each computer itself as it joins, the
 * domains it gave itself, and the networks it reaches by federation, whose names it resolves too.
 */
public final class NetworkDns {

    /* How many ticks a name two computers share stays on one of them before it flips to the other. */
    private static final int FLIP_TICKS = 20;
    /*
     * Each network's domain with the name it was made from: asked for by every name looked up and every way found,
     * and made again only when the network is renamed, since telling names apart takes a pass of rules over the name.
     */
    private static final Map<NetworkUuid, Zone> ZONES = new ConcurrentHashMap<>();

    private NetworkDns() {
    }

    /** {@code network}'s own domain: its name as names are told apart, then {@code .com}; its short id unnamed. */
    public static String zone(final MinecraftServer server, final NetworkUuid network) {
        final String name = NetworkNames.of(server, network).orElse("");
        final Zone kept = ZONES.get(network);
        if (kept != null && kept.name().equals(name)) {
            return kept.domain();
        }
        final String key = name.isEmpty() ? "" : NetworkNameKey.of(name);
        final String domain = (key.isEmpty() ? "net-" + ShortId.of(network.asString()) : key) + ".com";
        ZONES.put(network, new Zone(name, domain));
        return domain;
    }

    /** Lets go of what was kept for {@code network}, which is gone. */
    public static void forget(final NetworkUuid network) {
        ZONES.remove(network);
    }

    /** Resolves {@code query} as a computer of {@code network} asks its DNS for it. */
    public static Optional<DnsResolver.Answer> resolve(final ServerLevel level, final NetworkUuid network,
                                                       final String query) {
        final List<DnsResolver.View> reached = new ArrayList<>();
        for (final NetworkUuid far : reached(level, network)) {
            reached.add(view(level, far));
        }
        final boolean flip = level.getGameTime() / FLIP_TICKS % 2 == 1;
        return DnsResolver.resolve(query, view(level, network), reached, flip);
    }

    /** The hostnames more than one computer of {@code network} holds: DNS's real conflict. */
    public static Set<String> duplicates(final ServerLevel level, final NetworkUuid network) {
        return HostIndex.of(level, network).shared();
    }

    /**
     * {@code network} as its DNS sees it: its zone, its own domains, its computers' addresses by hostname, taken from
     * the network's index rather than a walk over its computers.
     */
    public static DnsResolver.View view(final ServerLevel level, final NetworkUuid network) {
        final MinecraftServer server = level.getServer();
        return new DnsResolver.View(network.value(), zone(server, network), Domains.of(server, network),
                HostIndex.of(level, network).dns(), bareHost(server, network), FormerDomains.of(server, network));
    }

    /* What the network's own domain, no hostname before it, answers with: its public address, else its Mainframe. */
    private static DnsResolver.Host bareHost(final MinecraftServer server, final NetworkUuid network) {
        final Ipv4 base = AddressPlan.privateBase(network.value());
        return Addresses.publicOf(server, network)
                .map(outside -> new DnsResolver.Host(outside.toString(), ""))
                .orElseGet(() -> new DnsResolver.Host(AddressPlan.host(base, AddressPlan.MAINFRAME).toString(),
                        AddressPlan.ipv6(Addresses.prefixOf(server, network), AddressPlan.MAINFRAME)));
    }

    /** The networks {@code network} reaches by federation, through any network between that relays for it. */
    public static Set<NetworkUuid> reached(final ServerLevel level, final NetworkUuid network) {
        final Set<NetworkUuid> out = new LinkedHashSet<>();
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            out.add(path.target());
        }
        return out;
    }

    /* A network's domain and the name it was made from. */
    private record Zone(String name, String domain) {
    }
}
