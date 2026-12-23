/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.operation.OpenNetwork;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/** The networks of a world, on the server. */
public final class Networks {

    private Networks() {
    }

    /**
     * The network of that id, or empty when it has no Mainframe in a loaded chunk of {@code level}: a network without
     * its Mainframe holds nothing and does nothing.
     */
    public static Optional<INetwork> of(final ServerLevel level, final NetworkUuid network) {
        return OpenNetwork.of(level, network);
    }

    /** The network {@code computer} is on, as {@link #of(ServerLevel, NetworkUuid)} finds it. */
    public static Optional<INetwork> of(final IComputer computer) {
        return computer.network().flatMap(network -> of(computer.level(), network));
    }
}
