/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
     * What a name or an address reached.
     *
     * @param name    the full name it answers to
     * @param ipv4    its IPv4 address
     * @param ipv6    its IPv6 address, empty when it has none
     * @param chain   the CNAMEs followed to it
     * @param borders how many network borders lie between, 0 inside one network
     * @param up      whether a running machine answers at that address
     */
    public record Target(String name, String ipv4, String ipv6, List<String> chain, int borders, boolean up) {

        public Target {
            chain = List.copyOf(chain);
        }

        /** The round trip to it, in milliseconds. */
        public double roundTripMs() {
            return LAN_MS + borders * BORDER_MS;
        }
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
            final int borders = far.equals(self.network()) ? 0 : bordersTo(self, far);
            return new Target(answer.name(), answer.host().ipv4(), answer.host().ipv6(), answer.chain(), borders,
                    running(self.level(), far, answer.host().ipv4()));
        });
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
        return new Target(ipv4, ipv4, "", List.of(), 0, running(self.level(), self.network(), ipv4));
    }

    private static int bordersTo(final Self self, final NetworkUuid far) {
        return WanFederation.of(self.level()).path(self.network(), far, self.level().getGameTime())
                .map(path -> path.networks().size() - 1).orElse(1);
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
