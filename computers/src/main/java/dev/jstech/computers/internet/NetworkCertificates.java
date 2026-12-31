/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * Every network's certificate authority and what it issued, kept with the world for the whole server
 * (computers/docs/design/internet.md). A network runs one on a server it picks; the authority issues certificates for
 * the names its servers answer to, for 90 days, a year, or with no limit, and renews and revokes them.
 */
@TextHolder
public final class NetworkCertificates {

    private static final long TICKS_PER_DAY = 24000L;
    /* What stands between two names typed in one field: a comma, a semicolon or spaces. */
    private static final String BETWEEN_NAMES = "[,;\\s]+";
    private static final TextKey RUNS_ONE = TextKey.of("jsc.certs.runs_one",
            "this network runs a certificate authority already");
    private static final TextKey NO_AUTHORITY = TextKey.of("jsc.certs.no_authority",
            "this network runs no certificate authority: set one up first");
    private static final TextKey BAD_NAME = TextKey.of("jsc.certs.bad_name",
            "%s is not a name a certificate covers: letters, digits, hyphens and dots");
    private static final TextKey TOO_MANY = TextKey.of("jsc.certs.too_many",
            "an authority keeps at most %s certificates: revoke one first");
    private static final Codec<CertificateBook.Authority> AUTHORITY = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(CertificateBook.Authority::name),
            Codec.STRING.fieldOf("node").forGetter(CertificateBook.Authority::node),
            Codec.STRING.fieldOf("hostname").forGetter(CertificateBook.Authority::hostname),
            Codec.LONG.fieldOf("created").forGetter(CertificateBook.Authority::created)
    ).apply(i, CertificateBook.Authority::new));
    private static final Codec<Certificate> CERTIFICATE = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("serial").forGetter(Certificate::serial),
            Codec.STRING.listOf().fieldOf("names").forGetter(Certificate::names),
            Codec.LONG.fieldOf("issued").forGetter(Certificate::issued),
            Codec.LONG.fieldOf("expires").forGetter(Certificate::expires),
            Codec.BOOL.fieldOf("revoked").forGetter(Certificate::revoked)
    ).apply(i, Certificate::new));
    private static final Codec<CertificateBook> BOOK = RecordCodecBuilder.create(i -> i.group(
            AUTHORITY.optionalFieldOf("authority").forGetter(CertificateBook::authority),
            CERTIFICATE.listOf().fieldOf("certificates").forGetter(CertificateBook::certificates),
            Codec.INT.fieldOf("next_serial").forGetter(CertificateBook::nextSerial)
    ).apply(i, CertificateBook::new));
    /** Every network's authority and certificates. */
    public static final ServerState<Map<NetworkUuid, CertificateBook>> BOOKS = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "certificates"),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value), BOOK),
                    Map.<NetworkUuid, CertificateBook>of())
            .fileName("jsc_certificates")
            .server();

    private NetworkCertificates() {
    }

    /** The world's day, which certificates are dated by. */
    public static long today(final MinecraftServer server) {
        return server.overworld().getDayTime() / TICKS_PER_DAY;
    }

    /** {@code network}'s authority and certificates. */
    public static CertificateBook of(final MinecraftServer server, final NetworkUuid network) {
        return BOOKS.get(server).getOrDefault(network, CertificateBook.EMPTY);
    }

    /**
     * Sets up {@code network}'s certificate authority on the server {@code hostname} (node {@code node}), named after
     * the network; why not, if not.
     */
    public static Optional<Text> setUp(final MinecraftServer server, final NetworkUuid network,
                                       final String networkName, final String node, final String hostname) {
        final CertificateBook book = of(server, network);
        if (book.authority().isPresent()) {
            return Optional.of(RUNS_ONE.text());
        }
        store(server, network, book.withAuthority(new CertificateBook.Authority(networkName + " Root CA", node,
                hostname, today(server))));
        return Optional.empty();
    }

    /**
     * Issues a certificate for {@code forName}, and for the names in {@code alsoFor}, any number of them with commas
     * between; why not, if not.
     */
    public static Optional<Text> issue(final MinecraftServer server, final NetworkUuid network, final String forName,
                                       final String alsoFor, final Certificate.Validity validity) {
        final CertificateBook book = of(server, network);
        if (book.authority().isEmpty()) {
            return Optional.of(NO_AUTHORITY.text());
        }
        final List<String> asked = new ArrayList<>();
        asked.add(forName == null ? "" : forName);
        asked.addAll(List.of((alsoFor == null ? "" : alsoFor).split(BETWEEN_NAMES)));
        final List<String> names = new ArrayList<>();
        for (final String typed : asked) {
            final String name = typed.strip().toLowerCase(Locale.ROOT);
            if (name.isEmpty()) {
                continue;
            }
            if (!validName(name)) {
                return Optional.of(BAD_NAME.with(typed));
            }
            names.add(name);
        }
        if (names.isEmpty()) {
            return Optional.of(BAD_NAME.with(forName == null ? "" : forName));
        }
        final Optional<CertificateBook> issued = book.issued(names, validity, today(server));
        if (issued.isEmpty()) {
            return Optional.of(TOO_MANY.with(CertificateBook.MOST_CERTIFICATES));
        }
        store(server, network, issued.get());
        return Optional.empty();
    }

    /** Issues certificate {@code serial} again from today, for as long as it lasted. */
    public static void renew(final MinecraftServer server, final NetworkUuid network, final int serial) {
        store(server, network, of(server, network).renewed(serial, today(server)));
    }

    /** Revokes certificate {@code serial}. */
    public static void revoke(final MinecraftServer server, final NetworkUuid network, final int serial) {
        store(server, network, of(server, network).revoked(serial));
    }

    /** How the server answering {@code name} on {@code network} proves itself today. */
    public static CertificateBook.Verdict check(final MinecraftServer server, final NetworkUuid network,
                                                final String name) {
        return of(server, network).check(name, today(server));
    }

    /** Lets everything {@code network} kept go: what a network that is gone leaves. */
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        if (BOOKS.get(server).containsKey(network)) {
            BOOKS.update(server, all -> {
                final Map<NetworkUuid, CertificateBook> out = new LinkedHashMap<>(all);
                out.remove(network);
                return Map.copyOf(out);
            });
        }
    }

    /** Whether a certificate can cover {@code name}: labels of letters, digits and hyphens, joined by dots. */
    public static boolean validName(final String name) {
        if (name.isEmpty() || name.length() > Certificate.MOST_NAME || name.startsWith(".") || name.endsWith(".")) {
            return false;
        }
        for (final String label : name.split("\\.", -1)) {
            if (!Hostnames.valid(label)) {
                return false;
            }
        }
        return true;
    }

    private static void store(final MinecraftServer server, final NetworkUuid network, final CertificateBook book) {
        BOOKS.update(server, all -> {
            final Map<NetworkUuid, CertificateBook> out = new LinkedHashMap<>(all);
            out.put(network, book);
            return Map.copyOf(out);
        });
    }
}
