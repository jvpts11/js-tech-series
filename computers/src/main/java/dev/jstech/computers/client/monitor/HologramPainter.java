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
import dev.jstech.computers.gui.HoloMotion;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.core.client.live.LiveScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.Random;
import net.minecraft.Util;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Draws a Holographic Monitor's picture in the air over its plinth (computers/docs/design/peripherals.md): a quarter
 * block over the emitter, as wide as the player set it and two thirds as tall, its colours in a faint cyan cast. It
 * moves as light does ({@link HoloMotion}): fine lines drift down it, a band of light goes through it, its rules along
 * the top and the foot breathe, a tear comes and goes, and motes rise to it from the emitter's rings through a sheet
 * of light. The picture is light in the air, so from behind it reads mirrored.
 */
@PaletteHolder
final class HologramPainter {

    /** The emitter's face, in blocks over the plinth's foot. */
    static final float EMITTER = 6.0F / 16.0F;
    /** The picture's foot, a quarter block over the emitter. */
    static final float FOOT = EMITTER + 0.25F;
    /** The rules along the picture's top and foot, in blocks. */
    static final float RULE = 1.0F / 48.0F;
    /* The picture keeps the glass's shape: as wide as set, two thirds as tall. */
    private static final float TALL_PER_WIDE = (float) MonitorGlass.HEIGHT / MonitorGlass.WIDTH;
    /* The fine lines: how many there are to a block of picture, and how much of the room between two each covers. */
    private static final int LINES_PER_BLOCK = 75;
    private static final float LINE = 0.25F;
    /* How far away, in blocks, the lines and the motes begin to fade and are gone, before they would shimmer. */
    private static final float NEAR = 7.0F;
    private static final float FAR = 20.0F;
    /* The band of light: how far its trail reaches and how sharp its front is, in shares of the picture's height. */
    private static final float TRAIL = 0.20F;
    private static final float EDGE = 0.012F;
    /* Where the glow at the picture's foot begins, and how far the rules' own reaches past the picture, in blocks. */
    private static final float GLOW_FROM = 0.80F;
    private static final float HALO = 0.045F;
    /* The emitter's ring, in blocks across, where the sheet of light leaves the plinth. */
    private static final float EMITTER_WIDE = 12.0F / 16.0F;
    private static final int RING_SIDES = 24;
    private static final float RING = 0.012F;
    /* Each layer of light stands a hair nearer to whoever looks than the one it lies on. */
    private static final float LAYER = 0.003F;
    private static final float FRONT = MonitorKind.FRONT;
    private static final int ALPHA = 24;
    private static final int FULL = 0xFF;
    /* The motes: where across the emitter each rises, where in its rise it began, its size and how bright it is. */
    private static final int MOTES = 46;
    private static final float[][] MOTE = motes();
    private static final Palette<Light> LIGHT = Palettes.declare(JsComputers.MODID, "monitor/hologram",
            new Light(0xE6E9FFFF, 0xF282E4F5, 0x5C3FD6F0, 0x3C3FD6F0, 0x1A000000, 0xFF7DF0FF, 0xFF63E6F0,
                    0xFF3FD6F0));

    private HologramPainter() {
    }

    /** How high over the plinth's foot a projection {@code width} blocks wide reaches, its top rule taken in. */
    static float reach(final int width) {
        return FOOT + width * TALL_PER_WIDE + RULE + HALO;
    }

