/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.Notebooks;
import dev.jstech.computers.block.NotebookDock;
import dev.jstech.computers.block.NotebookDockBlock;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A notebook dock standing empty: it keeps nothing and does nothing until a notebook stands on it; it is there to be
 * drawn as its own model.
 */
public class NotebookDockBlockEntity extends SyncedBlockEntity {

    public NotebookDockBlockEntity(final BlockPos pos, final BlockState state) {
        super(Notebooks.DOCK_BE.get(), pos, state);
    }

    /** Which dock it is. */
    public NotebookDock dock() {
        return getBlockState().getBlock() instanceof NotebookDockBlock block ? block.dock() : NotebookDock.NONE;
    }
}
