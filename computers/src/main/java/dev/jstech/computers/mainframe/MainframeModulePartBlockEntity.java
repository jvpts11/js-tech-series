/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.MainframeModules;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A part of a Mainframe module, a big block, which knows its origin.
 */
public class MainframeModulePartBlockEntity extends BigBlockPartBlockEntity {

    public MainframeModulePartBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.PART_BE.get(), pos, state);
    }
}
