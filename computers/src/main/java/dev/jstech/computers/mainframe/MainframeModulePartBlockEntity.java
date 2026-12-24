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
import dev.jstech.core.look.IDescribed;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A part of a Mainframe module, a big block, which knows its origin. Looked at, it says which of the module's ports it
 * is, when it is one, and what the module says of itself.
 */
public class MainframeModulePartBlockEntity extends BigBlockPartBlockEntity implements IDescribed {

    public MainframeModulePartBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.PART_BE.get(), pos, state);
    }

    @Override
    public void describe(final List<Text> lines, final boolean details) {
        final BlockPos origin = originPos();
        final BlockEntity module = origin == null || getLevel() == null ? null
                : Loaded.blockEntity(getLevel(), origin);
        if (module instanceof IMainframeModule ported) {
            final TextKey port = ported.portName(getBlockPos());
            if (port != null) {
                lines.add(port.text());
            }
        }
        if (module instanceof IDescribed described) {
            described.describe(lines, details);
        }
    }
}
