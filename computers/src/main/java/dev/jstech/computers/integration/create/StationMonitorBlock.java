/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.mojang.serialization.MapCodec;
import dev.jstech.computers.block.PeripheralSockets;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.util.BlockEntityTickers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A Station Monitor (computers/docs/design/implementation.md, "Create"): a peripheral of a computer standing against
 * one of Create's Train Stations, shaped as the station is, a planked base under a narrower body. It faces the way its
 * lens looks, toward the station; its peripheral port is on the face opposite, and its flap display on the face
 * clockwise of the lens.
 */
public final class StationMonitorBlock extends HorizontalDirectionalBlock implements EntityBlock, IFaceConnector {

    public static final MapCodec<StationMonitorBlock> CODEC = simpleCodec(StationMonitorBlock::new);
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 2, 16), Block.box(1, 2, 1, 15, 14, 15));

    public StationMonitorBlock(final Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /* Placed against a station, its lens looks at it; otherwise it looks the way the player does. */
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction against = context.getClickedFace().getOpposite();
        return defaultBlockState().setValue(FACING, against.getAxis().isHorizontal() ? against
                : context.getHorizontalDirection());
    }

    @Override
    public FacePorts ports() {
        return PeripheralSockets.back();
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new StationMonitorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                          final BlockEntityType<T> type) {
        return level.isClientSide() ? null : BlockEntityTickers.create(type,
                IntegrationBlocks.STATION_MONITOR_BE.get(), StationMonitorBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        return StationMonitorMenu.open(level, pos, player, getName());
    }

    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos, final BlockState newState,
                            final boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof StationMonitorBlockEntity monitor) {
            monitor.fields().broken(level, pos);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
