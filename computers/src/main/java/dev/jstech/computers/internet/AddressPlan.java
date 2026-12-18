/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.UUID;

/**
 * Where a network's addresses come from (computers/docs/design/internet.md).
 *
 * <p>Inside, every network has a private IPv4 range of its own, as the real 10.x.0.0/16: host 1 is its WAN Gateway
 * (one address shared by all its gateways, as VRRP and CARP share one), host 2 its Mainframe, which hands out the
 * rest from host 10 on as DHCP leases. Outside, the server is the network's ISP: it hands every network a public IPv4
 * from the documentation ranges (then the shared address space past them) and an IPv6 /64 from 2001:db8::/32. A
 * machine makes its IPv6 address itself from that prefix (SLAAC), its interface id the two last numbers of its IPv4
 * address, so the two read alike: 10.24.0.31 is 2001:db8:68:24::31.
 */
public final class AddressPlan {

    /** The host number of the network's WAN Gateway: its default gateway. */
    public static final int GATEWAY = 1;
    /** The host number of the network's Mainframe: its DHCP and DNS server. */
    public static final int MAINFRAME = 2;
    /** The first host number the Mainframe leases. */
    public static final int FIRST_LEASE = 10;
    /** The last host number of a /16 a machine can hold (the one after it is the broadcast address). */
    public static final int LAST_HOST = 0xFFFE;
    /** How many bits a network's private range keeps for its hosts. */
    public static final int PREFIX_LENGTH = 16;

    private static final int RANGES = 254;
    /* The public ranges the server hands out, in turn: TEST-NET-3, TEST-NET-2, TEST-NET-1, then 100.64/10. */
    private static final List<Ipv4> PUBLIC_POOLS = List.of(Ipv4.of(203, 0, 113, 0), Ipv4.of(198, 51, 100, 0),
            Ipv4.of(192, 0, 2, 0));
    private static final int POOL = 254;
    private static final Ipv4 SHARED_SPACE = Ipv4.of(100, 64, 0, 0);
    private static final int SHARED_HOSTS = (1 << 22) / 256 * 254;
    private static final int PREFIX_START = 0x68_0024;
    private static final int GROUP = 0xFFFF;

    private AddressPlan() {
    }

    /** The first address of {@code network}'s private range, 10.x.0.0, x set by the network's id. */
    public static Ipv4 privateBase(final UUID network) {
        final long mixed = network.getMostSignificantBits() ^ network.getLeastSignificantBits();
        return Ipv4.of(10, 1 + (int) Math.floorMod(mixed, (long) RANGES), 0, 0);
    }

    /** Host {@code host} of the range starting at {@code base}. */
    public static Ipv4 host(final Ipv4 base, final int host) {
        return base.plus(host);
    }

    /** Which host of the range starting at {@code base} {@code address} is, when it is one a machine may hold. */
    public static OptionalInt hostOf(final Ipv4 base, final Ipv4 address) {
        final int host = address.bits() - base.bits();
        if (address.bits() >>> PREFIX_LENGTH != base.bits() >>> PREFIX_LENGTH || host < 1 || host > LAST_HOST
                || (host & 0xFF) == 0 || (host & 0xFF) == 0xFF) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(host);
    }

    /** Whether {@code host} is one the Mainframe can lease: not the gateway's, not its own, and a usable host. */
    public static boolean leasable(final int host) {
        return host >= FIRST_LEASE && host <= LAST_HOST && (host & 0xFF) != 0 && (host & 0xFF) != 0xFF;
    }

    /** The host number after {@code host} that the Mainframe can lease, skipping .0 and .255. */
    public static int nextLeasable(final int host) {
        int next = host + 1;
        while (next <= LAST_HOST && !leasable(next)) {
            next++;
        }
        return next;
    }

    /** The {@code index}th public IPv4 address the server hands out, 0 the first. */
    public static Ipv4 publicAddress(final int index) {
        if (index < PUBLIC_POOLS.size() * POOL) {
            return PUBLIC_POOLS.get(index / POOL).plus(1 + index % POOL);
        }
        final int shared = Math.floorMod(index - PUBLIC_POOLS.size() * POOL, SHARED_HOSTS);
        return SHARED_SPACE.plus(shared / POOL * 256 + 1 + shared % POOL);
    }

    /** The {@code index}th IPv6 /64 the server hands out, as its two own groups after 2001:db8. */
    public static String prefix(final int index) {
        final int groups = PREFIX_START + index;
        return String.format(Locale.ROOT, "2001:db8:%x:%x::/64", groups >>> 16 & GROUP, groups & GROUP);
    }

    /**
     * The prefix length {@code typed} names, as a settings page takes one: "/16", "16", a dotted mask such as
     * 255.255.0.0, or the two side by side as the page shows them; empty when it names none.
     */
    public static OptionalInt prefixLength(final String typed) {
        final String[] words = typed.strip().split("\\s+");
        final String first = words[0].startsWith("/") ? words[0].substring(1) : words[0];
        if (first.matches("\\d{1,2}")) {
            final int length = Integer.parseInt(first);
            return length <= 32 ? OptionalInt.of(length) : OptionalInt.empty();
        }
        return Ipv4.parse(first).map(mask -> {
            // A mask is ones then zeros: its complement plus one is a power of two.
            final long inverted = ~mask.bits() & 0xFFFF_FFFFL;
            return (inverted & (inverted + 1)) == 0 ? OptionalInt.of(32 - Long.bitCount(inverted))
                    : OptionalInt.empty();
        }).orElse(OptionalInt.empty());
    }

    /** The dotted mask of a prefix {@code length} long, 255.255.0.0 for 16. */
    public static String mask(final int length) {
        final long bits = length == 0 ? 0L : 0xFFFF_FFFFL << (32 - length) & 0xFFFF_FFFFL;
        return Ipv4.of((int) (bits >>> 24), (int) (bits >>> 16 & 0xFF), (int) (bits >>> 8 & 0xFF),
                (int) (bits & 0xFF)).toString();
    }

    /** The IPv6 address a machine makes from the prefix {@code prefix} for host {@code host} of its range. */
    public static String ipv6(final String prefix, final int host) {
        final String net = prefix.substring(0, prefix.indexOf("::"));
        final int high = host >>> 8;
        final int low = host & 0xFF;
        return net + "::" + (high == 0 ? Integer.toString(low) : high + ":" + low);
    }
}
