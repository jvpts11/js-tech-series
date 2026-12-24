/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.OpenComputer;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** The computers of a world, on the server, found by where they are. */
public final class Computers {

    private Computers() {
    }

    /**
     * The computer at that address, or empty when there is none there or its chunk is not loaded; asking never loads
     * a chunk. In a rack it is the server the rack's screen is on.
     */
    public static Optional<IComputer> at(final ServerLevel level, final IHostAddress address) {
        return of(Hosts.loaded(level, address));
    }

    /**
     * The computer of that id at that address, or empty when it is not there any more or its chunk is not loaded. In a
     * rack it is that very server, whichever one the rack's screen is on: what is kept for a computer (work left
     * running, an agent at work on it) names it by both.
     */
    @ApiStatus.Experimental
    public static Optional<IComputer> at(final ServerLevel level, final IHostAddress address, final NodeUuid node) {
        return OpenComputer.of(Hosts.loaded(level, address), node);
    }

    /** The computer that block entity is, or empty when it is no computer. */
    public static Optional<IComputer> of(@Nullable final BlockEntity block) {
        return OpenComputer.of(block);
    }

    /**
     * Whether {@code player} is at a screen of the computer at that address now: its desktop, its prompt or its
     * network terminal. This is what lets a player act on it, and what every message registered with
     * {@link ComputerMessages} is asked first.
     */
    public static boolean isAt(final ServerPlayer player, final IHostAddress address) {
        return ComputerAccess.<IHostAddress>machine(at -> at).admits(player, address);
    }
}
