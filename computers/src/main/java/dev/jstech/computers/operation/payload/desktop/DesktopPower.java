/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.os.IOsHost;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Taking a machine down from inside its system, in front of whoever has its desktop open.
 *
 * <p>A machine shows its goodbye to the monitors watching it. A player at its desktop is at the desktop rather than at
 * such a monitor, so each of them is taken to that goodbye here, as the Start menu's own Shut Down takes the player
 * who pressed it.
 */
public final class DesktopPower {

    private DesktopPower() {
    }

    /** Shuts {@code machine} down, or starts it again when {@code restarts}. */
    public static void down(final IOsHost machine, final boolean restarts) {
        if (!machine.isRunning()) {
            return;
        }
        if (restarts) {
            machine.restart();
        } else {
            machine.shutDown();
        }
        if (!(machine instanceof BlockEntity block) || !(block.getLevel() instanceof ServerLevel level)) {
            return;
        }
        final IHostAddress address = machine.hostAddress();
        for (final ServerPlayer player : List.copyOf(level.players())) {
            if (player.containerMenu instanceof DesktopMenu desktop && address.equals(desktop.hostAddress())) {
                final IHostAddress screen = desktop.screenAddress();
                player.closeContainer();
                if (machine.goingDown()) {
                    MonitorBlock.openSystemDown(player, level, screen, address, machine);
                } else if (restarts) {
                    // A system with nothing to show on its way down starts over at once.
                    MonitorBlock.openPost(player, level, screen, address);
                }
            }
        }
    }
}
