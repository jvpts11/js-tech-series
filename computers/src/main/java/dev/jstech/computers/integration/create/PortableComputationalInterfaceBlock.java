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
import dev.jstech.core.connect.Connection;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.BlockEntityTickers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A Portable Computational Interface (computers/docs/design/implementation.md, "Create"): Create's Portable Storage
 * Interface for J's Computers' cables. Its face docks with another's face to face, one on a contraption, a train or a
 * ship and one standing still, or both standing; its back takes any of J's Computers' cables, data of every line and
 * the peripheral cable. Docked, the cable at the back of one is carried to the cable at the back of the other when
 * both are of the same kind: data federates the two networks, a peripheral cable reaches across as a long cable. It
 * faces the way its face looks, any of six ways, and has no screen.
 */
public final class PortableComputationalInterfaceBlock extends DirectionalBlock implements EntityBlock,
        IFaceConnector {

    public static final MapCodec<PortableComputationalInterfaceBlock> CODEC =
            simpleCodec(PortableComputationalInterfaceBlock::new);
    /* Its back takes every era's cable of each data line, and the peripheral cable of every era. */
    private static final FacePorts PORTS = FacePorts.builder().port(FaceRule.BACK, takes()).build();

    public PortableComputationalInterfaceBlock(final Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /* Its face looks away from the player, to the block it was placed against, as a Portable Storage Interface's. */
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    public FacePorts ports() {
        return PORTS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new PortableComputationalInterfaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                          final BlockEntityType<T> type) {
        return level.isClientSide() ? BlockEntityTickers.create(type, IntegrationBlocks.PCI_BE.get(),
                PortableComputationalInterfaceBlockEntity::clientTick)
                : BlockEntityTickers.create(type, IntegrationBlocks.PCI_BE.get(),
                PortableComputationalInterfaceBlockEntity::serverTick);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    private static Connection[] takes() {
        final List<Connection> lines = new ArrayList<>(List.of(DataLines.upTo(HardwareEra.SERIES.getLast(),
                DataLine.ACCESS, DataLine.BACKBONE, DataLine.LONG_DISTANCE, DataLine.HPC)));
        lines.add(PeripheralLine.of(HardwareEra.SERIES.getLast()));
        return lines.toArray(Connection[]::new);
    }
}
