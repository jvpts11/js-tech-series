/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.JsComputers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A slice of the ground as a picture on the graphics card, one pixel a block, drawn shrunk or grown to the room it is
 * given: made again only when the slice changes, so a slice of thousands of blocks costs one picture a frame.
 */
final class SeismicSliceImage {

    private final ResourceLocation name;
    @Nullable
    private DynamicTexture texture;
    private int width;
    private int height;

    private static int made;

    SeismicSliceImage(final String kind) {
        this.name = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "seismic_slice/" + kind + "_" + next());
    }

    /** Paints the picture {@code w} by {@code h}, its colours as {@code 0xAARRGGBB}, row by row. */
    void paint(final int w, final int h, final int[] colours) {
        if (w <= 0 || h <= 0 || colours.length < w * h) {
            return;
        }
        if (texture == null || width != w || height != h) {
            close();
            texture = new DynamicTexture(w, h, false);
            Minecraft.getInstance().getTextureManager().register(name, texture);
            width = w;
            height = h;
        }
        final NativeImage pixels = texture.getPixels();
        if (pixels == null) {
            return;
        }
        for (int row = 0; row < h; row++) {
            for (int col = 0; col < w; col++) {
                pixels.setPixelRGBA(col, row, abgr(colours[row * w + col]));
            }
        }
        texture.upload();
    }

    /** Whether a picture is painted. */
    boolean painted() {
        return texture != null;
    }

    /** Draws the picture over {@code w} by {@code h} at {@code x, y}. */
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        if (texture != null) {
            g.blit(name, x, y, w, h, 0, 0, width, height, width, height);
        }
    }

    /** Lets the picture go, as the window closes. */
    void close() {
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(name);
            texture = null;
        }
    }

    /* The game's pictures keep a pixel's colour red last: 0xAABBGGRR. */
    private static int abgr(final int argb) {
        return argb & (0xFF << 24 | 0xFF << 8) | (argb & 0xFF) << 16 | argb >> 16 & 0xFF;
    }

    private static synchronized int next() {
        return ++made;
    }
}
