/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.core.integration.create.CreateIntegration;
import java.util.List;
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

/**
 * The parts of other mods that J's Computers' blocks for them are made with, each in a tag of J's Computers' own.
 * Its data is generated without those mods, so a recipe cannot name their items: it names a tag whose one entry is the
 * part, written as optional so the tag loads empty without the mod, and the recipe itself loads only with the mod.
 */
public final class IntegrationPartTags extends TagsProvider<Item> {

    static final Part SHAFT = part(CreateIntegration.MOD_ID, "shaft");
    static final Part ANDESITE_CASING = part(CreateIntegration.MOD_ID, "andesite_casing");
    static final Part STRESSOMETER = part(CreateIntegration.MOD_ID, "stressometer");
    static final Part TRAIN_CASING = part(CreateIntegration.MOD_ID, "railway_casing");
    static final Part DISPLAY_LINK = part(CreateIntegration.MOD_ID, "display_link");
    static final Part STOCK_LINK = part(CreateIntegration.MOD_ID, "stock_link");
    static final Part ME_INTERFACE = part(Ae2Computers.MOD.modid(), "interface");
    static final Part RS_INTERFACE = part(RefinedComputers.MOD.modid(), "interface");
    private static final List<Part> PARTS = List.of(SHAFT, ANDESITE_CASING, STRESSOMETER, TRAIN_CASING, DISPLAY_LINK,
            STOCK_LINK, ME_INTERFACE, RS_INTERFACE);

    public IntegrationPartTags(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookup,
                               final ExistingFileHelper existingFiles) {
        super(output, Registries.ITEM, lookup, JsComputers.MODID, existingFiles);
    }

    /* A name of its own: the item tags its creative tabs name are written by another provider of the mod's. */
    @Override
    public String getName() {
        return JsComputers.MODID + ":integration_part_tags";
    }

    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        for (final Part part : PARTS) {
            tag(part.tag()).addOptional(part.item());
        }
    }

    /* The part {@code path} of {@code mod}, in J's Computers' tag integration/{@code mod}/{@code path}. */
    private static Part part(final String mod, final String path) {
        return new Part(ItemTags.create(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "integration/" + mod + "/" + path)), ResourceLocation.fromNamespaceAndPath(mod, path));
    }

    /** A part of another mod's, by its id, and the tag J's Computers names it by. */
    record Part(TagKey<Item> tag, ResourceLocation item) {
    }
}
