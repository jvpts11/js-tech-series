/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.core.bigblock.IBigBlockGeometry;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.util.BlockEntityTickers;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * The Subframe (computers/docs/design/computers.md): a cabinet one block wide, two tall and two deep, the size of a
 * Mainframe's module, wired as a Mainframe is and with the same modules along its sides, its era's. Its parts are
 * behind its door and it has no power button in the world: it is switched on at its assembly window.
 */
public class SubframeBlock extends MainframeBlock {

    public static final MapCodec<SubframeBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(SubframeBlock::era)
    ).apply(i, SubframeBlock::new));
    /* From how high up a click is on the name plate over the door, whatever its age's height, in blocks. */
    private static final double PLATE_FROM = 27.0 / 16.0;

    public SubframeBlock(final Properties properties, final Era era) {
        super(properties, era);
    }

    @Override
    public String cabinetModel() {
        return ComputingLooks.subframe(era());
    }

    @Override
    public MainframeStyle moduleStyle() {
        return MainframeStyle.ofEra(era());
    }

    /** One block wide, so its modules stand against its own block. */
    @Override
    public int halfWidth() {
        return 0;
    }

    /**
     * A click on its front opens its door; with the door open, a click on what is behind it opens the assembly window,
     * and one on the name plate over it shuts it. A click anywhere else on the cabinet opens the window at once, and
     * sneaking opens or shuts the door from anywhere, as it takes a Mainframe's panel off.
     */
    @Override
    public void useCabinet(final ServerPlayer player, final MainframeBlockEntity mainframe, final BlockHitResult hit) {
        final boolean front = hit.getDirection() == mainframe.getBlockState().getValue(FACING);
        final boolean plate = hit.getLocation().y - mainframe.getBlockPos().getY() >= PLATE_FROM;
        if (!player.isShiftKeyDown() && front && plate == mainframe.servicePanelOff()) {
            mainframe.toggleServicePanel();
            return;
        }
        super.useCabinet(player, mainframe, hit);
    }

    @Override
    public List<BlockPos> cabinetPositions(final BlockPos origin, final Direction facing) {
        return geometry().allPositions(origin, facing);
    }

    @Override
    protected MapCodec<? extends SubframeBlock> codec() {
        return CODEC;
    }

    @Override
    protected IBigBlockGeometry geometry() {
        return MainframeModuleStructure.FOOTPRINT;
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack held, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new SubframeBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                  final BlockEntityType<T> type) {
        return level.isClientSide() ? null : BlockEntityTickers.create(type, ComputingModule.SUBFRAME_BE.get(),
                MainframeBlockEntity::serverTick);
    }
}
