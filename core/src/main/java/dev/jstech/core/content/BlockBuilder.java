/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.content;

import dev.jstech.core.util.DeclarationError;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Everything about one block, said once: what it is made from, what it is called, how it and its item look, what
 * it drops, which tab shows it, which tool mines it. {@link #register()} registers it and keeps the declaration for
 * the generator and the checks.
 *
 * @param <B> the block's class
 */
public final class BlockBuilder<B extends Block> {

    private final ModContent content;
    private final String id;
    private final Function<BlockBehaviour.Properties, ? extends B> factory;
    private final List<TagKey<Block>> tags = new ArrayList<>();
    private BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
    private @Nullable String english;
    private @Nullable IBlockLook look;
    private @Nullable BiFunction<B, Item.Properties, ? extends Item> itemFactory;
    private @Nullable IItemLook itemLook;
    private @Nullable Drops drops;
    private ContentTab.@Nullable Section section;
    private @Nullable GeoLook<?> geoLook;
    private @Nullable String withMod;

    BlockBuilder(final ModContent content, final String id, final Function<BlockBehaviour.Properties, ? extends B> factory) {
        this.content = content;
        this.id = id;
        this.factory = factory;
    }

    /** Sets the block's properties, starting from the plain ones. */
    public BlockBuilder<B> properties(final UnaryOperator<BlockBehaviour.Properties> change) {
        this.properties = change.apply(properties);
        return this;
    }

    /** What the block, and its item, are called in English. */
    public BlockBuilder<B> named(final String name) {
        this.english = name;
        return this;
    }

    public BlockBuilder<B> look(final IBlockLook blockLook) {
        this.look = blockLook;
        return this;
    }

    /** A look whose files are named after the block's id, such as {@code IBlockLook::orientable}. */
    public BlockBuilder<B> look(final Function<String, IBlockLook> byId) {
        return look(byId.apply(id));
    }

    /** Gives the block a plain item of its own. */
    public BlockBuilder<B> item() {
        return item(BlockItem::new);
    }

    /** Gives the block an item made this way. */
    public BlockBuilder<B> item(final BiFunction<B, Item.Properties, ? extends Item> made) {
        this.itemFactory = made;
        return this;
    }

    /** How the block's item looks; without this it shows the block's model. */
    public BlockBuilder<B> itemLook(final IItemLook look) {
        this.itemLook = look;
        return this;
    }

    /** What its loot table gives; without this a block with an item drops it, and one without drops nothing. */
    public BlockBuilder<B> drops(final Drops what) {
        this.drops = what;
        return this;
    }

    /** The section of a tab its item is shown in. */
    public BlockBuilder<B> tab(final ContentTab.Section inSection) {
        this.section = inSection;
        return this;
    }

    /** A block tag it belongs to, such as {@code minecraft:mineable/pickaxe} for the tool that mines it. */
    public BlockBuilder<B> tag(final TagKey<Block> tag) {
        tags.add(tag);
        return this;
    }

    /** It is drawn by its block entity, from the geometry files {@code family} names, with the Core's models. */
    public BlockBuilder<B> geo(final GeoLook<?> family) {
        this.geoLook = family;
        return this;
    }

    /**
     * It exists only beside the mod {@code modid}: the mod registers it only while that mod is installed, and the data
     * generator, which declares it for every game, writes its data so a game without that mod reads none of it. The
     * tags take it as an entry they may go without, and its loot table is read only with that mod.
     */
    @ApiStatus.Experimental
    public BlockBuilder<B> withMod(final String modid) {
        this.withMod = modid;
        return this;
    }

    /**
     * Registers the block, and its item if it has one, and keeps what was declared.
     *
     * @throws DeclarationError when the declaration misses what every block needs (a name and a look), or asks for
     *                          something only an item can have
     */
    public BlockEntry<B> register() {
        if (english == null) {
            throw DeclarationError.of(content.modid(), "the block " + content.modid() + ":" + id, "has no name",
                    "give it its English name with named(...) before register()");
        }
        if (look == null) {
            throw DeclarationError.of(content.modid(), "the block " + content.modid() + ":" + id, "has no look",
                    "say how it is drawn with look(...) before register()");
        }
        final Drops dropped = drops != null ? drops : itemFactory != null ? Drops.SELF : Drops.NONE;
        // A table written by hand may give anything, the block's own item or not, so only dropping itself needs one.
        final boolean dropsItself = dropped == Drops.SELF || dropped == Drops.SELF_WITH_CONTENTS;
        if (itemFactory == null && (dropsItself || section != null || itemLook != null)) {
            throw DeclarationError.of(content.modid(), "the block " + content.modid() + ":" + id,
                    "drops itself, sits in a creative tab or has an item look, but has no item",
                    "give it one with item(), or have it drop nothing or by a table of its own (Drops.NONE or "
                            + "Drops.HANDMADE) and take away its tab(...) and itemLook(...)");
        }
        final BlockBehaviour.Properties madeWith = properties;
        final DeferredBlock<B> block = content.blockRegister().register(id, () -> factory.apply(madeWith));
        final BiFunction<B, Item.Properties, ? extends Item> itemMade = itemFactory;
        final DeferredItem<Item> item = itemMade == null ? null
                : content.itemRegister().register(id, () -> itemMade.apply(block.get(), new Item.Properties()));
        final BlockEntry<B> entry = new BlockEntry<>(block.getId(), english, look, item,
                item == null ? null : itemLook != null ? itemLook : IItemLook.OF_BLOCK, dropped, tags, geoLook,
                withMod);
        if (section != null) {
            section.add(entry);
        }
        content.declare(entry);
        return entry;
    }
}
