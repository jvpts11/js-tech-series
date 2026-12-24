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
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.persistence.IdentityLedger;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * Every network's addresses, kept with the world for the whole server, which is every network's ISP: the public IPv4
 * and IPv6 prefix it handed each network, and the leases each network's Mainframe gave its machines
 * (computers/docs/design/internet.md). What a network that is gone held goes back to the server.
 */
public final class Addresses {

    private static final Codec<NetworkAddressing.Lease> LEASE = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("host").forGetter(NetworkAddressing.Lease::host),
            Codec.BOOL.fieldOf("fixed").forGetter(NetworkAddressing.Lease::fixed),
            Codec.LONG.fieldOf("until").forGetter(NetworkAddressing.Lease::until)
    ).apply(i, NetworkAddressing.Lease::new));
    private static final Codec<NetworkAddressing> NETWORK = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("public").forGetter(NetworkAddressing::publicIndex),
            Codec.INT.fieldOf("prefix").forGetter(NetworkAddressing::prefixIndex),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NodeUuid::new, NodeUuid::value), LEASE)
                    .fieldOf("leases").forGetter(NetworkAddressing::leases)
    ).apply(i, NetworkAddressing::new));
    private static final Codec<Book> BOOK = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value), NETWORK)
                    .fieldOf("networks").forGetter(Book::networks),
            Codec.INT.fieldOf("next_public").forGetter(Book::nextPublic),
            Codec.INT.fieldOf("next_prefix").forGetter(Book::nextPrefix)
    ).apply(i, Book::new));
    /** The server's address book. */
    public static final ServerState<Book> BOOKS = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "addresses"), BOOK,
                    new Book(Map.of(), 0, 0))
            .fileName("jsc_addresses")
            .server();

    private Addresses() {
    }

    /**
     * The server's address book: every network's addresses, and the next public IPv4 and IPv6 prefix it hands out
     * (never one it handed out before, so an address freed is not handed to another network at once).
     */
    public record Book(Map<NetworkUuid, NetworkAddressing> networks, int nextPublic, int nextPrefix) {

        public Book {
            networks = Map.copyOf(networks);
        }

        Book with(final NetworkUuid network, final NetworkAddressing addressing, final int publics,
                  final int prefixes) {
            final Map<NetworkUuid, NetworkAddressing> out = new LinkedHashMap<>(networks);
            out.put(network, addressing);
            return new Book(out, publics, prefixes);
        }
    }

    /** {@code network}'s addresses, handing it its IPv6 prefix the first time it is asked for. */
    public static NetworkAddressing of(final MinecraftServer server, final NetworkUuid network) {
        final NetworkAddressing held = BOOKS.get(server).networks().get(network);
        if (held != null) {
            return held;
        }
        return BOOKS.update(server, book -> book.networks().containsKey(network) ? book
                : book.with(network, NetworkAddressing.fresh(book.nextPrefix()), book.nextPublic(),
                        book.nextPrefix() + 1)).networks().get(network);
    }

    /** The host {@code node} holds in {@code network}'s range now, leasing or renewing it as the Mainframe does. */
    public static int lease(final MinecraftServer server, final NetworkUuid network, final NodeUuid node) {
        final NetworkAddressing held = of(server, network);
        final NetworkAddressing.Leased leased = held.lease(node, now(server), other -> stands(server, other));
        if (leased.addressing() != held) {
            put(server, network, leased.addressing());
        }
        return leased.host();
    }

    /**
     * How long until {@code node}'s lease renews: at half its length, as a DHCP client renews; zero for a fixed address
     * or none.
     */
    public static long renewsIn(final MinecraftServer server, final NetworkUuid network, final NodeUuid node) {
        final NetworkAddressing.Lease held = of(server, network).leases().get(node);
        return held == null || held.fixed() ? 0L
                : Math.max(0L, held.until() - now(server) - NetworkAddressing.LEASE_TICKS / 2);
    }

    /** Gives {@code node} the fixed address {@code host}, refused when another machine of the network was given it. */
    public static NetworkAddressing.Fixed fix(final MinecraftServer server, final NetworkUuid network,
                                              final NodeUuid node, final int host) {
        return fix(server, network, node, host, other -> true);
    }

    /**
     * The same, refused only for another machine that is still there: one {@code answers} finds on the network now, or
     * one that stands somewhere, switched off or not loaded. The address of one broken or picked up is nobody's.
     */
    public static NetworkAddressing.Fixed fix(final MinecraftServer server, final NetworkUuid network,
                                              final NodeUuid node, final int host,
                                              final Predicate<NodeUuid> answers) {
        final NetworkAddressing.Fixed fixed = of(server, network).fix(node, host,
                other -> stands(server, other) || answers.test(other));
        if (!fixed.refused()) {
            put(server, network, fixed.addressing());
            HostIdentities.changed(network);
        }
        return fixed;
    }

    /** Lets {@code node}'s fixed address become a lease from the Mainframe again. */
    public static void unfix(final MinecraftServer server, final NetworkUuid network, final NodeUuid node) {
        put(server, network, of(server, network).unfix(node, now(server)));
        HostIdentities.changed(network);
    }

    /**
     * {@code network}'s public IPv4, handing it the next one the first time its WAN Gateway connects; a network keeps
     * it while it has no gateway, until it is gone.
     */
    public static Ipv4 handPublic(final MinecraftServer server, final NetworkUuid network) {
        final NetworkAddressing held = of(server, network);
        if (held.hasPublic()) {
            return AddressPlan.publicAddress(held.publicIndex());
        }
        final Book book = BOOKS.update(server, b -> b.networks().get(network).hasPublic() ? b
                : b.with(network, b.networks().get(network).withPublic(b.nextPublic()), b.nextPublic() + 1,
                        b.nextPrefix()));
        return AddressPlan.publicAddress(book.networks().get(network).publicIndex());
    }

    /** {@code network}'s public IPv4, if the server has handed it one. */
    public static Optional<Ipv4> publicOf(final MinecraftServer server, final NetworkUuid network) {
        final NetworkAddressing held = BOOKS.get(server).networks().get(network);
        return held == null || !held.hasPublic() ? Optional.empty()
                : Optional.of(AddressPlan.publicAddress(held.publicIndex()));
    }

    /** {@code network}'s IPv6 prefix, as {@code 2001:db8:68:24::/64}. */
    public static String prefixOf(final MinecraftServer server, final NetworkUuid network) {
        return AddressPlan.prefix(of(server, network).prefixIndex());
    }

    /** Gives back to the server everything {@code network} held: what a network that is gone leaves. */
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        if (BOOKS.get(server).networks().containsKey(network)) {
            BOOKS.update(server, book -> {
                final Map<NetworkUuid, NetworkAddressing> out = new LinkedHashMap<>(book.networks());
                out.remove(network);
                return new Book(out, book.nextPublic(), book.nextPrefix());
            });
        }
    }

    /* Whether the machine of node {@code node} stands somewhere in the world, by its book of what stands where. */
    private static boolean stands(final MinecraftServer server, final NodeUuid node) {
        return IdentityLedger.get(server).holderOf(new Identity(MachineIdentities.NODE, node.value())) != null;
    }

    private static void put(final MinecraftServer server, final NetworkUuid network,
                            final NetworkAddressing addressing) {
        BOOKS.update(server, book -> book.with(network, addressing, book.nextPublic(), book.nextPrefix()));
    }

    private static long now(final MinecraftServer server) {
        return server.overworld().getGameTime();
    }
}
