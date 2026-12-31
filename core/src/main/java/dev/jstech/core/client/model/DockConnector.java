/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.jstech.core.JsCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The connector a block that docks face to face pushes out of its face to meet another's: a flange with the mating
 * face on its end, a hood behind it, the cable's rubber boot behind that with a band of its kind's colour, and, once
 * docked, the steel clips over the joint. In, its mating face sits in the mouth; out, the mouth behind it is dark, as
 * the block's own model draws it. Everything is drawn in sixteenths of a block out of the face, turned to the way the
 * block faces.
 */
@ApiStatus.Experimental
public final class DockConnector {

    /** The steel of the flange and the clip, the hood's and the boot's, which every connector shares. */
    public static final ResourceLocation FLANGE = art("flange");
    public static final ResourceLocation HOOD = art("hood");
    public static final ResourceLocation BOOT = art("boot");
    public static final ResourceLocation CLIP = art("clip");
    /* How deep the flange and the hood are, and half the clip's length, in sixteenths. */
    private static final float FLANGE_DEEP = 2;
    private static final float HOOD_DEEP = 6;
    private static final float CLIP_HALF = 1.5F;
    private static final float CLIP_THICK = 0.7F;
    /* The band stands this much proud of the boot, and of the hood. */
    private static final float BAND_PROUD = 0.2F;
    /* The band on the hood shows once this much of it is out. */
    private static final float HOOD_SHOWS = 3;
    /* How far proud of the face the mating face sits while the connector is in, so the two never fight. */
    private static final float MOUTH_LIFT = 0.02F;
    /* How the game lights a block's faces: its top, its sides across and along, its bottom. */
    private static final float TOP = 1.0F;
    private static final float ACROSS = 0.8F;
    private static final float ALONG = 0.6F;
    private static final float BOTTOM = 0.5F;
    private static final float SIXTEENTH = 1 / 16F;
    private static final int TEXELS = 16;

    private DockConnector() {
    }

    /**
     * Draws the connector {@code reach} sixteenths out of a block facing {@code facing}, in the pose of the block's
     * own corner, with its clips closed when {@code docked}.
     */
    public static void draw(final PoseStack poses, final MultiBufferSource buffers, final int light,
                            final Direction facing, final float reach, final boolean docked, final Look look) {
        final float out = Math.max(MOUTH_LIFT, reach);
        final VertexConsumer consumer = buffers.getBuffer(RenderType.solid());
        poses.pushPose();
        poses.translate(0.5, 0.5, 0.5);
        turnTo(poses, facing);
        final Pen pen = new Pen(consumer, poses.last(), light);
        final float hoodBack = Math.max(0, out - FLANGE_DEEP - HOOD_DEEP);
        if (hoodBack > 0) {
            pen.box(0, hoodBack, look.boot(), sprite(look.bootArt()), CommonColors.WHITE, null);
            pen.box(Math.max(0, hoodBack - 1), hoodBack, look.boot().grown(BAND_PROUD), sprite(look.band()),
                    look.bandTint(), null);
        }
        final float hoodFront = Math.max(0, out - FLANGE_DEEP);
        if (hoodFront > hoodBack) {
            pen.box(hoodBack, hoodFront, look.hood(), sprite(HOOD), CommonColors.WHITE, null);
            if (look.bandOnHood() && hoodFront - hoodBack > HOOD_SHOWS) {
                final float middle = (hoodBack + hoodFront) / 2;
                pen.box(middle - 0.5F, middle + 0.5F, look.hood().grown(BAND_PROUD / 2), sprite(look.band()),
                        look.bandTint(), null);
            }
        }
        pen.box(hoodFront, out, look.flange(), sprite(FLANGE), CommonColors.WHITE, look.mating());
        if (docked) {
            clips(pen, out, look);
        }
        poses.popPose();
    }

    private static void clips(final Pen pen, final float out, final Look look) {
        final TextureAtlasSprite steel = sprite(CLIP);
        final Section flange = look.flange();
        final float across = (flange.left() + flange.right()) / 2;
        final float up = (flange.bottom() + flange.top()) / 2;
        pen.box(out - CLIP_HALF, out, new Section(across - CLIP_HALF, across + CLIP_HALF, flange.top(),
                flange.top() + CLIP_THICK), steel, CommonColors.WHITE, null);
        pen.box(out - CLIP_HALF, out, new Section(flange.right(), flange.right() + CLIP_THICK, up - CLIP_HALF,
                up + CLIP_HALF), steel, CommonColors.WHITE, null);
        if (look.clipBothSides()) {
            pen.box(out - CLIP_HALF, out, new Section(flange.left() - CLIP_THICK, flange.left(), up - CLIP_HALF,
                    up + CLIP_HALF), steel, CommonColors.WHITE, null);
        }
    }

