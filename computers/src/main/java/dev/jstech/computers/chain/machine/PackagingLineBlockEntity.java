/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Packaging Line at work (computers/docs/design/survival.md): a wafer's machine that tests the dies it packages
 * and sorts them, each grade into an output of its own, the plain chips into the first and then classes A to F
 * (ChipClasses).
 */
public final class PackagingLineBlockEntity extends WaferMachineBlockEntity {

    public PackagingLineBlockEntity(final ChainMachine machine, final BlockPos pos, final BlockState state) {
        super(machine, pos, state);
    }

    @Override
    protected boolean sortsOutputs() {
        return true;
    }
}
