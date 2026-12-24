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

import java.util.List;
import org.junit.jupiter.api.Test;

/** What nft's and pf's rules do with an address or a source port, which a firewall here keeps neither of. */
class FirewallAddressRulesTest {

    private static final String OWN = "10.24.0.0/16";

    @Test
    void nft_refusesARuleForOneAddressRatherThanWidenItToEverybody() {
        final Firewall closed = nft(Firewall.OPEN, "chain inet filter input { policy drop ; }").firewall();
        final NftRules.Applied one = nft(closed, "add rule inet filter input ip saddr 10.24.0.31 tcp dport 22 accept");

        assertTrue(one.error().contains("10.24.0.31"), one.error());
        assertEquals(closed, one.firewall());
    }

    @Test
    void nft_takesAnyAddressAsEverybodyAndTheOwnRangeAsThisNetwork() {
        final Firewall closed = nft(Firewall.OPEN, "chain inet filter input { policy drop ; }").firewall();
        final Firewall open = nft(nft(closed, "add rule inet filter input ip saddr 0.0.0.0/0 tcp dport 80 accept")
                .firewall(), "add rule inet filter input ip saddr != 10.24.0.0/16 tcp dport 22 accept").firewall();

        assertTrue(lets(open, 80, true) && lets(open, 80, false), "any address is everybody");
        assertTrue(lets(open, 22, false), "all but this network");
        assertFalse(lets(open, 22, true));
    }

    @Test
    void pf_leavesUnreadARuleForOneAddressRatherThanWidenItToEverybody() {
        final PfRules.Read read = PfRules.read("""
                block in all
                pass in proto tcp from 10.24.0.31 to any port 80
                pass in proto tcp from !10.24.0.0/16 to any port 443
                pass out proto tcp from any to 10.24.0.31 port 22
                """, OWN);

        assertEquals(List.of(2, 4), read.unread());
        assertFalse(lets(read.firewall(), 80, true) || lets(read.firewall(), 80, false));
        assertTrue(lets(read.firewall(), 443, false), "every other network");
        assertFalse(lets(read.firewall(), 443, true));
    }

    @Test
    void pf_neverTakesARuleWithASourcePortAsThePolicy() {
        final PfRules.Read read = PfRules.read("""
                block in from any port 25 to any
                block in proto tcp from any port 80 to any
                """, OWN);

        assertEquals(List.of(1, 2), read.unread());
        assertTrue(lets(read.firewall(), 22, false), "a rule about where packets come from closes nothing else");
    }

    @Test
    void pf_takesARuleForIcmpAloneAsNothingForPorts() {
        final PfRules.Read read = PfRules.read("block in all\npass in proto icmp\n", OWN);

        assertTrue(read.unread().isEmpty(), "unread " + read.unread());
        assertFalse(lets(read.firewall(), 22, false), "block in all stands");
    }

    private static NftRules.Applied nft(final Firewall firewall, final String command) {
        return NftRules.apply(firewall, List.of(command.split(" ")), OWN);
    }

    private static boolean lets(final Firewall firewall, final int port, final boolean own) {
        return firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, port, own);
    }
}
