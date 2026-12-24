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
import java.util.function.Predicate;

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
     * lease run out frees its host), as a DHCP server answers. A lease that ran out comes back with its old host only
     * while no other machine holds that host since; otherwise the machine is given a free one, as two computers with
     * one address never come to be.
     */
    public Leased lease(final NodeUuid node, final long now) {
        return lease(node, now, other -> false);
    }

    /**
     * The same, where {@code stands} says which machines are still in the world: a lease is renewed only as somebody
     * asks for its machine's address, so one that ran out while its machine stands keeps its host, and a machine that
     * has just joined is never given the address another goes by.
     */
    public Leased lease(final NodeUuid node, final long now, final Predicate<NodeUuid> stands) {
        final Lease held = leases.get(node);
        if (held != null) {
            if (held.fixed() || held.until() - now > LEASE_TICKS / 2) {
                return new Leased(this, held.host());
            }
            if (held.live(now) || heldByAnother(node, held.host(), now).isEmpty()) {
                return new Leased(with(node, new Lease(held.host(), false, now + LEASE_TICKS)), held.host());
            }
        }
        final Set<Integer> taken = new HashSet<>();
        leases.forEach((holder, lease) -> {
            if (lease.live(now) || !holder.equals(node) && stands.test(holder)) {
                taken.add(lease.host());
            }
        });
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
     * computers with one address never come to be. Another machine's lease on that host that ran out is let go, so its
     * machine is given a free host the next time it asks.
     */
    public Fixed fix(final NodeUuid node, final int host, final long now) {
        return fix(node, host, other -> leases.get(other).live(now));
    }

    /**
     * The same, where {@code stands} says which machines are still in the world: one that stands holds its host even
     * with its lease run out, and the address of one that is gone, broken or picked up, is free to be set again.
     */
    public Fixed fix(final NodeUuid node, final int host, final Predicate<NodeUuid> stands) {
        for (final Map.Entry<NodeUuid, Lease> entry : leases.entrySet()) {
            if (!entry.getKey().equals(node) && entry.getValue().host() == host && stands.test(entry.getKey())) {
                return new Fixed(this, Optional.of(entry.getKey()));
            }
        }
        final Map<NodeUuid, Lease> out = new LinkedHashMap<>(leases);
        out.entrySet().removeIf(entry -> !entry.getKey().equals(node) && entry.getValue().host() == host);
        out.put(node, new Lease(host, true, 0L));
        return new Fixed(new NetworkAddressing(publicIndex, prefixIndex, out), Optional.empty());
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

    /* The machine other than {@code node} whose lease holds {@code host} at {@code now}, if one does. */
    private Optional<NodeUuid> heldByAnother(final NodeUuid node, final int host, final long now) {
        for (final Map.Entry<NodeUuid, Lease> entry : leases.entrySet()) {
            if (!entry.getKey().equals(node) && entry.getValue().host() == host && entry.getValue().live(now)) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    private NetworkAddressing with(final NodeUuid node, final Lease lease) {
        final Map<NodeUuid, Lease> out = new LinkedHashMap<>(leases);
        out.put(node, lease);
        return new NetworkAddressing(publicIndex, prefixIndex, out);
    }
}
