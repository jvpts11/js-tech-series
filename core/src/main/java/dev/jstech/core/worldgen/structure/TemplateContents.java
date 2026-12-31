/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.worldgen.structure;

import dev.jstech.core.bigblock.AbstractBigBlock;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * What a structure template holds, read once from what it saves: its big blocks, and which of its places hold a block
 * at all. The game keeps both to itself, and working either out anew would go over the whole template each time.
 */
final class TemplateContents {

    private final List<Block> bigBlocks;
    private final BitSet held;
    private final Vec3i size;

    private static final String NAME = "Name";
    /* By the template itself, so a template read again on a reload, a new one, is read again too. */
    private static final Map<StructureTemplate, TemplateContents> READ =
            Collections.synchronizedMap(new WeakHashMap<>());

    private TemplateContents(final List<Block> bigBlocks, final BitSet held, final Vec3i size) {
        this.bigBlocks = List.copyOf(bigBlocks);
        this.held = held;
        this.size = size;
    }

    /** What {@code template} holds. */
    static TemplateContents of(final StructureTemplate template) {
        return READ.computeIfAbsent(template, TemplateContents::read);
    }

    /** The big blocks it holds, by its palette. */
    List<Block> bigBlocks() {
        return this.bigBlocks;
    }

    /** Whether the template holds a block, and no air, at that place of its own, as it was saved. */
    boolean holds(final BlockPos place) {
        return place.getX() >= 0 && place.getY() >= 0 && place.getZ() >= 0 && place.getX() < this.size.getX()
                && place.getY() < this.size.getY() && place.getZ() < this.size.getZ()
                && this.held.get(index(this.size, place.getX(), place.getY(), place.getZ()));
    }

    private static TemplateContents read(final StructureTemplate template) {
        final CompoundTag saved = template.save(new CompoundTag());
        // A template of several palettes holds the same places in each, so the first says which are held.
        final ListTag palette = saved.contains(StructureTemplate.PALETTE_LIST_TAG, Tag.TAG_LIST)
                ? saved.getList(StructureTemplate.PALETTE_LIST_TAG, Tag.TAG_LIST).getList(0)
                : saved.getList(StructureTemplate.PALETTE_TAG, Tag.TAG_COMPOUND);
        final Set<Block> big = new HashSet<>();
        final List<Block> inOrder = new ArrayList<>();
        final BitSet empty = new BitSet();
        for (int i = 0; i < palette.size(); i++) {
            final ResourceLocation name = ResourceLocation.tryParse(palette.getCompound(i).getString(NAME));
            final Block block = name == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(name);
            if (block instanceof AbstractBigBlock && big.add(block)) {
                inOrder.add(block);
            }
            final BlockState state = block.defaultBlockState();
            if (state.isAir() || state.is(Blocks.STRUCTURE_VOID)) {
                empty.set(i);
            }
        }
        final Vec3i size = template.getSize();
        final BitSet held = new BitSet(size.getX() * size.getY() * size.getZ());
        for (final Tag entry : saved.getList(StructureTemplate.BLOCKS_TAG, Tag.TAG_COMPOUND)) {
            final CompoundTag placed = (CompoundTag) entry;
            final ListTag at = placed.getList(StructureTemplate.BLOCK_TAG_POS, Tag.TAG_INT);
            if (!empty.get(placed.getInt(StructureTemplate.BLOCK_TAG_STATE))) {
                held.set(index(size, at.getInt(0), at.getInt(1), at.getInt(2)));
            }
        }
        return new TemplateContents(inOrder, held, size);
    }

    private static int index(final Vec3i size, final int x, final int y, final int z) {
        return (y * size.getZ() + z) * size.getX() + x;
    }
}