    /**
     * Draws {@code picture} over the plinth of a monitor facing {@code facing}, {@code width} blocks wide, the pose
     * standing at the monitor block's corner.
     *
     * @param where    the monitor's block, so that two side by side do not move together
     * @param distance how far away whoever looks is, in blocks
     */
    static void draw(final PoseStack pose, final MultiBufferSource buffers, final LiveScreen picture,
                     final Direction facing, final int width, final BlockPos where, final double distance) {
        if (!picture.ready()) {
            return;
        }
        final Light light = LIGHT.get();
        final HoloMotion now = HoloMotion.at(Util.getMillis(), where.hashCode() * 977);
        final float clear = Math.clamp((FAR - (float) distance) / (FAR - NEAR), 0.0F, 1.0F);
        final float wide = width * FRONT;
        final float tall = width * TALL_PER_WIDE * FRONT;
        pose.pushPose();
        // As a monitor's face is laid out: units across the front as it is seen, from the top left, down and right;
        // here in the plinth's middle, the picture's top left over its right side as the front is seen.
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        if (clear > 0) {
            rings(buffers.getBuffer(RenderType.debugQuads()), pose.last().pose(), now, light, clear);
        }
        pose.translate(width / 2.0F, FOOT + width * TALL_PER_WIDE, 0.0F);
        pose.scale(-1.0F / FRONT, -1.0F / FRONT, 1.0F);
        final Matrix4f at = pose.last().pose();
        picture(buffers.getBuffer(RenderType.text(picture.texture())), at, wide, tall, now, light);
        final Pen pen = new Pen(buffers.getBuffer(RenderType.debugQuads()), at, towards(at, wide, tall));
        if (clear > 0) {
            lines(pen, wide, tall, now, faded(light.line(), clear));
        }
        glow(pen, wide, tall, now, light);
        rules(pen, wide, tall, now, light);
        sheet(pen, wide, tall, now, light, clear);
        pose.popPose();
    }

    /* The picture whole, or in strips while it tears, some of them to a side; seen from the front and from behind. */
    private static void picture(final VertexConsumer quad, final Matrix4f at, final float wide, final float tall,
                                final HoloMotion now, final Light light) {
        final int cast = lit(light.cast(), 0.982 * now.flicker());
        if (!now.torn()) {
            strip(quad, at, wide, tall, 0.0F, 1.0F, 0.0F, cast);
            return;
        }
        for (int i = 0; i < HoloMotion.STRIPS; i++) {
            strip(quad, at, wide, tall, (float) i / HoloMotion.STRIPS, (float) (i + 1) / HoloMotion.STRIPS,
                    (float) now.tear(i) * wide, cast);
        }
    }

    private static void strip(final VertexConsumer quad, final Matrix4f at, final float wide, final float tall,
                              final float from, final float to, final float aside, final int cast) {
        final float x0 = aside;
        final float x1 = wide + aside;
        final float y0 = from * tall;
        final float y1 = to * tall;
        // The texture's top row is the picture's top.
        final float v0 = 1.0F - from;
        final float v1 = 1.0F - to;
        vertex(quad, at, x0, y0, 0.0F, v0, cast);
        vertex(quad, at, x0, y1, 0.0F, v1, cast);
        vertex(quad, at, x1, y1, 1.0F, v1, cast);
        vertex(quad, at, x1, y0, 1.0F, v0, cast);
        vertex(quad, at, x0, y0, 0.0F, v0, cast);
        vertex(quad, at, x1, y0, 1.0F, v0, cast);
        vertex(quad, at, x1, y1, 1.0F, v1, cast);
        vertex(quad, at, x0, y1, 0.0F, v1, cast);
    }

    private static void vertex(final VertexConsumer quad, final Matrix4f at, final float x, final float y,
                               final float u, final float v, final int colour) {
        quad.addVertex(at, x, y, 0.0F).setColor(colour).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }

    /* The fine lines, a shade darker than the picture and never enough to hide a letter. */
    private static void lines(final Pen pen, final float wide, final float tall, final HoloMotion now,
                              final int colour) {
        final float pitch = FRONT / LINES_PER_BLOCK;
        final int count = Math.round(tall / pitch);
        for (int i = -1; i < count; i++) {
            final float top = (i + (float) now.drift()) * pitch;
            pen.band(1, 0, Math.max(0, top), wide, Math.min(tall, top + pitch * LINE), colour, colour);
        }
    }

