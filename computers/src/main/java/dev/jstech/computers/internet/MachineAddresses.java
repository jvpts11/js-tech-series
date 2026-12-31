/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/**
 * The address a machine holds on its network (computers/docs/design/internet.md): the WAN Gateway the range's first
 * host, the Mainframe that runs the network the second, every other machine a lease from the Mainframe or the fixed
 * address set on it, and the IPv6 address it makes from the network's prefix when its system knows IPv6.
 */
public final class MachineAddresses {

    private MachineAddresses() {
    }

    /**
     * A machine's addresses.
     *
     * @param ipv4  its IPv4 address in the network's private range
     * @param ipv6  its global IPv6 address, empty when its system has no IPv6
     * @param fixed whether its IPv4 address is a fixed one set on it, rather than a lease
     * @param host  its host number in the network's range
     */
    public record Address(Ipv4 ipv4, String ipv6, boolean fixed, int host) {
    }

    /** {@code machine}'s addresses, leasing one from the Mainframe as it asks; empty while it is on no network. */
    public static Optional<Address> of(final MinecraftServer server, final AbstractComputerBlockEntity machine) {
        final NetworkUuid network = machine.networkUuid();
        if (network == null) {
            return Optional.empty();
        }
        return Optional.of(of(server, network, machine.nodeUuid(), machine.installedOsId(), reservedHost(machine)));
    }

    /**
     * The addresses of the computer {@code node} of {@code network} running {@code os} (none yet for null), leasing one
     * from the Mainframe as it asks: a server in a rack is addressed by its own node, as every computer is.
     *
     * @param reservedHost the network's own host number it holds (the WAN Gateway's, the Mainframe's), 0 for a lease
     */
    public static Address of(final MinecraftServer server, final NetworkUuid network, final NodeUuid node,
                             @Nullable final ResourceLocation os, final int reservedHost) {
        final int host;
        final boolean fixed;
        if (reservedHost > 0) {
            host = reservedHost;
            fixed = true;
        } else {
            host = Addresses.lease(server, network, node);
            final NetworkAddressing.Lease lease = Addresses.of(server, network).leases().get(node);
            fixed = lease != null && lease.fixed();
        }
        final Ipv4 ipv4 = AddressPlan.host(AddressPlan.privateBase(network.value()), host);
        // A machine with no system yet answers in its firmware, which knows IPv6 as the network does.
        final String ipv6 = os == null || SystemStacks.ipv6(os.getPath())
                ? AddressPlan.ipv6(Addresses.prefixOf(server, network), host) : "";
        return new Address(ipv4, ipv6, fixed, host);
    }

    /**
     * The network's own host number {@code machine} holds: the WAN Gateway's or the Mainframe's, else 0. The
     * Mainframe's is held by whichever runs the network, since its DNS answers there: a Subframe lending its
     * processors and a Mainframe standing by are leased one of their own, and one that takes the network over takes
     * the number with it.
     */
    public static int reservedHost(final AbstractComputerBlockEntity machine) {
        if (machine instanceof WanGatewayBlockEntity) {
            return AddressPlan.GATEWAY;
        }
        return machine instanceof MainframeBlockEntity mainframe && mainframe.runsItsNetwork()
                ? AddressPlan.MAINFRAME : 0;
    }
}
