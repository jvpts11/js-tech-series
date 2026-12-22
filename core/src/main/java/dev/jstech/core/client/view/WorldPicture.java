/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.view;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.core.client.live.RenderTargets;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.GameRenderer;
import org.jetbrains.annotations.Nullable;

/**
 * The player's own view drawn once more at any size, by the game's own drawing: what a camera takes, sharper than the
 * window it is looked at in. The weather, the clouds and whatever other mods draw in the world are in it; the hand,
 * the HUD and the outline of the block looked at are not.
 *
 * <p>Taken between frames, from {@code RenderFrameEvent.Post}, never while a frame is drawn. It takes as long as a
 * frame of that size does and is read back at once, so it is for a picture, never for a video.
 */
public final class WorldPicture {

    private static boolean taking;

    private WorldPicture() {
    }

    /** Whether one is being drawn now, for what answers the world being drawn as if it were the player's window. */
    public static boolean taking() {
        return taking;
    }

    /**
     * Whether one of {@code width} by {@code height} can be taken: not with a shader mod loaded, whose own pictures
     * are of the window's size, nor larger than the graphics card draws.
     */
    public static boolean available(final int width, final int height) {
        return WorldViews.available() && Math.max(width, height) <= RenderSystem.maxSupportedTextureSize();
    }

    /**
     * The player's view, {@code width} by {@code height} pixels; null where there is no world to see. Whoever asks for
     * it closes it.
     *
     * @param zoom how near: the cotangent of half the angle it sees from its foot to its top, as a projection has it
     */
    @Nullable
    public static NativeImage take(final int width, final int height, final float zoom) {
        final Minecraft game = Minecraft.getInstance();
        if (game.level == null || game.player == null || taking || !available(width, height)) {
            return null;
        }
        final Window window = game.getWindow();
        final int windowWidth = window.getWidth();
        final int windowHeight = window.getHeight();
        final GameRenderer renderer = game.gameRenderer;
        final RenderTarget shown = game.getMainRenderTarget();
        final TextureTarget picture = RenderTargets.make(width, height);
        // Fabulous graphics draws clear land on pictures of the window's size: without it, all goes on this one.
        final boolean fabulous = game.options.graphicsMode().get() == GraphicsStatus.FABULOUS;
        taking = true;
        try {
            game.mainRenderTarget = picture;
            window.setWidth(width);
            window.setHeight(height);
            // The game's panorama mode: a square angle that the zoom then makes the one asked for, and no outlines.
            renderer.setPanoramicMode(true);
            if (fabulous) {
                game.levelRenderer.graphicsChanged();
            }
            picture.bindWrite(true);
            renderer.renderZoomed(zoom, 0.0F, 0.0F);
            return Screenshot.takeScreenshot(picture);
        } finally {
            taking = false;
            renderer.setPanoramicMode(false);
            renderer.setRenderBlockOutline(true);
            renderer.setRenderHand(true);
            window.setWidth(windowWidth);
            window.setHeight(windowHeight);
            game.mainRenderTarget = shown;
            if (fabulous) {
                game.levelRenderer.graphicsChanged();
            }
            RenderTargets.release(picture);
            shown.bindWrite(true);
        }
    }
}
