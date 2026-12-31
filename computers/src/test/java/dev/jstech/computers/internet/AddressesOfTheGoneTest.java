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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/* What a network keeps for machines that stand, whose leases nobody renewed, and lets go of for those that are gone. */
class AddressesOfTheGoneTest {

    private static final long RUN_OUT = NetworkAddressing.LEASE_TICKS + 1;
    private static final CertificateBook.Authority AUTHORITY = new CertificateBook.Authority("Iron Network Root CA",
            "node", "srv-8c53c1", 1L);

    @Test
    void lease_neverGivesANewMachineTheHostOfOneThatStands() {
        final NodeUuid server = node();
        final NodeUuid desk = node();
        final NetworkAddressing held = NetworkAddressing.fresh(0).lease(server, 0L).addressing();

        final NetworkAddressing.Leased later = held.lease(desk, RUN_OUT, Set.of(server)::contains);

        assertNotEquals(AddressPlan.FIRST_LEASE, later.host());
        assertEquals(AddressPlan.FIRST_LEASE, later.addressing().lease(server, RUN_OUT, Set.of(desk)::contains).host(),
                "and the server has its own again when it asks");
    }

    @Test
    void lease_givesTheHostOfOneThatIsGoneAgain() {
        final NetworkAddressing held = NetworkAddressing.fresh(0).lease(node(), 0L).addressing();

        assertEquals(AddressPlan.FIRST_LEASE, held.lease(node(), RUN_OUT, other -> false).host());
    }

    @Test
    void fix_takesTheFixedAddressOfAMachineThatIsGone() {
        final NodeUuid broken = node();
        final NodeUuid placed = node();
        final NetworkAddressing held = NetworkAddressing.fresh(0).fix(broken, 50, 0L).addressing();

        assertTrue(held.fix(placed, 50, Set.of(broken)::contains).refused(), "one that stands keeps its own");
        final NetworkAddressing.Fixed fixed = held.fix(placed, 50, other -> false);
        assertFalse(fixed.refused());
        assertEquals(Set.of(placed), fixed.addressing().leases().keySet());
    }

    @Test
    void fix_refusesTheHostOfAMachineThatStandsWithItsLeaseRunOut() {
        final NodeUuid server = node();
        final NetworkAddressing held = NetworkAddressing.fresh(0).lease(server, 0L).addressing();

        assertEquals(server, held.fix(node(), AddressPlan.FIRST_LEASE, Set.of(server)::contains).heldBy()
                .orElseThrow());
    }

    @Test
    void issued_makesRoomByLettingARevokedCertificateGo() {
        final CertificateBook full = full();

        assertTrue(full.issued(List.of("one.more.com"), Certificate.Validity.DAYS_90, 1L).isEmpty());
        final CertificateBook after = full.revoked(3).issued(List.of("one.more.com"), Certificate.Validity.DAYS_90,
                1L).orElseThrow();
        assertEquals(CertificateBook.MOST_CERTIFICATES, after.certificates().size());
        assertTrue(after.certificates().stream().noneMatch(one -> one.serial() == 3), "the revoked one is gone");
        assertEquals(CertificateBook.Verdict.VALID, after.check("one.more.com", 1L));
    }

    @Test
    void issued_makesRoomByLettingOneThatRanOutGo() {
        final CertificateBook after = full().issued(List.of("one.more.com"), Certificate.Validity.DAYS_90, 500L)
                .orElseThrow();

        assertEquals(CertificateBook.MOST_CERTIFICATES, after.certificates().size());
        assertEquals(2, after.certificates().getFirst().serial(), "the oldest went, and no more than it");
    }

    /* An authority that keeps its most, every certificate for ninety days from the first. */
    private static CertificateBook full() {
        CertificateBook book = CertificateBook.EMPTY.withAuthority(AUTHORITY);
        for (int i = 0; i < CertificateBook.MOST_CERTIFICATES; i++) {
            book = book.issued(List.of("n" + i + ".iron.com"), Certificate.Validity.DAYS_90, 1L).orElseThrow();
        }
        return book;
    }

    private static NodeUuid node() {
        return new NodeUuid(UUID.randomUUID());
    }
}
