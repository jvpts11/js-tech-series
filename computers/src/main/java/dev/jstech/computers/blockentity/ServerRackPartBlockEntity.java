/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.look.IDescribed;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A part of the Server Rack, a big block, and of every cabinet of its family. Looked at, one with a water port says
 * which it is.
 */
public class ServerRackPartBlockEntity extends BigBlockPartBlockEntity implements IDescribed {

    public ServerRackPartBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.SERVER_RACK_PART_BE.get(), pos, state);
    }

    @Override
    public void describe(final List<Text> lines, final boolean details) {
        final BlockPos origin = originPos();
        if (origin != null && getLevel() != null
                && Loaded.blockEntity(getLevel(), origin) instanceof AbstractServerHostBlockEntity rack) {
            final TextKey port = rack.waterPortName(getBlockPos());
            if (port != null) {
                lines.add(port.text());
            }
        }
    }
}
