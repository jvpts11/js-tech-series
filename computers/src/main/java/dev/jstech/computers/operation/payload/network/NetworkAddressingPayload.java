/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what the Network Manager's Addressing tab shows (computers/docs/design/internet.md): the network's
 * own addresses, every computer's name, hostname and addresses and how it got them, and the domains the network gave
 * itself with the names set in them. Every text is cut to its bound here, so nothing past a codec's length is sent.
 *
 * @param hostPos    the Mainframe whose Network Manager asked
 * @param domains    the network's domains, its own {@code <name>.com} first
 * @param publicIpv4 its public IPv4, empty while it has none
 * @param gateways   how many WAN Gateways share that address
 * @param prefix     its IPv6 prefix
 * @param inside     its private range
 * @param rows       its computers
 * @param own        the domains it gave itself
 * @param notice     why the last thing done on the tab was refused, empty when it was not
 * @param gateway    the name of its WAN Gateway, empty while it has none up
 * @param federated  the networks it is federated with, by the names their gateways go by
 * @param rules      its gateway's port forwarding
 * @param authority  its certificate authority; its name empty while it runs none
 * @param certificates the certificates the authority issued
 * @param computers  how many computers the network has, more than {@code rows} lists on one larger than a tab lists
 */
public record NetworkAddressingPayload(IHostAddress hostPos, List<String> domains, String publicIpv4, int gateways,
                                       String prefix, String inside, List<Row> rows, List<Domain> own, Text notice,
                                       String gateway, List<String> federated, List<Rule> rules, Authority authority,
                                       List<Cert> certificates, int computers)
        implements CustomPacketPayload {

    /** The most computers a tab lists; past it, the tab says how many of them it shows. */
    public static final int MOST_ROWS = 512;
    /** The most domains a tab lists. */
    public static final int MOST_DOMAINS = 16;
    /** The most names one domain shows. */
    public static final int MOST_RECORDS = 64;
    /** The most words one action carries: the forwarding rule it is about and its six fields. */
    public static final int MOST_ARGS = 7;
    /** What an action that puts a forwarding rule in place names instead of one, for a new rule. */
    public static final String NEW_RULE = "-1";
    /** The most networks the gateway's lines are shown reaching. */
    public static final int MOST_FEDERATED = 32;
    /** The most forwarding rules a tab lists. */
    public static final int MOST_RULES = 32;
    /** The most certificates a tab lists. */
    public static final int MOST_CERTIFICATES = 64;
    /** The longest text any field carries. */
    public static final int MOST_TEXT = 253;
    private static final int MOST_ID = 36;

    public static final CustomPacketPayload.Type<NetworkAddressingPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "network_addressing"));

    /**
     * One computer of the network.
     *
     * @param node      its node's id, which the tab's actions name it by
     * @param name      the description a player gave it
     * @param hostname  its hostname
     * @param ipv4      its IPv4 address
     * @param ipv6      its IPv6 address, empty when its system has none
     * @param fixed     whether its address is fixed rather than leased
     * @param duplicate whether another computer of the network holds its hostname too
     */
    public record Row(String node, String name, String hostname, String ipv4, String ipv6, boolean fixed,
                      boolean duplicate) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Row> STREAM_CODEC = StreamCodec.of(
                (buf, row) -> {
                    buf.writeUtf(row.node(), MOST_ID);
                    buf.writeUtf(row.name(), MOST_TEXT);
                    buf.writeUtf(row.hostname(), MOST_TEXT);
                    buf.writeUtf(row.ipv4(), MOST_TEXT);
                    buf.writeUtf(row.ipv6(), MOST_TEXT);
                    buf.writeBoolean(row.fixed());
                    buf.writeBoolean(row.duplicate());
                },
                buf -> new Row(buf.readUtf(MOST_ID), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readBoolean(), buf.readBoolean()));

        public Row {
            node = TextBounds.clip(node, MOST_ID);
            name = TextBounds.clip(name, MOST_TEXT);
            hostname = TextBounds.clip(hostname, MOST_TEXT);
            ipv4 = TextBounds.clip(ipv4, MOST_TEXT);
            ipv6 = TextBounds.clip(ipv6, MOST_TEXT);
        }
    }

    /**
     * A name set in one of the network's domains.
     *
     * @param name   the name under the domain, {@code @} for the domain itself
     * @param type   A, AAAA or CNAME
     * @param target what it points to
     */
    public record Name(String name, String type, String target) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Name> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_TEXT), Name::name,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Name::type,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Name::target,
                Name::new);

        public Name {
            name = TextBounds.clip(name, MOST_TEXT);
            type = TextBounds.clip(type, MOST_TEXT);
            target = TextBounds.clip(target, MOST_TEXT);
        }
    }

    /**
     * A domain the network gave itself.
     *
     * @param name          the domain
     * @param everyComputer whether every computer is named under it too
     * @param names         the names set in it
     * @param conflict      the network federated with this one that gave itself the same domain, empty for none
     */
    public record Domain(String name, boolean everyComputer, List<Name> names, String conflict) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Domain> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_TEXT), Domain::name,
                ByteBufCodecs.BOOL, Domain::everyComputer,
                Name.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_RECORDS)), Domain::names,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Domain::conflict,
                Domain::new);

        public Domain {
            name = TextBounds.clip(name, MOST_TEXT);
            names = List.copyOf(names.size() > MOST_RECORDS ? names.subList(0, MOST_RECORDS) : names);
            conflict = TextBounds.clip(conflict, MOST_TEXT);
        }
    }

    /**
     * A port forwarding rule of the network's gateway.
     *
     * @param name       what the player called it
     * @param outside    the port of the network's public address
     * @param protocol   TCP or UDP
     * @param inside     the hostname of the computer it goes to
     * @param insideIpv4 that computer's address now, empty when no computer of the network holds the hostname
     * @param insidePort the port it goes to there
     * @param on         whether it is in force
     */
    public record Rule(String name, int outside, String protocol, String inside, String insideIpv4, int insidePort,
                       boolean on) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Rule> STREAM_CODEC = StreamCodec.of(
                (buf, rule) -> {
                    buf.writeUtf(rule.name(), MOST_TEXT);
                    buf.writeVarInt(rule.outside());
                    buf.writeUtf(rule.protocol(), MOST_TEXT);
                    buf.writeUtf(rule.inside(), MOST_TEXT);
                    buf.writeUtf(rule.insideIpv4(), MOST_TEXT);
                    buf.writeVarInt(rule.insidePort());
                    buf.writeBoolean(rule.on());
                },
                buf -> new Rule(buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readBoolean()));

        public Rule {
            name = TextBounds.clip(name, MOST_TEXT);
            protocol = TextBounds.clip(protocol, MOST_TEXT);
            inside = TextBounds.clip(inside, MOST_TEXT);
            insideIpv4 = TextBounds.clip(insideIpv4, MOST_TEXT);
        }

        /** What an action names it by, 8080/TCP: no two rules of a gateway take one port for one protocol. */
        public String key() {
            return outside + "/" + protocol;
        }
    }

    /**
     * The network's certificate authority, as the Certificates page shows it.
     *
     * @param name   its name; empty while the network runs none
     * @param host   the hostname of the server it runs on
     * @param runsOn the server it runs on, by its hostname and the name a player gave it
     */
    public record Authority(String name, String host, String runsOn) {

        /** A network that runs no authority. */
        public static final Authority NONE = new Authority("", "", "");

        public static final StreamCodec<ByteBuf, Authority> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_TEXT), Authority::name,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Authority::host,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Authority::runsOn,
                Authority::new);

        public Authority {
            name = TextBounds.clip(name, MOST_TEXT);
            host = TextBounds.clip(host, MOST_TEXT);
            runsOn = TextBounds.clip(runsOn, MOST_TEXT);
        }

        /** Whether the network runs one. */
        public boolean present() {
            return !this.name.isEmpty();
        }
    }

    /**
     * A certificate the authority issued, as the page lists it.
     *
     * @param serial  its number, which the page's actions name it by
     * @param forName the name it is for
     * @param alsoFor the other name it covers, empty for none
     * @param issued  the world's day it was issued
     * @param expires the day it runs out, or -1 for never
     * @param state   valid, expired or revoked
     */
    public record Cert(int serial, String forName, String alsoFor, long issued, long expires, String state) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Cert> STREAM_CODEC = StreamCodec.of(
                (buf, cert) -> {
                    buf.writeVarInt(cert.serial());
                    buf.writeUtf(cert.forName(), MOST_TEXT);
                    buf.writeUtf(cert.alsoFor(), MOST_TEXT);
                    buf.writeVarLong(cert.issued());
                    buf.writeLong(cert.expires());
                    buf.writeUtf(cert.state(), MOST_TEXT);
                },
                buf -> new Cert(buf.readVarInt(), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarLong(),
                        buf.readLong(), buf.readUtf(MOST_TEXT)));

        public Cert {
            forName = TextBounds.clip(forName, MOST_TEXT);
            alsoFor = TextBounds.clip(alsoFor, MOST_TEXT);
            state = TextBounds.clip(state, MOST_TEXT);
        }
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Cert>> CERTS =
            Cert.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_CERTIFICATES));
    private static final StreamCodec<ByteBuf, List<String>> FEDERATED =
            ByteBufCodecs.stringUtf8(MOST_TEXT).apply(ByteBufCodecs.list(MOST_FEDERATED));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Rule>> RULES =
            Rule.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_RULES));
    private static final StreamCodec<ByteBuf, List<String>> DOMAIN_NAMES =
            ByteBufCodecs.stringUtf8(MOST_TEXT).apply(ByteBufCodecs.list(MOST_DOMAINS + 1));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Row>> ROWS =
            Row.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_ROWS));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Domain>> DOMAINS =
            Domain.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_DOMAINS));

    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkAddressingPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                IHostAddress.STREAM_CODEC.encode(buf, payload.hostPos());
                DOMAIN_NAMES.encode(buf, payload.domains());
                buf.writeUtf(payload.publicIpv4(), MOST_TEXT);
                buf.writeVarInt(payload.gateways());
                buf.writeUtf(payload.prefix(), MOST_TEXT);
                buf.writeUtf(payload.inside(), MOST_TEXT);
                ROWS.encode(buf, payload.rows());
                DOMAINS.encode(buf, payload.own());
                TextCodecs.STREAM_CODEC.encode(buf, payload.notice());
                buf.writeUtf(payload.gateway(), MOST_TEXT);
                FEDERATED.encode(buf, payload.federated());
                RULES.encode(buf, payload.rules());
                Authority.STREAM_CODEC.encode(buf, payload.authority());
                CERTS.encode(buf, payload.certificates());
                buf.writeVarInt(payload.computers());
            },
            buf -> new NetworkAddressingPayload(IHostAddress.STREAM_CODEC.decode(buf), DOMAIN_NAMES.decode(buf),
                    buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                    ROWS.decode(buf), DOMAINS.decode(buf), TextCodecs.STREAM_CODEC.decode(buf),
                    buf.readUtf(MOST_TEXT), FEDERATED.decode(buf), RULES.decode(buf),
                    Authority.STREAM_CODEC.decode(buf), CERTS.decode(buf), buf.readVarInt()));

    public NetworkAddressingPayload {
        domains = domains.stream().limit(MOST_DOMAINS + 1L).map(d -> TextBounds.clip(d, MOST_TEXT)).toList();
        publicIpv4 = TextBounds.clip(publicIpv4, MOST_TEXT);
        gateways = Math.max(0, gateways);
        prefix = TextBounds.clip(prefix, MOST_TEXT);
        inside = TextBounds.clip(inside, MOST_TEXT);
        computers = Math.max(computers, rows.size());
        rows = List.copyOf(rows.size() > MOST_ROWS ? rows.subList(0, MOST_ROWS) : rows);
        own = List.copyOf(own.size() > MOST_DOMAINS ? own.subList(0, MOST_DOMAINS) : own);
        gateway = TextBounds.clip(gateway, MOST_TEXT);
        federated = federated.stream().limit(MOST_FEDERATED).map(n -> TextBounds.clip(n, MOST_TEXT)).toList();
        rules = List.copyOf(rules.size() > MOST_RULES ? rules.subList(0, MOST_RULES) : rules);
        authority = authority == null ? Authority.NONE : authority;
        certificates = certificates == null ? List.of() : List.copyOf(certificates.size() > MOST_CERTIFICATES
                ? certificates.subList(0, MOST_CERTIFICATES) : certificates);
    }

    @Override
    public CustomPacketPayload.Type<NetworkAddressingPayload> type() {
        return TYPE;
    }

    /**
     * Client to server: the Addressing tab of the Mainframe at {@code hostPos} asks for what it shows.
     *
     * @param hostPos the Mainframe
     */
    public record Request(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Request> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "request_network_addressing"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Request::hostPos, Request::new);

        @Override
        public CustomPacketPayload.Type<Request> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: something done on the Addressing tab: fix a computer's address ({@code fix node ipv4}), let it
     * go back to a lease ({@code release node}), give a computer a hostname ({@code rename node hostname}), give the
     * network a domain ({@code add_domain name every}), take one away ({@code remove_domain name}), set a name in one
     * ({@code set_name domain name type target}) or take one out ({@code remove_name domain name}), and put a port
     * forwarding rule in place ({@code put_rule rule name outside protocol inside insidePort on}, the rule it takes the
     * place of as {@link Rule#key}, or {@link #NEW_RULE} for a new one) or take one out ({@code remove_rule rule}).
     *
     * @param hostPos the Mainframe
     * @param verb    what is done
     * @param args    its words
     */
    public record Act(IHostAddress hostPos, String verb, List<String> args) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Act> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "act_network_addressing"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Act> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Act::hostPos,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Act::verb,
                ByteBufCodecs.stringUtf8(MOST_TEXT).apply(ByteBufCodecs.list(MOST_ARGS)), Act::args,
                Act::new);

        public Act {
            verb = TextBounds.clip(verb, MOST_TEXT);
            args = args.stream().limit(MOST_ARGS).map(a -> TextBounds.clip(a, MOST_TEXT)).toList();
        }

        @Override
        public CustomPacketPayload.Type<Act> type() {
            return TYPE;
        }
    }
}
