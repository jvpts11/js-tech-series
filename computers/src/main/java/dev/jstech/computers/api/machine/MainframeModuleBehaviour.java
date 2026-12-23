/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * What a mod's own Mainframe module does: one is made for each that stands in the world, and it lives as long as its
 * block is loaded. State that has to last is declared on {@link IOwnMainframeModule#fields()} in the constructor.
 */
public abstract class MainframeModuleBehaviour {

    private final IOwnMainframeModule module;

    protected MainframeModuleBehaviour(final IOwnMainframeModule module) {
        this.module = module;
    }

    /** The module it belongs to. */
    public final IOwnMainframeModule module() {
        return module;
    }

    /** One tick on the server, docked or not. */
    public void tick(final ServerLevel level) {
    }

    /**
     * The player used the module with {@code held}, on both sides; answers whether that did something, so the game
     * does nothing else with the click.
     */
    public boolean used(final ItemStack held, final Player player, final InteractionHand hand) {
        return false;
    }

    /** The module was broken: drops what the player had put in it. */
    public void spill(final ServerLevel level) {
    }
}
