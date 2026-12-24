/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * The domains every network gave itself, and the names set in them, kept with the world for the whole server
 * (computers/docs/design/internet.md). There is no registry and nothing to buy: any network may give itself any
 * domain but the one another network has by its name, and two networks holding the same one conflict only once they are
 * federated.
 */
@TextHolder
public final class Domains {

    /** The most domains one network gives itself. */
    public static final int MOST_DOMAINS = 16;

    private static final TextKey BAD_DOMAIN = TextKey.of("jsc.dns.bad_domain",
            "%s is not a domain: labels of letters, digits and hyphens, with an ending, as oresnetwork.com");
    /* The ending a network's own name takes as its domain. */
    private static final String COM = ".com";
    private static final TextKey HELD = TextKey.of("jsc.dns.held", "this network already holds %s");
    private static final TextKey NAMED = TextKey.of("jsc.dns.named", "%s comes with the name of the network %s");
    private static final TextKey TOO_MANY = TextKey.of("jsc.dns.too_many", "a network holds at most %s domains");
    private static final TextKey NO_DOMAIN = TextKey.of("jsc.dns.no_domain", "this network holds no domain %s");
    private static final TextKey BAD_NAME = TextKey.of("jsc.dns.bad_name",
            "%s is not a name: letters, digits and hyphens, or @ for the domain itself");
    private static final TextKey BAD_TARGET = TextKey.of("jsc.dns.bad_target", "%s cannot point to %s");
    private static final TextKey TOO_MANY_NAMES = TextKey.of("jsc.dns.too_many_names",
            "a domain holds at most %s names");
    private static final Codec<DnsRecord.Type> TYPE = Codec.STRING.comapFlatMap(
            id -> DnsRecord.Type.byId(id).map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "no record type " + id)), DnsRecord.Type::id);
    private static final Codec<DnsRecord> RECORD = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(DnsRecord::name),
            TYPE.fieldOf("type").forGetter(DnsRecord::type),
            Codec.STRING.fieldOf("target").forGetter(DnsRecord::target)
    ).apply(i, DnsRecord::new));
    private static final Codec<OwnDomain> DOMAIN = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(OwnDomain::name),
            Codec.BOOL.fieldOf("every_computer").forGetter(OwnDomain::everyComputer),
            RECORD.listOf().fieldOf("records").forGetter(OwnDomain::records)
    ).apply(i, OwnDomain::new));
    /** Every network's own domains. */
    public static final ServerState<Map<NetworkUuid, List<OwnDomain>>> DOMAINS = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "domains"),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value),
                            DOMAIN.listOf()), Map.<NetworkUuid, List<OwnDomain>>of())
            .fileName("jsc_domains")
            .server();

    private Domains() {
    }

    /** The domains {@code network} gave itself. */
    public static List<OwnDomain> of(final MinecraftServer server, final NetworkUuid network) {
        return DOMAINS.get(server).getOrDefault(network, List.of());
    }

    /** Gives {@code network} the domain {@code name}; the reason it was refused, if it was. */
    public static Optional<Text> add(final MinecraftServer server, final NetworkUuid network, final String name,
                                     final boolean everyComputer) {
        final String domain = OwnDomain.plain(name);
        final List<OwnDomain> held = of(server, network);
        if (!OwnDomain.valid(domain)) {
            return Optional.of(BAD_DOMAIN.with(name));
        }
        if (held.stream().anyMatch(d -> d.name().equals(domain))) {
            return Optional.of(HELD.with(domain));
        }
        if (held.size() >= MOST_DOMAINS) {
            return Optional.of(TOO_MANY.with(MOST_DOMAINS));
        }
        final Optional<NetworkUuid> named = namedBy(server, domain).filter(other -> !other.equals(network));
        if (named.isPresent()) {
            return Optional.of(NAMED.with(domain, NetworkNames.of(server, named.get()).orElse(domain)));
        }
        final List<OwnDomain> out = new ArrayList<>(held);
        out.add(new OwnDomain(domain, everyComputer, List.of()));
        put(server, network, out);
        return Optional.empty();
    }

    /** Takes the domain {@code name} away from {@code network}, with every name set in it. */
    public static void remove(final MinecraftServer server, final NetworkUuid network, final String name) {
        final String domain = OwnDomain.plain(name);
        final List<OwnDomain> out = new ArrayList<>(of(server, network));
        if (out.removeIf(d -> d.name().equals(domain))) {
            put(server, network, out);
        }
    }

    /**
     * Sets the name {@code record} in {@code network}'s domain {@code domain}, in place of one by the same name; the
     * reason it was refused, if it was.
     */
    public static Optional<Text> setName(final MinecraftServer server, final NetworkUuid network, final String domain,
                                         final DnsRecord record) {
        final String plain = OwnDomain.plain(domain);
        final List<OwnDomain> held = new ArrayList<>(of(server, network));
        final int at = indexOf(held, plain);
        if (at < 0) {
            return Optional.of(NO_DOMAIN.with(plain));
        }
        if (!record.name().equals("@") && !Hostnames.valid(record.name())) {
            return Optional.of(BAD_NAME.with(record.name()));
        }
        if (!record.type().accepts(record.target())) {
            return Optional.of(BAD_TARGET.with(record.type().id(), record.target()));
        }
        final OwnDomain was = held.get(at);
        final List<DnsRecord> records = new ArrayList<>(was.records());
        records.removeIf(r -> r.name().equals(record.name()));
        if (records.size() >= OwnDomain.MOST_RECORDS) {
            return Optional.of(TOO_MANY_NAMES.with(OwnDomain.MOST_RECORDS));
        }
        records.add(record);
        held.set(at, new OwnDomain(was.name(), was.everyComputer(), records));
        put(server, network, held);
        return Optional.empty();
    }

    /** Takes the name {@code name} out of {@code network}'s domain {@code domain}. */
    public static void removeName(final MinecraftServer server, final NetworkUuid network, final String domain,
                                  final String name) {
        final List<OwnDomain> held = new ArrayList<>(of(server, network));
        final int at = indexOf(held, OwnDomain.plain(domain));
        if (at < 0) {
            return;
        }
        final OwnDomain was = held.get(at);
        final List<DnsRecord> records = new ArrayList<>(was.records());
        if (records.removeIf(r -> r.name().equals(name))) {
            held.set(at, new OwnDomain(was.name(), was.everyComputer(), records));
            put(server, network, held);
        }
    }

    /** Lets every domain {@code network} held go: what a network that is gone leaves. */
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        if (DOMAINS.get(server).containsKey(network)) {
            DOMAINS.update(server, all -> {
                final Map<NetworkUuid, List<OwnDomain>> out = new LinkedHashMap<>(all);
                out.remove(network);
                return Map.copyOf(out);
            });
        }
    }

    /* The network whose name gives it {@code domain}: names are one network's alone, and so are the domains of them. */
    private static Optional<NetworkUuid> namedBy(final MinecraftServer server, final String domain) {
        if (!domain.endsWith(COM)) {
            return Optional.empty();
        }
        return NetworkNames.holder(server, domain.substring(0, domain.length() - COM.length()))
                .filter(holder -> NetworkDns.zone(server, holder).equals(domain));
    }

    private static int indexOf(final List<OwnDomain> held, final String domain) {
        for (int i = 0; i < held.size(); i++) {
            if (held.get(i).name().equals(domain)) {
                return i;
            }
        }
        return -1;
    }

    private static void put(final MinecraftServer server, final NetworkUuid network, final List<OwnDomain> domains) {
        DOMAINS.update(server, all -> {
            final Map<NetworkUuid, List<OwnDomain>> out = new LinkedHashMap<>(all);
            out.put(network, List.copyOf(domains));
            return Map.copyOf(out);
        });
    }
}
