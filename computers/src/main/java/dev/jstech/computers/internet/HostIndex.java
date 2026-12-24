/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.internet.NetworkHosts.Host;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Each network's index of its computers (computers/docs/design/internet.md), for the lookups every connection, message,
 * request and name looked up makes: by node, by hostname, by address, and the network as its DNS answers for it. A
 * lookup costs a map's, not a walk over every computer.
 *
 * <p>It is built again only when something changes: the Core's stamp of the network's roster moves (a computer joined
 * or left) or the network's stamp of hostname, address and guest changes does ({@link HostIdentities}); never on a
 * schedule. A computer found in it is checked against its own block before it is handed out, and one out of step drops
 * the index; a computer not in it is looked for the long way at most once a second for its network, so a scan of
 * names nobody holds costs no walk each.
 */
public final class HostIndex {

    /*
     * Each dimension's networks' indexes, with what they were built from. A dimension's go as it unloads: they hold its
     * computers, which hold the dimension, so held by it alone they would keep it for as long as the game runs.
     */
    private static final Map<ServerLevel, Map<NetworkUuid, Built>> INDEXES = new HashMap<>();
    /* How often, in ticks, a name or address the index has not is looked for the long way, for one network. */
    private static final long WALK_EVERY = 20L;

    private HostIndex() {
    }

    /**
     * A network's computers as one index.
     *
     * @param hosts      every computer, in the order the walk found them, as lists show them
     * @param byNode     each computer by its node
     * @param byHostname each hostname's computer, the first found when two share it
     * @param shared     the hostnames two computers or more hold, which DNS answers in turn
     * @param byIpv4     each computer by its address on the network
     * @param byIpv6     each computer by its IPv6 address, in small letters
     * @param dns        each hostname's holders as DNS answers for them: their IPv4 and IPv6 addresses
     */
    public record Index(List<Host> hosts, Map<NodeUuid, Host> byNode, Map<String, Host> byHostname,
                        Set<String> shared, Map<Ipv4, Host> byIpv4, Map<String, Host> byIpv6,
                        Map<String, List<DnsResolver.Host>> dns) {

        public Index {
            hosts = List.copyOf(hosts);
            byNode = Map.copyOf(byNode);
            byHostname = Map.copyOf(byHostname);
            // In the order the names first appear, as conflicts are listed to a player.
            shared = Collections.unmodifiableSet(new LinkedHashSet<>(shared));
            byIpv4 = Map.copyOf(byIpv4);
            byIpv6 = Map.copyOf(byIpv6);
            // Copied as DNS's view copies it, so a view made from it copies nothing more.
            final Map<String, List<DnsResolver.Host>> kept = new HashMap<>();
            dns.forEach((hostname, holders) -> kept.put(hostname, List.copyOf(holders)));
            dns = Map.copyOf(kept);
        }
    }

    /** Hears dimensions unload and the server stop, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(LevelEvent.Unload.class, event -> {
            if (event.getLevel() instanceof ServerLevel level) {
                forget(level);
            }
        });
        // The last word after the server's own: whatever still asked while it stopped leaves nothing either.
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            synchronized (INDEXES) {
                INDEXES.clear();
            }
        });
    }

    /**
     * {@code network}'s index, kept while its roster and its stamp of hostname, address and guest changes stay the
     * same, and built again on the first use after either moves.
     */
    public static Index of(final ServerLevel level, final NetworkUuid network) {
        final ServerLevel home = DataWires.homeOf(level, network);
        final long roster = NetworkSystem.get(home).rosterOf(network);
        final long identities = HostIdentities.of(network);
        synchronized (INDEXES) {
            final Map<NetworkUuid, Built> ofLevel = INDEXES.computeIfAbsent(home, key -> new HashMap<>());
            final Built built = ofLevel.get(network);
            if (built != null && built.roster == roster && built.identities == identities) {
                return built.index;
            }
            final Index made = build(home, network);
            ofLevel.put(network, new Built(roster, identities, made));
            return made;
        }
    }

    /** Drops {@code network}'s index, found out of step with its computers; the next use builds it again. */
    public static void forget(final ServerLevel level, final NetworkUuid network) {
        synchronized (INDEXES) {
            final Map<NetworkUuid, Built> ofLevel = INDEXES.get(DataWires.homeOf(level, network));
            if (ofLevel != null) {
                ofLevel.remove(network);
            }
        }
    }

    /** Drops the index of every network of {@code level}, which is unloading. */
    public static void forget(final ServerLevel level) {
        synchronized (INDEXES) {
            INDEXES.remove(level);
        }
    }

    /**
     * Every computer of {@code network}, servers in their cabinets among them, in the order lists show them: the
     * index's, when each still stands where it says, else a walk, which drops the index.
     */
    public static List<Host> hostsOf(final ServerLevel level, final NetworkUuid network) {
        final List<Host> indexed = of(level, network).hosts();
        for (final Host host : indexed) {
            if (!NetworkHosts.holds(host)) {
                forget(level, network);
                return NetworkHosts.on(level, network);
            }
        }
        return indexed;
    }

    /** The computer of {@code network} whose node is {@code node}. */
    public static Optional<Host> nodeOf(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        final Host indexed = of(level, network).byNode().get(node);
        if (indexed != null && NetworkHosts.holds(indexed)) {
            return Optional.of(indexed);
        }
        return longWay(level, network, indexed != null, hosts -> first(hosts, host -> node.equals(host.node())));
    }

