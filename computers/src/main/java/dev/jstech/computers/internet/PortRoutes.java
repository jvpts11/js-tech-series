/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Where a program's packet to an address and a port goes (computers/docs/design/internet.md): to a computer of its own
 * network straight; to one of another network it reaches over IPv6 straight, since IPv6 addresses are global; and over
 * IPv4 to the other network's public address, whose gateway sends it on only through a port forwarding rule. A name is
 * asked of the network's DNS first. Each way takes a tick to cross a network, one more when the sender is on Wi-Fi, and
 * one for every link between networks, as a value sent on a channel does.
 */
@TextHolder
public final class PortRoutes {

    /** The names and addresses a computer reaches itself by, whatever its own are. */
    private static final List<String> LOOPBACK = List.of("localhost", "127.0.0.1", "::1");

    private static final TextKey NO_SUCH_HOST = TextKey.of("jsc.ports.no_such_host", "no computer answers to %s");
    private static final TextKey NO_IPV4 = TextKey.of("jsc.ports.no_ipv4",
            "%s has only an IPv6 address, and this computer speaks no IPv6");
    private static final TextKey NOT_REACHED = TextKey.of("jsc.ports.not_reached",
            "%s is on no network this one reaches");
    private static final TextKey NOT_ALLOWED = TextKey.of("jsc.ports.not_allowed",
            "the network holding %s does not let this one call its computers");
    private static final TextKey NO_FORWARD = TextKey.of("jsc.ports.no_forward",
            "%s forwards nothing on %s %s: its computers are reached over IPv4 only through a rule");
    private static final TextKey BLOCKED_HERE = TextKey.of("jsc.ports.blocked_here",
            "this computer's firewall blocks %s port %s going out");
    private static final TextKey TIMED_OUT = TextKey.of("jsc.ports.timed_out",
            "connection to %s on port %s timed out");

    private PortRoutes() {
    }

    /**
     * Where a packet arrives.
     *
     * @param network the network of the computer it arrives at
     * @param host    the computer it arrives at
     * @param port    the port it arrives on
     * @param ticks   how many ticks it takes on its way
     * @param from    the address the computer it arrives at sees it come from: the sender's own on its network or over
     *                IPv6, its network's public address when it crossed a gateway over IPv4
     * @param to      the address the sender sees the far end by: its own on the network or over IPv6, its network's
     *                public address through a gateway
     */
    public record Route(NetworkUuid network, NetworkHosts.Host host, int port, int ticks, String from, String to) {

        public Route {
            Objects.requireNonNull(network, "network");
            Objects.requireNonNull(host, "host");
            Objects.requireNonNull(from, "from");
            Objects.requireNonNull(to, "to");
        }
    }

    /**
     * What came of looking for a way: the way, or why there is none.
     *
     * @param route   where the packet goes, null when it goes nowhere
     * @param refusal why it goes nowhere, null when it goes
     * @param lost    whether it got as far as a gateway that sent it nowhere, which a single message never learns
     * @param unknown whether no computer answers to the name at all, which curl says as a name it could not resolve
     */
    public record Found(@Nullable Route route, @Nullable Text refusal, boolean lost, boolean unknown) {

        static Found to(final Route route) {
            return new Found(route, null, false, false);
        }

        static Found refused(final Text why) {
            return new Found(null, why, false, false);
        }

        static Found lostAt(final Text why) {
            return new Found(null, why, true, false);
        }

        static Found unknownHost(final Text why) {
            return new Found(null, why, false, true);
        }

        /** Whether there is a way. */
        public boolean found() {
            return route != null;
        }

        /** The port it arrives on, or {@code asked} when it goes nowhere. */
        public int portOr(final int asked) {
            return route == null ? asked : route.port();
        }

        /** How many ticks it takes; one, for the word that it went nowhere, when it does. */
        public int ticks() {
            return route == null ? 1 : route.ticks();
        }

        /** The address the far end sees it come from, empty when it goes nowhere. */
        public String from() {
            return route == null ? "" : route.from();
        }

        /** Why it goes nowhere, in English as a program reads it; empty when it goes. */
        public String refusalText() {
            return route == null && refusal != null ? refusal.english() : "";
        }

        /** Whether the way ended at a federated network's gateway that forwards nothing to the computer asked. */
        public boolean unforwarded() {
            return refusal instanceof Text.Translated translated && translated.key() == NO_FORWARD;
        }

