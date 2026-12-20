/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import dev.jstech.computers.SeismicDevices;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.menu.SeismicStationMenu;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.content.Device;
import dev.jstech.core.content.DeviceBlock;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * The Seismic Survey Station (computers/docs/design/servers-and-racks.md): a vibroseis rig two blocks long on its skid.
 * Its rear block is the station: it records, draws the whole rig and carries the series' data port on its back, where
 * the network's cable joins it as it joins any machine; the front block stands under the rig's front (its recorder),
 * opens the same window, and goes with the rear when either is broken.
 */
public class SeismicStationBlock extends DeviceBlock {

    /** Which of its two blocks this is: the rear, the station itself, or the front under its recorder. */
    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    /** The rear block. */
    public static final BedPart REAR = BedPart.FOOT;
    /** The front block. */
    public static final BedPart FRONT = BedPart.HEAD;
    public static final MapCodec<SeismicStationBlock> CODEC = simpleCodec(SeismicStationBlock::new);

    private static final Device<SeismicStationBlockEntity> DEVICE =
            Device.of(() -> SeismicDevices.SEISMIC_STATION_BE.get())
                    .ticks(SeismicStationBlockEntity::serverTick)
                    .opensMenu(SeismicStationMenu::new)
                    .ports(FacePorts.builder().port(FaceRule.BACK,
                            DataLines.upTo(HardwareEra.STANDARD, DataLine.ACCESS, DataLine.BACKBONE)).build());

    public SeismicStationBlock(final Properties properties) {
        super(properties, DEVICE);
        registerDefaultState(defaultBlockState().setValue(PART, REAR));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART);
    }

    /* The rig needs the block in front of it free: the station faces the player, its recorder toward them. */
    @Override
    @Nullable
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState placed = super.getStateForPlacement(context);
        final BlockPos front = context.getClickedPos().relative(placed.getValue(FACING));
        if (!context.getLevel().getBlockState(front).canBeReplaced(context)) {
            return null;
        }
        return placed.setValue(PART, REAR);
    }

    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state,
                            @Nullable final LivingEntity placer, final ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        level.setBlock(pos.relative(state.getValue(FACING)), state.setValue(PART, FRONT), Block.UPDATE_ALL);
    }

    /* Each block goes when the other does, so a broken rig drops once. */
    @Override
    protected BlockState updateShape(final BlockState state, final Direction direction, final BlockState neighbour,
                                     final LevelAccessor level, final BlockPos pos, final BlockPos neighbourPos) {
        final Direction toOther = state.getValue(PART) == REAR ? state.getValue(FACING)
                : state.getValue(FACING).getOpposite();
        if (direction == toOther && (!neighbour.is(this) || neighbour.getValue(PART) == state.getValue(PART))) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return state.getValue(PART) == REAR ? super.newBlockEntity(pos, state) : null;
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                  final BlockEntityType<T> type) {
        return state.getValue(PART) == REAR ? super.getTicker(level, state, type) : null;
    }

    /** The rear block draws the whole rig; the front one draws nothing over it. */
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return state.getValue(PART) == REAR ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    /* The front block opens the window of the rear one. */
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (state.getValue(PART) == FRONT) {
            final BlockPos rear = pos.relative(state.getValue(FACING).getOpposite());
            final BlockState station = level.getBlockState(rear);
            return station.is(this) ? super.useWithoutItem(station, level, rear, player, hit) : InteractionResult.PASS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }
}
