/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuValidity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The screen of a named device on a computer's peripheral cable that keeps a {@link NamedPeripheral}: the name typed
 * on it is looked at as it is typed and taken as it closes, as a Redstone Interface's. A kind of device adds its own
 * buttons; the name travels by the one payload every such device shares.
 */
public abstract class NamedDeviceMenu extends CoreMenu {

    private final NamedPeripheral peripheral;
    private final NamedDeviceOpening opening;

    /** The longest name the screen sends. */
    public static final int MAX_NAME = NamedPeripheral.MAX_NAME;

    protected NamedDeviceMenu(final MenuType<?> type, final int containerId, final Inventory inventory,
                              final BlockEntity device, final NamedPeripheral peripheral,
                              final NamedDeviceOpening opening) {
        super(type, containerId, inventory, MenuValidity.blockEntity(device));
        this.peripheral = peripheral;
        this.opening = opening;
    }

    /** What the screen of {@code device}, whose peripheral is {@code peripheral}, opens with. */
    public static NamedDeviceOpening openingOf(final ServerLevel level, final BlockEntity device,
                                               final NamedPeripheral peripheral) {
        final NamedPeripheral.Computer computer = peripheral.computer(level);
        return new NamedDeviceOpening(device.getBlockPos(), peripheral.name(), computer.name(), computer.kind(),
                HardwareEra.STANDARD);
    }

    /** The screen closed: the name typed on it is taken, unless another device of its kind on its computer has it. */
    @Override
    public void removed(final Player player) {
        super.removed(player);
        if (!onClient()) {
            peripheral.takeAskedName();
        }
    }

    /** Where the device stands. */
    public BlockPos devicePos() {
        return opening.pos();
    }

    /** What its screen opened with. */
    public NamedDeviceOpening opening() {
        return opening;
    }

    /** Its link to its computer and its name, as the side this menu lives on sees them. */
    public NamedPeripheral peripheral() {
        return peripheral;
    }
}