        /**
         * Why it goes nowhere, as a browser tells the cases apart: no such name, this computer's firewall, a far
         * firewall that drops it (a wait that runs out), or no way there at all.
         */
        public HttpRefusal refusalKind() {
            if (route != null) {
                return HttpRefusal.NONE;
            }
            if (unknown) {
                return HttpRefusal.NO_HOST;
            }
            final TextKey said = refusal instanceof Text.Translated translated ? translated.key() : null;
            if (said == TIMED_OUT) {
                return HttpRefusal.TIMED_OUT;
            }
            return said == BLOCKED_HERE ? HttpRefusal.BLOCKED_HERE : HttpRefusal.UNREACHABLE;
        }
    }

    /**
     * The way from {@code sender}, a computer of {@code network}, to {@code target} on {@code port}.
     *
     * @param wireless whether the sender is on Wi-Fi, a tick more on every way
     * @param target   a hostname, a full name, an IPv4 or an IPv6 address, or {@code localhost}
     */
    public static Found route(final ServerLevel level, final NetworkUuid network, final NetworkHosts.Host sender,
                              final boolean wireless, final String target, final int port,
                              final PortProtocol protocol) {
        final Found found = find(level, network, sender, wireless, target, port, protocol);
        final Route route = found.route();
        // A computer reaches itself whatever its firewall says, as its loopback always lets through.
        if (route == null || route.host().node().equals(sender.node())) {
            return found;
        }
        final boolean own = route.network().equals(network);
        if (!firewallOf(sender).allows(Firewall.Direction.OUT, protocol, port, own)) {
            return Found.refused(BLOCKED_HERE.with(protocol.shown(), port));
        }
        // The answer to a message it sent out is let back in, as nft and pf let in what belongs to a state they keep.
        if (!firewallOf(route.host()).allows(Firewall.Direction.IN, protocol, route.port(), own)
                && !(protocol == PortProtocol.UDP && PortNat.awaits(route.host().node(), route.port(), sender.node(),
                        level.getGameTime()))) {
            // A firewall that drops says nothing: a connection waits until it gives up, a message is lost.
            final Text silence = TIMED_OUT.with(route.to(), route.port());
            return protocol == PortProtocol.TCP ? Found.refused(silence) : Found.lostAt(silence);
        }
        return found;
    }

    /* The way, before either end's firewall has its say. */
    private static Found find(final ServerLevel level, final NetworkUuid network, final NetworkHosts.Host sender,
                              final boolean wireless, final String target, final int port,
                              final PortProtocol protocol) {
        final String wanted = plain(target);
        final MachineAddresses.Address own = sender.address(level, network);
        final int base = wireless ? 2 : 1;
        if (isSelf(level, network, sender, own, wanted)) {
            final String self = LOOPBACK.contains(wanted) ? wanted : own.ipv4().toString();
            return Found.to(new Route(network, sender, port, 1, self, self));
        }
        final Optional<Ipv4> ipv4 = Ipv4.parse(wanted);
        if (ipv4.isPresent()) {
            return byIpv4(level, network, own, base, ipv4.get(), port, protocol, wanted);
        }
        if (wanted.indexOf(':') >= 0) {
            return byIpv6(level, network, own, base, wanted, port, wanted);
        }
        // A plain hostname is this network's own, as DNS reads it; one two computers share is DNS's, which takes turns.
        if (wanted.indexOf('.') < 0 && !HostIndex.of(level, network).shared().contains(wanted)) {
            return byOwnHostname(level, network, own, base, wanted, port, target);
        }
        return byDns(level, network, own, base, wanted, port, protocol, target);
    }

    /* Whether {@code wanted} names the sender itself: loopback, its hostname, its full name, or an address of its. */
    private static boolean isSelf(final ServerLevel level, final NetworkUuid network, final NetworkHosts.Host sender,
                                  final MachineAddresses.Address own, final String wanted) {
        if (LOOPBACK.contains(wanted) || wanted.equals(sender.hostname()) || wanted.equals(own.ipv4().toString())
                || wanted.equalsIgnoreCase(own.ipv6())) {
            return true;
        }
        // Its full name has a dot in it: only a name with one is worth working the network's zone out for.
        return wanted.indexOf('.') >= 0 && wanted.equals(sender.fqdn(level, network));
    }

