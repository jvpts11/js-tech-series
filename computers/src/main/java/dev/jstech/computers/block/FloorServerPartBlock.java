/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import dev.jstech.computers.blockentity.FloorServerPartBlockEntity;
import dev.jstech.core.bigblock.AbstractBigBlock;
import dev.jstech.core.connect.Connection;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

/**
 * One of the three blocks of a Floor Server besides its origin: collision and a link back to the origin, which draws
 * the whole of it. Every Floor Server's parts are this one block; the origin stamps its era on each, which sets the
 * cables it takes ({@link PartEras}).
 */
public class FloorServerPartBlock extends HorizontalDirectionalBlock implements EntityBlock, IFaceConnector {

    public static final MapCodec<FloorServerPartBlock> CODEC = simpleCodec(FloorServerPartBlock::new);
    /** The era of the Floor Server the part belongs to. */
    public static final IntegerProperty ERA = PartEras.property();
    /* What any part may take, every era's, which accepts() narrows to its own Floor Server's era. */
    private static final FacePorts PORTS = FloorServerBlock.portsOf(HardwareEra.ADVANCED);
    private static final List<FacePorts> BY_ERA = byEra();

    public FloorServerPartBlock(final Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(ERA, PartEras.valueFor(HardwareEra.STANDARD)));
    }

    @Override
    public FacePorts ports() {
        return PORTS;
    }

    @Override
    public boolean accepts(final BlockState state, final Direction face, final Connection offered) {
        return BY_ERA.get(state.getValue(ERA)).accepts(state, face, offered);
    }

    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state,
                                        final Player player) {
        // The whole Floor Server goes with any of its blocks, so a player's break here is a break of all of it.
        if (level instanceof ServerLevel serverLevel && origin(level, pos) instanceof BlockPos origin
                && level.getBlockState(origin).getBlock() instanceof AbstractBigBlock big) {
            big.brokenBy(serverLevel, origin, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** What the middle mouse button picks off a part: the Floor Server itself. */
    @Override
    public ItemStack getCloneItemStack(final BlockState state, final HitResult target, final LevelReader level,
                                       final BlockPos pos, final Player player) {
        final BlockPos origin = origin(level, pos);
        if (origin != null && level.getBlockState(origin).getBlock() instanceof FloorServerBlock floor) {
            return new ItemStack(floor);
        }
        return super.getCloneItemStack(state, target, level, pos, player);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new FloorServerPartBlockEntity(pos, state);
    }

    /** The origin of the Floor Server the part at {@code pos} belongs to, or null when it has lost it. */
    @Nullable
    public static BlockPos origin(final LevelReader level, final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FloorServerPartBlockEntity part ? part.originPos() : null;
    }

    @Override
    protected MapCodec<FloorServerPartBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ERA);
    }

    /* A part is collision and a link back to the origin; the Floor Server is drawn from there. */
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        final BlockPos origin = origin(level, pos);
        return origin == null ? InteractionResult.PASS : FloorServerBlock.openAt(level, origin, player);
    }

    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos, final BlockState newState,
                            final boolean movedByPiston) {
        final BlockPos origin = origin(level, pos);
        /* Lifted whole, as a moving structure or a contraption takes its blocks, it is moved, not broken. */
        if (!state.is(newState.getBlock()) && !movedByPiston && level instanceof ServerLevel serverLevel
                && origin != null && level.getBlockState(origin).getBlock() instanceof AbstractBigBlock big) {
            big.dissolve(serverLevel, origin, state.getValue(FACING));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private static List<FacePorts> byEra() {
        final List<FacePorts> ports = new ArrayList<>();
        for (int value = 0; value <= PartEras.LAST; value++) {
            ports.add(FloorServerBlock.portsOf(PartEras.eraOf(value)));
        }
        return List.copyOf(ports);
    }
}
