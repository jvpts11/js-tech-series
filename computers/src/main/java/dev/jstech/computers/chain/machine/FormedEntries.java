/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import com.mojang.serialization.Codec;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.multiblock.ShapeMatch;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The terminal and the entries a structure's terminal told to draw nothing while it stands formed, its model drawing
 * them, by position. They are kept with the terminal, so a structure that came apart while it was away still lets them
 * draw themselves again.
 */
public final class FormedEntries {

    private final ValueField<List<Long>> flagged;

    /** Keeps them for {@code terminal}, from its constructor; broken, it lets them draw again. */
    public FormedEntries(final SyncedBlockEntity terminal) {
        this.flagged = terminal.fields().value("Flagged", Codec.LONG.listOf(), List.<Long>of()).save();
        terminal.fields().whenBroken((level, at) -> letGo(level));
    }

    /** Has every entry of {@code formed}, and its terminal, draw nothing. */
    public void hide(final Level level, final ShapeMatch.Formed formed) {
        final List<Long> told = new ArrayList<>();
        for (final long at : formed.parts()) {
            final BlockPos pos = BlockPos.of(at);
            final BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ChainFormedBlock) {
                told.add(at);
                if (!state.getValue(ChainFormedBlock.FORMED)) {
                    level.setBlock(pos, state.setValue(ChainFormedBlock.FORMED, true), Block.UPDATE_ALL);
                }
            }
        }
        flagged.set(List.copyOf(told));
    }

    /** Lets them draw themselves again: the structure came apart. */
    public void letGo(final Level level) {
        for (final long at : flagged.get()) {
            final BlockPos pos = BlockPos.of(at);
            final BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ChainFormedBlock && state.getValue(ChainFormedBlock.FORMED)) {
                level.setBlock(pos, state.setValue(ChainFormedBlock.FORMED, false), Block.UPDATE_ALL);
            }
        }
        flagged.set(List.of());
    }
}