    /* A hostname of this network that one computer holds, found in its index. */
    private static Found byOwnHostname(final ServerLevel level, final NetworkUuid network,
                                       final MachineAddresses.Address own, final int base, final String wanted,
                                       final int port, final String target) {
        return HostIndex.hostnameOf(level, network, wanted)
                .map(named -> Found.to(new Route(network, named, port, base, own.ipv4().toString(),
                        named.address(level, network).ipv4().toString())))
                .orElseGet(() -> Found.unknownHost(NO_SUCH_HOST.with(target)));
    }

    /* A full name, or a hostname two computers share: as DNS answers it, on this network or another. */
    private static Found byDns(final ServerLevel level, final NetworkUuid network, final MachineAddresses.Address own,
                               final int base, final String wanted, final int port, final PortProtocol protocol,
                               final String target) {
        final Optional<DnsResolver.Answer> answer = NetworkDns.resolve(level, network, wanted);
        if (answer.isEmpty()) {
            return Found.unknownHost(NO_SUCH_HOST.with(target));
        }
        final DnsResolver.Host named = answer.get().host();
        if (answer.get().network().equals(network.value())) {
            // A name with only an IPv6 address is reached over IPv6, when this computer speaks it; never at the sender.
            final Optional<Ipv4> ipv4 = Ipv4.parse(named.ipv4());
            if (ipv4.isPresent()) {
                return byIpv4(level, network, own, base, ipv4.get(), port, protocol, wanted);
            }
            if (named.ipv6().isEmpty()) {
                return Found.unknownHost(NO_SUCH_HOST.with(target));
            }
            return own.ipv6().isEmpty() ? Found.unknownHost(NO_IPV4.with(target))
                    : byIpv6(level, network, own, base, named.ipv6(), port, wanted);
        }
        // Another network's computer: straight over IPv6 when both ends speak it, else through its gateway.
        if (!own.ipv6().isEmpty() && !named.ipv6().isEmpty()) {
            return byIpv6(level, network, own, base, named.ipv6(), port, wanted);
        }
        return throughGateway(level, network, own, base, new NetworkUuid(answer.get().network()), port, protocol,
                wanted);
    }

    /* An IPv4 address: one of this network's own, its public one, or another network's public one. */
    private static Found byIpv4(final ServerLevel level, final NetworkUuid network,
                                final MachineAddresses.Address own, final int base, final Ipv4 address,
                                final int port, final PortProtocol protocol, final String asked) {
        if (AddressPlan.hostOf(AddressPlan.privateBase(network.value()), address).isPresent()) {
            return HostIndex.ipv4Of(level, network, address)
                    .map(host -> Found.to(new Route(network, host, port, base, own.ipv4().toString(),
                            address.toString())))
                    .orElseGet(() -> Found.unknownHost(NO_SUCH_HOST.with(asked)));
        }
        final Optional<NetworkUuid> holder = publicHolder(level, network, address);
        if (holder.isEmpty()) {
            return Found.refused(NOT_REACHED.with(asked));
        }
        return throughGateway(level, network, own, base, holder.get(), port, protocol, asked);
    }

    /*
     * Through {@code far}'s gateway over IPv4: its rule for the port sends the packet on to a computer of its; the
     * computer sees it come from this network's public address. A network's own public address comes back in.
     */
    private static Found throughGateway(final ServerLevel level, final NetworkUuid network,
                                        final MachineAddresses.Address own, final int base, final NetworkUuid far,
                                        final int port, final PortProtocol protocol, final String asked) {
        int ticks = base;
        if (!far.equals(network)) {
            final FederationPath path = pathTo(level, network, far);
            if (path == null) {
                return Found.refused(NOT_REACHED.with(asked));
            }
            if (!path.allows(WanRight.CALL)) {
                return Found.refused(NOT_ALLOWED.with(asked));
            }
            ticks += path.hops() + path.lagTicks();
        }
        final String publicAddress = Addresses.publicOf(level.getServer(), far).map(Ipv4::toString).orElse(asked);
        final String from = far.equals(network) ? own.ipv4().toString()
                : Addresses.publicOf(level.getServer(), network).map(Ipv4::toString).orElse(own.ipv4().toString());
        final Optional<PortForward> rule = PortForwards.find(level.getServer(), far, port, protocol);
        if (rule.isEmpty()) {
            // An answer to a message one of its computers sent out comes back in through what the gateway remembers.
            final Optional<PortNat.Mapping> answer = PortNat.answer(far, protocol, port, level.getGameTime());
            final Optional<NetworkHosts.Host> answered = answer.flatMap(mapping ->
                    HostIndex.nodeOf(level, far, mapping.node()));
            if (answered.isPresent()) {
                return Found.to(new Route(far, answered.get(), answer.get().port(), ticks, from, publicAddress));
            }
            return Found.lostAt(NO_FORWARD.with(publicAddress, protocol.shown(), port));
        }
        final NetworkHosts.Host inside = HostIndex.hostnameOf(level, far, rule.get().inside()).orElse(null);
        if (inside == null) {
            return Found.refused(NO_SUCH_HOST.with(rule.get().inside() + "." + NetworkDns.zone(level.getServer(),
                    far)));
        }
        return Found.to(new Route(far, inside, rule.get().insidePort(), ticks, from, publicAddress));
    }

