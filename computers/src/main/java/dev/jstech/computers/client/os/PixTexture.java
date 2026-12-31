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
import dev.jstech.computers.os.fs.ColourPicture;
import dev.jstech.computers.os.fs.PixImage;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

/**
 * A drawing kept as a texture of the game, for one drawn frame after frame. Whoever makes one lets go of it.
 *
 * @param id     the texture
 * @param width  the drawing's own width, in its own dots
 * @param height its height
 */
public record PixTexture(ResourceLocation id, int width, int height) {

    private static int next;

    /** The texture of {@code image}, under a name nobody else has. */
    public static PixTexture of(final PixImage image) {
        return of(image.width(), image.height(), at -> {
            final int index = image.get(at % image.width(), at / image.width());
            return PixImage.isTransparent(index) ? 0 : PixImage.colourOf(index);
        });
    }

    /** The texture of a picture with colours of its own. */
    public static PixTexture of(final ColourPicture image) {
        return of(image.width(), image.height(), at -> image.argb()[at]);
    }

    private static PixTexture of(final int width, final int height, final IntUnaryOperator dots) {
        final NativeImage pixels = new NativeImage(width, height, true);
        for (int at = 0; at < width * height; at++) {
            pixels.setPixelRGBA(at % width, at / width, FastColor.ABGR32.fromArgb32(dots.applyAsInt(at)));
        }
        final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "drawing/" + next++);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(pixels));
        return new PixTexture(id, width, height);
    }

    /** Draws it whole into a box. */
    public void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        g.blit(id, x, y, w, h, 0.0F, 0.0F, width, height, width, height);
    }

    /** Covers a box with it, one copy beside another from the corner at {@code (fromX, fromY)}, a dot to a pixel. */
    public void tile(final GuiGraphics g, final int x, final int y, final int w, final int h, final int fromX,
                     final int fromY) {
        // The texture goes round past its own edge, so one drawing covers it all.
        g.blit(id, x, y, w, h, Math.floorMod(x - fromX, width), Math.floorMod(y - fromY, height), w, h, width, height);
    }

    /** Lets go of the texture. */
    public void release() {
        Minecraft.getInstance().getTextureManager().release(id);
    }
}
