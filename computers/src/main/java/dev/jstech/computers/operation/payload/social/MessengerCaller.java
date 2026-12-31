/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.os.IOsHost;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Who asks something of a Messenger Service, and from what: a computer in front of them, or a telephone in their hand.
 *
 * @param player   whoever asks
 * @param level    the world they are in
 * @param place    the service of the network that machine is on, or null while there is none
 * @param seat     the player at that machine
 * @param machine  what the others see the machine as
 * @param computer the computer, or null for a telephone
 * @param device   the telephone, or null for a computer
 * @param atServer whether the computer is the very server that runs the service
 */
public record MessengerCaller(ServerPlayer player, ServerLevel level, @Nullable MessengerPlace place,
                              MessengerSessions.Seat seat, String machine, @Nullable IOsHost computer,
                              @Nullable UUID device, boolean atServer) {

    /** The player's own name, by which an account with no password is known to be theirs. */
    String name() {
        return player.getGameProfile().getName();
    }

    /** What a machine remembers an account for: itself and the player before it, nobody else who sits down there. */
    String memory() {
        return memory(seat.machine(), name());
    }

    /** The same of any machine and any player, by name. */
    public static String memory(final String machine, final String player) {
        return machine + "/" + player;
    }
}
