/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorKind;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.core.client.live.LiveScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

/**
 * Draws a Holographic Monitor's picture in the air over its plinth (computers/docs/design/peripherals.md): a quarter
 * block over the emitter, as wide as the player set it and two thirds as tall, its colours in a cyan cast with every
 * third row open to the world behind, a bright rule along its top and its foot, and a sheet of light rising to it from
 * the emitter. The picture is light in the air, so from behind it reads mirrored.
 */
@PaletteHolder
final class HologramPainter {

    /** The emitter's face, in blocks over the plinth's foot. */
    static final float EMITTER = 6.0F / 16.0F;
    /** The picture's foot, a quarter block over the emitter. */
    static final float FOOT = EMITTER + 0.25F;
    /** The rules along the picture's top and foot, in blocks. */
    static final float RULE = 1.0F / 32.0F;
    /* The picture keeps the glass's shape: as wide as set, two thirds as tall. */
    private static final float TALL_PER_WIDE = (float) MonitorGlass.HEIGHT / MonitorGlass.WIDTH;
    /* Rows of light to a block of picture, every third left open. */
    private static final int ROWS_PER_BLOCK = 96;
    private static final int OPEN_EVERY = 3;
    /* The emitter's ring, in blocks across, where the sheet of light leaves the plinth. */
    private static final float EMITTER_WIDE = 12.0F / 16.0F;
    private static final float FRONT = MonitorKind.FRONT;
    /* The cast the picture takes, its rules' light, and the sheet's at the emitter and at the picture's foot. */
    private static final Palette<Light> LIGHT = Palettes.declare(JsComputers.MODID, "monitor/hologram",
            new Light(0xE6B2ECFF, 0xE682E4F5, 0x903FD6F0, 0x183FD6F0));

    private HologramPainter() {
    }

    /** How high over the plinth's foot a projection {@code width} blocks wide reaches, its top rule taken in. */
    static float reach(final int width) {
        return FOOT + width * TALL_PER_WIDE + RULE;
    }

    /**
     * Draws {@code picture} over the plinth of a monitor facing {@code facing}, {@code width} blocks wide, the pose
     * standing at the monitor block's corner.
     */
    static void draw(final PoseStack pose, final MultiBufferSource buffers, final LiveScreen picture,
                     final Direction facing, final int width) {
        if (!picture.ready()) {
            return;
        }
        final Light light = LIGHT.get();
        final float wide = width * FRONT;
        final float tall = width * TALL_PER_WIDE * FRONT;
        pose.pushPose();
        // As a monitor's face is laid out: units across the front as it is seen, from the top left, down and right;
        // here in the plinth's middle, the picture's top left over its right side as the front is seen.
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        pose.translate(-0.5F, 0.0F, -0.5F);
        pose.translate(0.5F + width / 2.0F, FOOT + width * TALL_PER_WIDE, 0.5F);
        pose.scale(-1.0F / FRONT, -1.0F / FRONT, 1.0F);
        final Matrix4f at = pose.last().pose();
        rows(buffers.getBuffer(RenderType.text(picture.texture())), at, wide, tall, light.cast());
        final VertexConsumer glow = buffers.getBuffer(RenderType.debugQuads());
        final float rule = RULE * FRONT;
        band(glow, at, 0, -rule, wide, 0, light.rule(), light.rule());
        band(glow, at, 0, tall, wide, tall + rule, light.rule(), light.rule());
        // The sheet of light, from the emitter's ring up to the picture's whole foot.
        final float emitterLeft = (wide - EMITTER_WIDE * FRONT) / 2;
        final float emitterY = tall + (FOOT - EMITTER) * FRONT;
        glow.addVertex(at, 0, tall + rule, 0).setColor(light.sheetTop());
        glow.addVertex(at, emitterLeft, emitterY, 0).setColor(light.sheetFoot());
        glow.addVertex(at, wide - emitterLeft, emitterY, 0).setColor(light.sheetFoot());
        glow.addVertex(at, wide, tall + rule, 0).setColor(light.sheetTop());
        pose.popPose();
    }

    /* The picture in rows, every third open, each row a quad seen from the front and one seen from behind. */
    private static void rows(final VertexConsumer quad, final Matrix4f at, final float wide, final float tall,
                             final int cast) {
        final int rows = Math.max(OPEN_EVERY, Math.round(tall / FRONT * ROWS_PER_BLOCK));
        final float rowTall = tall / rows;
        for (int row = 0; row < rows; row++) {
            if (row % OPEN_EVERY == OPEN_EVERY - 1) {
                continue;
            }
            final float y0 = row * rowTall;
            final float y1 = y0 + rowTall;
            // The texture's top row is the picture's top.
            final float v0 = 1.0F - (float) row / rows;
            final float v1 = 1.0F - (float) (row + 1) / rows;
            vertex(quad, at, 0, y0, 0.0F, v0, cast);
            vertex(quad, at, 0, y1, 0.0F, v1, cast);
            vertex(quad, at, wide, y1, 1.0F, v1, cast);
            vertex(quad, at, wide, y0, 1.0F, v0, cast);
            vertex(quad, at, 0, y0, 0.0F, v0, cast);
            vertex(quad, at, wide, y0, 1.0F, v0, cast);
            vertex(quad, at, wide, y1, 1.0F, v1, cast);
            vertex(quad, at, 0, y1, 0.0F, v1, cast);
        }
    }

    private static void vertex(final VertexConsumer quad, final Matrix4f at, final float x, final float y,
                               final float u, final float v, final int colour) {
        quad.addVertex(at, x, y, 0.0F).setColor(colour).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }

    /* A band of light from (x0, y0) to (x1, y1), its top in one colour and its foot in another. */
    private static void band(final VertexConsumer glow, final Matrix4f at, final float x0, final float y0,
                             final float x1, final float y1, final int top, final int foot) {
        glow.addVertex(at, x0, y0, 0).setColor(top);
        glow.addVertex(at, x0, y1, 0).setColor(foot);
        glow.addVertex(at, x1, y1, 0).setColor(foot);
        glow.addVertex(at, x1, y0, 0).setColor(top);
    }

    /** A hologram's light, each as 0xAARRGGBB. */
    private record Light(int cast, int rule, int sheetFoot, int sheetTop) {
    }
}
