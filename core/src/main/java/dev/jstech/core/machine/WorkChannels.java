/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.machine;

import java.util.Map;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;

/**
 * What goes through a machine, by the names its model and its screen call it by: the item of each channel, which they
 * draw as it is, and the colour of each, which they paint what stands for it in; and the way it works, for one drawn
 * differently in each. A channel the work has nothing for has neither.
 *
 * @param items   the item of each channel
 * @param colours the colour of each channel, {@code 0xRRGGBB}
 * @param mode    the way it works, empty for a machine of one
 */
@ApiStatus.Experimental
public record WorkChannels(Map<String, ItemStack> items, Map<String, Integer> colours, String mode) {

    /** Nothing going through it. */
    public static final WorkChannels NONE = new WorkChannels(Map.of(), Map.of(), "");

    public WorkChannels {
        items = Map.copyOf(items);
        colours = Map.copyOf(colours);
        Objects.requireNonNull(mode, "mode");
    }

    /** The item of {@code channel}, empty for none. */
    public ItemStack item(final String channel) {
        return this.items.getOrDefault(channel, ItemStack.EMPTY);
    }

    /** The colour of {@code channel}, or {@code none} when the work has nothing for it. */
    public int colour(final String channel, final int none) {
        return this.colours.getOrDefault(channel, none);
    }
}
