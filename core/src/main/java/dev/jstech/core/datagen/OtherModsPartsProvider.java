/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.datagen;

import dev.jstech.core.JsCore;
import dev.jstech.core.integration.create.CreateIntegration;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.ApiStatus;

/**
 * The parts of other mods the Core's own blocks for them are made with, each in a tag of the Core's. The data is
 * generated without those mods, so a recipe names a tag whose one entry is the part, written as optional so the tag
 * loads empty without the mod; the recipe itself loads only with the mod.
 */
@ApiStatus.Experimental
public final class OtherModsPartsProvider extends TagsProvider<Item> {

    /** Create's andesite casing, the body of the portable interfaces. */
    public static final TagKey<Item> ANDESITE_CASING = ItemTags.create(ResourceLocation.fromNamespaceAndPath(
            JsCore.MODID, "integration/create/andesite_casing"));

    public OtherModsPartsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookup,
                                  final ExistingFileHelper existingFiles) {
        super(output, Registries.ITEM, lookup, JsCore.MODID, existingFiles);
    }

    /* A name of its own: the item tags of the Core's content are written by another provider. */
    @Override
    public String getName() {
        return "Parts of other mods: " + JsCore.MODID;
    }

    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        tag(ANDESITE_CASING).addOptional(ResourceLocation.fromNamespaceAndPath(CreateIntegration.MOD_ID,
                "andesite_casing"));
    }
}
