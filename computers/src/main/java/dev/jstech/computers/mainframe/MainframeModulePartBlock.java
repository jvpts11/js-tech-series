/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import com.mojang.serialization.MapCodec;
import dev.jstech.core.bigblock.AbstractBigBlock;
import dev.jstech.core.content.IStandingParts;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

/**
 * One of the three blocks of a Mainframe module round its origin, every module's alike. Used, it is the module used at
 * this block; broken, the whole module goes with it; the middle mouse button picks the module off it.
 */
public class MainframeModulePartBlock extends HorizontalDirectionalBlock implements EntityBlock, IStandingParts {

    public static final MapCodec<MainframeModulePartBlock> CODEC = simpleCodec(MainframeModulePartBlock::new);

    public MainframeModulePartBlock(final Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** The origin of the module the part at {@code pos} belongs to, or null when it has lost it. */
    @Nullable
    public static BlockPos origin(final LevelReader level, final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MainframeModulePartBlockEntity part ? part.originPos() : null;
    }

    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state,
                                        final Player player) {
        // The whole module goes with any of its blocks, so a player's break here is a break of the module.
        if (level instanceof ServerLevel serverLevel && origin(level, pos) instanceof BlockPos origin
                && level.getBlockState(origin).getBlock() instanceof AbstractBigBlock big) {
            big.brokenBy(serverLevel, origin, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public ItemStack getCloneItemStack(final BlockState state, final HitResult target, final LevelReader level,
                                       final BlockPos pos, final Player player) {
        final BlockPos origin = origin(level, pos);
        if (origin != null && level.getBlockState(origin).getBlock() instanceof MainframeModuleBlock module) {
            return new ItemStack(module);
        }
        return super.getCloneItemStack(state, target, level, pos, player);
    }

    /*
     * The sticks in an I/O Module's ports and its drives' open trays stand out of its upper front block, which its
     * front is counted from, looked at and clicked as its own; so do the bays of a module of parts, out or in.
     */
    @Override
    public List<AABB> standingParts(final BlockState state, final BlockGetter level, final BlockPos pos) {
        final PartsModuleBlockEntity parts = PartsModuleBlockEntity.frontAt(level, pos);
        if (parts != null) {
            return parts.standingBoxes(pos);
        }
        final IoModuleBlockEntity module = IoModuleBlockEntity.frontAt(level, pos);
        return module == null ? List.of() : module.standingBoxes();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new MainframeModulePartBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<MainframeModulePartBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack held, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        final BlockPos origin = origin(level, pos);
        if (origin != null && level.getBlockState(origin).getBlock() instanceof MainframeModuleBlock module) {
            return module.used(held, level, origin, pos, player, hand, hit);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos, final BlockState newState,
                            final boolean movedByPiston) {
        final BlockPos origin = origin(level, pos);
        // Lifted whole, as a moving structure takes its blocks, the module is moved, not broken.
        if (!state.is(newState.getBlock()) && !movedByPiston && level instanceof ServerLevel serverLevel
                && origin != null && level.getBlockState(origin).getBlock() instanceof AbstractBigBlock big) {
            big.dissolve(serverLevel, origin, state.getValue(FACING));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
