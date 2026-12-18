/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.core.uuid.NodeUuid;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * One network's addresses as the server keeps them: the public IPv4 and the IPv6 prefix it was handed, and the leases
 * its Mainframe gave its machines, as a DHCP server keeps them (computers/docs/design/internet.md). Immutable: every
 * change makes a new one.
 *
 * @param publicIndex which public IPv4 the server handed it ({@link AddressPlan#publicAddress}), -1 while it has none
 * @param prefixIndex which IPv6 /64 the server handed it ({@link AddressPlan#prefix})
 * @param leases      every machine's lease, by its node
 */
public record NetworkAddressing(int publicIndex, int prefixIndex, Map<NodeUuid, Lease> leases) {

    /** How long a lease lasts, in ticks: four days; a machine renews it at half. */
    public static final long LEASE_TICKS = 4L * 24_000L;

    public NetworkAddressing {
        leases = Map.copyOf(leases);
    }

    /**
     * A machine's lease.
     *
     * @param host  its host number in the network's range ({@link AddressPlan})
     * @param fixed whether it is a fixed address set on the machine, which the Mainframe keeps for it and never lets
     *              run out
     * @param until the tick a lease that is not fixed runs out
     */
    public record Lease(int host, boolean fixed, long until) {

        /** Whether the lease still holds its address at {@code now}. */
        public boolean live(final long now) {
            return fixed || until > now;
        }
    }

    /** What asking for an address came to: the network's addresses after it, and the host the machine holds. */
    public record Leased(NetworkAddressing addressing, int host) {
    }

    /** What setting a fixed address came to: the network's addresses after it, or the machine already holding it. */
    public record Fixed(NetworkAddressing addressing, Optional<NodeUuid> heldBy) {

        /** Whether the address was refused, because another machine holds it. */
        public boolean refused() {
            return heldBy.isPresent();
        }
    }

    /** A network's addresses before any machine has asked, with the IPv6 prefix {@code prefixIndex}. */
    public static NetworkAddressing fresh(final int prefixIndex) {
        return new NetworkAddressing(-1, prefixIndex, Map.of());
    }

    /**
     * {@code node}'s address at {@code now}: its lease renewed once half of it is gone, or the first host free (a
     * lease run out frees its host), as a DHCP server answers.
     */
    public Leased lease(final NodeUuid node, final long now) {
        final Lease held = leases.get(node);
        if (held != null) {
            if (held.fixed() || held.until() - now > LEASE_TICKS / 2) {
                return new Leased(this, held.host());
            }
            return new Leased(with(node, new Lease(held.host(), false, now + LEASE_TICKS)), held.host());
        }
        final Set<Integer> taken = new HashSet<>();
        for (final Lease lease : leases.values()) {
            if (lease.live(now)) {
                taken.add(lease.host());
            }
        }
        int host = AddressPlan.FIRST_LEASE;
        while (host <= AddressPlan.LAST_HOST && (taken.contains(host) || !AddressPlan.leasable(host))) {
            host = AddressPlan.nextLeasable(host);
        }
        final Map<NodeUuid, Lease> out = new LinkedHashMap<>(leases);
        out.values().removeIf(lease -> !lease.live(now) && !taken.contains(lease.host()));
        out.put(node, new Lease(host, false, now + LEASE_TICKS));
        return new Leased(new NetworkAddressing(publicIndex, prefixIndex, out), host);
    }

    /**
     * Gives {@code node} the fixed host {@code host}, refused when another machine's live lease holds it: two
     * computers with one address never come to be.
     */
    public Fixed fix(final NodeUuid node, final int host, final long now) {
        for (final Map.Entry<NodeUuid, Lease> entry : leases.entrySet()) {
            if (!entry.getKey().equals(node) && entry.getValue().host() == host && entry.getValue().live(now)) {
                return new Fixed(this, Optional.of(entry.getKey()));
            }
        }
        return new Fixed(with(node, new Lease(host, true, 0L)), Optional.empty());
    }

    /** Lets {@code node}'s fixed address become a lease again, keeping the host it had. */
    public NetworkAddressing unfix(final NodeUuid node, final long now) {
        final Lease held = leases.get(node);
        return held == null || !held.fixed() ? this : with(node, new Lease(held.host(), false, now + LEASE_TICKS));
    }

    /** This network with the public IPv4 {@code index} the server handed it. */
    public NetworkAddressing withPublic(final int index) {
        return new NetworkAddressing(index, prefixIndex, leases);
    }

    /** Whether the server has handed this network a public IPv4 yet. */
    public boolean hasPublic() {
        return publicIndex >= 0;
    }

    private NetworkAddressing with(final NodeUuid node, final Lease lease) {
        final Map<NodeUuid, Lease> out = new LinkedHashMap<>(leases);
        out.put(node, lease);
        return new NetworkAddressing(publicIndex, prefixIndex, out);
    }
}
