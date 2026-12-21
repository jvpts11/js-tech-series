/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.neural.AiSlop;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/** The game's data maps the mod's things go in: AI Slop in the composter's (computers/docs/design/ai.md). */
public final class ComputersDataMaps extends DataMapProvider {

    public ComputersDataMaps(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    public String getName() {
        return JsComputers.MODID + ":data_maps";
    }

    @Override
    protected void gather() {
        final Builder<Compostable, Item> compostables = builder(NeoForgeDataMaps.COMPOSTABLES);
        compostables.add(AiSlop.ITEM.get().builtInRegistryHolder(), new Compostable(AiSlop.COMPOST_CHANCE), false);
    }
}
