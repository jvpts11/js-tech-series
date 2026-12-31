/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.block.ImmersionTankBlock;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.gui.layout.ImmersionTankLayout;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import dev.jstech.core.menu.PlayerSlots;
import dev.jstech.core.menu.SlotGroup;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The immersion tank's screen's menu: its eight seats, a server set in from the inventory or taken out, and the
 * player's inventory; what the screen shows of the tank comes from the tank's own figures.
 */
public class ImmersionTankMenu extends CoreMenu {

    private final ImmersionTankBlockEntity tank;

    public ImmersionTankMenu(final int containerId, final Inventory playerInventory,
                             final ImmersionTankBlockEntity tank) {
        super(ComputingMenus.IMMERSION_TANK_MENU.get(), containerId, playerInventory,
                MenuValidity.block(tank.getLevel(), tank.getBlockPos(), ImmersionTankBlock.class));
        this.tank = tank;
        final GuiLayout layout = ImmersionTankLayout.layout();
        // Seat i is the rack's row i: a 2U server set in a seat covers the next, which the tank's rows refuse.
        final IItemHandler servers = tank.getServers();
        final Slot[] seats = new Slot[ImmersionTankLayout.SEATS];
        for (int i = 0; i < seats.length; i++) {
            seats[i] = slot(servers, i, layout.slotAt("seat" + i));
        }
        final SlotGroup seatGroup = slots(seats);
        final PlayerSlots player = playerInventory(playerInventory, layout.playerInventoryAt());
        shiftClick(seatGroup, player.all());
        shiftClick(player.all(), seatGroup);
        data(tank.fields().menuData());
    }

    public static ImmersionTankMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                                final RegistryFriendlyByteBuf buf) {
        return new ImmersionTankMenu(containerId, playerInventory,
                MenuOpening.blockEntity(playerInventory, buf, ImmersionTankBlockEntity.class));
    }

    /** A double click gathers the servers the player carries, never the ones in the tank. */
    @Override
    public boolean canTakeItemForPickAll(final ItemStack stack, final Slot slot) {
        return slot.container instanceof Inventory && super.canTakeItemForPickAll(stack, slot);
    }

    /** The tank's origin, which its buttons' payloads name. */
    public BlockPos tankPos() {
        return tank.getBlockPos();
    }

    /** The tank, whose figures the screen reads as its menu last had them. */
    public ImmersionTankBlockEntity tank() {
        return tank;
    }

    /** The server in seat {@code seat}, or an empty stack. */
    public ItemStack seated(final int seat) {
        return tank.getServers().getStackInSlot(seat);
    }

    /** Whether seat {@code seat} is covered by a 2U server set in the seat before it. */
    public boolean covered(final int seat) {
        final RackLayout.Unit unit = RackLayout.unitAt(seat, tank.mountedUnits());
        return unit != null && unit.topU() != seat;
    }
}
