/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.wan.FederationEdge;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * What the network tools (ping, nslookup, dig, ipconfig, ip, traceroute) ask of the world: the machine they run on
 * and its addresses, and what a name or an address reaches (computers/docs/design/internet.md).
 */
public final class NetTools {

    /* A round trip inside one network, in milliseconds: a LAN answers in well under one. */
    private static final double LAN_MS = 0.4;
    /* What each border of a federation adds to a round trip, in milliseconds. */
    private static final double BORDER_MS = 18.0;
    /* The round trip to a network's own gateway, in milliseconds. */
    private static final double GATEWAY_MS = 1.0;
    /* A game tick in milliseconds, which is what a line's wait is counted in. */
    private static final double MS_PER_TICK = 50.0;

    private NetTools() {
    }

    /**
     * The machine a tool runs on, as the network sees it.
     *
     * @param level   where it stands
     * @param machine the machine
     * @param network its network
     * @param address its addresses
     * @param zone    its network's own domain
     * @param dns     its DNS server's addresses: the Mainframe's
     * @param dnsName its DNS server's full name
     * @param gateway its default gateway, the WAN Gateway's shared address
     */
    public record Self(ServerLevel level, BlockEntity machine, NetworkUuid network,
                       MachineAddresses.Address address, String zone, DnsResolver.Host dns, String dnsName,
                       Ipv4 gateway) {
    }

    /**
     * A gateway on the way to another network, as traceroute names it.
     *
     * @param address the address it answers from: the asking network's own gateway first, then the outside address of
     *                each network crossed
     * @param millis  the round trip as far as it, in milliseconds
     */
    public record Hop(String address, double millis) {
    }

    /**
     * What a name or an address reached.
     *
     * @param name   the full name it answers to
     * @param ipv4   its IPv4 address as the asking network sees it: its own inside its network, and its network's
     *               public one from another, whose gateway sends on what its port rules say
     * @param ipv6   its IPv6 address, empty when it has none
     * @param chain  the CNAMEs followed to it
     * @param way    the gateways crossed on the way, none inside one network
     * @param waitMs what the lines crossed add to a round trip, in milliseconds
     * @param up     whether a running machine answers at that address
     */
    public record Target(String name, String ipv4, String ipv6, List<String> chain, List<Hop> way, double waitMs,
                         boolean up) {

        public Target {
            chain = List.copyOf(chain);
            way = List.copyOf(way);
        }

        /** How many network borders lie between, 0 inside one network. */
        public int borders() {
            return way.size();
        }

        /** The round trip to it, in milliseconds. */
        public double roundTripMs() {
            return LAN_MS + waitMs;
        }
    }

    /**
     * A computer a name picked out, on the asking network or on one federated with it.
     *
     * @param host    the computer
     * @param network the network it is on
     * @param level   the dimension that network is in
     */
    public record Machine(NetworkHosts.Host host, NetworkUuid network, ServerLevel level) {
    }

    /**
     * The machine {@code host} is, when it is a computer on a network: a machine of its own, or a cabinet's server its
     * screen acts on, addressed by that server's own node.
     */
    public static Optional<Self> self(final Object host) {
        if (!(host instanceof BlockEntity machine) || !(machine.getLevel() instanceof ServerLevel level)) {
            return Optional.empty();
        }
        final Optional<NetworkUuid> on = networkOf(host);
        if (on.isEmpty()) {
            return Optional.empty();
        }
        final NetworkUuid network = on.get();
        final Optional<MachineAddresses.Address> held = host instanceof AbstractComputerBlockEntity computer
                ? MachineAddresses.of(level.getServer(), computer)
                : serverNode(host).flatMap(node -> HostIndex.nodeOf(level, network, node))
                        .map(server -> server.address(level, network));
        return held.map(address -> selfAt(level, machine, network, address));
    }

