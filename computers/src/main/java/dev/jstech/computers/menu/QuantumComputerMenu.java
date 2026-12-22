/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.block.QuantumComputerBlock;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/**
 * The quantum computer's console's menu: no slot, for it holds no items a player moves here; what the console shows
 * comes from the machine's own figures.
 */
public class QuantumComputerMenu extends CoreMenu {

    private final QuantumComputerBlockEntity computer;

    public QuantumComputerMenu(final int containerId, final Inventory playerInventory,
                               final QuantumComputerBlockEntity computer) {
        super(ComputingMenus.QUANTUM_COMPUTER_MENU.get(), containerId, playerInventory,
                MenuValidity.block(computer.getLevel(), computer.getBlockPos(), QuantumComputerBlock.class));
        this.computer = computer;
        data(computer.fields().menuData());
    }

    public static QuantumComputerMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                                  final RegistryFriendlyByteBuf buf) {
        return new QuantumComputerMenu(containerId, playerInventory,
                MenuOpening.blockEntity(playerInventory, buf, QuantumComputerBlockEntity.class));
    }

    /** The console's place, which its buttons' payloads name. */
    public BlockPos computerPos() {
        return computer.getBlockPos();
    }

    /** The machine, whose figures the console reads as its menu last had them. */
    public QuantumComputerBlockEntity computer() {
        return computer;
    }
}
