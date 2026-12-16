/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * One opening of a machine's operating space, as the screen that draws it is handed it: which machine and monitor it
 * belongs to, which space it is, the era of the machine's hardware, and the menu that is already wired to the machine.
 *
 * <p>The menu holds the player's inventory as real slots, which a space builds its container screen on; everything a
 * player sees and types is the space's. What the network holds and does, the space asks the machine for through its
 * own payloads, as any screen of its own mod does.
 */
public interface IOperatingSpace {

    /** The machine's menu, holding the player's inventory as real slots, for the screen to be built on. */
    AbstractContainerMenu menu();

    /** The machine this opening shows: a block's computer, or a notebook's, which is found by its identity. */
    @ApiStatus.Experimental
    IHostAddress hostAddress();

    /** The screen it is shown on: a monitor, or a notebook's own glass. */
    @ApiStatus.Experimental
    IHostAddress screenAddress();

    /**
     * The block the machine stands in, or null for a notebook's.
     *
     * @deprecated a notebook's machine stands in no block; use {@link #hostAddress()}
     */
    @Deprecated
    @ApiStatus.Experimental
    @Nullable
    default BlockPos hostPos() {
        return hostAddress().blockPos();
    }

    /**
     * The monitor it is shown on, or null for a notebook's own glass.
     *
     * @deprecated a notebook's own glass is no block; use {@link #screenAddress()}
     */
    @Deprecated
    @ApiStatus.Experimental
    @Nullable
    default BlockPos monitorPos() {
        return screenAddress().blockPos();
    }

    /** Which space the machine runs. */
    ResourceLocation spaceId();

    /** The era of the machine's hardware, for the look; any mod's era, the series' own among them. */
    Era era();
}
