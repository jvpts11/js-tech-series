/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.computers.QuantumDevices;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.chain.machine.ChainFormedBlock;
import dev.jstech.computers.menu.QuantumComputerMenu;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.content.Device;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The quantum computer's console (computers/docs/design/quantum.md), the terminal of its structure: at the foot of the
 * front, it forms the machine once the structure stands whole round it and opens its screen. A processor's module held
 * is set in its chandelier, and taken out again with an empty hand while sneaking, only while it is switched off.
 */
@TextHolder
public class QuantumComputerBlock extends ChainFormedBlock {

    public static final TextKey SWITCH_OFF_FIRST = TextKey.of("block.jsc.quantum_computer.switch_off_first",
            "Switch it off before its cryostat is opened");
    public static final TextKey MODULE_TAKEN = TextKey.of("block.jsc.quantum_computer.module_taken",
            "Its chandelier holds a processor already: sneak with an empty hand to take it out");

    public QuantumComputerBlock(final Properties properties) {
        super(properties, Device.of(() -> QuantumDevices.COMPUTER_BE.get())
                .ticks(QuantumComputerBlockEntity::serverTick).opensMenu(QuantumComputerMenu::new));
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (player.isSecondaryUseActive() && player.getMainHandItem().isEmpty()
                && level.getBlockEntity(pos) instanceof QuantumComputerBlockEntity computer
                && !computer.moduleStack().isEmpty()) {
            if (player instanceof ServerPlayer server) {
                final ItemStack taken = computer.takeModule();
                if (taken.isEmpty()) {
                    server.displayClientMessage(GameText.component(SWITCH_OFF_FIRST), true);
                } else if (!player.getInventory().add(taken)) {
                    player.drop(taken, false);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        if (HardwareRegistry.quantumModule(stack) == null
                || !(level.getBlockEntity(pos) instanceof QuantumComputerBlockEntity computer)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (player instanceof ServerPlayer server) {
            if (!computer.moduleStack().isEmpty()) {
                server.displayClientMessage(GameText.component(MODULE_TAKEN), true);
            } else {
                computer.setModule(stack);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }
}
