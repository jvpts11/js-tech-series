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

class NftRulesTest {

    private static final String OWN = "10.24.0.0/16";

    @Test
    void apply_buildsTheStatusServersRulesetAndListsItAsNftDoes() {
        Firewall firewall = Firewall.OPEN;
        firewall = apply(firewall, "chain inet filter input { policy drop ; }");
        firewall = apply(firewall, "add rule inet filter input tcp dport { 80, 443 } accept");
        firewall = apply(firewall, "add rule inet filter input ip saddr 10.24.0.0/16 tcp dport 22 accept");

        assertEquals(List.of(
                "table inet filter {",
                "\tchain input {",
                "\t\ttype filter hook input priority 0; policy drop;",
                "\t\tct state established,related accept",
                "\t\tiif \"lo\" accept",
                "\t\ttcp dport { 80, 443 } accept",
                "\t\tip saddr 10.24.0.0/16 tcp dport 22 accept",
                "\t}",
                "\tchain output {",
                "\t\ttype filter hook output priority 0; policy accept;",
                "\t}",
                "}"), NftRules.list(firewall, OWN, false));
        assertTrue(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 443, false));
        assertTrue(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 22, true));
        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 22, false), "ssh from this network only");
        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 8080, false), "policy drop");
    }

    @Test
    void apply_insertsOnTopAndDeletesByTheHandleTheListingGives() {
        Firewall firewall = apply(Firewall.OPEN, "add rule inet filter input tcp dport 80 accept");
        firewall = apply(firewall, "insert rule inet filter input tcp dport 80 drop");

        assertFalse(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 80, false), "the inserted rule is first");
        final String handled = String.join("\n", NftRules.list(firewall, OWN, true));
        assertTrue(handled.contains("tcp dport 80 drop # handle 4"), handled);
        firewall = apply(firewall, "delete rule inet filter input handle 4");
        assertTrue(firewall.allows(Firewall.Direction.IN, PortProtocol.TCP, 80, false));
    }

    @Test
    void apply_refusesWhatItCannotRead() {
        final NftRules.Applied wrong = NftRules.apply(Firewall.OPEN, List.of("add", "rule", "inet", "filter",
                "input", "tcp", "dport", "eighty", "accept"), OWN);

        assertTrue(wrong.error().startsWith("Error: syntax error"), wrong.error());
        assertEquals(Firewall.OPEN, wrong.firewall());
        assertTrue(NftRules.list(Firewall.OPEN, OWN, false).isEmpty(), "a system as it comes lists no table");
    }

    @Test
    void apply_flushesTheWholeRuleset() {
        final Firewall firewall = apply(apply(Firewall.OPEN, "add rule inet filter input tcp dport 23 drop"),
                "flush ruleset");

        assertEquals(Firewall.OPEN, firewall);
    }

    @Test
    void apply_takesTheTableEveryGuideAddsFirstAndRefusesAnother() {
        final Firewall firewall = apply(Firewall.OPEN, "add table inet filter");

        assertEquals(Firewall.OPEN, firewall);
        final NftRules.Applied other = NftRules.apply(Firewall.OPEN, List.of("add", "table", "ip", "nat"), OWN);
        assertFalse(other.error().isEmpty(), "a table the machine cannot keep is refused");
        assertEquals(List.of("table inet filter"),
                NftRules.apply(Firewall.OPEN, List.of("list", "tables"), OWN).listed());
    }

    private static Firewall apply(final Firewall firewall, final String command) {
        final NftRules.Applied applied = NftRules.apply(firewall, List.of(command.split(" ")), OWN);
        assertTrue(applied.error().isEmpty(), applied.error());
        return applied.firewall();
    }
}
