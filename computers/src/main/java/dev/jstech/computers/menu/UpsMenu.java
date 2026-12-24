/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.blockentity.UpsBlockEntity;
import dev.jstech.computers.power.UpsPanel;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import dev.jstech.core.menu.SyncedValue;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/**
 * The window of an MF PowerGuard (computers/docs/design/power.md): how it stands, which its players see on the block
 * already, and what only the window shows, carried while it is open; its alarm's switch and its test's button.
 */
public class UpsMenu extends CoreMenu {

    private final UpsBlockEntity ups;
    private final SyncedValue<UpsPanel> panel;

    /** Turns the alarm on or off. */
    public static final int BUTTON_ALARM = 0;
    /** Tests the battery. */
    public static final int BUTTON_TEST = 1;

    public UpsMenu(final int containerId, final Inventory inventory, final UpsBlockEntity ups) {
        super(ComputingMenus.UPS_MENU.get(), containerId, inventory, MenuValidity.blockEntity(ups));
        this.ups = ups;
        this.panel = synced("panel", UpsPanel.STREAM_CODEC, UpsPanel.NONE, ups::panel);
        button(BUTTON_ALARM, player -> ups.setAlarm(!ups.alarm()));
        button(BUTTON_TEST, player -> ups.test());
    }

    public static UpsMenu fromNetwork(final int containerId, final Inventory inventory,
                                      final RegistryFriendlyByteBuf buf) {
        return new UpsMenu(containerId, inventory, MenuOpening.blockEntity(inventory, buf, UpsBlockEntity.class));
    }

    /** The UPS. */
    public UpsBlockEntity ups() {
        return ups;
    }

    /** What the window shows besides how it stands. */
    public UpsPanel panel() {
        return panel.get();
    }
}
