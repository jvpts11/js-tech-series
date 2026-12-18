/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AddressPlanTest {

    @Test
    void privateBase_isATenRangeTheSameForOneNetwork() {
        final UUID network = UUID.randomUUID();
        final Ipv4 base = AddressPlan.privateBase(network);
        assertEquals(10, base.octet(0));
        assertTrue(base.octet(1) >= 1 && base.octet(1) <= 254);
        assertEquals(0, base.octet(2));
        assertEquals(0, base.octet(3));
        assertEquals(base, AddressPlan.privateBase(new UUID(network.getMostSignificantBits(),
                network.getLeastSignificantBits())));
    }

    @Test
    void hostOf_readsTheHostOfAnAddressInTheRange() {
        final Ipv4 base = Ipv4.of(10, 24, 0, 0);
        assertEquals(31, AddressPlan.hostOf(base, Ipv4.of(10, 24, 0, 31)).orElseThrow());
        assertEquals(261, AddressPlan.hostOf(base, Ipv4.of(10, 24, 1, 5)).orElseThrow());
    }

    @Test
    void hostOf_refusesOtherRangesAndTheNetworkAndBroadcastNumbers() {
        final Ipv4 base = Ipv4.of(10, 24, 0, 0);
        assertTrue(AddressPlan.hostOf(base, Ipv4.of(10, 25, 0, 31)).isEmpty());
        assertTrue(AddressPlan.hostOf(base, Ipv4.of(10, 24, 0, 0)).isEmpty());
        assertTrue(AddressPlan.hostOf(base, Ipv4.of(10, 24, 3, 0)).isEmpty());
        assertTrue(AddressPlan.hostOf(base, Ipv4.of(10, 24, 255, 255)).isEmpty());
    }

    @Test
    void leasable_keepsTheGatewayAndTheMainframeOut() {
        assertFalse(AddressPlan.leasable(AddressPlan.GATEWAY));
        assertFalse(AddressPlan.leasable(AddressPlan.MAINFRAME));
        assertTrue(AddressPlan.leasable(AddressPlan.FIRST_LEASE));
        assertFalse(AddressPlan.leasable(255));
        assertFalse(AddressPlan.leasable(256));
    }

    @Test
    void nextLeasable_skipsTheZeroAndBroadcastNumbers() {
        assertEquals(257, AddressPlan.nextLeasable(254));
    }

    @Test
    void publicAddress_startsInTheDocumentationRangesAndNeverRepeats() {
        assertEquals("203.0.113.1", AddressPlan.publicAddress(0).toString());
        assertEquals("203.0.113.254", AddressPlan.publicAddress(253).toString());
        assertEquals("198.51.100.1", AddressPlan.publicAddress(254).toString());
        assertEquals("100.64.0.1", AddressPlan.publicAddress(3 * 254).toString());
        final Set<Ipv4> seen = new HashSet<>();
        for (int i = 0; i < 2_000; i++) {
            final Ipv4 address = AddressPlan.publicAddress(i);
            assertTrue(seen.add(address), "handed out twice: " + address);
            assertTrue(address.octet(3) != 0 && address.octet(3) != 255, "a network or broadcast number: " + address);
        }
    }

    @Test
    void prefix_startsAtTheExampleNetworksPrefix() {
        assertEquals("2001:db8:68:24::/64", AddressPlan.prefix(0));
        assertEquals("2001:db8:68:25::/64", AddressPlan.prefix(1));
    }

    @Test
    void ipv6_readsLikeTheIpv4Address() {
        assertEquals("2001:db8:68:24::31", AddressPlan.ipv6("2001:db8:68:24::/64", 31));
        assertEquals("2001:db8:68:24::1:5", AddressPlan.ipv6("2001:db8:68:24::/64", 261));
    }

    @Test
    void prefixLength_readsASlashANumberOrAMask() {
        assertEquals(16, AddressPlan.prefixLength("/16").orElse(-1));
        assertEquals(16, AddressPlan.prefixLength(" 16 ").orElse(-1));
        assertEquals(16, AddressPlan.prefixLength("/16  255.255.0.0").orElse(-1));
        assertEquals(16, AddressPlan.prefixLength("255.255.0.0").orElse(-1));
        assertEquals(24, AddressPlan.prefixLength("255.255.255.0").orElse(-1));
    }

    @Test
    void prefixLength_refusesWhatIsNoPrefix() {
        assertFalse(AddressPlan.prefixLength("").isPresent());
        assertFalse(AddressPlan.prefixLength("/33").isPresent());
        assertFalse(AddressPlan.prefixLength("255.0.255.0").isPresent());
        assertFalse(AddressPlan.prefixLength("sixteen").isPresent());
    }

    @Test
    void mask_isTheDottedFormOfTheRangesPrefix() {
        assertEquals("255.255.0.0", AddressPlan.mask(16));
        assertEquals("255.255.255.0", AddressPlan.mask(24));
        assertEquals("0.0.0.0", AddressPlan.mask(0));
    }
}
