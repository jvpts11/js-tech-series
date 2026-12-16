/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** Makes a program's window each time it is opened. */
@FunctionalInterface
public interface IDesktopProgramFactory {

    /**
     * The program, for one window on a computer that is a block.
     *
     * @param host    the computer the desktop belongs to
     * @param monitor the monitor the desktop is shown on
     * @param desktop the id of the desktop the machine runs, which names its system
     */
    DesktopProgram create(BlockPos host, BlockPos monitor, ResourceLocation desktop);

    /**
     * The program, for one window on any computer: a block's, or a notebook's, which is found by its identity rather
     * than by a place. The desktop always asks this one; by default it hands a block's computer to the form above and
     * opens no window on a notebook, so a program that also runs on notebooks overrides it.
     *
     * @param host    the computer the desktop belongs to
     * @param screen  the screen the desktop is shown on: a monitor, or the notebook's own glass
     * @param desktop the id of the desktop the machine runs, which names its system
     */
    @ApiStatus.Experimental
    @Nullable
    default DesktopProgram create(final IHostAddress host, final IHostAddress screen, final ResourceLocation desktop) {
        final BlockPos machine = host.blockPos();
        final BlockPos glass = screen.blockPos();
        return machine == null || glass == null ? null : create(machine, glass, desktop);
    }
}
