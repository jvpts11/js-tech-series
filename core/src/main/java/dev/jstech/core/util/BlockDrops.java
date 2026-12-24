/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.ApiStatus;

/**
 * Spills a block entity's stored items into the world when its block is removed, so a machine's input and output, a
 * computer's installed hardware or a rack's servers are never destroyed with it. A spilled slot is emptied, so a block
 * that spills on a player's break in {@code playerWillDestroy} can spill again in {@code onRemove}, for any other
 * removal, without giving anything twice.
 */
public final class BlockDrops {

    /** How far from the block's middle what falls may lie, as the game lets a block's own drop fall. */
    private static final double SPREAD = 0.25;

    private BlockDrops() {
    }

    public static void spill(final Level level, final BlockPos pos, final ItemStackHandler handler) {
        if (level.isClientSide()) {
            return;
        }
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            final ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                drop(level, pos, stack);
                handler.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    /**
     * Lets {@code stack}, something the block at {@code pos} held, fall as that block goes, on the server. It falls
     * whatever the game rule on blocks' own drops says, as what a chest held does: the rule withholds the block, never
     * what a player kept in it. A stack grown past what the item stacks to, as a machine with bigger buffers holds
     * one, falls in stacks the world can save. Nothing falls while the game takes back a block a mod refused, since
     * the player still has the item it came from.
     */
    @ApiStatus.Experimental
    public static void drop(final Level level, final BlockPos pos, final ItemStack stack) {
        if (level.isClientSide() || level.restoringBlockSnapshots) {
            return;
        }
        final double low = EntityType.ITEM.getHeight() / 2.0;
        final ItemStack left = stack.copy();
        while (!left.isEmpty()) {
            final ItemEntity fallen = new ItemEntity(level,
                    pos.getX() + 0.5 + Mth.nextDouble(level.random, -SPREAD, SPREAD),
                    pos.getY() + 0.5 + Mth.nextDouble(level.random, -SPREAD, SPREAD) - low,
                    pos.getZ() + 0.5 + Mth.nextDouble(level.random, -SPREAD, SPREAD),
                    left.split(left.getMaxStackSize()));
            fallen.setDefaultPickUpDelay();
            level.addFreshEntity(fallen);
        }
    }
}
