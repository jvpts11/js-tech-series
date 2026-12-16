/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/**
 * The window of the dock a notebook stands on (computers/docs/design/peripherals.md): the notebook on it, a row for
 * each thing it joins (its power, its network and its two monitors) with its lamp, and the switch that keeps the
 * notebook running when its lid is closed on the dock, its picture on the dock's monitors.
 */
public class NotebookDockMenu extends CoreMenu {

    private final NotebookBlockEntity notebook;

    /** The switch that keeps it running with its lid closed on the dock. */
    public static final int BUTTON_LID_CLOSED_DISPLAYS = 0;

    public NotebookDockMenu(final int containerId, final Inventory inventory, final NotebookBlockEntity notebook) {
        super(ComputingMenus.NOTEBOOK_DOCK_MENU.get(), containerId, inventory, MenuValidity.blockEntity(notebook));
        this.notebook = notebook;
        data(notebook.fields().menuData());
        button(BUTTON_LID_CLOSED_DISPLAYS, p -> notebook.setDrivesDisplaysClosed(!notebook.drivesDisplaysClosed()));
    }

    public static NotebookDockMenu fromNetwork(final int containerId, final Inventory inventory,
                                               final RegistryFriendlyByteBuf buf) {
        return new NotebookDockMenu(containerId, inventory,
                MenuOpening.blockEntity(inventory, buf, NotebookBlockEntity.class));
    }

    /** The notebook standing on the dock. */
    public NotebookBlockEntity notebook() {
        return notebook;
    }
}
