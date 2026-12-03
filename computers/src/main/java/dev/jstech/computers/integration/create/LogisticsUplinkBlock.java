/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.mojang.serialization.MapCodec;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.BlockEntityTickers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * A Logistics Uplink (computers/docs/design/implementation.md, "Create"): its item face, where a Create Packager stands
 * as against a chest, faces the way it faces, any of six ways; its data port, where the network's cable meets it, is on
 * the face opposite.
 */
public final class LogisticsUplinkBlock extends DirectionalBlock implements EntityBlock, IFaceConnector {

    public static final MapCodec<LogisticsUplinkBlock> CODEC = simpleCodec(LogisticsUplinkBlock::new);
    /* Its back takes every era's cable of the access and the backbone lines, as a network member's port does. */
    private static final FacePorts PORTS = FacePorts.builder().port(FaceRule.BACK,
            DataLines.upTo(HardwareEra.SERIES.getLast(), DataLine.ACCESS, DataLine.BACKBONE)).build();

    public LogisticsUplinkBlock(final Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /* Its item face looks toward the block it was placed against, where the Packager stands. */
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    public FacePorts ports() {
        return PORTS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new LogisticsUplinkBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                          final BlockEntityType<T> type) {
        return level.isClientSide() ? null : BlockEntityTickers.create(type,
                IntegrationBlocks.LOGISTICS_UPLINK_BE.get(), LogisticsUplinkBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        return LogisticsUplinkMenu.open(level, pos, player, getName());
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
