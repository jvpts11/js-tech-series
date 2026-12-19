/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.projector;

import com.mojang.serialization.MapCodec;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.connect.RelativeFace;
import dev.jstech.core.content.Device;
import dev.jstech.core.content.DeviceBlock;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Structure Projector's block: a low dark body with its lens on top, which opens the projector's screen and shows
 * the chosen multiblock beyond itself, away from whoever placed it. A computing peripheral cable plugs into either of
 * its sides, the ones neither toward its player nor toward what it shows, so a computer can send it a drawing; a port
 * takes every era's cable, as a device's does.
 */
public final class StructureProjectorBlock extends DeviceBlock {

    private final MapCodec<StructureProjectorBlock> codec;

    private static final Device<StructureProjectorBlockEntity> DEVICE = Device.of(
            () -> StructureProjector.ENTITY.get()).opensMenu(StructureProjectorMenu::new)
            .ticks(StructureProjectorBlockEntity::serverTick)
            .ports(FacePorts.builder().port(FaceRule.of(RelativeFace.LEFT, RelativeFace.RIGHT),
                    PeripheralLine.of(HardwareEra.SERIES.getLast())).build());
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 10, 16), Block.box(3, 10, 3, 13, 11, 13));

    public StructureProjectorBlock(final Properties properties) {
        super(properties, DEVICE);
        this.codec = simpleCodec(StructureProjectorBlock::new);
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return this.codec;
    }
}
