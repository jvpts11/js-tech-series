/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy;

import com.mojang.serialization.MapCodec;
import dev.jstech.core.text.GameText;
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
 * A portable energy interface's block, of J's Energy or of FE, a sister of J's Computers' for its cables: its face
 * docks with another's face to face, and its back takes the line. It faces any of six ways, away from whoever places
 * it, and has no screen: an empty hand turns it to give, to take, or to see to it by itself.
 */
public final class PortableEnergyInterfaceBlock extends DirectionalBlock implements EntityBlock {

    private final boolean fe;
    private final MapCodec<PortableEnergyInterfaceBlock> codec;

    /** The one for FE, or the one for J's Energy. */
    public PortableEnergyInterfaceBlock(final Properties properties, final boolean fe) {
        super(properties);
        this.fe = fe;
        this.codec = simpleCodec(made -> new PortableEnergyInterfaceBlock(made, fe));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(EnergyConverterBlock.VOLTAGE, VoltageClass.LOW.rank()));
    }

    /** Whether it is the one for FE. */
    public boolean fe() {
        return this.fe;
    }

    /* Its face looks away from the player, to the block it was placed against, as a Portable Storage Interface's. */
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return this.fe ? new PortableFeInterfaceBlockEntity(pos, state) : new PortableJeInterfaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                          final BlockEntityType<T> type) {
        final BlockEntityTicker<AbstractPortableEnergyInterfaceBlockEntity> ticker = level.isClientSide()
                ? AbstractPortableEnergyInterfaceBlockEntity::clientTick
                : AbstractPortableEnergyInterfaceBlockEntity::serverTick;
        return this.fe ? BlockEntityTickers.create(type, PortableEnergyInterfaces.feEntity(), ticker::tick)
                : BlockEntityTickers.create(type, PortableEnergyInterfaces.jeEntity(), ticker::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (!level.isClientSide()
                && level.getBlockEntity(pos) instanceof AbstractPortableEnergyInterfaceBlockEntity face) {
            player.displayClientMessage(GameText.component(PortableEnergyInterfaces.said(face.turn())), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EnergyConverterBlock.VOLTAGE);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return this.codec;
    }
}
