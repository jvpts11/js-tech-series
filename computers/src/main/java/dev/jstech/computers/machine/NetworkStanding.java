/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Where a machine stands on its network for its programs' traffic, ports' and HTTP's alike
 * (computers/docs/design/internet.md): its network, itself as the network knows it, whether it is on Wi-Fi (a tick more
 * on every way), and its programs.
 */
record NetworkStanding(NetworkUuid network, NetworkHosts.Host self, boolean wireless, MachinePrograms programs) {

    /** Where {@code machine}, the block {@code block}, stands; null when it is on no network or runs no programs. */
    @Nullable
    static NetworkStanding of(final IOsHost machine, final BlockEntity block, final ServerLevel level) {
        final NetworkUuid network = machine.networkUuid();
        final NodeUuid node = machine.nodeUuid();
        final MachinePrograms programs = machine.programs();
        if (network == null || node == null || programs == null) {
            return null;
        }
        final Optional<NetworkHosts.Host> self = HostIndex.nodeOf(level, network, node);
        if (self.isEmpty()) {
            return null;
        }
        final boolean wireless = block instanceof AbstractComputerBlockEntity computer
                && computer.wirelessLink(level) != null;
        return new NetworkStanding(network, self.get(), wireless, programs);
    }

    /** The way from here to {@code port} of {@code target}, through both ends' firewalls. */
    PortRoutes.Found route(final ServerLevel level, final String target, final int port,
                           final PortProtocol protocol) {
        return PortRoutes.route(level, network, self, wireless, target, port, protocol);
    }
}
