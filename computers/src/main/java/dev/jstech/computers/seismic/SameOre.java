/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import java.util.Comparator;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Which ore a block of the ground is, whatever rock it lies in: tin in stone, tin in deepslate and another mod's tin
 * are one tin. What says so is the tag every mod's ores share, {@code c:ores/tin}, and the ore goes by the plainest
 * of the blocks in it, so a survey counts and names it once.
 */
public final class SameOre {

    private static final String COMMON = "c";
    private static final String ORES = "ores/";

    private SameOre() {
    }

    /** The id the ore {@code block} is counted by: its own when no tag says it is the same as another. */
    public static String idOf(final Block block) {
        return block.builtInRegistryHolder().tags().filter(SameOre::namesAnOre)
                .min(Comparator.comparing(TagKey::location))
                .flatMap(BuiltInRegistries.BLOCK::getTag).map(SameOre::plainest)
                .orElseGet(() -> id(block));
    }

    private static boolean namesAnOre(final TagKey<Block> tag) {
        return COMMON.equals(tag.location().getNamespace()) && tag.location().getPath().startsWith(ORES);
    }

    /* The block with the shortest name, "tin_ore" before "deepslate_tin_ore"; of two as short, the first by its id. */
    private static String plainest(final HolderSet.Named<Block> ores) {
        return ores.stream().map(ore -> id(ore.value())).min(Comparator
                .comparingInt((String id) -> id.length() - id.indexOf(':')).thenComparing(Comparator.naturalOrder()))
                .orElse("");
    }

    private static String id(final Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }
}