    /** The computer of {@code network} holding {@code hostname}, the first found when two share it. */
    public static Optional<Host> hostnameOf(final ServerLevel level, final NetworkUuid network,
                                            final String hostname) {
        final Host indexed = of(level, network).byHostname().get(hostname);
        if (indexed != null && NetworkHosts.holds(indexed) && indexed.hostname().equals(hostname)) {
            return Optional.of(indexed);
        }
        return longWay(level, network, indexed != null, hosts -> first(hosts,
                host -> host.hostname().equals(hostname)));
    }

    /** The computer of {@code network} at {@code address}. */
    public static Optional<Host> ipv4Of(final ServerLevel level, final NetworkUuid network, final Ipv4 address) {
        final Host indexed = of(level, network).byIpv4().get(address);
        if (indexed != null && NetworkHosts.holds(indexed) && indexed.address(level, network).ipv4().equals(address)) {
            return Optional.of(indexed);
        }
        return longWay(level, network, indexed != null, hosts -> first(hosts,
                host -> host.address(level, network).ipv4().equals(address)));
    }

    /**
     * The computer of {@code network} at the IPv6 address {@code address}, from the index alone, for a search across
     * several networks that asks every index before it walks any.
     */
    public static Optional<Host> indexedIpv6(final ServerLevel level, final NetworkUuid network, final String address) {
        final Host indexed = of(level, network).byIpv6().get(address.toLowerCase(Locale.ROOT));
        if (indexed == null) {
            return Optional.empty();
        }
        if (NetworkHosts.holds(indexed) && address.equalsIgnoreCase(indexed.address(level, network).ipv6())) {
            return Optional.of(indexed);
        }
        forget(level, network);
        return Optional.empty();
    }

    /** The same, the long way, for when no index had it. */
    public static Optional<Host> walkedIpv6(final ServerLevel level, final NetworkUuid network, final String address) {
        return longWay(level, network, false, hosts -> first(hosts,
                host -> address.equalsIgnoreCase(host.address(level, network).ipv6())));
    }

    /* The index of what {@code network}'s computers are now, the first one found keeping a node, name or address. */
    private static Index build(final ServerLevel level, final NetworkUuid network) {
        final Map<NodeUuid, Host> byNode = new HashMap<>();
        final Map<String, Host> byHostname = new HashMap<>();
        final Map<Ipv4, Host> byIpv4 = new HashMap<>();
        final Map<String, Host> byIpv6 = new HashMap<>();
        final Map<String, List<DnsResolver.Host>> dns = new LinkedHashMap<>();
        final List<Host> hosts = NetworkHosts.on(level, network);
        // Those that had an address ask for it before any that just joined, which is then never given one of theirs.
        final Set<NodeUuid> known = Addresses.of(level.getServer(), network).leases().keySet();
        for (final Host host : hosts) {
            if (host.node() != null && known.contains(host.node())) {
                host.address(level, network);
            }
        }
        for (final Host host : hosts) {
            if (host.node() != null) {
                byNode.putIfAbsent(host.node(), host);
            }
            byHostname.putIfAbsent(host.hostname(), host);
            final MachineAddresses.Address address = host.address(level, network);
            byIpv4.putIfAbsent(address.ipv4(), host);
            if (!address.ipv6().isEmpty()) {
                byIpv6.putIfAbsent(address.ipv6().toLowerCase(Locale.ROOT), host);
            }
            dns.computeIfAbsent(host.hostname(), name -> new ArrayList<>())
                    .add(new DnsResolver.Host(address.ipv4().toString(), address.ipv6()));
        }
        final Set<String> shared = new LinkedHashSet<>();
        dns.forEach((hostname, holders) -> {
            if (holders.size() > 1) {
                shared.add(hostname);
            }
        });
        return new Index(hosts, byNode, byHostname, shared, byIpv4, byIpv6, dns);
    }

    /*
     * What the long way finds of the computer {@code match} picks, the index dropped when it is out of step: when it
     * held one its block no longer says ({@code staleHit}), or lacked one the network has. A miss with nothing stale
     * walks at most once a second for its network: the index is told of every change it knows to wait for.
     */
    private static Optional<Host> longWay(final ServerLevel level, final NetworkUuid network, final boolean staleHit,
                                          final Function<List<Host>, Optional<Host>> match) {
        if (!staleHit && !mayWalk(level, network)) {
            return Optional.empty();
        }
        final Optional<Host> found = match.apply(NetworkHosts.on(level, network));
        if (staleHit || found.isPresent()) {
            forget(level, network);
        }
        return found;
    }

    /* Whether {@code network}'s miss may walk now: once a second, counted from its index's last walk. */
    private static boolean mayWalk(final ServerLevel level, final NetworkUuid network) {
        final long now = level.getGameTime();
        synchronized (INDEXES) {
            final Map<NetworkUuid, Built> ofLevel = INDEXES.get(DataWires.homeOf(level, network));
            final Built built = ofLevel == null ? null : ofLevel.get(network);
            if (built == null || now - built.walkedAt >= WALK_EVERY) {
                if (built != null) {
                    built.walkedAt = now;
                }
                return true;
            }
            return false;
        }
    }

    private static Optional<Host> first(final List<Host> hosts, final Predicate<Host> picks) {
        for (final Host host : hosts) {
            if (picks.test(host)) {
                return Optional.of(host);
            }
        }
        return Optional.empty();
    }

    /* An index and what it was built from, with when a miss last walked its network. */
    private static final class Built {

        private final long roster;
        private final long identities;
        private final Index index;
        private long walkedAt = Long.MIN_VALUE / 2;

        Built(final long roster, final long identities, final Index index) {
            this.roster = roster;
            this.identities = identities;
            this.index = index;
        }
    }
}
