/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.cluster;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The servers a Cluster Manager may manage (computers/docs/design/servers-and-racks.md): every one its network
 * reaches, its own and those of federated networks whose path allows calls, and which group each is in.
 */
public final class ManagedServers {

    private ManagedServers() {
    }

    /** Every server {@code network} reaches: its own, and those of federated networks whose path allows calls. */
    public static List<Reached> reachable(final ServerLevel level, final NetworkUuid network) {
        final List<Reached> out = new ArrayList<>();
        for (final NetworkHosts.Host host : NetworkHosts.on(level, network)) {
            if (server(host)) {
                out.add(new Reached(host, network, false));
            }
        }
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            if (!path.allows(WanRight.CALL) || path.target().equals(network)) {
                continue;
            }
            for (final NetworkHosts.Host host : NetworkHosts.on(level, path.target())) {
                if (server(host)) {
                    out.add(new Reached(host, path.target(), true));
                }
            }
        }
        return out;
    }

    /** The group a server is in ("" the standalone servers) by its full name, or null when it is in none. */
    @Nullable
    public static String groupOf(final Map<String, List<String>> groups, final String fqdn) {
        for (final Map.Entry<String, List<String>> group : groups.entrySet()) {
            if (group.getValue().contains(fqdn)) {
                return group.getKey();
            }
        }
        return null;
    }

    /** The machine's own name in its full one, without its network's: {@code web-b} of {@code web-b.net-3f2a.jsnet}. */
    public static String shortName(final String fqdn) {
        final int dot = fqdn.indexOf('.');
        return dot <= 0 ? fqdn : fqdn.substring(0, dot);
    }

    /** How full the disk its system runs from is, in percent. */
    public static int diskPercent(final IOsHost os) {
        final long free = os.systemDiskFreeMb();
        final DiskSpec disk = HardwareRegistry.disk(os.systemDisk());
        final long capacity = disk == null ? 0L : disk.capacityMb();
        return capacity <= 0 ? 0 : (int) Math.max(0, Math.min(100, 100 - 100 * free / capacity));
    }

    private static boolean server(final NetworkHosts.Host host) {
        return host.block() instanceof AbstractServerHostBlockEntity && host.guest() == null;
    }

    /** A server reached: its host, the network it is on, and whether that is a federated one. */
    public record Reached(NetworkHosts.Host host, NetworkUuid network, boolean federated) {

        /** Its full name on its network, which its group keeps it by. */
        public String fqdn(final ServerLevel level) {
            return host.fqdn(level, network);
        }
    }
}
