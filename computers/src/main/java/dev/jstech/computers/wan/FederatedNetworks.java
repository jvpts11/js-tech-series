/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/** The networks one is federated with now, read off the federations standing this tick. */
public final class FederatedNetworks {

    private static final int MS_PER_TICK = 50;

    private FederatedNetworks() {
    }

    /** Every network {@code network} reaches from {@code level}, the nearest first. */
    public static List<FederatedNetwork> of(final ServerLevel level, final NetworkUuid network) {
        final List<FederatedNetwork> out = new ArrayList<>();
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            out.add(read(level, path));
        }
        return out;
    }

    private static FederatedNetwork read(final ServerLevel level, final FederationPath path) {
        final MinecraftServer server = level.getServer();
        final NetworkUuid far = path.target();
        final List<String> may = new ArrayList<>();
        for (final WanRight right : WanRight.values()) {
            if (path.allows(right)) {
                // As the gateway's own command writes them: craftfor, not craft_for.
                may.add(right.name().toLowerCase(Locale.ROOT).replace("_", ""));
            }
        }
        final int computers = path.allows(WanRight.SEE) ? HostIndex.hostsOf(DataWires.homeOf(level, far), far).size()
                : FederatedNetwork.UNSEEN;
        return new FederatedNetwork(FederatedSends.nameOf(level, far), NetworkDns.zone(server, far),
                Addresses.publicOf(server, far).map(Ipv4::toString).orElse(""), path.hops(),
                path.ticksPerItem() > 1 ? 1.0 / path.ticksPerItem() : path.speed(), path.lagTicks() * MS_PER_TICK,
                computers, may);
    }
}
