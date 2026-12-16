/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/**
 * A notebook charger's window (computers/docs/design/power.md): the notebook its cord is plugged into, its power line
 * and what it gives, and the charge it is putting into the notebook's battery.
 */
public class NotebookChargerMenu extends CoreMenu {

    private final NotebookChargerBlockEntity charger;

    public NotebookChargerMenu(final int containerId, final Inventory inventory,
                               final NotebookChargerBlockEntity charger) {
        super(ComputingMenus.NOTEBOOK_CHARGER_MENU.get(), containerId, inventory, MenuValidity.blockEntity(charger));
        this.charger = charger;
    }

    public static NotebookChargerMenu fromNetwork(final int containerId, final Inventory inventory,
                                                  final RegistryFriendlyByteBuf buf) {
        return new NotebookChargerMenu(containerId, inventory,
                MenuOpening.blockEntity(inventory, buf, NotebookChargerBlockEntity.class));
    }

    /** The charger. */
    public NotebookChargerBlockEntity charger() {
        return charger;
    }
}
