/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The blanking covers over the module ports on the two sides of a Mainframe or of a module. A side with a neighbour
 * docked has none; on a side with nothing beside it a hand takes the cover off, and puts it back
 * (computers/docs/design/computers.md).
 */
public final class SideCovers {

    private final IntField off;

    private static final String KEY = "CoversOff";
    private static final double MIDDLE = 0.5;
    /* Where a cover lies on its side, in blocks: up from the floor, and back from the first block's middle. */
    private static final double FOOT = 7.0 / 16.0;
    private static final double HEAD = 25.0 / 16.0;
    private static final double NEAR = 3.0 / 16.0;
    private static final double FAR = 13.0 / 16.0;

    /** The covers of {@code machine}, from its constructor: both on. */
    public SideCovers(final SyncedBlockEntity machine) {
        this.off = machine.fields().integer(KEY, 0).save().toClient();
    }

    /** Whether the cover of {@code side} is seen, {@code docked} the sides with a neighbour. */
    public boolean on(final MainframeSide side, final int docked) {
        return !side.in(docked) && !side.in(this.off.get());
    }

    /**
     * What a click at {@code hit} on a machine whose first block stands at {@code origin}, facing {@code facing}, does
     * to its covers: the one it lands on comes off, or goes back on. False when it lands on none.
     */
    public boolean click(final BlockPos origin, final Direction facing, final int docked, final BlockHitResult hit) {
        final MainframeSide side = at(origin, facing, hit);
        if (side == null || side.in(docked)) {
            return false;
        }
        this.off.set(this.off.get() ^ side.bit());
        return true;
    }

    /** The side whose cover's place {@code hit} lands on, whether the cover is on it or off; null for none. */
    public static @Nullable MainframeSide at(final BlockPos origin, final Direction facing, final BlockHitResult hit) {
        for (final MainframeSide side : MainframeSide.values()) {
            if (side.toward(facing) != hit.getDirection()) {
                continue;
            }
            final Vec3 at = hit.getLocation();
            final Direction back = facing.getOpposite();
            final double up = at.y - origin.getY();
            final double deep = (at.x - origin.getX() - MIDDLE) * back.getStepX()
                    + (at.z - origin.getZ() - MIDDLE) * back.getStepZ();
            return up >= FOOT && up <= HEAD && deep >= NEAR && deep <= FAR ? side : null;
        }
        return null;
    }
}
