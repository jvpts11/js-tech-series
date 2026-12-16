/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.api.client.IOperatingSpace;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * One opening of a machine's operating space, as a space's screen is handed it: the terminal menu behind the narrow
 * face the API shows, so nothing of the menu's own reaches a space but what that face names.
 *
 * @param terminal the menu the server opened for the player at the machine
 */
record TerminalSpaceOpening(ComputerTerminalMenu terminal) implements IOperatingSpace {

    @Override
    public AbstractContainerMenu menu() {
        return this.terminal;
    }

    @Override
    public IHostAddress hostAddress() {
        return this.terminal.hostAddress();
    }

    @Override
    public IHostAddress screenAddress() {
        return this.terminal.screenAddress();
    }

    @Override
    public ResourceLocation spaceId() {
        return this.terminal.spaceId();
    }

    @Override
    public Era era() {
        return this.terminal.hardwareEra();
    }
}
