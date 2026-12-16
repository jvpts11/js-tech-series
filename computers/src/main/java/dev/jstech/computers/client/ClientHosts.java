/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.notebook.NotebookMachines;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The computer an address names, as this game has it: what the screens read the machine's state from, its network and
 * its power among them, the client's half of {@code Hosts}.
 */
public final class ClientHosts {

    private ClientHosts() {
    }

    /** The machine at {@code address} in the level this game shows, or null when it has none loaded. */
    @Nullable
    public static BlockEntity at(final IHostAddress address) {
        final Level level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        final BlockPos pos = address.blockPos();
        if (pos != null) {
            return level.getBlockEntity(pos);
        }
        return address instanceof IHostAddress.Notebook notebook ? NotebookMachines.find(level, notebook.id()) : null;
    }
}
