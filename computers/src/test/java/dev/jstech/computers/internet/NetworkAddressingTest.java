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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NetworkAddressingTest {

    private static final long DAY = 24_000L;

    @Test
    void lease_givesTheFirstLeasableHostThenTheNext() {
        final NetworkAddressing.Leased first = NetworkAddressing.fresh(0).lease(node(), 0L);
        assertEquals(AddressPlan.FIRST_LEASE, first.host());
        final NetworkAddressing.Leased second = first.addressing().lease(node(), 0L);
        assertEquals(AddressPlan.FIRST_LEASE + 1, second.host());
    }

    @Test
    void lease_keepsAMachinesAddressWhenItAsksAgain() {
        final NodeUuid pc = node();
        final NetworkAddressing.Leased first = NetworkAddressing.fresh(0).lease(pc, 0L);
        final NetworkAddressing.Leased again = first.addressing().lease(pc, 3 * DAY);
        assertEquals(first.host(), again.host());
        assertTrue(again.addressing().leases().get(pc).until() > first.addressing().leases().get(pc).until(),
                "past half its time the lease is renewed");
    }

    @Test
    void lease_reusesTheHostOfALeaseRunOut() {
        final NodeUuid gone = node();
        final NetworkAddressing held = NetworkAddressing.fresh(0).lease(gone, 0L).addressing();
        final NetworkAddressing.Leased later = held.lease(node(), NetworkAddressing.LEASE_TICKS + 1);
        assertEquals(AddressPlan.FIRST_LEASE, later.host());
        assertFalse(later.addressing().leases().containsKey(gone), "the lease run out is forgotten");
    }

    @Test
    void fix_refusesAHostAnotherMachineHolds() {
        final NodeUuid server = node();
        final NetworkAddressing held = NetworkAddressing.fresh(0).lease(server, 0L).addressing();
        final NetworkAddressing.Fixed fixed = held.fix(node(), AddressPlan.FIRST_LEASE, 0L);
        assertTrue(fixed.refused());
        assertEquals(server, fixed.heldBy().orElseThrow());
    }

    @Test
    void fix_keepsTheHostOutOfTheLeasesForever() {
        final NodeUuid desk = node();
        final NetworkAddressing fixed = NetworkAddressing.fresh(0).fix(desk, AddressPlan.FIRST_LEASE, 0L).addressing();
        final NetworkAddressing.Leased other = fixed.lease(node(), 100 * DAY);
        assertNotEquals(AddressPlan.FIRST_LEASE, other.host());
    }

    @Test
    void unfix_makesTheFixedHostALeaseAgain() {
        final NodeUuid desk = node();
        final NetworkAddressing fixed = NetworkAddressing.fresh(0).fix(desk, 50, 0L).addressing();
        final NetworkAddressing.Lease lease = fixed.unfix(desk, 0L).leases().get(desk);
        assertEquals(50, lease.host());
        assertFalse(lease.fixed());
    }

    @Test
    void lease_anExpiredLeaseComesBackWithItsHostWhileNoOneTookIt() {
        final NodeUuid pc = node();
        final NetworkAddressing held = NetworkAddressing.fresh(0).lease(pc, 0L).addressing();
        assertEquals(AddressPlan.FIRST_LEASE, held.lease(pc, NetworkAddressing.LEASE_TICKS + 5).host());
    }

    @Test
    void lease_anExpiredLeaseWhoseHostAnotherHoldsGetsAFreeHost() {
        final NodeUuid pc = node();
        final NodeUuid other = node();
        final long now = NetworkAddressing.LEASE_TICKS * 2;
        // As an older world can hold it: the machine's lease ran out and another machine's live lease has its host.
        final Map<NodeUuid, NetworkAddressing.Lease> leases = new LinkedHashMap<>();
        leases.put(pc, new NetworkAddressing.Lease(AddressPlan.FIRST_LEASE, false, 10L));
        leases.put(other, new NetworkAddressing.Lease(AddressPlan.FIRST_LEASE, false, now + DAY));
        final NetworkAddressing.Leased again = new NetworkAddressing(-1, 0, leases).lease(pc, now);
        assertNotEquals(AddressPlan.FIRST_LEASE, again.host());
        assertEquals(AddressPlan.FIRST_LEASE, again.addressing().leases().get(other).host());
    }

    @Test
    void fix_letsGoOfAnotherMachinesExpiredLeaseOnTheHost() {
        final NodeUuid pc = node();
        final NodeUuid desk = node();
        final long later = NetworkAddressing.LEASE_TICKS + 1;
        final NetworkAddressing held = NetworkAddressing.fresh(0).lease(pc, 0L).addressing();
        final NetworkAddressing.Fixed fixed = held.fix(desk, AddressPlan.FIRST_LEASE, later);
        assertFalse(fixed.refused());
        assertFalse(fixed.addressing().leases().containsKey(pc));
        assertNotEquals(AddressPlan.FIRST_LEASE, fixed.addressing().lease(pc, later).host());
    }

    @Test
    void withPublic_marksThePublicAddressHandedOut() {
        assertFalse(NetworkAddressing.fresh(0).hasPublic());
        assertTrue(NetworkAddressing.fresh(0).withPublic(3).hasPublic());
    }

    private static NodeUuid node() {
        return new NodeUuid(UUID.randomUUID());
    }
}
