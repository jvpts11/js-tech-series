/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.sunray;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

/**
 * Where a Sun Ray desktop unit finds its server (computers/docs/design/operating-systems.md): the data cable on its
 * back joins it to a network, and the server is that network's running Solarix machine with Sun Ray Server Software
 * installed.
 */
public final class SunRayServers {

    /** The program a Sun Ray server runs, by its id. */
    public static final String SERVER_SOFTWARE = "jsc:srss";

    private SunRayServers() {
    }

    /** The network the data cable on the {@code back} of the unit at {@code pos} joins it to, if any. */
    public static Optional<NetworkUuid> networkAt(final ServerLevel level, final BlockPos pos, final Direction back) {
        return Loaded.blockEntity(level, pos.relative(back)) instanceof CableBlockEntity cable
                ? Optional.ofNullable(DataWires.networkOf(cable)) : Optional.empty();
    }

    /** The Sun Ray server of the network the unit at {@code pos} is cabled to by its {@code back}, if one runs. */
    public static Optional<IOsHost> serverFor(final ServerLevel level, final BlockPos pos, final Direction back) {
        final NetworkUuid network = networkAt(level, pos, back).orElse(null);
        if (network == null) {
            return Optional.empty();
        }
        /*
         * Asked of the network's own index of its computers, desk machines and the servers of its cabinets alike. The
         * places a network's cable runs through hold cables and no computer, so a search of them found no server at
         * all, and walked every cable of the world to find none.
         */
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (host.guest() != null || !host.running() || !screenReaches(level, host)) {
                continue;
            }
            // The block answers: a machine for itself, a cabinet for the server it shows, which is this one.
            if (host.block() instanceof IOsHost machine && serves(machine)) {
                return Optional.of(machine);
            }
        }
        return Optional.empty();
    }

    /*
     * Whether a unit's glass in {@code level} can show {@code host}: one standing in the unit's own dimension, since
     * a screen names a computer by where it stands; a machine that is its own block always, a server in a cabinet
     * while it is the one its cabinet answers as, a cabinet's block answering for one server at a time.
     */
    private static boolean screenReaches(final ServerLevel level, final NetworkHosts.Host host) {
        if (host.block().getLevel() != level) {
            return false;
        }
        return host.slot() < 0 || (host.block() instanceof AbstractServerHostBlockEntity cabinet
                && cabinet.shownRow() == host.slot());
    }

    /** Whether {@code machine} serves Sun Rays: a running Solarix with Sun Ray Server Software installed. */
    public static boolean serves(final IOsHost machine) {
        final OsDef system = machine.installedOs();
        return system != null && system.platform() == Platform.SOLARIX && machine.isRunning()
                && machine.console() != null && machine.console().isInstalled(SERVER_SOFTWARE);
    }
}
