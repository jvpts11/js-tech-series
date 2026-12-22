/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.os.IOsHost;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Mirror a machine reaches just by being on its network, with no list of sources of its own yet: what a system
 * being installed, a boot from the network and the lines a machine starts with go by
 * (computers/docs/design/internet.md). It is the network's Mirror Servers, each serving what was brought to it.
 *
 * @param servers the network's Mirror Servers, in the order its hosts are listed
 */
public record NetworkMirror(List<MirrorServers.Served> servers) {

    public NetworkMirror {
        servers = List.copyOf(servers);
    }

    /** The Mirror {@code machine} reaches on its network. */
    public static NetworkMirror of(final IOsHost machine, final ServerLevel level) {
        return new NetworkMirror(MirrorServers.on(level, machine.networkUuid()));
    }

    /** The name it goes by: the first Mirror Server's; empty when none answers. */
    public String host() {
        return servers.isEmpty() ? "" : servers.getFirst().hostname();
    }

    /** What its Mirror Servers hold of {@code repository} together, by name. */
    public Map<String, MirrorIndex.Entry> held(final ServerLevel level, @Nullable final MirrorRepository repository) {
        final Map<String, MirrorIndex.Entry> out = new LinkedHashMap<>();
        if (repository == null) {
            return out;
        }
        for (final MirrorServers.Served served : servers) {
            served.held(level, repository).forEach(out::putIfAbsent);
        }
        return out;
    }

    /** The name of the first that holds anything of {@code repository}, empty when none does. */
    public String holderOf(final ServerLevel level, final MirrorRepository repository) {
        for (final MirrorServers.Served served : servers) {
            if (!served.held(level, repository).isEmpty()) {
                return served.hostname();
            }
        }
        return "";
    }

    /** Every package in the players' repositories of its Mirror Servers, by name, as its package file. */
    public Map<String, String> playerPackages(final ServerLevel level) {
        final Map<String, String> out = new LinkedHashMap<>();
        for (final MirrorServers.Served served : servers) {
            served.<Map<String, String>>onIt(level, MirrorDisk::playerPackages).forEach(out::putIfAbsent);
        }
        return out;
    }
}
