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
 * A Rotational Scanner as Create sees it: a kinetic block in its network by the shaft leaving the face it faces, as a
 * gauge of Create's is, asking nothing of it, its peripheral port on the face opposite. Loaded only with Create.
 */
final class KineticRotationalScannerBlock extends DirectionalKineticBlock
        implements IBE<KineticRotationalScannerBlockEntity>, IFaceConnector {

    KineticRotationalScannerBlock(final Properties properties) {
        super(properties);
    }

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

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    public FacePorts ports() {
        return PeripheralSockets.back();
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        return RotationalScannerMenu.open(level, pos, player, getName());
    }

    @Override
    public void onRemove(final BlockState state, final Level level, final BlockPos pos, final BlockState newState,
                         final boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos)
                instanceof KineticRotationalScannerBlockEntity scanner) {
            scanner.fields().broken(level, pos);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public Class<KineticRotationalScannerBlockEntity> getBlockEntityClass() {
        return KineticRotationalScannerBlockEntity.class;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntityType<? extends KineticRotationalScannerBlockEntity> getBlockEntityType() {
        return (BlockEntityType<? extends KineticRotationalScannerBlockEntity>)
                (BlockEntityType<?>) IntegrationBlocks.ROTATIONAL_SCANNER_BE.get();
    }
}
