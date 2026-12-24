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

import org.junit.jupiter.api.Test;

/** How much room a firewall has for more rules, which whoever adds one asks before it. */
class FirewallRoomTest {

    @Test
    void hasRoomFor_countsWhatIsStillFree() {
        final Firewall nearlyFull = with(Firewall.MOST_RULES - 1);
        assertTrue(nearlyFull.hasRoomFor(1));
        assertFalse(nearlyFull.hasRoomFor(2));
    }

    @Test
    void with_leavesAFullFirewallAsItWas() {
        final Firewall full = with(Firewall.MOST_RULES);
        assertFalse(full.hasRoomFor(1));
        assertEquals(full, full.with(-1, rule(9_999)));
    }

    @Test
    void with_stillChangesARuleOfAFullFirewall() {
        assertEquals(9_999, with(Firewall.MOST_RULES).with(3, rule(9_999)).rules().get(3).port());
    }

    private static Firewall with(final int rules) {
        Firewall out = Firewall.OPEN;
        for (int i = 0; i < rules; i++) {
            out = out.with(-1, rule(1_000 + i));
        }
        return out;
    }

    private static Firewall.Rule rule(final int port) {
        return new Firewall.Rule("rule " + port, Firewall.Direction.IN, PortProtocol.TCP, port,
                Firewall.Action.ALLOW, Firewall.Profile.ALL, true);
    }
}
