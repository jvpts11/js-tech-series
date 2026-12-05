/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.villager.ComputerVillagers;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * The mod's job sites in the tag a villager with no job looks among: a villager goes to a Programmer's Desk or a Repair
 * Bench, and takes its profession there, only when that kind of place is in it, as a lectern is for a librarian.
 */
public final class JobSiteTagsProvider extends TagsProvider<PoiType> {

    public JobSiteTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookup,
                               final ExistingFileHelper existingFiles) {
        super(output, Registries.POINT_OF_INTEREST_TYPE, lookup, JsComputers.MODID, existingFiles);
    }

    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        tag(PoiTypeTags.ACQUIRABLE_JOB_SITE).add(ComputerVillagers.PROGRAMMER_POI.getKey(),
                ComputerVillagers.IT_TECHNICIAN_POI.getKey());
    }
}
