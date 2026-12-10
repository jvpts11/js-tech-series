/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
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

/**
 * A network bridge (computers/docs/AE2_AND_REFINED_STORAGE.md): the ME Computational Interface
 * or the Refined Computational Interface. Its face, where the other mod's cable meets it, faces the way it faces, any
 * of six ways; its data port, where our network's cable meets it, is on the face opposite. It has no screen.
 */
public final class NetworkBridgeBlock extends DirectionalBlock implements EntityBlock, IFaceConnector {

    public static final MapCodec<NetworkBridgeBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            NetworkBridgeBlockEntity.Kind.CODEC.fieldOf("kind").forGetter(NetworkBridgeBlock::kind)
    ).apply(i, NetworkBridgeBlock::new));
    /* Its back takes every era's cable of the access and the backbone lines, as a network member's port does. */
    private static final FacePorts PORTS = FacePorts.builder().port(FaceRule.BACK,
            DataLines.upTo(HardwareEra.SERIES.getLast(), DataLine.ACCESS, DataLine.BACKBONE)).build();

    private final NetworkBridgeBlockEntity.Kind kind;

    public NetworkBridgeBlock(final Properties properties, final NetworkBridgeBlockEntity.Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** Whose network its face joins. */
    public NetworkBridgeBlockEntity.Kind kind() {
        return kind;
    }

    /*
     * Its face looks toward the block it was placed against, where the other mod's cable is. Placed against our own
     * cable it is the data port that belongs there, so the face looks the other way, out to the other mod.
     */
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction toward = context.getClickedFace().getOpposite();
        final BlockPos against = context.getClickedPos().relative(toward);
        final boolean ourCable = context.getLevel().getBlockEntity(against) instanceof CableBlockEntity;
        return defaultBlockState().setValue(FACING, ourCable ? toward.getOpposite() : toward);
    }

    @Override
    public FacePorts ports() {
        return PORTS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new NetworkBridgeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                          final BlockEntityType<T> type) {
        return level.isClientSide() ? null : BlockEntityTickers.create(type, IntegrationBlocks.BRIDGE_BE.get(),
                NetworkBridgeBlockEntity::serverTick);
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