    /** What {@code query}, a name or an IPv4 address, reaches from {@code self}'s network. */
    public static Optional<Target> reach(final Self self, final String query) {
        final Optional<Ipv4> literal = Ipv4.parse(query);
        if (literal.isPresent()) {
            return Optional.of(byAddress(self, literal.get().toString()));
        }
        return NetworkDns.resolve(self.level(), self.network(), query).map(answer -> {
            final NetworkUuid far = new NetworkUuid(answer.network());
            final boolean up = running(self.level(), far, answer.host().ipv4());
            if (far.equals(self.network())) {
                return new Target(answer.name(), answer.host().ipv4(), answer.host().ipv6(), answer.chain(),
                        List.of(), 0.0, up);
            }
            /*
             * From outside, a network's computers are behind its one public address: its own range is no other
             * network's to route to, so an answer handing it out named an address nothing could then reach.
             */
            final String outside = Addresses.publicOf(self.level().getServer(), far).map(Ipv4::toString)
                    .orElse(answer.host().ipv4());
            final List<Hop> way = wayTo(self, far);
            return new Target(answer.name(), outside, answer.host().ipv6(), answer.chain(), way, waitOf(self, far),
                    up);
        });
    }

    /**
     * The computer {@code name} picks out for a machine of {@code asking}: a hostname of its own network, or the full
     * name of a computer of a network federated with it (computers/docs/design/internet.md). One place for every tool
     * that goes to a computer by name, so ssh, a network path and a program reach what ping answers for.
     */
    public static Optional<Machine> machine(final ServerLevel level, final NetworkUuid asking, final String name) {
        final String wanted = name == null ? "" : name.strip();
        if (wanted.isEmpty()) {
            return Optional.empty();
        }
        if (wanted.indexOf('.') < 0) {
            return HostIndex.hostnameOf(level, asking, wanted).map(host -> new Machine(host, asking, level));
        }
        final Optional<DnsResolver.Answer> answer = NetworkDns.resolve(level, asking, wanted);
        if (answer.isEmpty()) {
            return Optional.empty();
        }
        final NetworkUuid far = new NetworkUuid(answer.get().network());
        final ServerLevel there = DataWires.homeOf(level, far);
        // By the address the far network's own DNS holds for it, which is the computer's whatever name led to it.
        return Ipv4.parse(answer.get().host().ipv4()).flatMap(address -> HostIndex.ipv4Of(there, far, address))
                .map(host -> new Machine(host, far, there));
    }

    /** {@code self} as its network knows it: the machine, or the server of its cabinet the screen acts on. */
    public static Optional<NetworkHosts.Host> hostOf(final Self self) {
        final Optional<NodeUuid> node = self.machine() instanceof AbstractComputerBlockEntity computer
                ? Optional.ofNullable(computer.nodeUuid()) : serverNode(self.machine());
        return node.flatMap(held -> HostIndex.nodeOf(self.level(), self.network(), held));
    }

    /** The networks between {@code self}'s and {@code far}, gateways first, as traceroute walks them. */
    public static List<UUID> hopsTo(final Self self, final UUID far) {
        return WanFederation.of(self.level()).path(self.network(), new NetworkUuid(far), self.level().getGameTime())
                .map(FederationPath::networks).orElse(List.of()).stream().map(NetworkUuid::value).toList();
    }

    /* The machine at {@code address} of {@code network}, with its network's DNS server: the Mainframe, by its name. */
    private static Self selfAt(final ServerLevel level, final BlockEntity machine, final NetworkUuid network,
                               final MachineAddresses.Address address) {
        final Ipv4 base = AddressPlan.privateBase(network.value());
        final Ipv4 mainframe = AddressPlan.host(base, AddressPlan.MAINFRAME);
        final String zone = NetworkDns.zone(level.getServer(), network);
        final DnsResolver.Host dns = new DnsResolver.Host(mainframe.toString(),
                AddressPlan.ipv6(Addresses.prefixOf(level.getServer(), network), AddressPlan.MAINFRAME));
        final String dnsName = HostIndex.ipv4Of(level, network, mainframe)
                .map(server -> server.hostname() + "." + zone).orElse(zone);
        return new Self(level, machine, network, address, zone, dns, dnsName,
                AddressPlan.host(base, AddressPlan.GATEWAY));
    }

