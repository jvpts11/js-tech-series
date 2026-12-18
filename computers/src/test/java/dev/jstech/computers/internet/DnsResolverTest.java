/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DnsResolverTest {

    private static final DnsResolver.Host WEB = new DnsResolver.Host("10.24.0.10", "2001:db8:68:24::10");
    private static final DnsResolver.Host DESK = new DnsResolver.Host("10.24.0.31", "2001:db8:68:24::31");
    private static final DnsResolver.Host TEST_BOX = new DnsResolver.Host("10.24.0.40", "");
    private static final DnsResolver.Host ORES_OUTSIDE = new DnsResolver.Host("203.0.113.24", "");
    private static final DnsResolver.Host MESA_SERVER = new DnsResolver.Host("10.80.0.10", "");

    @Test
    void resolve_findsAShortNameInTheAskingNetwork() {
        final DnsResolver.Answer answer = DnsResolver.resolve("srv-web", ores(), List.of(), false).orElseThrow();
        assertEquals(WEB, answer.host());
        assertEquals("srv-web.ores.com", answer.name());
    }

    @Test
    void resolve_findsAFullNameInAReachedNetwork() {
        final DnsResolver.Answer answer = DnsResolver.resolve("srv-1.mesa-works.com", ores(), List.of(mesa(false)),
                false).orElseThrow();
        assertEquals(MESA_SERVER, answer.host());
    }

    @Test
    void resolve_seesNothingOfANetworkItDoesNotReach() {
        assertTrue(DnsResolver.resolve("srv-1.mesa-works.com", ores(), List.of(), false).isEmpty());
    }

    @Test
    void resolve_followsACnameToTheComputerItPointsTo() {
        final DnsResolver.Answer answer = DnsResolver.resolve("www.oresnetwork.com", ores(), List.of(), false)
                .orElseThrow();
        assertEquals(WEB, answer.host());
        assertEquals(List.of("srv-web.ores.com"), answer.chain());
    }

    @Test
    void resolve_namesEveryComputerUnderADomainThatSaysSo() {
        assertEquals(DESK, DnsResolver.resolve("pc-3ee932.oresnetwork.com", ores(), List.of(), false)
                .orElseThrow().host());
    }

    @Test
    void resolve_answersTheBareOwnDomainAsTheNetworksName() {
        assertEquals(ORES_OUTSIDE, DnsResolver.resolve("oresnetwork.com", ores(), List.of(), false)
                .orElseThrow().host());
    }

    @Test
    void resolve_stopsADomainTwoReachedNetworksHoldBetweenThem() {
        final DnsResolver.View third = new DnsResolver.View(UUID.randomUUID(), "third.com", List.of(), Map.of(),
                MESA_SERVER);
        assertTrue(DnsResolver.resolve("www.oresnetwork.com", third, List.of(ores(), mesa(true)), false).isEmpty());
    }

    @Test
    void resolve_keepsTheDomainInsideEachNetworkInAConflict() {
        assertEquals(WEB, DnsResolver.resolve("www.oresnetwork.com", ores(), List.of(mesa(true)), false)
                .orElseThrow().host());
    }

    @Test
    void resolve_flipsANameTwoComputersShare() {
        assertEquals(WEB, DnsResolver.resolve("dup", ores(), List.of(), false).orElseThrow().host());
        assertEquals(TEST_BOX, DnsResolver.resolve("dup", ores(), List.of(), true).orElseThrow().host());
    }

    @Test
    void resolve_givesUpOnACnameLoop() {
        final OwnDomain loop = new OwnDomain("loop.net", false, List.of(
                new DnsRecord("a", DnsRecord.Type.CNAME, "b.loop.net"),
                new DnsRecord("b", DnsRecord.Type.CNAME, "a.loop.net")));
        final DnsResolver.View view = new DnsResolver.View(UUID.randomUUID(), "looped.com", List.of(loop), Map.of(),
                ORES_OUTSIDE);
        assertTrue(DnsResolver.resolve("a.loop.net", view, List.of(), false).isEmpty());
    }

    private static DnsResolver.View ores() {
        final OwnDomain own = new OwnDomain("oresnetwork.com", true, List.of(
                new DnsRecord("www", DnsRecord.Type.CNAME, "srv-web"),
                new DnsRecord("shop", DnsRecord.Type.CNAME, "srv-web")));
        return new DnsResolver.View(UUID.randomUUID(), "ores.com", List.of(own),
                Map.of("srv-web", List.of(WEB), "pc-3ee932", List.of(DESK), "dup", List.of(WEB, TEST_BOX)),
                ORES_OUTSIDE);
    }

    private static DnsResolver.View mesa(final boolean holdsOresDomain) {
        final List<OwnDomain> own = holdsOresDomain
                ? List.of(new OwnDomain("oresnetwork.com", false, List.of())) : List.of();
        return new DnsResolver.View(UUID.randomUUID(), "mesa-works.com", own,
                Map.of("srv-1", List.of(MESA_SERVER)), MESA_SERVER);
    }
}
