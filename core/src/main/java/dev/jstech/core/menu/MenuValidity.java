/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.menu;

import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.multipart.IFacePart;
import dev.jstech.core.multipart.ISpaceHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/**
 * While a menu stays open. A menu opened on a block stays open while that very block entity stands there and the
 * player can reach it, which holds for every variant of the block (every era of a machine) that makes the same
 * block entity, so no menu can close the moment it opens because it was checked against one variant only.
 */
public final class MenuValidity {

    /** How far past the player's reach a menu stays open, as the game's own containers allow. */
    private static final double REACH_MARGIN = 4.0;

    private MenuValidity() {
    }

    /**
     * Valid while a block of {@code kind} (a class or an interface every variant of it shares) stands at {@code pos}
     * and the player can reach it, for a menu opened on a block with nothing of its own behind it.
     */
    public static Predicate<Player> block(final Level level, final BlockPos pos, final Class<?> kind) {
        return player -> player.level() == level && kind.isInstance(level.getBlockState(pos).getBlock())
                && player.canInteractWithBlock(pos, REACH_MARGIN);
    }

    /**
     * Valid while the player stands within {@code blocks} of the centre of {@code pos} in the same level, for a menu
     * that reaches further than the hand does, such as one shown on a monitor read from across a room. A block aboard
     * a moving structure is measured from where the structure has it in the world now.
     */
    public static Predicate<Player> near(final Level level, final BlockPos pos, final double blocks) {
        final Vec3 centre = Vec3.atCenterOf(pos);
        return player -> player.level() == level
                && player.distanceToSqr(MovingStructures.inWorld(level, centre)) <= blocks * blocks;
    }

    /**
     * Valid while {@code part} is still mounted on {@code face} of the block space at {@code pos}, a cable or a space
     * of parts alone, and the player can reach it, for a menu opened on a part: a part taken off, or swapped, under an
     * open menu closes it.
     */
    public static Predicate<Player> part(final Level level, final BlockPos pos, final Direction face,
                                         final IFacePart part) {
        return player -> player.level() == level && level.getBlockEntity(pos) instanceof ISpaceHolder holder
                && holder.parts().get(face) == part && player.canInteractWithBlock(pos, REACH_MARGIN);
    }

    /** Valid while {@code blockEntity} still stands where it was and the player can reach it. */
    public static Predicate<Player> blockEntity(final BlockEntity blockEntity) {
        return player -> {
            final Level level = blockEntity.getLevel();
            final BlockPos pos = blockEntity.getBlockPos();
            return level != null && !blockEntity.isRemoved() && level.getBlockEntity(pos) == blockEntity
                    && player.canInteractWithBlock(pos, REACH_MARGIN);
        };
    }
}
