/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.motion;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.jstech.core.client.live.LiveGraphics;
import dev.jstech.core.client.live.RenderTargets;
import dev.jstech.core.motion.MotionStyles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Draws a {@link MotionStyles#GENIE} motion: the thing is drawn whole off the glass, then laid down in thin bands,
 * each carried from its row of the thing towards the place that stands for it and narrowed to that place's width. The
 * foot leads and the top follows, so the bands spread out on the way and the thing pours into its place, as a window
 * minimised into a dock does; at the end it is all there, the size of the place.
 */
public final class GenieLayer {

    /* How many bands the thing is cut into: enough that its edges curve smoothly at any size it is drawn. */
    private static final int BANDS = 48;
    /* How far ahead of the top the foot runs: the top starts once the foot is this far along, of the whole way. */
    private static final double LEAD = 0.7;

    @Nullable
    private static TextureTarget layer;

    private GenieLayer() {
    }

    /**
     * Draws what {@code paint} draws, the thing standing at ({@code x}, {@code y}), {@code w} by {@code h}, poured
     * {@code toward} of the way, from 0 (where it stands) to 1 (all in its place), into the place ({@code tx},
     * {@code ty}, {@code tw} by {@code th}); all in the coordinates of the pose in force.
     */
    public static void draw(final GuiGraphics g, final double toward, final int x, final int y, final int w,
                            final int h, final int tx, final int ty, final int tw, final int th, final Runnable paint) {
        if (toward <= 0.0 || w <= 0 || h <= 0) {
            paint.run();
            return;
        }
        if (g instanceof LiveGraphics) {
            // A picture drawn for the world has no layer to pour from: it goes down whole, as a zoom does.
            shrunk(g, toward, x, y, w, h, tx, ty, tw, th, paint);
            return;
        }
        final Matrix4f pose = new Matrix4f(g.pose().last().pose());
        final RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        g.flush();
        final TextureTarget into = sized(main.width, main.height);
        // Poured back onto what is being drawn on now, which in a remote session is the far desktop's own picture.
        final int[] bound = RenderTargets.bound();
        into.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        into.clear(Minecraft.ON_OSX);
        into.bindWrite(true);
        try {
            paint.run();
            g.flush();
        } finally {
            RenderTargets.rebind(bound);
        }
        pour(g, into, pose, toward, x, y, w, h, tx, ty, tw, th);
    }

    /* The bands laid down, each a strip of the layer stretched between its two edges' places this frame. */
    private static void pour(final GuiGraphics g, final TextureTarget from, final Matrix4f pose, final double toward,
                             final int x, final int y, final int w, final int h, final int tx, final int ty,
                             final int tw, final int th) {
        final float guiW = g.guiWidth();
        final float guiH = g.guiHeight();
        // Where the thing and its place are on the glass, through the pose they were given in.
        final float sx0 = pose.m00() * x + pose.m30();
        final float sx1 = pose.m00() * (x + w) + pose.m30();
        final float sy0 = pose.m11() * y + pose.m31();
        final float sy1 = pose.m11() * (y + h) + pose.m31();
        final float px0 = pose.m00() * tx + pose.m30();
        final float px1 = pose.m00() * (tx + tw) + pose.m30();
        final float py0 = pose.m11() * ty + pose.m31();
        final float py1 = pose.m11() * (ty + th) + pose.m31();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, from.getColorTextureId());
        final BufferBuilder quads = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX);
        final Matrix4f flat = new Matrix4f();
        final float u0 = sx0 / guiW;
        final float u1 = sx1 / guiW;
        for (int band = 0; band < BANDS; band++) {
            final double top = band / (double) BANDS;
            final double foot = (band + 1) / (double) BANDS;
            final double[] a = edge(toward, top, sx0, sx1, sy0, sy1, px0, px1, py0, py1);
            final double[] b = edge(toward, foot, sx0, sx1, sy0, sy1, px0, px1, py0, py1);
            // A texture's first row is its bottom one, so a row of the glass samples from the top down.
            final float vTop = 1.0F - (float) (sy0 + (sy1 - sy0) * top) / guiH;
            final float vFoot = 1.0F - (float) (sy0 + (sy1 - sy0) * foot) / guiH;
            quads.addVertex(flat, (float) a[0], (float) a[2], 0.0F).setUv(u0, vTop);
            quads.addVertex(flat, (float) b[0], (float) b[2], 0.0F).setUv(u0, vFoot);
            quads.addVertex(flat, (float) b[1], (float) b[2], 0.0F).setUv(u1, vFoot);
            quads.addVertex(flat, (float) a[1], (float) a[2], 0.0F).setUv(u1, vTop);
        }
        BufferUploader.drawWithShader(quads.buildOrThrow());
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
    }

    /*
     * Where the row {@code row} of the way down the thing is this frame, as its left, its right and its height on the
     * glass: the lower the row, the further along it is, so the foot reaches the place first and the top last.
     */
    private static double[] edge(final double toward, final double row, final float sx0, final float sx1,
                                 final float sy0, final float sy1, final float px0, final float px1, final float py0,
                                 final float py1) {
        final double along = smooth(Math.max(0.0, Math.min(1.0, toward * (1.0 + LEAD) - (1.0 - row) * LEAD)));
        final double fromY = sy0 + (sy1 - sy0) * row;
        final double toY = py0 + (py1 - py0) * row;
        return new double[] {sx0 + (px0 - sx0) * along, sx1 + (px1 - sx1) * along, fromY + (toY - fromY) * along};
    }

    /* Slow off and slow in: how far along a row is for how far its own time has gone. */
    private static double smooth(final double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    /* The thing drawn whole, smaller and nearer its place the further along it is. */
    private static void shrunk(final GuiGraphics g, final double toward, final int x, final int y, final int w,
                               final int h, final int tx, final int ty, final int tw, final int th,
                               final Runnable paint) {
        final double t = smooth(Math.min(1.0, toward));
        g.pose().pushPose();
        g.pose().translate((float) (x + (tx - x) * t), (float) (y + (ty - y) * t), 0);
        g.pose().scale((float) ((w + (tw - w) * t) / w), (float) ((h + (th - h) * t) / h), 1);
        g.pose().translate(-x, -y, 0);
        paint.run();
        g.pose().popPose();
    }

    private static TextureTarget sized(final int width, final int height) {
        final TextureTarget held = layer;
        if (held != null && held.width == width && held.height == height) {
            return held;
        }
        if (held != null) {
            RenderTargets.release(held);
        }
        final TextureTarget made = RenderTargets.make(width, height);
        // Squeezed bands read smoother filtered than sampled to the nearest texel.
        made.setFilterMode(GL11.GL_LINEAR);
        layer = made;
        return made;
    }
}
