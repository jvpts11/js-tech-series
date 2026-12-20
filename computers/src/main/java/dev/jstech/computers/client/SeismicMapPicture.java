/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.seismic.SeismicMapData;
import dev.jstech.core.client.material.ThingColours;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * A Seismic Map's picture on the graphics card (computers/docs/design/servers-and-racks.md): the parchment, the rock
 * in its speckled brown, each ore in its colour, a grid line every eight blocks; made once for each map's content and
 * shared by the screen that reads it, the hand that holds it and the frame that hangs it.
 */
@PaletteHolder
public final class SeismicMapPicture {

    /** How many pixels a block of the map takes in its picture, so the grid lines sit between blocks. */
    public static final int PIXELS = 2;
    private static final int OPAQUE = 0xFF << 24;
    private static final int GRID = 8;
    /* The bands are a twenty-eighth of the picture each, as the printed map draws them. */
    private static final int BANDS = 28;
    private static final int MOST_KEPT = 16;
    private static final Map<String, ResourceLocation> KEPT = new LinkedHashMap<>();
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "item/seismic_map",
            new Colours(0xFFD8C69A, 0xFF7A6440, 0xFFC9B07A, 0xFFA79068, 0xFF9B845E, 0xFFB49A6A, 0xFF3A2C18,
                    0xFFE8E2D0, 0xFFC8C0A8));
    private static int made;

    private SeismicMapPicture() {
    }

    /** The map's colours. */
    public static Colours colours() {
        return PALETTE.get();
    }

    /** The picture of {@code map}, made the first time it is asked for; the oldest let go past a few. */
    public static synchronized ResourceLocation of(final SeismicMapData map) {
        final String key = map.encode();
        final ResourceLocation kept = KEPT.get(key);
        if (kept != null) {
            return kept;
        }
        final ResourceLocation name = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "seismic_map/" + (++made));
        Minecraft.getInstance().getTextureManager().register(name, picture(map));
        KEPT.put(key, name);
        if (KEPT.size() > MOST_KEPT) {
            final String oldest = KEPT.keySet().iterator().next();
            Minecraft.getInstance().getTextureManager().release(KEPT.remove(oldest));
        }
        return name;
    }

    /** The colour ore {@code id} is drawn in on a map, as {@code 0xAARRGGBB}. */
    public static int oreColour(final String id) {
        final ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null || !BuiltInRegistries.BLOCK.containsKey(key)) {
            return OPAQUE | ThingColours.GREY;
        }
        return OPAQUE | ThingColours.of(new ItemStack(BuiltInRegistries.BLOCK.get(key)));
    }

    /** How many pixels wide each of the parchment's and the sheet's bands is around a map of {@code side} blocks. */
    public static int band(final int side) {
        return Math.max(2, side * PIXELS / BANDS);
    }

    /** The picture's whole size in pixels, its bands included, for a map of {@code side} blocks. */
    public static int size(final int side) {
        return side * PIXELS + 4 * band(side);
    }

    /*
     * The picture itself: the parchment with its edge, the sheet inside it, then a pixel square a block, the rock
     * speckled, the ores coloured, the grid over them.
     */
    private static DynamicTexture picture(final SeismicMapData map) {
        final Colours c = PALETTE.get();
        final int band = band(map.side());
        final int size = size(map.side());
        final DynamicTexture texture = new DynamicTexture(size, size, false);
        final NativeImage pixels = texture.getPixels();
        if (pixels == null) {
            return texture;
        }
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                final int in = Math.min(Math.min(x, y), Math.min(size - 1 - x, size - 1 - y));
                pixels.setPixelRGBA(x, y, abgr(in == 0 ? c.edge() : in < band ? c.parchment() : c.sheet()));
            }
        }
        final int inset = 2 * band;
        for (int dz = 0; dz < map.side(); dz++) {
            for (int dx = 0; dx < map.side(); dx++) {
                final int kind = map.kindAt(dx, dz);
                final int rock = (dx * 3 + dz * 5) % 7 == 0 ? c.speck() : c.rock();
                final int colour = kind < 0 || kind >= map.kinds().size() ? rock : oreColour(map.kinds().get(kind));
                for (int py = 0; py < PIXELS; py++) {
                    for (int px = 0; px < PIXELS; px++) {
                        final boolean grid = (dx % GRID == 0 && px == 0) || (dz % GRID == 0 && py == 0);
                        pixels.setPixelRGBA(inset + dx * PIXELS + px, inset + dz * PIXELS + py,
                                abgr(grid && kind < 0 ? c.grid() : colour));
                    }
                }
            }
        }
        texture.upload();
        return texture;
    }

    private static int abgr(final int argb) {
        return argb & (0xFF << 24 | 0xFF << 8) | (argb & 0xFF) << 16 | argb >> 16 & 0xFF;
    }

    /** The map's colours: the parchment and its edge, the sheet, the rock and its specks, the grid and the words. */
    public record Colours(int parchment, int edge, int sheet, int rock, int speck, int grid, int ink, int title,
                          int subtitle) {
    }
}
