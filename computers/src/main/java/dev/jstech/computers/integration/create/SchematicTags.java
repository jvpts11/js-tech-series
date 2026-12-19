/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.autodeck.AdkDrawing;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * An AutodeckCAD drawing as a structure the game saves, which is what a Create schematic is: its size, the blocks it
 * uses, each block's place from the drawing's low corner, and the version of the game that wrote it. It needs no Create
 * to make, so the window writes it into the player's schematics folder and the server into Create's uploads alike.
 */
public final class SchematicTags {

    /** The extension Create's schematics have. */
    public static final String EXTENSION = ".nbt";

    private SchematicTags() {
    }

    /** The structure {@code drawing} is, its blocks moved so its low corner is the origin. */
    public static CompoundTag of(final AdkDrawing drawing) {
        final int[] box = drawing.bounds();
        final CompoundTag tag = new CompoundTag();
        tag.put("size", ints(box[3] - box[0] + 1, box[4] - box[1] + 1, box[5] - box[2] + 1));
        final ListTag palette = new ListTag();
        final List<String> kinds = drawing.blocks();
        for (final String kind : kinds) {
            palette.add(NbtUtils.writeBlockState(blockOf(kind).defaultBlockState()));
        }
        tag.put("palette", palette);
        final ListTag blocks = new ListTag();
        for (final Map.Entry<Integer, Integer> cell : drawing.cells().entrySet()) {
            final CompoundTag block = new CompoundTag();
            block.put("pos", ints(AdkDrawing.xOf(cell.getKey()) - box[0], AdkDrawing.yOf(cell.getKey()) - box[1],
                    AdkDrawing.zOf(cell.getKey()) - box[2]));
            block.putInt("state", cell.getValue());
            blocks.add(block);
        }
        tag.put("blocks", blocks);
        tag.put("entities", new ListTag());
        tag.putInt("DataVersion", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
        return tag;
    }

    /** A file name for {@code name}, kept to letters, digits, hyphens and underscores, with the extension. */
    public static String fileName(final String name) {
        final String clean = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]+", "_").replaceAll("^_+|_+$", "");
        return (clean.isEmpty() ? "drawing" : clean) + EXTENSION;
    }

    private static Block blockOf(final String id) {
        final ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(key);
    }

    private static ListTag ints(final int x, final int y, final int z) {
        final ListTag list = new ListTag();
        list.add(IntTag.valueOf(x));
        list.add(IntTag.valueOf(y));
        list.add(IntTag.valueOf(z));
        return list;
    }
}
