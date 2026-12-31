/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.AddressActions;
import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.Certificate;
import dev.jstech.computers.internet.CertificateBook;
import dev.jstech.computers.internet.DnsRecord;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.DomainConflicts;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.MachineAddresses;
import dev.jstech.computers.internet.NameConflicts;
import dev.jstech.computers.internet.NetworkCertificates;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.OwnDomain;
import dev.jstech.computers.internet.PortForward;
import dev.jstech.computers.internet.PortForwards;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.RootCertificates;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.PayloadNumbers;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.UnixTree;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.PosixPath;
import dev.jstech.computers.wan.FederatedSends;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The Network Manager's Addressing tab on the server (computers/docs/design/internet.md): what it shows, and what is
 * done on it: an address fixed or let go back to a lease, a hostname given, a domain or a name in one set.
 */
@TextHolder
public final class NetworkAddressingPayloads {

    /** A network renamed to a name another holds: names, and so domains, are unique on the server. */
    static final TextKey NAME_TAKEN = TextKey.of("jsc.addressing.name_taken",
            "A network on this server is already called %s. Names, and so domains, are unique: %s.com is taken.");
    private static final TextKey NO_COMPUTER = TextKey.of("jsc.addressing.no_computer",
            "that computer is not on this network now");
    private static final TextKey BAD_HOSTNAME = TextKey.of("jsc.addressing.bad_hostname",
            "%s is not a hostname: lower case letters, digits and hyphens, at most 63, no hyphen at an end");
    private static final TextKey BAD_TYPE = TextKey.of("jsc.addressing.bad_type",
            "%s is not a record type: A, AAAA or CNAME");
    private static final TextKey BAD_PROTOCOL = TextKey.of("jsc.addressing.bad_protocol",
            "%s is not a protocol: TCP or UDP");
    private static final TextKey RULE_GONE = TextKey.of("jsc.addressing.rule_gone",
            "that rule is no longer there: somebody took it out or changed it meanwhile");
    /* How many words setting a name takes: the domain, the name, the type and where it points. */
    private static final int MOST_NAME_ARGS = 4;
    /* How many words putting a forwarding rule in place takes: the rule it replaces and its six fields. */
    private static final int RULE_ARGS = 7;
    /* How many words issuing a certificate takes: the name it is for, the other it covers, the days it lasts. */
    private static final int CERT_ARGS = 3;
    private static final TextKey NO_AUTHORITY = TextKey.of("jsc.addressing.no_authority",
            "this network runs no certificate authority to export");
    private static final TextKey EXPORTED = TextKey.of("jsc.addressing.exported",
            "The root certificate was saved on this computer as %s.");

