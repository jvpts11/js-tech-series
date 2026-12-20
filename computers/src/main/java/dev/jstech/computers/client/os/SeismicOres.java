/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.material.ThingColours;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * How the Seismic Viewer shows an ore a survey found: its colour in the lists, the slices and the map, its name, and
 * the block that stands for it in the volume (its raw or storage block, which reads as the ore at a glance). The ores
 * the game has by their family, their deepslate kin with them; any other by its block's own colour and name.
 */
@PaletteHolder
final class SeismicOres {

    private static final Map<String, Integer> COLOURS = new HashMap<>();
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/seismic_ores",
            new Colours(0xFFC8A07A, 0xFFF2C94C, 0xFFD9814A, 0xFF3A3A3A, 0xFFD83A3A, 0xFF4FE0E0, 0xFF3ECF6A,
                    0xFF2F5BD1, 0xFFE8E2D6, 0xFF6B4A3A));

    private SeismicOres() {
    }

    /** The colour ore {@code id} is drawn in, as {@code 0xAARRGGBB}. */
    static int colour(final String id) {
        final Family family = family(id);
        final Colours c = PALETTE.get();
        return switch (family) {
            case IRON -> c.iron();
            case GOLD -> c.gold();
            case COPPER -> c.copper();
            case COAL -> c.coal();
            case REDSTONE -> c.redstone();
            case DIAMOND -> c.diamond();
            case EMERALD -> c.emerald();
            case LAPIS -> c.lapis();
            case QUARTZ -> c.quartz();
            case DEBRIS -> c.debris();
            case OTHER -> COLOURS.computeIfAbsent(id, SeismicOres::blockColour);
        };
    }

    /** The colour a block of the ground is drawn in, at a glance, as {@code 0xAARRGGBB}. */
    static int blockColour(final String id) {
        final Block block = block(id);
        return 0xFF << 24 | (block == null ? ThingColours.GREY : ThingColours.of(new ItemStack(block)));
    }

    /** The name ore {@code id} is called by. */
    static String name(final String id) {
        final TextKey key = switch (family(id)) {
            case IRON -> SeismicViewerTexts.IRON;
            case GOLD -> SeismicViewerTexts.GOLD;
            case COPPER -> SeismicViewerTexts.COPPER;
            case COAL -> SeismicViewerTexts.COAL;
            case REDSTONE -> SeismicViewerTexts.REDSTONE;
            case DIAMOND -> SeismicViewerTexts.DIAMOND;
            case EMERALD -> SeismicViewerTexts.EMERALD;
            case LAPIS -> SeismicViewerTexts.LAPIS;
            case QUARTZ -> SeismicViewerTexts.QUARTZ;
            case DEBRIS -> SeismicViewerTexts.DEBRIS;
            case OTHER -> null;
        };
        if (key != null) {
            return GameText.resolve(key);
        }
        final Block block = block(id);
        return block == null ? id : block.getName().getString();
    }

    /** The block that stands for ore {@code id} in the volume. */
    static BlockState shown(final String id) {
        final Block block = switch (family(id)) {
            case IRON -> Blocks.RAW_IRON_BLOCK;
            case GOLD -> Blocks.RAW_GOLD_BLOCK;
            case COPPER -> Blocks.RAW_COPPER_BLOCK;
            case COAL -> Blocks.COAL_BLOCK;
            case REDSTONE -> Blocks.REDSTONE_BLOCK;
            case DIAMOND -> Blocks.DIAMOND_BLOCK;
            case EMERALD -> Blocks.EMERALD_BLOCK;
            case LAPIS -> Blocks.LAPIS_BLOCK;
            case QUARTZ -> Blocks.QUARTZ_BLOCK;
            case DEBRIS -> Blocks.ANCIENT_DEBRIS;
            case OTHER -> block(id);
        };
        return block == null ? Blocks.STONE.defaultBlockState() : block.defaultBlockState();
    }

    /** The block of the ground {@code id} names, or null for one the game does not have. */
    @Nullable
    static Block block(final String id) {
        final ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null || !BuiltInRegistries.BLOCK.containsKey(key) ? null : BuiltInRegistries.BLOCK.get(key);
    }

    /* The family of the game's ores an ore's id belongs to, by its words. */
    private static Family family(final String id) {
        final String path = id.substring(id.indexOf(':') + 1);
        if (!id.startsWith("minecraft:")) {
            return Family.OTHER;
        }
        for (final Family family : Family.values()) {
            if (family != Family.OTHER && path.contains(family.word)) {
                return family;
            }
        }
        return Family.OTHER;
    }

    /* The game's ores, each by a word of its block's id. */
    private enum Family {
        IRON("iron_ore"),
        GOLD("gold_ore"),
        COPPER("copper_ore"),
        COAL("coal_ore"),
        REDSTONE("redstone_ore"),
        DIAMOND("diamond_ore"),
        EMERALD("emerald_ore"),
        LAPIS("lapis_ore"),
        QUARTZ("quartz_ore"),
        DEBRIS("ancient_debris"),
        OTHER("");

        private final String word;

        Family(final String word) {
            this.word = word;
        }
    }

    /* The game's ores' colours, as the survey's pictures draw them. */
    private record Colours(int iron, int gold, int copper, int coal, int redstone, int diamond, int emerald, int lapis,
                           int quartz, int debris) {
    }
}
