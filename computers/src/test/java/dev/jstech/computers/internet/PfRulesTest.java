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

class PfRulesTest {

    private static final String OWN = "10.24.0.0/16";

    @Test
    void read_takesAllWithNoPortAsThePolicyAndTheRestLastDeciding() {
        final PfRules.Read read = PfRules.read("""
                # the shop's rules
                block in all
                pass out all
                pass in proto tcp to port { 80 443 }
                block in proto tcp to port 443
                """, OWN);

        final Firewall firewall = read.firewall();
        assertTrue(read.unread().isEmpty(), "every line is read; unread " + read.unread());
        assertTrue(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 80, false));
        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 443, false),
                "the later block wins, as pf's last match does");
        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 22, false), "block in all");
        assertTrue(firewall.allows(Firewall.Direction.OUT, PortProtocol.TCP, 22, false), "pass out all");
    }

    @Test
    void read_takesARuleFromThisNetworkAsPrivateAndIpfsPortEquals() {
        final Firewall firewall = PfRules.read("""
                block in all
                pass in proto tcp from 10.24.0.0/16 to any port = 22
                """, OWN).firewall();

        assertTrue(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 22, true));
        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 22, false));
    }

    @Test
    void read_takesOpenBsdsInstalledFileWithNothingUnread() {
        final PfRules.Read read = PfRules.read("""
                # See pf.conf(5) and /etc/examples/pf.conf

                set skip on lo

                block return    # block stateless traffic
                pass            # establish keep-state

                # By default, do not permit remote connections to X11
                block return in on ! lo0 proto tcp to port 6000:6010

                # Port build user does not need network
                block return out log proto {tcp udp} user _pbuild
                """, OWN);

        assertTrue(read.unread().isEmpty(), "unread " + read.unread());
        final Firewall firewall = read.firewall();
        assertTrue(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 80, false), "pass lets the rest in");
        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 6005, false), "X11's ports are kept out");
        assertTrue(firewall.allows(Firewall.Direction.OUT, PortProtocol.TCP, 80, false), "no _pbuild user here");
    }

    @Test
    void read_givesTheNumbersOfTheLinesItCannotRead() {
        final PfRules.Read read = PfRules.read("pass in proto tcp to port 80\nfrobnicate in all\n", OWN);

        assertEquals(List.of(2), read.unread());
    }

    @Test
    void lines_writeThePoliciesThenTheRulesAsTheFileHoldsThem() {
        final Firewall firewall = PfRules.read("""
                block in all
                pass in proto tcp to port 80
                """, OWN).firewall();

        assertEquals(List.of("block drop in all", "pass out all flags S/SA",
                "pass in proto tcp from any to any port = 80 flags S/SA"), PfRules.lines(firewall, OWN, false));
        assertEquals(List.of("block in all", "pass out all", "pass in proto tcp from any to any port = 80 keep state"),
                PfRules.lines(firewall, OWN, true));
    }
}
