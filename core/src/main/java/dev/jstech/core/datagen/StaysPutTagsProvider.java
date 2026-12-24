/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.datagen;

import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.ModContent;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Writes the tag of the blocks a player may not lift with their hands ({@link ContentData#staysPut}): every block a mod
 * declares that keeps something of its own. The tag is the one Carry On reads, which lifts a block by taking its block
 * entity first and the block after, so a block of several, or one tied to others by cable, would be left in pieces.
 */
final class StaysPutTagsProvider extends BlockTagsProvider {

    private static final TagKey<Block> NOT_CARRIED = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("carryon", "block_blacklist"));

    private final ModContent content;

    StaysPutTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookup,
                         final ModContent content, final ExistingFileHelper existingFiles) {
        super(output, lookup, content.modid(), existingFiles);
        this.content = content;
    }

    /* The mod's own block tags are another provider's, and the game wants every provider's name its own. */
    @Override
    public String getName() {
        return "Blocks that stay put: " + content.modid();
    }

    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        for (final BlockEntry<?> entry : content.declaredBlocks()) {
            // A block that exists only beside another mod may be absent, and the tag would not load with it in.
            if (entry.withMod().isPresent()) {
                tag(NOT_CARRIED).addOptional(entry.getId());
            } else if (entry.get() instanceof EntityBlock) {
                tag(NOT_CARRIED).add(entry.get());
            }
        }
    }
}
