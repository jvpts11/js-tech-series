/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.internet.Ipv4;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * What a network card reads out when its machine boots from the network, and the addresses of the desktop units of a
 * thin client server.
 *
 * <p>A computer's own address is the one its network leases it ({@link AddressPlan}); here are its mask, the
 * Mainframe's address beside it, and the card's hardware address, worked out from the number the machine is given, so
 * the same machine always reads out the same one. A desktop unit is no computer and holds no lease: it stands in the
 * one small network its server keeps for its units, at an address worked out from where it is.
 */
public final class NetworkAddresses {

    /** The mask of a network's range. */
    public static final String MASK = AddressPlan.mask(AddressPlan.PREFIX_LENGTH);

    /** The first address of the units' small network, their server's, which no unit is given. */
    public static final String MAINFRAME = "10.0.0.1";

    /* The first three bytes of every card's address: the block given to virtual network cards. */
    private static final String CARD_PREFIX = "52 54 00";
    /* The units' network's first three numbers, and the range a unit's last number is taken from: 2 to 254. */
    private static final String NETWORK_PREFIX = "10.0.0.";
    private static final int FIRST_HOST = 2;
    private static final int HOSTS = 253;

    private NetworkAddresses() {
    }

    /** The card's hardware address, six bytes in pairs of hex digits: "52 54 00 3A 91 0C". */
    public static String card(final long seed) {
        final long mixed = mix(seed);
        return String.format(Locale.ROOT, "%s %02X %02X %02X", CARD_PREFIX, (mixed >>> 16) & 0xFF,
                (mixed >>> 8) & 0xFF, mixed & 0xFF);
    }

    /**
     * The address of the Mainframe of the network whose range {@code address} is in, which hands every machine its
     * own; empty when {@code address} is none.
     */
    public static String mainframeOf(final String address) {
        return Ipv4.parse(address).map(at -> AddressPlan.host(Ipv4.of(at.octet(0), at.octet(1), 0, 0),
                AddressPlan.MAINFRAME).toString()).orElse("");
    }

    /** The address a unit alone on its network has: "10.0.0.23", never its server's own. */
    public static String host(final long seed) {
        return NETWORK_PREFIX + (FIRST_HOST + numberOf(seed));
    }

    /**
     * The addresses of the units of one server, in the order of {@code seeds}: each the one {@link #host} gives it,
     * or the next free one when a unit before it has that, so no two of them read alike.
     */
    public static List<String> hosts(final List<Long> seeds) {
        final Set<Integer> taken = new HashSet<>();
        final List<String> out = new ArrayList<>(seeds.size());
        for (final long seed : seeds) {
            int number = numberOf(seed);
            for (int tried = 0; tried < HOSTS && !taken.add(number); tried++) {
                number = (number + 1) % HOSTS;
            }
            out.add(NETWORK_PREFIX + (FIRST_HOST + number));
        }
        return out;
    }

    /* Which of the network's addresses a seed falls on, from 0. */
    private static int numberOf(final long seed) {
        return Math.floorMod(mix(seed) >>> 24, HOSTS);
    }

    /* Spreads a seed's bits so neighbouring machines get unlike addresses (the finaliser of SplitMix64). */
    private static long mix(final long seed) {
        long z = seed + 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
