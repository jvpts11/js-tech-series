/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.content;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * A declared block: the block itself, reached like any registered block, and everything said about it where it was
 * declared, from which its files are generated and against which it is checked.
 *
 * @param <B> the block's class
 */
public final class BlockEntry<B extends Block> extends DeferredBlock<B> {

    private final String english;
    private final IBlockLook look;
    private final @Nullable DeferredItem<Item> item;
    private final @Nullable IItemLook itemLook;
    private final Drops drops;
    private final List<TagKey<Block>> tags;
    private final @Nullable GeoLook<?> geoLook;
    private final @Nullable String withMod;

    BlockEntry(final ResourceLocation id, final String english, final IBlockLook look,
               final @Nullable DeferredItem<Item> item, final @Nullable IItemLook itemLook, final Drops drops,
               final List<TagKey<Block>> tags, final @Nullable GeoLook<?> geoLook, final @Nullable String withMod) {
        super(ResourceKey.create(Registries.BLOCK, id));
        this.english = english;
        this.look = look;
        this.item = item;
        this.itemLook = itemLook;
        this.drops = drops;
        this.tags = List.copyOf(tags);
        this.geoLook = geoLook;
        this.withMod = withMod;
    }

    /** The block's item. */
    public Item item() {
        if (item == null) {
            throw new IllegalStateException(getId() + " was declared without an item");
        }
        return item.get();
    }

    public boolean hasItem() {
        return item != null;
    }

    /** What the block is called in English. */
    public String english() {
        return english;
    }

    public IBlockLook look() {
        return look;
    }

    /** How the block's item looks; {@code null} when it has none. */
    public @Nullable IItemLook itemLook() {
        return itemLook;
    }

    public Drops drops() {
        return drops;
    }

    /** The block tags it was declared into, such as the one saying which tool mines it. */
    public List<TagKey<Block>> declaredTags() {
        return tags;
    }

    /** The family of geometry files its block entity draws it from, when it is drawn so. */
    public Optional<GeoLook<?>> geoLook() {
        return Optional.ofNullable(geoLook);
    }

    /**
     * The mod it exists only beside, when it was declared {@link BlockBuilder#withMod so}: a game without that mod
     * has no such block, so the data written for it is read only with that mod installed.
     */
    @ApiStatus.Experimental
    public Optional<String> withMod() {
        return Optional.ofNullable(withMod);
    }
}
