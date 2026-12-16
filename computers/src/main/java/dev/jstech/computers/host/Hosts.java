/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.host;

import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.os.IOsHost;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Finds the computer an address names, the one place every payload, menu and record of the server goes through: a
 * block's in the level, a notebook's wherever its machine runs now.
 */
public final class Hosts {

    private Hosts() {
    }

    /**
     * The block entity of the computer at {@code address}, as seen from {@code level}: the block's there, or the
     * notebook's machine when it runs in that level; none when nothing answers to the address now.
     */
    public static @Nullable BlockEntity at(final Level level, final IHostAddress address) {
        return switch (address) {
            case IHostAddress.Block block -> level.getBlockEntity(block.pos());
            case IHostAddress.Notebook notebook -> NotebookMachines.find(level, notebook.id());
        };
    }

    /**
     * The same, without loading anything to answer: a block standing where nothing is loaded now answers as none, as
     * the notebook's machine that runs nowhere does.
     */
    public static @Nullable BlockEntity loaded(final Level level, final IHostAddress address) {
        return switch (address) {
            case IHostAddress.Block block -> level.isLoaded(block.pos()) ? level.getBlockEntity(block.pos()) : null;
            case IHostAddress.Notebook notebook -> NotebookMachines.find(level, notebook.id());
        };
    }

    /** The address a machine already in hand is named by in payloads: its own, or its block's for any other. */
    public static IHostAddress addressOf(final BlockEntity machine) {
        return machine instanceof IOsHost host ? host.hostAddress() : IHostAddress.of(machine.getBlockPos());
    }

    /**
     * The name a computer's screens are titled with: its block's, or its notebook's. A machine that answers to the
     * address no more is named by nothing.
     */
    public static Component nameOf(final Level level, final IHostAddress address) {
        final BlockEntity machine = at(level, address);
        return machine == null ? Component.empty() : machine.getBlockState().getBlock().getName();
    }

    /**
     * The address of the computer standing at {@code pos}, as its screens name it: a machine's own, which for a server
     * in a rack is its rack's; a block that is no machine is named by its place.
     */
    public static IHostAddress addressAt(final Level level, final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof IOsHost host ? host.hostAddress() : IHostAddress.of(pos);
    }
}
