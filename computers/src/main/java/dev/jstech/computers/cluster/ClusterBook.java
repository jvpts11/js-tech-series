/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.cluster;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * What the Cluster Manager keeps (computers/docs/design/servers-and-racks.md): each server's admin password, which a
 * manager gives to take it into a group (empty until its admin sets one, and then any manager of its own network takes
 * it); the groups each network's managers made, by name, each its servers by their full names; the alerts settled;
 * what each network asked to be alerted on; and which server each one told apart from a copy of it had been. Kept for
 * the whole server, since a federated server is another network's.
 */
public final class ClusterBook {

    /** What a network asks to be alerted on unless it says otherwise: everything. */
    public static final Set<String> EVERY_ALERT = Set.of(Alerts.HEAT, Alerts.DISK, Alerts.REFUSED, Alerts.INSTALL,
            Alerts.JOB, Alerts.CALL);
    private static final Codec<Network> NETWORK = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()).fieldOf("groups").forGetter(Network::groups),
            Codec.LONG.listOf().fieldOf("settled").forGetter(Network::settled),
            Codec.STRING.listOf().fieldOf("alert_on").forGetter(Network::alertOn)
    ).apply(instance, Network::new));
    private static final Codec<Book> BOOK = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, Codec.STRING).fieldOf("admins").forGetter(Book::admins),
            Codec.unboundedMap(Codec.STRING, NETWORK).fieldOf("networks").forGetter(Book::networks),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("renewed", Map.of())
                    .forGetter(Book::renewed)
    ).apply(instance, Book::new));
    private static final ServerState<Book> STATE = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "cluster_book"), BOOK,
            Book.EMPTY).server();
    private static final int MOST_SETTLED = 256;
    /* What a network that wants no alert at all keeps, since an empty list is one that never said. */
    private static final String NO_ALERT = "none";

    private ClusterBook() {
    }

    /** Registers the book, once, from the mod's constructor, and starts looking after what it manages. */
    public static void listen() {
        CoreStates.register(STATE);
        ClusterAlerts.listen();
    }

    /** The networks whose managers have servers in a group. */
    public static List<NetworkUuid> managing(final MinecraftServer server) {
        final List<NetworkUuid> out = new ArrayList<>();
        for (final Map.Entry<String, Network> entry : STATE.get(server).networks().entrySet()) {
            if (entry.getValue().groups().values().stream().anyMatch(members -> !members.isEmpty())) {
                NetworkUuid.parse(entry.getKey()).ifPresent(out::add);
            }
        }
        return out;
    }

    /** Sets the admin password of the server {@code node}; empty takes it away. */
    public static void setAdmin(final MinecraftServer server, final NodeUuid node, final String password) {
        STATE.update(server, book -> book.withAdmin(node.value().toString(), password));
    }

    /** Whether {@code given} lets a manager take the server {@code node}: its password, or none set. */
    public static boolean admits(final MinecraftServer server, final NodeUuid node, final String given) {
        final String password = STATE.get(server).admins().getOrDefault(node.value().toString(), "");
        return password.isEmpty() || password.equals(given);
    }

    /** Whether the server {@code node} has an admin password. */
    public static boolean guarded(final MinecraftServer server, final NodeUuid node) {
        return !STATE.get(server).admins().getOrDefault(node.value().toString(), "").isEmpty();
    }

    /**
     * The server {@code was} turned out to be a copy of another and is {@code now} from now on: it is guarded by the
     * password it was guarded by, and what was written down about it under its old node can still find it.
     */
    public static void renewed(final MinecraftServer server, final NodeUuid was, final NodeUuid now) {
        STATE.update(server, book -> book.withAdmin(now.value().toString(),
                book.admins().getOrDefault(was.value().toString(), "")).withRenewed(now.value().toString(),
                was.value().toString()));
    }

    /** Whether the server {@code node} was {@code was} until it was told apart from a copy. */
    public static boolean hadBeen(final MinecraftServer server, final NodeUuid node, final NodeUuid was) {
        return was.value().toString().equals(STATE.get(server).renewed().get(node.value().toString()));
    }

    /** {@code network}'s groups, by name, each its servers' full names, in the order they were made. */
    public static Map<String, List<String>> groups(final MinecraftServer server, final NetworkUuid network) {
        return networkOf(server, network).groups();
    }

    /** Makes the group {@code name} on {@code network}, empty; whether it was new. */
    public static boolean newGroup(final MinecraftServer server, final NetworkUuid network, final String name) {
        final String clean = name.trim();
        if (clean.isEmpty() || groups(server, network).containsKey(clean)) {
            return false;
        }
        final Map<String, List<String>> next = new LinkedHashMap<>(groups(server, network));
        next.put(clean, List.of());
        save(server, network, networkOf(server, network).withGroups(next));
        return true;
    }

    /**
     * Adds the server {@code host} to the group {@code group} of {@code network}, making the group if it is new, and
     * takes it out of any other: a server is in one group at a time. The group "" is the standalone servers.
     */
    public static void add(final MinecraftServer server, final NetworkUuid network, final String group,
                           final String host) {
        final Map<String, List<String>> next = new LinkedHashMap<>();
        for (final Map.Entry<String, List<String>> other : groups(server, network).entrySet()) {
            final List<String> kept = new ArrayList<>(other.getValue());
            kept.remove(host);
            next.put(other.getKey(), List.copyOf(kept));
        }
        final List<String> members = new ArrayList<>(next.getOrDefault(group.trim(), List.of()));
        if (!members.contains(host)) {
            members.add(host);
        }
        next.put(group.trim(), List.copyOf(members));
        save(server, network, networkOf(server, network).withGroups(next));
    }

    /** Takes the server {@code host} out of the group {@code group} of {@code network}. */
    public static void remove(final MinecraftServer server, final NetworkUuid network, final String group,
                              final String host) {
        final Map<String, List<String>> next = new LinkedHashMap<>(groups(server, network));
        final List<String> members = new ArrayList<>(next.getOrDefault(group, List.of()));
        members.remove(host);
        next.put(group, List.copyOf(members));
        save(server, network, networkOf(server, network).withGroups(next));
    }

    /** Whether the alert of game time {@code time} is settled on {@code network}. */
    public static boolean settled(final MinecraftServer server, final NetworkUuid network, final long time) {
        return networkOf(server, network).settled().contains(time);
    }

    /** Settles the alert of game time {@code time} on {@code network}. */
    public static void settle(final MinecraftServer server, final NetworkUuid network, final long time) {
        final List<Long> next = new ArrayList<>(networkOf(server, network).settled());
        if (!next.contains(time)) {
            next.add(time);
        }
        while (next.size() > MOST_SETTLED) {
            next.removeFirst();
        }
        save(server, network, networkOf(server, network).withSettled(next));
    }

    /** What {@code network} asks to be alerted on: everything until it says otherwise, and nothing when it says so. */
    public static Set<String> alertOn(final MinecraftServer server, final NetworkUuid network) {
        final Set<String> kept = new TreeSet<>(networkOf(server, network).alertOn());
        if (kept.isEmpty()) {
            return EVERY_ALERT;
        }
        kept.remove(NO_ALERT);
        return kept;
    }

    /** Turns alerts of {@code kind} on or off for {@code network}. */
    public static void alertOn(final MinecraftServer server, final NetworkUuid network, final String kind,
                               final boolean on) {
        final Set<String> next = new TreeSet<>(alertOn(server, network));
        if (on) {
            next.add(kind);
        } else {
            next.remove(kind);
        }
        save(server, network, networkOf(server, network).withAlertOn(next.isEmpty() ? List.of(NO_ALERT)
                : List.copyOf(next)));
    }

    private static Network networkOf(final MinecraftServer server, final NetworkUuid network) {
        return Optional.ofNullable(STATE.get(server).networks().get(network.value().toString())).orElse(Network.EMPTY);
    }

    private static void save(final MinecraftServer server, final NetworkUuid network, final Network kept) {
        STATE.update(server, book -> book.withNetwork(network.value().toString(), kept));
    }

    /** The kinds of alert a network may ask for. */
    public static final class Alerts {
        public static final String HEAT = "heat";
        public static final String DISK = "disk";
        public static final String REFUSED = "refused";
        public static final String INSTALL = "install";
        public static final String JOB = "job";
        public static final String CALL = "call";

        private Alerts() {
        }
    }

    /* One network's groups, its settled alerts and what it asks to be alerted on. */
    private record Network(Map<String, List<String>> groups, List<Long> settled, List<String> alertOn) {

        static final Network EMPTY = new Network(Map.of(), List.of(), List.of());

        Network {
            groups = new LinkedHashMap<>(groups);
            settled = List.copyOf(settled);
            alertOn = List.copyOf(alertOn);
        }

        Network withGroups(final Map<String, List<String>> next) {
            return new Network(next, settled, alertOn);
        }

        Network withSettled(final List<Long> next) {
            return new Network(groups, next, alertOn);
        }

        Network withAlertOn(final List<String> next) {
            return new Network(groups, settled, next);
        }
    }

    /*
     * Every server's admin password, by its node, every network's part, by its id, and the node each server told apart
     * from a copy had before, by the one it has now.
     */
    private record Book(Map<String, String> admins, Map<String, Network> networks, Map<String, String> renewed) {

        static final Book EMPTY = new Book(Map.of(), Map.of(), Map.of());

        Book {
            admins = Map.copyOf(admins);
            networks = Map.copyOf(networks);
            renewed = Map.copyOf(renewed);
        }

        Book withAdmin(final String node, final String password) {
            final Map<String, String> next = new HashMap<>(admins);
            if (password.isEmpty()) {
                next.remove(node);
            } else {
                next.put(node, password);
            }
            return new Book(next, networks, renewed);
        }

        Book withRenewed(final String node, final String was) {
            final Map<String, String> next = new HashMap<>(renewed);
            next.put(node, was);
            return new Book(admins, networks, next);
        }

        Book withNetwork(final String network, final Network kept) {
            final Map<String, Network> next = new HashMap<>(networks);
            next.put(network, kept);
            return new Book(admins, next, renewed);
        }
    }
}
