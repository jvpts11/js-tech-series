/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Two networks that gave themselves the same domain conflict once they are federated
 * (computers/docs/design/internet.md): the domain stops resolving between them while each keeps it inside. The log of
 * each says so and names the other, so their owners learn why the name answers nobody and can rename one.
 */
@TextHolder
public final class DomainConflicts {

    public static final TextKey CONFLICT = TextKey.of("jsc.event_log.domain_conflict",
            "Domain conflict with network %s: %s does not resolve between the two until one of them renames it");
    /* How often, in ticks, the domains held twice are looked at: a link coming up or a domain given shows by then. */
    private static final int LOOK_EVERY = 100;
    /*
     * What each network's log was told, until one of the two lets the domain go: a line that drops and comes back
     * does not write the same thing again.
     */
    private static final Set<Told> TOLD = new HashSet<>();

    private DomainConflicts() {
    }

    /** Hears the server's ticks and its stop, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            if (event.getServer().getTickCount() % LOOK_EVERY == 0) {
                look(event.getServer());
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> TOLD.clear());
    }

    /** Writes each conflict that stands on {@code server} and was not told yet into the logs of both its networks. */
    public static void look(final MinecraftServer server) {
        final Map<NetworkUuid, List<OwnDomain>> all = Domains.DOMAINS.get(server);
        if (all.size() < 2 && TOLD.isEmpty()) {
            return;
        }
        final Map<String, List<NetworkUuid>> holders = new HashMap<>();
        all.forEach((network, domains) -> {
            for (final OwnDomain domain : domains) {
                holders.computeIfAbsent(domain.name(), any -> new ArrayList<>()).add(network);
            }
        });
        TOLD.removeIf(told -> {
            final List<NetworkUuid> still = holders.getOrDefault(told.domain(), List.of());
            return !still.contains(told.network()) || !still.contains(told.other());
        });
        holders.forEach((domain, networks) -> {
            for (int i = 0; i < networks.size(); i++) {
                for (int j = i + 1; j < networks.size(); j++) {
                    tell(server, domain, networks.get(i), networks.get(j));
                }
            }
        });
    }

    /** A network {@code network} reaches that gave itself {@code domain} too, so it does not resolve between them. */
    public static Optional<NetworkUuid> with(final ServerLevel level, final NetworkUuid network, final String domain) {
        final Map<NetworkUuid, List<OwnDomain>> all = Domains.DOMAINS.get(level.getServer());
        for (final NetworkUuid other : NetworkDns.reached(level, network)) {
            if (!other.equals(network) && all.getOrDefault(other, List.of()).stream()
                    .anyMatch(held -> held.name().equals(domain))) {
                return Optional.of(other);
            }
        }
        return Optional.empty();
    }

    /* Writes into the logs of {@code one} and {@code other} that they share {@code domain}, once they are joined. */
    private static void tell(final MinecraftServer server, final String domain, final NetworkUuid one,
                             final NetworkUuid other) {
        if (TOLD.contains(new Told(one, other, domain)) && TOLD.contains(new Told(other, one, domain))) {
            return;
        }
        final ServerLevel home = DataWires.homeOf(server.overworld(), one);
        final ServerLevel farHome = DataWires.homeOf(server.overworld(), other);
        if (!NetworkDns.reached(home, one).contains(other) && !NetworkDns.reached(farHome, other).contains(one)) {
            return;
        }
        record(home, one, other, domain);
        record(farHome, other, one, domain);
    }

    private static void record(final ServerLevel level, final NetworkUuid network, final NetworkUuid other,
                               final String domain) {
        if (TOLD.add(new Told(network, other, domain))) {
            final MinecraftServer server = level.getServer();
            NetworkEvents.record(level, network, EventLevel.WARN, null, "", CONFLICT.with(
                    NetworkNames.of(server, other).orElseGet(() -> NetworkDns.zone(server, other)), domain));
        }
    }

    /* That {@code network}'s log says {@code other} holds {@code domain} too. */
    private record Told(NetworkUuid network, NetworkUuid other, String domain) {
    }
}