    /* An address typed as numbers: a machine of the network's own range answers, if one holds it and runs. */
    private static Target byAddress(final Self self, final String ipv4) {
        final MinecraftServer server = self.level().getServer();
        // The public address of a network this one reaches is its gateway's, which answers while the way is up.
        for (final FederationPath path : WanFederation.of(self.level()).reachable(self.network(),
                self.level().getGameTime())) {
            if (Addresses.publicOf(server, path.target()).map(Ipv4::toString).filter(ipv4::equals).isPresent()) {
                return new Target(ipv4, ipv4, "", List.of(), wayAlong(self, path), waitAlong(path), true);
            }
        }
        return new Target(ipv4, ipv4, "", List.of(), List.of(), 0.0, running(self.level(), self.network(), ipv4));
    }

    private static Optional<FederationPath> pathTo(final Self self, final NetworkUuid far) {
        return WanFederation.of(self.level()).path(self.network(), far, self.level().getGameTime());
    }

    /* The gateways crossed to {@code far}; this network's own alone when the way is not known. */
    private static List<Hop> wayTo(final Self self, final NetworkUuid far) {
        return pathTo(self, far).map(path -> wayAlong(self, path))
                .orElseGet(() -> List.of(new Hop(self.gateway().toString(), GATEWAY_MS)));
    }

    private static double waitOf(final Self self, final NetworkUuid far) {
        return pathTo(self, far).map(NetTools::waitAlong).orElse(BORDER_MS);
    }

    /*
     * Each border answers from the gateway the way leaves by: this network's own, on its inside address, then the
     * outside address of every network passed through, which is the one the next line arrives at.
     */
    private static List<Hop> wayAlong(final Self self, final FederationPath path) {
        final MinecraftServer server = self.level().getServer();
        final List<Hop> way = new ArrayList<>();
        double millis = GATEWAY_MS;
        for (int border = 0; border < path.out().size(); border++) {
            final NetworkUuid leaving = path.networks().get(border);
            final String address = border == 0 ? self.gateway().toString()
                    : Addresses.publicOf(server, leaving).map(Ipv4::toString).orElseGet(() -> AddressPlan.host(
                            AddressPlan.privateBase(leaving.value()), AddressPlan.GATEWAY).toString());
            way.add(new Hop(address, millis));
            millis += waitAcross(path.out().get(border));
        }
        return way;
    }

    /* What the lines of a way add to a round trip: each one's own wait, as a call across it is really kept. */
    private static double waitAlong(final FederationPath path) {
        double millis = 0.0;
        for (final FederationEdge side : path.out()) {
            millis += waitAcross(side);
        }
        return millis;
    }

    /* A line that keeps a call waiting, a modem's or an interstellar one, says how long; any other is a border. */
    private static double waitAcross(final FederationEdge side) {
        final int ticks = side.pace().lagTicks();
        return ticks > 0 ? ticks * MS_PER_TICK : BORDER_MS;
    }

    /* The network {@code host} is on: a machine's own, or its cabinet's for a server. */
    private static Optional<NetworkUuid> networkOf(final Object host) {
        if (host instanceof AbstractComputerBlockEntity computer) {
            return Optional.ofNullable(computer.networkUuid());
        }
        return host instanceof IServerHost cabinet ? Optional.ofNullable(cabinet.networkUuid()) : Optional.empty();
    }

    /* The node of the server a cabinet's screen acts on, when it is one. */
    private static Optional<NodeUuid> serverNode(final Object host) {
        if (!(host instanceof IServerHost cabinet) || cabinet.soleComputerSlot() < 0) {
            return Optional.empty();
        }
        final UUID node = ServerItem.nodeUuid(cabinet.getServers().getStackInSlot(cabinet.soleComputerSlot()));
        return node == null ? Optional.empty() : Optional.of(new NodeUuid(node));
    }

    /* Whether a running machine of {@code network} holds {@code ipv4}. */
    private static boolean running(final ServerLevel level, final NetworkUuid network, final String ipv4) {
        // A machine found in the index is checked against its block, its power with it, before it is handed out.
        return Ipv4.parse(ipv4).flatMap(address -> HostIndex.ipv4Of(level, network, address))
                .map(NetworkHosts.Host::running).orElse(false);
    }
}