    /* An IPv6 address: global, so a computer of this network or of any it reaches, with no rule on the way. */
    private static Found byIpv6(final ServerLevel level, final NetworkUuid network,
                                final MachineAddresses.Address own, final int base, final String address,
                                final int port, final String asked) {
        final List<NetworkUuid> candidates = new ArrayList<>();
        candidates.add(network);
        final List<FederationPath> paths = WanFederation.of(level).reachable(network, level.getGameTime());
        for (final FederationPath path : paths) {
            candidates.add(path.target());
        }
        // Each candidate's index answers at once; the computers are walked only when none of the indexes has it.
        for (final NetworkUuid candidate : candidates) {
            final Optional<NetworkHosts.Host> indexed = HostIndex.indexedIpv6(level, candidate, address);
            if (indexed.isPresent()) {
                return toIpv6(level, network, own, base, address, port, asked, candidate, indexed.get());
            }
        }
        for (final NetworkUuid candidate : candidates) {
            final Optional<NetworkHosts.Host> walked = HostIndex.walkedIpv6(level, candidate, address);
            if (walked.isPresent()) {
                return toIpv6(level, network, own, base, address, port, asked, candidate, walked.get());
            }
        }
        return Found.refused(NOT_REACHED.with(asked));
    }

    /* The way to {@code host} of {@code candidate}, found by its IPv6 address: straight, or over a federation. */
    private static Found toIpv6(final ServerLevel level, final NetworkUuid network, final MachineAddresses.Address own,
                                final int base, final String address, final int port, final String asked,
                                final NetworkUuid candidate, final NetworkHosts.Host host) {
        if (candidate.equals(network)) {
            return Found.to(new Route(network, host, port, base, own.ipv6(), address));
        }
        final FederationPath path = pathTo(level, network, candidate);
        if (path == null || !path.allows(WanRight.CALL)) {
            return Found.refused(NOT_ALLOWED.with(asked));
        }
        // A telephone call on the way adds its modems' lag.
        return Found.to(new Route(candidate, host, port, base + path.hops() + path.lagTicks(), own.ipv6(), address));
    }

    /* The network whose public address is {@code address}: this one, or one it reaches. */
    private static Optional<NetworkUuid> publicHolder(final ServerLevel level, final NetworkUuid network,
                                                      final Ipv4 address) {
        if (Addresses.publicOf(level.getServer(), network).filter(address::equals).isPresent()) {
            return Optional.of(network);
        }
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            if (Addresses.publicOf(level.getServer(), path.target()).filter(address::equals).isPresent()) {
                return Optional.of(path.target());
            }
        }
        return Optional.empty();
    }

    /*
     * The firewall of a computer's system, or an open one for a computer with no system to keep one. A virtual machine
     * or a zone is a computer of its own on the network, so its own system's says, not its machine's.
     */
    private static Firewall firewallOf(final NetworkHosts.Host host) {
        final ComputerConsoleState console = host.guest() == null ? host.console()
                : host.osHost().map(IOsHost::console).orElse(null);
        return console == null ? Firewall.OPEN : console.firewall();
    }

    /* The nearest way from {@code network} to {@code far}, or null when it reaches it by none. */
    @Nullable
    private static FederationPath pathTo(final ServerLevel level, final NetworkUuid network, final NetworkUuid far) {
        FederationPath best = null;
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            if (path.target().equals(far) && (best == null || path.hops() < best.hops())) {
                best = path;
            }
        }
        return best;
    }

    /* A name or address as it is compared: no spaces round it, small letters, no brackets round an IPv6 one. */
    private static String plain(final String target) {
        String out = target.strip().toLowerCase(Locale.ROOT);
        if (out.startsWith("[") && out.endsWith("]")) {
            out = out.substring(1, out.length() - 1);
        }
        return out.endsWith(".") ? out.substring(0, out.length() - 1) : out;
    }
}