    /* The glow at the foot, and the band of light on its way down with its trail behind it. */
    private static void glow(final Pen pen, final float wide, final float tall, final HoloMotion now,
                             final Light light) {
        pen.band(2, 0, tall * GLOW_FROM, wide, tall, faded(light.band(), 0), faded(light.band(), now.foot()));
        final float front = (float) now.sweep() * tall;
        final int strong = faded(light.band(), 0.16);
        final int gone = faded(light.band(), 0);
        pen.fade(3, 0, front - TRAIL * tall, wide, front, gone, strong, tall);
        pen.fade(3, 0, front, wide, front + EDGE * tall, strong, gone, tall);
    }

    /* The two bright rules and the faint sides, each with its light spilling out past the picture. */
    private static void rules(final Pen pen, final float wide, final float tall, final HoloMotion now,
                              final Light light) {
        final float rule = RULE * FRONT;
        final float halo = HALO * FRONT;
        final int bright = lit(light.rule(), now.pulse());
        final int spill = faded(light.band(), 0.34 * now.pulse());
        final int gone = faded(light.band(), 0);
        pen.band(3, 0, -rule, wide, 0, bright, bright);
        pen.band(3, 0, tall, wide, tall + rule, bright, bright);
        pen.band(0, 0, -rule - halo, wide, -rule, gone, spill);
        pen.band(0, 0, tall + rule, wide, tall + rule + halo, spill, gone);
        final int side = faded(light.band(), 0.30);
        pen.across(0, -halo, 0, 0, tall, gone, side);
        pen.across(0, wide, 0, wide + halo, tall, side, gone);
    }

    /* The sheet of light, from the emitter's ring up to the picture's whole foot, and what rises in it. */
    private static void sheet(final Pen pen, final float wide, final float tall, final HoloMotion now,
                              final Light light, final float clear) {
        final float foot = tall + RULE * FRONT;
        final float emitter = tall + (FOOT - EMITTER) * FRONT;
        final float middle = wide / 2;
        final float half = EMITTER_WIDE * FRONT / 2;
        pen.quad(0, 0, foot, light.sheetTop(), middle - half, emitter, light.sheetFoot(), middle + half, emitter,
                light.sheetFoot(), wide, foot, light.sheetTop());
        if (clear <= 0) {
            return;
        }
        for (final float[] mote : MOTE) {
            final float size = mote[2] * FRONT / 224;
            final float up = (float) now.rise(mote[1], mote[2] > 1 ? 2 : 1);
            final float x = middle + mote[0] * (half + (middle - half) * up);
            final float y = emitter + (foot - emitter) * up;
            final int colour = faded(light.mote(), 0.75 * mote[3] * Math.sin(Math.PI * up) * clear);
            pen.band(1, x, y, x + size, y + size, colour, colour);
        }
    }

    /* The rings that leave the middle of the emitter, lying on it, in the pose of the plinth's middle. */
    private static void rings(final VertexConsumer glow, final Matrix4f at, final HoloMotion now, final Light light,
                              final float clear) {
        for (int which = 0; which < 2; which++) {
            final double out = now.ring(which);
            final float inner = (float) (EMITTER_WIDE / 2 * (0.25 + 0.70 * out));
            final float outer = inner + RING;
            final int colour = faded(light.ring(), 0.66 * (1 - out) * clear);
            for (int i = 0; i < RING_SIDES; i++) {
                final double from = 2 * Math.PI * i / RING_SIDES;
                final double to = 2 * Math.PI * (i + 1) / RING_SIDES;
                onEmitter(glow, at, from, inner, colour);
                onEmitter(glow, at, to, inner, colour);
                onEmitter(glow, at, to, outer, colour);
                onEmitter(glow, at, from, outer, colour);
            }
        }
    }

    private static void onEmitter(final VertexConsumer glow, final Matrix4f at, final double angle, final float far,
                                  final int colour) {
        glow.addVertex(at, (float) Math.cos(angle) * far, EMITTER + 2 * LAYER, (float) Math.sin(angle) * far)
                .setColor(colour);
    }

