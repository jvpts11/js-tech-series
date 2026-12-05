/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * What a block of J's Computers that has to be another mod's own kind (a kinetic block of Create's) is while that mod
 * is not installed: a block facing as the real one does, doing nothing, so the game's registries are the same with the
 * mod or without it and a world that held one keeps it. It is never shown or made without the mod.
 */
public final class IntegrationPlaceholderBlock extends DirectionalBlock {

    public static final MapCodec<IntegrationPlaceholderBlock> CODEC = simpleCodec(IntegrationPlaceholderBlock::new);

    public IntegrationPlaceholderBlock(final Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }
}
