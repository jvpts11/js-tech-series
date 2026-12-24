/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.SunRayBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.item.SmartCardItem;
import dev.jstech.computers.operation.payload.desktop.SunRayWaitingPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.sunray.SunRayRegistry;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.content.Device;
import dev.jstech.core.content.DeviceBlock;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * A Sun Ray desktop unit (computers/docs/design/operating-systems.md): a thin terminal with no disk, cabled to the data
 * network. A smart card goes into its slot, the lamp turns green, and using the unit shows the card's session on the
 * network's Sun Ray server; the card taken out and put into another unit carries the session there. Without a card it
 * shows the waiting screen. Sneaking with an empty hand takes the card back.
 */
@TextHolder
public class SunRayBlock extends DeviceBlock {

    /** Whether a card is in its slot, which turns its lamp from amber to green and shows the card. */
    public static final BooleanProperty CARD = BooleanProperty.create("card");
    public static final MapCodec<SunRayBlock> CODEC = simpleCodec(SunRayBlock::new);

    /* Its one socket is on its back: the cable of the data network, of any era, as the terminal is a small machine. */
    private static final FacePorts PORTS = FacePorts.builder().port(FaceRule.BACK,
            DataLines.upTo(HardwareEra.SERIES.getLast(), DataLine.ACCESS)).build();
    private static final Device<SunRayBlockEntity> DEVICE = Device.of(() -> ComputingModule.SUN_RAY_BE.get());
    private static final TextKey NO_SERVER = TextKey.of("jsc.sun_ray.no_server",
            "No Sun Ray server answers on this unit's network: a running Solarix with Sun Ray Server Software.");

    public SunRayBlock(final Properties properties) {
        super(properties, DEVICE);
        registerDefaultState(defaultBlockState().setValue(CARD, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public FacePorts ports() {
        return PORTS;
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CARD);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        if (!(stack.getItem() instanceof SmartCardItem) || state.getValue(CARD)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof SunRayBlockEntity unit) {
            // A card the server never saw gets its number and its owner the first time it goes in.
            if (!stack.has(ComputingComponents.SMART_CARD_ID.get())) {
                stack.set(ComputingComponents.SMART_CARD_ID.get(), UUID.randomUUID());
                stack.set(ComputingComponents.SMART_CARD_OWNER.get(), player.getGameProfile().getName());
            }
            // It leaves the hand in creative too: a card left there would be the same one in two units.
            unit.insert(stack);
            stack.shrink(1);
            level.setBlock(pos, state.setValue(CARD, true), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5F, 1.6F);
            final IOsHost serverHost = unit.findServer();
            if (serverHost != null && serverHost.console() != null && unit.cardId() != null) {
                serverHost.console().sunRays().insert(unit.unitName(), pos.asLong(), unit.ethernet(),
                        unit.cardId(), owner(unit.card()), server.getGameTime());
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /* A unit broken gives back the card in its slot, and its server stops keeping the card there. */
    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos, final BlockState newState,
                            final boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel
                && level.getBlockEntity(pos) instanceof SunRayBlockEntity unit && !unit.card().isEmpty()) {
            final IOsHost serverHost = unit.findServer();
            if (serverHost != null && serverHost.console() != null) {
                serverHost.console().sunRays().eject(unit.unitName(), pos.asLong(), unit.ethernet());
            }
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), unit.eject());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer serverPlayer)
                || !(level.getBlockEntity(pos) instanceof SunRayBlockEntity unit)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        final IOsHost serverHost = unit.findServer();
        if (player.isShiftKeyDown() && state.getValue(CARD)) {
            final ItemStack card = unit.eject();
            if (!player.getInventory().add(card)) {
                player.drop(card, false);
            }
            level.setBlock(pos, state.setValue(CARD, false), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.5F, 1.4F);
            if (serverHost != null && serverHost.console() != null) {
                serverHost.console().sunRays().eject(unit.unitName(), pos.asLong(), unit.ethernet());
            }
            return InteractionResult.CONSUME;
        }
        if (serverHost == null) {
            serverPlayer.displayClientMessage(GameText.component(NO_SERVER.text()), true);
            return InteractionResult.CONSUME;
        }
        final SunRayRegistry registry = serverHost.console() == null ? null : serverHost.console().sunRays();
        if (registry != null) {
            registry.seen(unit.unitName(), pos.asLong(), unit.ethernet());
        }
        final IHostAddress serverAddress = serverHost instanceof BlockEntity be ? IHostAddress.of(be.getBlockPos())
                : IHostAddress.of(pos);
        if (!state.getValue(CARD)) {
            final String serverName = serverHost instanceof IComputerTerminalHost terminal ? terminal.hostname() : "";
            PacketDistributor.sendToPlayer(serverPlayer, new SunRayWaitingPayload(unit.unitName(), serverName));
            return InteractionResult.CONSUME;
        }
        MonitorBlock.openSession(serverPlayer, server, IHostAddress.of(pos), serverAddress);
        return InteractionResult.CONSUME;
    }

    /* Whose a card is, as it was written the first time it went in. */
    private static String owner(final ItemStack card) {
        final String owner = card.get(ComputingComponents.SMART_CARD_OWNER.get());
        return owner == null ? "" : owner;
    }
}