    /* On which side of the picture whoever looks is, 1 or -1 along its own depth: the pose has the eye at 0. */
    private static float towards(final Matrix4f at, final float wide, final float tall) {
        final Vector3f middle = at.transformPosition(new Vector3f(wide / 2, tall / 2, 0));
        final Vector3f out = at.transformDirection(new Vector3f(0, 0, 1));
        return middle.dot(out) < 0 ? 1 : -1;
    }

    /* A colour with that much of its own strength left. */
    private static int faded(final int colour, final double share) {
        final int alpha = (int) Math.round((colour >>> ALPHA) * Math.clamp(share, 0.0, 1.0));
        return alpha << ALPHA | colour & ~(FULL << ALPHA);
    }

    /* A colour as strong as it is and that much as bright. */
    private static int lit(final int colour, final double share) {
        int out = colour & FULL << ALPHA;
        for (int shift = 0; shift < ALPHA; shift += 8) {
            out |= Math.min(FULL, (int) Math.round((colour >>> shift & FULL) * share)) << shift;
        }
        return out;
    }

    private static float[][] motes() {
        final Random random = new Random(4);
        final float[][] out = new float[MOTES][];
        for (int i = 0; i < MOTES; i++) {
            out[i] = new float[] {random.nextFloat() * 1.88F - 0.94F, random.nextFloat(),
                    random.nextInt(3) == 0 ? 2 : 1, 0.5F + random.nextFloat() / 2};
        }
        return out;
    }

    /** What draws the light: bands of it on the picture's plane, each layer nearer to the eye than the one before. */
    private record Pen(VertexConsumer glow, Matrix4f at, float towards) {

        /** A band from (x0, y0) to (x1, y1), its top in one colour and its foot in another. */
        void band(final int layer, final float x0, final float y0, final float x1, final float y1, final int top,
                  final int foot) {
            if (y1 > y0) {
                this.quad(layer, x0, y0, top, x0, y1, foot, x1, y1, foot, x1, y0, top);
            }
        }

        /** The same from side to side. */
        void across(final int layer, final float x0, final float y0, final float x1, final float y1, final int left,
                    final int right) {
            this.quad(layer, x0, y0, left, x0, y1, left, x1, y1, right, x1, y0, right);
        }

        /** A band cut where the picture, {@code tall} high, ends, its colours what they are there. */
        void fade(final int layer, final float x0, final float y0, final float x1, final float y1, final int top,
                  final int foot, final float tall) {
            final float from = Math.max(0, y0);
            final float to = Math.min(tall, y1);
            if (to > from) {
                this.band(layer, x0, from, x1, to, between(top, foot, (from - y0) / (y1 - y0)),
                        between(top, foot, (to - y0) / (y1 - y0)));
            }
        }

        void quad(final int layer, final float x0, final float y0, final int c0, final float x1, final float y1,
                  final int c1, final float x2, final float y2, final int c2, final float x3, final float y3,
                  final int c3) {
            final float z = layer * LAYER * this.towards;
            this.glow.addVertex(this.at, x0, y0, z).setColor(c0);
            this.glow.addVertex(this.at, x1, y1, z).setColor(c1);
            this.glow.addVertex(this.at, x2, y2, z).setColor(c2);
            this.glow.addVertex(this.at, x3, y3, z).setColor(c3);
        }

        /* The strength between two of the same colour. */
        private static int between(final int from, final int to, final float share) {
            final int alpha = Math.round((from >>> ALPHA) + ((to >>> ALPHA) - (from >>> ALPHA)) * share);
            return alpha << ALPHA | from & ~(FULL << ALPHA);
        }
    }

    /**
     * A hologram's light, each as 0xAARRGGBB.
     *
     * @param cast      what the picture is seen through
     * @param rule      the rules along its top and foot
     * @param sheetFoot the sheet of light at the emitter
     * @param sheetTop  the same at the picture's foot
     * @param line      the fine lines on the picture
     * @param mote      what rises in the sheet
     * @param ring      the emitter's rings
     * @param band      the band of light, the glow at the foot and what spills past the picture
     */
    private record Light(int cast, int rule, int sheetFoot, int sheetTop, int line, int mote, int ring, int band) {
    }
}
