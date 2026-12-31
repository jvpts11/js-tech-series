/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Whether a wallpaper is light where the desktop's icons stand, so their names are written dark on a light picture and
 * white on any other (computers/docs/design/interface.md). Each picture is read once and kept until the game reads its
 * resources again.
 */
final class WallpaperTone {

    private static final Map<Place, Boolean> LIGHT = new HashMap<>();
    /* The resources the pictures were read from: other ones may hold others. */
    private static ResourceManager readFrom;
    /* The share of the picture's width the icons stand on, from their side, and how far apart it is looked at. */
    private static final double ICONS_SHARE = 0.3;
    /* How far down the right side the icons mostly reach: one column of them, kept short of the foot. */
    private static final double RIGHT_COLUMN = 0.55;
    private static final int STEP = 6;
    /* How light a picture is, out of 255, before white is lost on it. */
    private static final double LIGHT_FROM = 165.0;

    private WallpaperTone() {
    }

    /**
     * Whether the picture at {@code picture} is light under the icons, which stand at its left or, with {@code right},
     * down its right side; false for one that cannot be read.
     */
    static boolean light(final ResourceLocation picture, final boolean right) {
        final ResourceManager resources = Minecraft.getInstance().getResourceManager();
        if (readFrom != resources) {
            readFrom = resources;
            LIGHT.clear();
        }
        return LIGHT.computeIfAbsent(new Place(picture, right), at -> read(resources, at));
    }

    private static boolean read(final ResourceManager resources, final Place place) {
        try (InputStream in = resources.open(place.picture()); NativeImage image = NativeImage.read(in)) {
            final int from = place.right() ? (int) (image.getWidth() * (1.0 - ICONS_SHARE)) : 0;
            final double down = image.getHeight() * (place.right() ? RIGHT_COLUMN : 1.0);
            double sum = 0.0;
            int looked = 0;
            for (int x = 0; x < image.getWidth() * ICONS_SHARE; x += STEP) {
                for (int y = 0; y < down; y += STEP) {
                    // The game keeps a pixel's red in its lowest byte and its blue in the third.
                    final int pixel = image.getPixelRGBA(Math.min(image.getWidth() - 1, from + x), y);
                    sum += 0.299 * (pixel & 0xFF) + 0.587 * (pixel >> 8 & 0xFF) + 0.114 * (pixel >> 16 & 0xFF);
                    looked++;
                }
            }
            return looked > 0 && sum / looked >= LIGHT_FROM;
        } catch (final IOException unreadable) {
            return false;
        }
    }

    /* A picture and the side of it the icons stand on. */
    private record Place(ResourceLocation picture, boolean right) {
    }
}