    private NetworkAddressingPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, NetworkAddressingPayload.Request.TYPE,
                NetworkAddressingPayload.Request.STREAM_CODEC,
                ComputerAccess.machineOrFace(NetworkAddressingPayload.Request::hostPos),
                (payload, player, level) -> tell(player, level, payload.hostPos(), Text.EMPTY, false));
        ComputerAccess.accept(registrar, NetworkAddressingPayload.Act.TYPE, NetworkAddressingPayload.Act.STREAM_CODEC,
                ComputerAccess.machine(NetworkAddressingPayload.Act::hostPos), NetworkAddressingPayloads::handleAct);
        registrar.playToClient(NetworkAddressingPayload.TYPE, NetworkAddressingPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> NetworkManagerApp.acceptAddressing(payload)));
    }

    /**
     * What the Addressing tab of the Network Manager on {@code mainframe} shows, null when it is on no network:
     * {@code answer} to something done on the tab, {@code notice} being why it was refused, or a look at it.
     */
    @Nullable
    public static NetworkAddressingPayload collect(final ServerLevel level, final MainframeBlockEntity mainframe,
                                                   final Text notice, final boolean answer) {
        final NetworkUuid network = mainframe.networkUuid();
        if (network == null) {
            return null;
        }
        final MinecraftServer server = level.getServer();
        final List<OwnDomain> owned = Domains.of(server, network);
        final List<String> domains = new ArrayList<>();
        domains.add(NetworkDns.zone(server, network));
        owned.forEach(domain -> domains.add(domain.name()));
        final Federated federated = federated(level, network);
        final CertificateBook book = NetworkCertificates.of(server, network);
        return new NetworkAddressingPayload(mainframe.hostAddress(), domains,
                Addresses.publicOf(server, network).map(Ipv4::toString).orElse(""), federated.gateways(),
                Addresses.prefixOf(server, network),
                AddressPlan.privateBase(network.value()) + "/" + AddressPlan.PREFIX_LENGTH, rows(level, network),
                owned.stream().map(one -> domain(level, network, one)).toList(), notice, federated.gateway(),
                federated.names(), rules(level, network), authority(level, network, book),
                certificates(server, book), answer);
    }

    /* The network's computers, servers in their cabinets among them, each with its addresses; a shared name marked. */
    private static List<NetworkAddressingPayload.Row> rows(final ServerLevel level, final NetworkUuid network) {
        final List<NetworkHosts.Host> hosts = HostIndex.hostsOf(level, network);
        final Set<String> shared = HostIndex.of(level, network).shared();
        final List<NetworkAddressingPayload.Row> rows = new ArrayList<>(hosts.size());
        for (final NetworkHosts.Host host : hosts) {
            final MachineAddresses.Address address = host.address(level, network);
            rows.add(new NetworkAddressingPayload.Row(host.node().value().toString(), host.description(),
                    host.hostname(), address.ipv4().toString(), address.ipv6(), address.fixed(),
                    shared.contains(host.hostname())));
        }
        return rows;
    }

    /* A domain the network gave itself, with the network federated with it that holds the same one, if any does. */
    private static NetworkAddressingPayload.Domain domain(final ServerLevel level, final NetworkUuid network,
                                                          final OwnDomain domain) {
        final MinecraftServer server = level.getServer();
        final String conflict = DomainConflicts.with(level, network, domain.name())
                .map(other -> NetworkNames.of(server, other).orElseGet(() -> NetworkDns.zone(server, other)))
                .orElse("");
        return new NetworkAddressingPayload.Domain(domain.name(), domain.everyComputer(), domain.records().stream()
                .map(r -> new NetworkAddressingPayload.Name(r.name(), r.type().id(), r.target(),
                        NetworkDns.resolve(level, network, "@".equals(r.name()) ? domain.name()
                                : r.name() + "." + domain.name()).isPresent()))
                .toList(), conflict);
    }

    /* The forwarding rules, each with the address its computer inside holds now, empty when none answers to it. */
    private static List<NetworkAddressingPayload.Rule> rules(final ServerLevel level, final NetworkUuid network) {
        final List<NetworkAddressingPayload.Rule> rules = new ArrayList<>();
        for (final PortForward rule : PortForwards.of(level.getServer(), network)) {
            final String inside = HostIndex.hostnameOf(level, network, rule.inside())
                    .map(host -> host.address(level, network).ipv4().toString()).orElse("");
            rules.add(new NetworkAddressingPayload.Rule(rule.name(), rule.outside(), rule.protocol().shown(),
                    rule.inside(), inside, rule.insidePort(), rule.on()));
        }
        return rules;
    }

    /* How the network reaches others, from one pass over the paths federation gives it. */
    private static Federated federated(final ServerLevel level, final NetworkUuid network) {
        String gateway = "";
        final Set<Long> lines = new HashSet<>();
        final Set<String> names = new LinkedHashSet<>();
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            if (!path.out().isEmpty()) {
                final long out = path.out().getFirst().gateway();
                gateway = gateway.isEmpty() ? WanFederation.gatewayName(level, out) : gateway;
                lines.add(out);
            }
            // The network's own name, as SEND TO NETWORK and net list have it, and not its gateway's.
            names.add(FederatedSends.nameOf(level, path.target()));
        }
        return new Federated(gateway, lines.size(), List.copyOf(names));
    }

    private static List<NetworkAddressingPayload.Cert> certificates(final MinecraftServer server,
                                                                    final CertificateBook book) {
        final long today = NetworkCertificates.today(server);
        final List<NetworkAddressingPayload.Cert> certificates = new ArrayList<>();
        for (final Certificate one : book.certificates()) {
            certificates.add(new NetworkAddressingPayload.Cert(one.serial(), one.name(),
                    String.join(", ", one.names().subList(Math.min(1, one.names().size()), one.names().size())),
                    one.issued(), one.expires(),
                    one.state(today).id()));
        }
        return certificates;
    }

    /* The network's authority as the Certificates page shows it: its name, and the server it runs on by its names. */
    private static NetworkAddressingPayload.Authority authority(final ServerLevel level, final NetworkUuid network,
                                                                final CertificateBook book) {
        if (book.authority().isEmpty()) {
            return NetworkAddressingPayload.Authority.NONE;
        }
        final CertificateBook.Authority held = book.authority().get();
        final Optional<NetworkHosts.Host> host = host(level, network, held.node());
        final String named = host.map(NetworkHosts.Host::description).filter(d -> !d.isEmpty()).orElse("");
        final String hostname = host.map(NetworkHosts.Host::hostname).orElse(held.hostname());
        return new NetworkAddressingPayload.Authority(held.name(), hostname, named.isEmpty() ? hostname
                : hostname + " (" + named + ")");
    }

    private static void handleAct(final NetworkAddressingPayload.Act payload, final ServerPlayer player,
                                  final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof MainframeBlockEntity mainframe)
                || mainframe.networkUuid() == null) {
            return;
        }
        final Text notice = "ca_export".equals(payload.verb()) ? export(level, mainframe)
                : act(level, mainframe.networkUuid(), payload.verb(), payload.args()).orElse(Text.EMPTY);
        tell(player, level, payload.hostPos(), notice, true);
    }

    /*
     * Writes the network's root certificate to the Mainframe whose Network Manager asked, where its system keeps a
     * user's files, and says where; or why not. It is the file another network's computers trust it with.
     */
    private static Text export(final ServerLevel level, final MainframeBlockEntity mainframe) {
        final NetworkUuid network = mainframe.networkUuid();
        final Optional<CertificateBook.Authority> authority = NetworkCertificates.of(level.getServer(), network)
                .authority();
        final FileService files = mainframe.services() == null ? null : mainframe.services().files();
        if (authority.isEmpty() || files == null) {
            return NO_AUTHORITY.text();
        }
        final Platform system = mainframe.installedOs() == null ? null : mainframe.installedOs().platform();
        // The player's own folder, which ~ means at the prompt and the file manager opens on.
        final UnixTree tree = system == null ? UnixTree.HOME_AND_MEDIA : UnixTree.of(system);
        final String path = (system == Platform.FRAMES ? "C:\\" : PosixPath.render(tree, PosixPath.home(tree)) + "/")
                + RootCertificates.fileName(authority.get().name());
        final ICliComputer.FsResult written = files.writeFile(path, RootCertificates.text(network.value().toString(),
                authority.get().name()));
        return written.ok() ? EXPORTED.with(path) : written.message();
    }

    /* Does {@code verb} on {@code network}; the reason it was refused, if it was. */
    private static Optional<Text> act(final ServerLevel level, final NetworkUuid network, final String verb,
                                      final List<String> args) {
        final String first = args.isEmpty() ? "" : args.getFirst();
        return switch (verb) {
            case "fix" -> args.size() < 2 ? Optional.empty() : fix(level, network, first, args.get(1));
            case "release" -> release(level, network, first);
            case "rename" -> args.size() < 2 ? Optional.empty() : rename(level, network, first, args.get(1));
            case "add_domain" -> Domains.add(level.getServer(), network, first,
                    args.size() > 1 && "1".equals(args.get(1)));
            case "remove_domain" -> {
                Domains.remove(level.getServer(), network, first);
                yield Optional.empty();
            }
            case "set_name" -> args.size() < MOST_NAME_ARGS ? Optional.empty() : setName(level, network, args);
            case "remove_name" -> {
                if (args.size() > 1) {
                    Domains.removeName(level.getServer(), network, first, args.get(1));
                }
                yield Optional.empty();
            }
            case "put_rule" -> args.size() < RULE_ARGS ? Optional.empty() : putRule(level, network, args);
            case "remove_rule" -> {
                final int place = rulePlace(level, network, first);
                if (place < 0) {
                    yield Optional.of(RULE_GONE.text());
                }
                PortForwards.remove(level.getServer(), network, place);
                yield Optional.empty();
            }
            case "ca_setup" -> setUpAuthority(level, network, first);
            case "cert_issue" -> args.size() < CERT_ARGS ? Optional.empty() : issue(level, network, args);
            case "cert_renew" -> {
                NetworkCertificates.renew(level.getServer(), network, number(first));
                yield Optional.empty();
            }
            case "cert_revoke" -> {
                NetworkCertificates.revoke(level.getServer(), network, number(first));
                yield Optional.empty();
            }
            default -> Optional.empty();
        };
    }

    /* Lets the address of the computer whose node is {@code node} go back to a lease. */
    private static Optional<Text> release(final ServerLevel level, final NetworkUuid network, final String node) {
        final Optional<NetworkHosts.Host> host = host(level, network, node);
        if (host.isEmpty()) {
            return Optional.of(NO_COMPUTER.text());
        }
        Addresses.unfix(level.getServer(), network, host.get().node());
        return Optional.empty();
    }

    /* Sets the network's certificate authority up on the server whose node is {@code node}, named as the network. */
    private static Optional<Text> setUpAuthority(final ServerLevel level, final NetworkUuid network,
                                                 final String node) {
        final Optional<NetworkHosts.Host> host = host(level, network, node);
        if (host.isEmpty()) {
            return Optional.of(NO_COMPUTER.text());
        }
        final NetworkHosts.Host server = host.get();
        final String name = NetworkNames.of(level.getServer(), network).orElse(server.hostname());
        return NetworkCertificates.setUp(level.getServer(), network, name, server.node().value().toString(),
                server.hostname());
    }

    /* Issues a certificate: the name it is for, the other name it covers, and the days it lasts. */
    private static Optional<Text> issue(final ServerLevel level, final NetworkUuid network, final List<String> args) {
        final Optional<Certificate.Validity> validity = Certificate.Validity.byDays(number(args.get(2)));
        if (validity.isEmpty()) {
            return Optional.empty();
        }
        return NetworkCertificates.issue(level.getServer(), network, args.getFirst(), args.get(1), validity.get());
    }

    /*
     * Puts a forwarding rule in place: the rule it takes the place of (-1 for a new one), name, outside port, protocol,
     * inside and on. An edit of a rule somebody took out meanwhile is refused rather than made a new one, or put over
     * whichever rule stands where that one stood.
     */
    private static Optional<Text> putRule(final ServerLevel level, final NetworkUuid network,
                                          final List<String> args) {
        final Optional<PortProtocol> protocol = PortProtocol.byId(args.get(3));
        if (protocol.isEmpty()) {
            return Optional.of(BAD_PROTOCOL.with(args.get(3)));
        }
        final boolean fresh = NetworkAddressingPayload.NEW_RULE.equals(args.getFirst());
        final int place = fresh ? -1 : rulePlace(level, network, args.getFirst());
        if (!fresh && place < 0) {
            return Optional.of(RULE_GONE.text());
        }
        return PortForwards.put(level.getServer(), network, place,
                new PortForward(args.get(1), number(args.get(2)), protocol.get(), args.get(4), number(args.get(5)),
                        "1".equals(args.get(6))));
    }

    /* Where the rule the tab names by its outside port and protocol, as 8080/tcp, is now; -1 when it is gone. */
    private static int rulePlace(final ServerLevel level, final NetworkUuid network, final String named) {
        final int slash = named.indexOf('/');
        final Optional<PortProtocol> protocol = slash < 0 ? Optional.empty()
                : PortProtocol.byId(named.substring(slash + 1));
        return protocol.isEmpty() ? -1 : PortForwards.placeOf(level.getServer(), network,
                number(named.substring(0, slash)), protocol.get());
    }

    /* A number the tab typed, or 0 when it is none, which every check after refuses as no port. */
    private static int number(final String typed) {
        return PayloadNumbers.of(typed, 0);
    }

    private static Optional<Text> fix(final ServerLevel level, final NetworkUuid network, final String node,
                                      final String typed) {
        final Optional<NetworkHosts.Host> host = host(level, network, node);
        if (host.isEmpty()) {
            return Optional.of(NO_COMPUTER.text());
        }
        return AddressActions.fix(level, network, host.get().node(), typed);
    }

    private static Optional<Text> rename(final ServerLevel level, final NetworkUuid network, final String node,
                                         final String hostname) {
        final Optional<NetworkHosts.Host> host = host(level, network, node);
        if (host.isEmpty() || host.get().console() == null) {
            return Optional.of(NO_COMPUTER.text());
        }
        final String wanted = hostname.strip().toLowerCase(Locale.ROOT);
        if (!wanted.isEmpty() && !Hostnames.valid(wanted)) {
            return Optional.of(BAD_HOSTNAME.with(hostname));
        }
        // A server's system is kept in its cabinet, which is the block that saves it.
        host.get().console().setChosenHostname(wanted);
        host.get().block().setChanged();
        if (!wanted.isEmpty()) {
            NameConflicts.tell(level, network, wanted);
        }
        return Optional.empty();
    }

    private static Optional<Text> setName(final ServerLevel level, final NetworkUuid network,
                                          final List<String> args) {
        final Optional<DnsRecord.Type> type = DnsRecord.Type.byId(args.get(2).toUpperCase(Locale.ROOT));
        if (type.isEmpty()) {
            return Optional.of(BAD_TYPE.with(args.get(2)));
        }
        return Domains.setName(level.getServer(), network, args.getFirst(),
                new DnsRecord(args.get(1).toLowerCase(Locale.ROOT), type.get(), args.get(3).strip()));
    }

    /* The computer of {@code network} whose node is {@code node}, a server in its cabinet as well, if it is loaded. */
    private static Optional<NetworkHosts.Host> host(final ServerLevel level, final NetworkUuid network,
                                                    final String node) {
        try {
            return HostIndex.nodeOf(level, network, new NodeUuid(UUID.fromString(node)));
        } catch (final IllegalArgumentException notANode) {
            // Not a node at all, as a window from an older client could send: no computer holds it.
            return Optional.empty();
        }
    }

    private static void tell(final ServerPlayer player, final ServerLevel level, final IHostAddress host,
                             final Text notice, final boolean answer) {
        if (Hosts.at(level, host) instanceof MainframeBlockEntity mainframe) {
            final NetworkAddressingPayload payload = collect(level, mainframe, notice, answer);
            if (payload != null) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    /*
     * How the network reaches others: the gateway it leaves by, how many of its WAN Gateways have a line up, all
     * sharing its one public address, and the names of the networks it reaches.
     */
    private record Federated(String gateway, int gateways, List<String> names) {

        private Federated {
            names = List.copyOf(names);
        }
    }
}
