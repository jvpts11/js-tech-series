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
import dev.jstech.computers.blockentity.NotebookDockBlockEntity;
import dev.jstech.computers.item.NotebookItem;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A notebook dock standing empty on a desk (computers/docs/design/peripherals.md). A notebook of its era set on it
 * stands on it: the two are one block from then on, the notebook's, which takes power through the dock's back and joins
 * the network and the dock's monitors through it; picked up, the notebook leaves the dock where it stood.
 */
@TextHolder
public final class NotebookDockBlock extends HorizontalDirectionalBlock implements EntityBlock {

    private final NotebookDock dock;

    public static final MapCodec<NotebookDockBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            StringRepresentable.fromEnum(NotebookDock::values).fieldOf("dock").forGetter(NotebookDockBlock::dock)
    ).apply(i, NotebookDockBlock::new));
    private static final TextKey TAKES = TextKey.of("block.jsc.notebook_dock.takes",
            "Set a notebook of its era on it: it charges it and joins it to the network and its monitors");
    private static final TextKey NOT_ITS_ERA = TextKey.of("block.jsc.notebook_dock.not_its_era",
            "This dock takes the notebooks of the %s era");
    private static final TextKey NOT_ITS_ERAS = TextKey.of("block.jsc.notebook_dock.not_its_eras",
            "This dock takes the notebooks of the %s to the %s era");
    /* Its plate on the desk, a little narrower than a block. */
    private static final double MARGIN = 1.5;

    public NotebookDockBlock(final Properties properties, final NotebookDock dock) {
        super(properties);
        this.dock = dock;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** Which dock it is. */
    public NotebookDock dock() {
        return dock;
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new NotebookDockBlockEntity(pos, state);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(GameText.component(TAKES).copy().withStyle(ChatFormatting.GRAY));
    }

    /** A notebook of its era set on it stands on it, facing as the dock does; another era's is refused, saying why. */
    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        if (!(stack.getItem() instanceof NotebookItem item) || !(item.getBlock() instanceof NotebookBlock notebook)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        final NotebookModel model = notebook.model();
        if (!dock.takes(model.era())) {
            if (!level.isClientSide()) {
                player.displayClientMessage(GameText.component(dock.first() == dock.last()
                        ? NOT_ITS_ERA.with(dock.first().name())
                        : NOT_ITS_ERAS.with(dock.first().name(), dock.last().name())), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (!level.isClientSide()) {
            final BlockState standing = notebook.defaultBlockState().setValue(FACING, state.getValue(FACING))
                    .setValue(NotebookBlock.DOCK, dock);
            level.setBlock(pos, standing, Block.UPDATE_ALL);
            notebook.setPlacedBy(level, pos, standing, player, stack);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6F, 1.4F);
            stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return Block.box(MARGIN, 0.0, MARGIN, 16.0 - MARGIN, Math.max(1.0, dock.height()), 16.0 - MARGIN);
    }

    /* It is drawn by its block entity, as its own model. */
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
