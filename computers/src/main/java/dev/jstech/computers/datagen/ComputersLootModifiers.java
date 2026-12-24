/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.abandoned.BroughtSoftwareLoot;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;

/** What this mod changes of loot already drawn: the other mods' programs in the chests of the abandoned buildings. */
public final class ComputersLootModifiers extends GlobalLootModifierProvider {

    public ComputersLootModifiers(final PackOutput output,
                                  final CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, JsComputers.MODID);
    }

    @Override
    protected void start() {
        add("brought_software", new BroughtSoftwareLoot(new LootItemCondition[0]));
    }
}
