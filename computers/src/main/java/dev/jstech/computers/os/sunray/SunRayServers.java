/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.sunray;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

/**
 * Where a Sun Ray desktop unit finds its server (computers/docs/design/operating-systems.md): the data cable beside
 * it joins it to a network, and the server is that network's running Solarix machine with Sun Ray Server Software
 * installed.
 */
public final class SunRayServers {

    /** The program a Sun Ray server runs, by its id. */
    public static final String SERVER_SOFTWARE = "jsc:srss";

    private SunRayServers() {
    }

    /** The network the data cable beside {@code pos} joins it to, if any. */
    public static Optional<NetworkUuid> networkAt(final ServerLevel level, final BlockPos pos) {
        final ConnectivityIndex index = NetworkSystem.get(level).connectivity();
        for (final Direction side : Direction.values()) {
            final Optional<NetworkUuid> network = index.networkOf(pos.relative(side).asLong());
            if (network.isPresent()) {
                return network;
            }
        }
        return Optional.empty();
    }

    /** The Sun Ray server of the network the unit at {@code pos} is cabled to, if one runs. */
    public static Optional<IOsHost> serverFor(final ServerLevel level, final BlockPos pos) {
        final NetworkUuid network = networkAt(level, pos).orElse(null);
        if (network == null) {
            return Optional.empty();
        }
        for (final long member : NetworkSystem.get(level).connectivity().positionsOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(member)) instanceof IOsHost machine && serves(machine)) {
                return Optional.of(machine);
            }
        }
        return Optional.empty();
    }

    /** Whether {@code machine} serves Sun Rays: a running Solarix with Sun Ray Server Software installed. */
    public static boolean serves(final IOsHost machine) {
        final OsDef system = machine.installedOs();
        return system != null && system.platform() == Platform.SOLARIX && machine.isRunning()
                && machine.console() != null && machine.console().isInstalled(SERVER_SOFTWARE);
    }
}
