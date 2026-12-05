/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import dev.jstech.computers.block.PeripheralSockets;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.IFaceConnector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A Rotational Interface as Create sees it: a kinetic block whose shaft leaves by the face it faces, as a Creative
 * Motor's does, its peripheral port on the face opposite. Loaded only with Create; without it the same block stands as
 * an inert one, so a world keeps it.
 */
final class KineticRotationalInterfaceBlock extends DirectionalKineticBlock
        implements IBE<KineticRotationalInterfaceBlockEntity>, IFaceConnector {

    KineticRotationalInterfaceBlock(final Properties properties) {
        super(properties);
    }

    /* Its shaft meets a shaft already there, as a motor's does; otherwise it faces away from the player. */
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction preferred = getPreferredFacing(context);
        if (preferred == null || context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            return super.getStateForPlacement(context);
        }
        return defaultBlockState().setValue(FACING, preferred);
    }

    @Override
    public boolean hasShaftTowards(final LevelReader world, final BlockPos pos, final BlockState state,
                                   final Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public Direction.Axis getRotationAxis(final BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    /* It asks nothing of its network; what it gives it says on its own screen. */
    @Override
    public boolean hideStressImpact() {
        return true;
    }

    /** The peripheral port on its back, opposite its shaft. */
    @Override
    public FacePorts ports() {
        return PeripheralSockets.back();
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        return RotationalInterfaceMenu.open(level, pos, player, getName());
    }

    @Override
    public void onRemove(final BlockState state, final Level level, final BlockPos pos, final BlockState newState,
                         final boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos)
                instanceof KineticRotationalInterfaceBlockEntity rotational) {
            rotational.fields().broken(level, pos);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public Class<KineticRotationalInterfaceBlockEntity> getBlockEntityClass() {
        return KineticRotationalInterfaceBlockEntity.class;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntityType<? extends KineticRotationalInterfaceBlockEntity> getBlockEntityType() {
        return (BlockEntityType<? extends KineticRotationalInterfaceBlockEntity>)
                (BlockEntityType<?>) IntegrationBlocks.ROTATIONAL_INTERFACE_BE.get();
    }
}