    /* Turns the pose so that out of the face is +X, as the parts are given. */
    private static void turnTo(final PoseStack poses, final Direction facing) {
        switch (facing) {
            case WEST -> poses.mulPose(Axis.YP.rotationDegrees(180));
            case NORTH -> poses.mulPose(Axis.YP.rotationDegrees(90));
            case SOUTH -> poses.mulPose(Axis.YP.rotationDegrees(-90));
            case UP -> poses.mulPose(Axis.ZP.rotationDegrees(90));
            case DOWN -> poses.mulPose(Axis.ZP.rotationDegrees(-90));
            default -> {
            }
        }
    }

    private static TextureAtlasSprite sprite(final ResourceLocation art) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(art);
    }

    private static ResourceLocation art(final String name) {
        return ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "block/portable_interface/" + name);
    }

    /**
     * What a connector of a kind looks like.
     *
     * @param flange        its flange's section across the face
     * @param hood          its hood's
     * @param boot          its boot's
     * @param bootArt       the boot's rubber
     * @param mating        the mating face on its end
     * @param band          the band's art
     * @param bandTint      the colour the band is tinted by, white to leave it as it is
     * @param bandOnHood    whether the hood carries a band too
     * @param clipBothSides whether a clip closes on each side, rather than on one
     */
    public record Look(Section flange, Section hood, Section boot, ResourceLocation bootArt, Mating mating,
                       ResourceLocation band, int bandTint, boolean bandOnHood, boolean clipBothSides) {

        /** The same, its band tinted another colour. */
        public Look tinted(final int tint) {
            return new Look(this.flange, this.hood, this.boot, this.bootArt, this.mating, this.band, tint,
                    this.bandOnHood, this.clipBothSides);
        }
    }

    /**
     * A mating face: the first {@code wide} by {@code high} texels of {@code art}, drawn over the whole of the flange.
     */
    public record Mating(ResourceLocation art, int wide, int high) {
    }

    /** A part's section across the face as seen facing it, in sixteenths from its left and its bottom. */
    public record Section(float left, float right, float bottom, float top) {

        Section grown(final float by) {
            return new Section(this.left - by, this.right + by, this.bottom - by, this.top + by);
        }
    }

    /* What the parts are drawn with: the buffer, the pose turned to the face, and the light around the connector. */
    private record Pen(VertexConsumer consumer, PoseStack.Pose pose, int light) {

        /*
         * A box from {@code from} to {@code to} sixteenths out of the face over {@code section}, its faces cut from
         * {@code sprite} a texel a sixteenth and tinted by {@code tint}; its outer end shows {@code end} as it is, the
         * connector's mating face, when there is one.
         */
        void box(final float from, final float to, final Section section, final TextureAtlasSprite sprite,
                 final int tint, final @Nullable Mating end) {
            final float x0 = 0.5F + from * SIXTEENTH;
            final float x1 = 0.5F + to * SIXTEENTH;
            final float z0 = (section.left() - 8) * SIXTEENTH;
            final float z1 = (section.right() - 8) * SIXTEENTH;
            final float y0 = (section.bottom() - 8) * SIXTEENTH;
            final float y1 = (section.top() - 8) * SIXTEENTH;
            final float length = to - from;
            final float across = section.right() - section.left();
            final float high = section.top() - section.bottom();
            this.quad(tint, TOP, Direction.UP, sprite, length, across, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
            this.quad(tint, BOTTOM, Direction.DOWN, sprite, length, across,
                    x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0);
            this.quad(tint, ACROSS, Direction.SOUTH, sprite, length, high,
                    x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1);
            this.quad(tint, ACROSS, Direction.NORTH, sprite, length, high,
                    x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0);
            if (end == null) {
                this.quad(tint, ALONG, Direction.EAST, sprite, across, high,
                        x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1);
            } else {
                this.quad(CommonColors.WHITE, ALONG, Direction.EAST, sprite(end.art()), end.wide(), end.high(),
                        x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1);
            }
            if (from > 0) {
                this.quad(tint, ALONG, Direction.WEST, sprite, across, high,
                        x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0);
            }
        }

        /*
         * One face: four corners from its top left going clockwise as seen from outside, the sprite's first {@code u}
         * by {@code v} texels across it. They are handed to the game the other way round, counter-clockwise, which is
         * the side a solid face is drawn from.
         */
        private void quad(final int tint, final float shade, final Direction faces, final TextureAtlasSprite sprite,
                          final float u, final float v, final float... corners) {
            final float u0 = sprite.getU0();
            final float u1 = sprite.getU(Math.min(1F, u / TEXELS));
            final float v0 = sprite.getV0();
            final float v1 = sprite.getV(Math.min(1F, v / TEXELS));
            final float[][] uvs = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
            final int r = (int) ((tint >> 16 & 0xFF) * shade);
            final int g = (int) ((tint >> 8 & 0xFF) * shade);
            final int b = (int) ((tint & 0xFF) * shade);
            for (int k = 3; k >= 0; k--) {
                this.consumer.addVertex(this.pose, corners[k * 3], corners[k * 3 + 1], corners[k * 3 + 2])
                        .setColor(r, g, b, 255).setUv(uvs[k][0], uvs[k][1]).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(this.light).setNormal(this.pose, faces.getStepX(), faces.getStepY(),
                                faces.getStepZ());
            }
        }
    }
}
