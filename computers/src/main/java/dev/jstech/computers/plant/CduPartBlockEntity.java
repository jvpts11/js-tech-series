/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.look.IDescribed;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A part of the CDU, a big block, which knows its origin. Looked at, it says which of the CDU's water ports it is, when
 * it is one, and what the CDU says of itself.
 */
public class CduPartBlockEntity extends BigBlockPartBlockEntity implements IDescribed {

    public CduPartBlockEntity(final BlockPos pos, final BlockState state) {
        super(CoolingPlant.CDU_PART_BE.get(), pos, state);
    }

    @Override
    public void describe(final List<Text> lines, final boolean details) {
        final CduBlockEntity cdu = CduBlockEntity.of(this);
        if (cdu == null) {
            return;
        }
        final TextKey port = cdu.portName(getBlockPos());
        if (port != null) {
            lines.add(port.text());
        }
        cdu.describe(lines, details);
    }
}
