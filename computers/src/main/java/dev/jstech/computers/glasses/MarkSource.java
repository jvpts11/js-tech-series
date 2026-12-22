/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Where a machine is chosen for a pair of augmented reality glasses to lead to: the Network Manager on the desktop of
 * a computer, whose network the machine is on. The Network Manager's lists name a machine by its node's short id.
 */
final class MarkSource {

    private MarkSource() {
    }

    /** The computer whose desktop {@code player} is at, or null when they are at none. */
    @Nullable
    static IHostAddress of(final ServerPlayer player) {
        return player.containerMenu instanceof DesktopMenu desktop && desktop.stillValid(player)
                ? desktop.hostAddress() : null;
    }

    /** The network of the computer at {@code host}. */
    static Optional<NetworkUuid> network(final ServerLevel level, final IHostAddress host) {
        return Hosts.at(level, host) instanceof IOsHost machine ? Optional.ofNullable(machine.networkUuid())
                : Optional.empty();
    }

    /** Whether {@code node} is how the lists name {@code host}. */
    static boolean isShort(final NetworkHosts.Host host, final String node) {
        return ShortId.of(host.node().asString()).equals(node);
    }
}
