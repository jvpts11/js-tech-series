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
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.menu.NotebookChargerMenu;
import dev.jstech.computers.notebook.ChargerBrick;
import dev.jstech.computers.notebook.NotebookCords;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.notebook.NotebookTexts;
import dev.jstech.core.connect.Connection;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.content.Device;
import dev.jstech.core.content.DeviceBlock;
import dev.jstech.core.jstechseries.energy.SharedEnergy;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.text.GameText;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A notebook charger (computers/docs/design/power.md): a brick on the desk, a power line's cable into its back and its
 * cord to one notebook's side, on a desk or a dock. Sneaking and using it takes its cord in hand, to be plugged into a
 * notebook within its reach, or puts back a cord plugged in; using it opens its window. It gives what its era's
 * charger gives, 45 to 140 W: to the running notebook's line, or straight to a sleeping one's battery.
 */
public final class NotebookChargerBlock extends DeviceBlock {

    private final Era era;
    /* The brick on the desk with its inlet behind it, by the way it faces. */
    private final Map<Direction, VoxelShape> shapes;

    public static final MapCodec<NotebookChargerBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(NotebookChargerBlock::era)
    ).apply(i, NotebookChargerBlock::new));
    /* How far past the brick what is aimed at goes, so the smallest of them is not hard to hit. */
    private static final double SPARE = 0.75;

    public NotebookChargerBlock(final Properties properties, final Era era) {
        super(properties, Device.of(() -> Notebooks.CHARGER_BE.get())
                .ticks(NotebookChargerBlockEntity::serverTick)
                .opensMenu(NotebookChargerMenu::new)
                .ports(FacePorts.builder().port(FaceRule.EVERY, SharedEnergy.LOW_VOLTAGE_LINE).build()));
        this.era = era;
        this.shapes = shapes(ChargerBrick.of(era));
    }

    /** The face of a charger in {@code state} its power line comes in through: its back. */
    public static Direction cableFace(final BlockState state) {
        return state.getValue(FACING).getOpposite();
    }

    /** The era whose charger it is. */
    public Era era() {
        return era;
    }

    /** Its line comes in behind it, and only there. */
    @Override
    public boolean accepts(final BlockState state, final Direction face, final Connection offered) {
        return face == cableFace(state) && super.accepts(state, face, offered);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(GameText.component(NotebookTexts.CHARGER_WHAT.with(NotebookParts.chargerWatts(era))).copy()
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(NotebookTexts.CHARGER_HOW).copy().withStyle(ChatFormatting.DARK_GRAY));
    }

    /** Sneaking, its cord is taken in hand, or put back when it is plugged in; else its window opens. */
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (!player.isShiftKeyDown()) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (!level.isClientSide() && player instanceof ServerPlayer server
                && level.getBlockEntity(pos) instanceof NotebookChargerBlockEntity charger) {
            if (charger.plugged()) {
                charger.unplug();
                server.displayClientMessage(GameText.component(NotebookTexts.CORD_UNPLUGGED), true);
            } else {
                NotebookCords.hold(server, pos);
                server.displayClientMessage(GameText.component(NotebookTexts.CORD_TAKEN), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    /* It is drawn by its block entity: its brick, and its cord along the desk to the notebook it charges. */
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    private static Map<Direction, VoxelShape> shapes(final ChargerBrick brick) {
        final Map<Direction, VoxelShape> out = new EnumMap<>(Direction.class);
        final double wide = brick.halfWide() + SPARE;
        final double front = brick.halfLong() + SPARE;
        final double back = brick.halfLong() + ChargerBrick.INLET;
        final double tall = brick.tall() + SPARE;
        out.put(Direction.NORTH, Block.box(8.0 - wide, 0.0, 8.0 - front, 8.0 + wide, tall, 8.0 + back));
        out.put(Direction.SOUTH, Block.box(8.0 - wide, 0.0, 8.0 - back, 8.0 + wide, tall, 8.0 + front));
        out.put(Direction.WEST, Block.box(8.0 - front, 0.0, 8.0 - wide, 8.0 + back, tall, 8.0 + wide));
        out.put(Direction.EAST, Block.box(8.0 - back, 0.0, 8.0 - wide, 8.0 + front, tall, 8.0 + wide));
        return out;
    }
}
