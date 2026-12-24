/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.server.level.ServerLevel;

/**
 * Setting a computer's address by hand, as the Network Manager's Addressing tab and a computer's own Settings do
 * (computers/docs/design/internet.md): an address of the network's range the Mainframe has not handed out, or back to
 * a lease from it.
 */
@TextHolder
public final class AddressActions {

    private static final TextKey NOT_IN_RANGE = TextKey.of("jsc.addressing.not_in_range",
            "%s is not an address of this network's range, %s");
    private static final TextKey LEASED = TextKey.of("jsc.addressing.leased",
            "%s is leased to %s: pick one the Mainframe has not handed out");
    private static final TextKey KEPT = TextKey.of("jsc.addressing.kept",
            "%s is kept for a computer that is off the network now: pick one the Mainframe has not handed out");
    private static final TextKey BAD_PREFIX = TextKey.of("jsc.addressing.bad_prefix",
            "%s is not this network's prefix: its range is /%s");
    private static final TextKey BAD_GATEWAY = TextKey.of("jsc.addressing.bad_gateway",
            "%s is not this network's gateway: its WAN Gateway answers at %s");
    private static final TextKey BAD_DNS = TextKey.of("jsc.addressing.bad_dns",
            "%s is not this network's DNS server: its Mainframe answers at %s");

    private AddressActions() {
    }

    /**
     * Gives the computer {@code node} the fixed address typed on its own Settings, with the prefix, gateway and DNS
     * server typed beside it; why it was refused, if it was. The three must be the network's own: only its WAN
     * Gateway routes out of it and only its Mainframe answers for names.
     */
    public static Optional<Text> fix(final ServerLevel level, final NetworkUuid network, final NodeUuid node,
                                     final String typed, final String prefix, final String gateway,
                                     final String dns) {
        final Ipv4 base = AddressPlan.privateBase(network.value());
        if (AddressPlan.prefixLength(prefix).orElse(-1) != AddressPlan.PREFIX_LENGTH) {
            return Optional.of(BAD_PREFIX.with(prefix.strip(), AddressPlan.PREFIX_LENGTH));
        }
        final Ipv4 router = AddressPlan.host(base, AddressPlan.GATEWAY);
        if (!Ipv4.parse(gateway.strip()).map(router::equals).orElse(false)) {
            return Optional.of(BAD_GATEWAY.with(gateway.strip(), router));
        }
        final Ipv4 resolver = AddressPlan.host(base, AddressPlan.MAINFRAME);
        if (!Ipv4.parse(dns.strip()).map(resolver::equals).orElse(false)) {
            return Optional.of(BAD_DNS.with(dns.strip(), resolver));
        }
        return fix(level, network, node, typed);
    }

    /**
     * Gives the computer {@code node} of {@code network} the fixed address {@code typed}; why it was refused, if it
     * was: not an address of the range, or one another machine holds.
     */
    public static Optional<Text> fix(final ServerLevel level, final NetworkUuid network, final NodeUuid node,
                                     final String typed) {
        final Ipv4 base = AddressPlan.privateBase(network.value());
        final OptionalInt host = Ipv4.parse(typed).map(address -> AddressPlan.hostOf(base, address))
                .orElse(OptionalInt.empty());
        if (host.isEmpty() || !AddressPlan.leasable(host.getAsInt())) {
            return Optional.of(NOT_IN_RANGE.with(typed, base + "/" + AddressPlan.PREFIX_LENGTH));
        }
        final NetworkAddressing.Fixed fixed = Addresses.fix(level.getServer(), network, node, host.getAsInt(),
                other -> HostIndex.nodeOf(level, network, other).isPresent());
        if (fixed.refused()) {
            return Optional.of(HostIndex.nodeOf(level, network, fixed.heldBy().orElseThrow())
                    .map(holder -> LEASED.with(typed, holder.hostname())).orElseGet(() -> KEPT.with(typed)));
        }
        return Optional.empty();
    }
}
