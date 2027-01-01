/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * What a piece of work takes and makes, by their ids, each list in the recipe's order: what a chain machine tells the
 * players' games of its work, for its model and its screen to show it, and what a recipe's page shows of the recipe.
 *
 * @param takes  the things it takes, those it only needs and keeps after the rest
 * @param makes  the things it makes, its byproducts aside
 * @param drinks the liquids it takes
 * @param pours  the liquids it makes
 * @param vents  the gases it makes
 * @param tools  the tools in the machine's slots, worked with or not
 */
public record ShownWork(List<ResourceLocation> takes, List<ResourceLocation> makes, List<ResourceLocation> drinks,
                        List<ResourceLocation> pours, List<ResourceLocation> vents, List<ResourceLocation> tools) {

    /** A machine with nothing in it. */
    public static final ShownWork NONE = new ShownWork(List.of(), List.of(), List.of(), List.of(), List.of(),
            List.of());

    public ShownWork {
        takes = List.copyOf(takes);
        makes = List.copyOf(makes);
        drinks = List.copyOf(drinks);
        pours = List.copyOf(pours);
        vents = List.copyOf(vents);
        tools = List.copyOf(tools);
    }

    /** The same machine with only its tools in it. */
    public ShownWork resting() {
        return new ShownWork(List.of(), List.of(), List.of(), List.of(), List.of(), this.tools);
    }
}
