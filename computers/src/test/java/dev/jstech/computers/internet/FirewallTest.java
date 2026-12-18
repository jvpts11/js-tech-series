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

class FirewallTest {

    @Test
    void allows_letsEverythingThroughAsASystemComes() {
        assertTrue(Firewall.OPEN.allows(Firewall.Direction.IN, PortProtocol.TCP, 8080, false));
        assertTrue(Firewall.OPEN.allows(Firewall.Direction.OUT, PortProtocol.UDP, 53, true));
    }

    @Test
    void allows_isDecidedByTheFirstRuleThatMatches() {
        final Firewall firewall = new Firewall(true, Firewall.Action.ALLOW, Firewall.Action.ALLOW, List.of(
                rule("Telnet", PortProtocol.TCP, 23, Firewall.Action.BLOCK, Firewall.Profile.ALL),
                rule("Everything", null, 0, Firewall.Action.ALLOW, Firewall.Profile.ALL),
                rule("Never reached", PortProtocol.TCP, 23, Firewall.Action.ALLOW, Firewall.Profile.ALL)));

        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 23, true));
        assertTrue(firewall.allows(Firewall.Direction.IN, PortProtocol.UDP, 23, true), "the rule is TCP's alone");
    }

    @Test
    void allows_fallsToThePolicyWhenNoRuleMatches() {
        final Firewall dropping = new Firewall(true, Firewall.Action.BLOCK, Firewall.Action.ALLOW, List.of(
                rule("Shop site", PortProtocol.TCP, 80, Firewall.Action.ALLOW, Firewall.Profile.ALL)));

        assertTrue(dropping.allows(Firewall.Direction.IN, PortProtocol.TCP, 80, false));
        assertFalse(dropping.allows(Firewall.Direction.IN, PortProtocol.TCP, 81, false), "policy drop");
        assertTrue(dropping.allows(Firewall.Direction.OUT, PortProtocol.TCP, 81, false), "going out is let through");
    }

    @Test
    void allows_privateRuleIsOnlyForThisNetwork() {
        final Firewall firewall = new Firewall(true, Firewall.Action.BLOCK, Firewall.Action.ALLOW, List.of(
                rule("Remote Control", PortProtocol.TCP, 3389, Firewall.Action.ALLOW, Firewall.Profile.PRIVATE)));

        assertTrue(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 3389, true));
        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 3389, false));
    }

    @Test
    void allows_offLetsEverythingThroughAndKeepsTheRules() {
        final Firewall blocking = new Firewall(true, Firewall.Action.BLOCK, Firewall.Action.BLOCK, List.of());
        final Firewall off = blocking.turned(false);

        assertTrue(off.allows(Firewall.Direction.IN, PortProtocol.TCP, 1, false));
        assertEquals(blocking, off.turned(true));
    }

    @Test
    void withFirstAndWithout_putARuleOnTopAndTakeItAway() {
        final Firewall firewall = Firewall.OPEN.with(-1, rule("Web", PortProtocol.TCP, 80, Firewall.Action.ALLOW,
                Firewall.Profile.ALL)).withFirst(rule("Telnet", PortProtocol.TCP, 23, Firewall.Action.BLOCK,
                Firewall.Profile.ALL));

        assertEquals(List.of("Telnet", "Web"), firewall.rules().stream().map(Firewall.Rule::name).toList());
        assertEquals(List.of("Web"), firewall.without(0).rules().stream().map(Firewall.Rule::name).toList());
        assertTrue(firewall.flushed(Firewall.Direction.IN).rules().isEmpty());
    }

    private static Firewall.Rule rule(final String name, final PortProtocol protocol, final int port,
                                      final Firewall.Action action, final Firewall.Profile profile) {
        return new Firewall.Rule(name, Firewall.Direction.IN, protocol, port, action, profile, true);
    }
}
